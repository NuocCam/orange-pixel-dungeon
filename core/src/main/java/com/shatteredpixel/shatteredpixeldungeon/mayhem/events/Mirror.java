/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.mayhem.events;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MirrorSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VaultMirrorSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//a tall mirror. Step up to it and your own image comes out to fight
public class Mirror extends RoomEvent {

	private static final String[] MAP = {
			"#############",
			"##b#######b##",
			"#,.........,#",
			"#..n..1..n..#",
			"#....___....#",
			"#.#..___..#.#",
			"#....___....#",
			"#.#..___..#.#",
			"#....___....#",
			"#,....<....,#",
			"#############"
	};

	@Override
	public boolean fits() {
		return (Dungeon.room-1) % 10 + 1 >= 5;
	}

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			spot = cell;
			level.map[cell] = Terrain.EMPTY_SP;
			Mob glass = new Glass();
			glass.pos = cell;
			level.mobs.add( glass );
		}
	}

	@Override
	public void use( int cell ) {
		//nothing to say while your image is out
		if (done) return;
		ask( person().sprite(), name(), Messages.get( this, "ask" ), 0, Messages.get( this, "start" ) );
	}

	@Override
	public void choose( int option ) {
		if (!can( option )) return;
		done = true;
		level.shut();

		Hero hero = Dungeon.hero;
		Mob twin = new Twin();
		twin.HP = twin.HT = Math.round( hero.HT * 0.75f );
		//out of the glass on the side away from you
		for (int step : PathFinder.NEIGHBOURS8) {
			int cell = spot + step;
			if (level.passable[cell] && level.findMob( cell ) == null && cell != hero.pos
					&& (twin.pos == 0 || level.trueDistance( cell, hero.pos ) > level.trueDistance( twin.pos, hero.pos ))) {
				twin.pos = cell;
			}
		}
		twin.state = twin.HUNTING;
		DimensionalSundial.applyToNewMob( twin );
		GameScene.add( twin );
		level.occupyCell( twin );
		save();
	}

	@Override
	public void won() {
		person().gone();
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		say( "broken" );
		//opens like any pick, once the room is won
		Buff.affect( Dungeon.hero, RoomTracker.class ).pending++;
	}

	public static class Glass extends Person {

		{
			spriteClass = VaultMirrorSprite.class;
		}

		@Override
		public String name() {
			return Messages.get( Mirror.class, "name" );
		}

		@Override
		public String description() {
			return Messages.get( Mirror.class, "ask" );
		}
	}

	//you, only a bit weaker: no rings, enchantments or glyphs
	public static class Twin extends Mob {

		{
			spriteClass = TwinSprite.class;

			defenseSkill = 1;
			EXP = 0;
		}

		private KindOfWeapon weapon() {
			KindOfWeapon weapon = Dungeon.hero.belongings.weapon();
			if (weapon != null) return weapon;
			//putting yours away doesnt disarm it
			for (Item item : Dungeon.hero.belongings.backpack) {
				if (item instanceof MeleeWeapon && ((MeleeWeapon) item).STRReq() <= Dungeon.hero.STR()
						&& (weapon == null || ((MeleeWeapon) item).tier > ((MeleeWeapon) weapon).tier)) {
					weapon = (MeleeWeapon) item;
				}
			}
			return weapon;
		}

		@Override
		public int damageRoll() {
			//your fists, without a ring or anything else you hit harder with
			int damage = weapon() != null ? weapon().damageRoll( this )
					: Random.NormalIntRange( 1, Math.max( 1, Dungeon.hero.STR() - 8 ) );
			return Math.max( 1, Math.round( damage * 0.6f ) );
		}

		@Override
		public int attackSkill( Char target ) {
			float skill = 9 + Dungeon.hero.lvl;
			if (weapon() != null) skill *= weapon().accuracyFactor( this, target );
			return (int) skill;
		}

		@Override
		public int defenseSkill( Char enemy ) {
			//the 1 is gone when it is surprised or held
			return super.defenseSkill( enemy ) * (4 + Dungeon.hero.lvl);
		}

		@Override
		public int drRoll() {
			int dr = super.drRoll();
			Armor armor = Dungeon.hero.belongings.armor();
			if (armor != null) dr += Math.round( Random.NormalIntRange( armor.DRMin(), armor.DRMax() ) * 0.6f );
			return dr;
		}

		@Override
		public float attackDelay() {
			float delay = super.attackDelay();
			if (weapon() != null) delay *= weapon().delayFactor( this );
			return delay;
		}

		@Override
		protected boolean canAttack( Char enemy ) {
			if (super.canAttack( enemy )) return true;
			//its own reach, nothing an enchantment adds
			return weapon() instanceof Weapon && Dungeon.level.distance( pos, enemy.pos ) <= ((Weapon) weapon()).RCH
					&& weapon().canReach( this, enemy.pos );
		}
	}

	public static class TwinSprite extends MirrorSprite {

		@Override
		public void updateArmor() {
			updateArmor( Dungeon.hero.tier() );
		}
	}
}
