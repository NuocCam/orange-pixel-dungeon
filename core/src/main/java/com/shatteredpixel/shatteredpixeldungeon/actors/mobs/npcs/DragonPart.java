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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

import java.util.HashSet;

//the grown dragon is 2x2, one of these stands on each of its other three tiles and hands
//everything that happens there over to the dragon
public class DragonPart extends Mob {

	{
		alignment = Alignment.ALLY;
		state = PASSIVE;
		EXP = 0;
		HP = HT = 1;
	}

	public AdultDragon dragon;

	@Override
	protected boolean act() {
		//left over if the dragon went somewhere without it
		if (dragon == null || !Dungeon.level.mobs.contains( dragon )) {
			Actor.remove( this );
			if (sprite != null) sprite.killAndErase();
			Dungeon.level.mobs.remove( this );
		} else {
			spend( TICK );
		}
		return true;
	}

	@Override
	public void damage( int dmg, Object src ) {
		dragon.hurt( pos, dmg, src );
	}

	@Override
	public void die( Object cause ) {
		dragon.die( cause );
	}

	//effects land on the dragon, never on a part
	@Override
	public synchronized boolean add( Buff buff ) {
		buff.target = dragon;
		return dragon.add( buff );
	}

	@Override
	public synchronized <T extends Buff> T buff( Class<T> c ) {
		if (dragon == null) return super.buff( c );
		return dragon.buff( c );
	}

	@Override
	public synchronized <T extends Buff> HashSet<T> buffs( Class<T> c ) {
		if (dragon == null) return super.buffs( c );
		return dragon.buffs( c );
	}

	@Override
	public HashSet<Property> properties() {
		if (dragon == null) return super.properties();
		return dragon.properties();
	}

	@Override
	public boolean isImmune( Class effect ) {
		return dragon.isImmune( effect );
	}

	@Override
	public float resist( Class effect ) {
		return dragon.resist( effect );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return dragon.isInvulnerable( effect );
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return dragon.defenseSkill( enemy );
	}

	@Override
	public int drRoll() {
		return dragon.drRoll();
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		return dragon.defenseProc( enemy, damage );
	}

	@Override
	public String name() {
		return dragon.name();
	}

	@Override
	public String description() {
		return dragon.description();
	}

	//rage scrolls, alarms and noises call every creature. the dragon ignores them, so do these
	@Override
	public void beckon( int cell ) {
	}

	//too big to swap places with
	@Override
	public boolean interact( Char c ) {
		return true;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public CharSprite sprite() {
		//never seen, the dragons own sprite covers this tile
		return new MobSprite() {
			{
				texture( Assets.Sprites.ADULT_DRAGON );
				idle = new Animation( 1, true );
				idle.frames( new TextureFilm( texture, 16, 16 ), 0 );
				run = attack = die = idle;
				play( idle );
			}

			@Override
			public void link( Char ch ) {
				super.link( ch );
				//the dragons own bar is enough
				if (health != null) {
					health.killAndErase();
					health = null;
				}
			}

			//these icons dont care that the sprite is hidden, so never make them
			@Override
			public void showAlert() {
			}

			@Override
			public void showSleep() {
			}

			@Override
			public void showLost() {
			}

			@Override
			public void showInvestigate() {
			}

			//words like dodged show over the dragon instead of being lost
			@Override
			public void showStatus( int color, String text, Object... args ) {
				if (dragon.sprite != null) dragon.sprite.showStatus( color, text, args );
			}

			@Override
			public void showStatusWithIcon( int color, String text, int icon, Object... args ) {
				if (dragon.sprite != null) dragon.sprite.showStatusWithIcon( color, text, icon, args );
			}

			@Override
			public void update() {
				super.update();
				visible = false;
			}
		};
	}

}
