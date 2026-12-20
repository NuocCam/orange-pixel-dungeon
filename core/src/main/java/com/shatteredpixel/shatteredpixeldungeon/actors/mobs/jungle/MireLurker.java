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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.jungle;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MireLurkerSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//waits under the jungle's water and grabs whatever wades past. It climbs out to chase, unlike a piranha
public class MireLurker extends JungleAnimal {

	//a gripped target can't be gripped again for this long, so two of them can't hold it in place
	public static final float GRIP_COOLDOWN = 5f;

	{
		spriteClass = MireLurkerSprite.class;

		HP = HT = 14;
		defenseSkill = 8;

		EXP = 3;
		maxLvl = 9;

		loot = MysteryMeat.class;
		lootChance = 0.2f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 7 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 2);
	}

	@Override
	public int berryTurns() {
		return 3;
	}

	@Override
	protected boolean act() {
		boolean hidden = Dungeon.level.water[pos] && state != HUNTING && state != FLEEING;
		Submerged under = buff( Submerged.class );
		if (hidden && under == null){
			Buff.affect( this, Submerged.class );
		} else if (!hidden && under != null){
			under.detach();
			if (Dungeon.level.water[pos]) {
				Splash.at( pos, 0x5E7A4A, 6 );
				if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play( Assets.Sounds.WATER );
			}
		}
		return super.act();
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy.buff( GripCooldown.class ) == null && !enemy.flying){
			Buff.prolong( enemy, Roots.class, 1f );
			Buff.affect( enemy, GripCooldown.class, GRIP_COOLDOWN );
		}
		return damage;
	}

	//out of sight under the water until it starts hunting
	public static class Submerged extends Buff {

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )){
				target.invisible++;
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			target.invisible--;
			super.detach();
		}

		//just a faint shape under the surface
		@Override
		public void fx( boolean on ) {
			if (target.sprite == null) return;
			target.sprite.alpha( on ? 0.25f : 1f );
		}
	}

	public static class GripCooldown extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}
	}
}
