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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

import java.util.HashSet;

//stands on one tile of a creature bigger than a tile, and hands everything that happens
//there over to the whole
public class MobPart extends Mob {

	{
		state = PASSIVE;
		EXP = 0;
		HP = HT = 1;
	}

	public Mob whole;

	//the creature itself, whichever of its tiles was found
	public static Char body( Char ch ) {
		return ch instanceof MobPart ? ((MobPart) ch).whole : ch;
	}

	//the four tiles of a 2x2 creature, its position is the bottom left one
	public static int[] square( int anchor ) {
		int w = Dungeon.level.width();
		return new int[]{ anchor, anchor + 1, anchor - w, anchor - w + 1 };
	}

	//how far the closest of some tiles is from a cell
	public static int gap( int[] tiles, int cell ) {
		int best = Integer.MAX_VALUE;
		for (int tile : tiles) {
			best = Math.min( best, Dungeon.level.distance( tile, cell ) );
		}
		return best;
	}

	public static int closest( int[] tiles, int cell ) {
		int best = tiles[0];
		for (int tile : tiles) {
			if (Dungeon.level.trueDistance( tile, cell ) < Dungeon.level.trueDistance( best, cell )) {
				best = tile;
			}
		}
		return best;
	}

	//true if all of them are on the map and open
	public static boolean clear( boolean[] open, int[] tiles ) {
		for (int tile : tiles) {
			if (!Dungeon.level.insideMap( tile ) || !open[tile]) return false;
		}
		return true;
	}

	@Override
	protected boolean act() {
		//left over if the whole went somewhere without it
		if (whole == null || !Dungeon.level.mobs.contains( whole )) {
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
		((BigMob) whole).hurt( pos, dmg, src );
	}

	@Override
	public void die( Object cause ) {
		whole.die( cause );
	}

	//never a kill of its own, and the buffs it shows belong to the whole
	@Override
	public void destroy() {
		HP = 0;
		Actor.remove( this );
		Dungeon.level.mobs.remove( this );
	}

	@Override
	public boolean isAlive() {
		return whole instanceof BigMob ? whole.isAlive() : super.isAlive();
	}

	//effects land on the whole, never on a part
	@Override
	public synchronized boolean add( Buff buff ) {
		buff.target = whole;
		return whole.add( buff );
	}

	@Override
	public synchronized <T extends Buff> T buff( Class<T> c ) {
		if (whole == null) return super.buff( c );
		return whole.buff( c );
	}

	@Override
	public synchronized <T extends Buff> HashSet<T> buffs( Class<T> c ) {
		if (whole == null) return super.buffs( c );
		return whole.buffs( c );
	}

	@Override
	public HashSet<Property> properties() {
		if (whole == null) return super.properties();
		return whole.properties();
	}

	@Override
	public boolean isImmune( Class effect ) {
		return whole.isImmune( effect );
	}

	@Override
	public float resist( Class effect ) {
		return whole.resist( effect );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return whole.isInvulnerable( effect );
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return whole.defenseSkill( enemy );
	}

	@Override
	public int drRoll() {
		return whole.drRoll();
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		return whole.defenseProc( enemy, damage );
	}

	//every tile sees it coming, or not, together
	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		return whole.surprisedBy( enemy, attacking );
	}

	@Override
	public String name() {
		return whole.name();
	}

	@Override
	public String description() {
		return whole.description();
	}

	//rage scrolls, alarms and noises call every creature. the whole answers for itself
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
		//never seen, the wholes own sprite covers this tile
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
				//the wholes own bar is enough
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

			//words like dodged show over the whole instead of being lost
			@Override
			public void showStatus( int color, String text, Object... args ) {
				if (whole.sprite != null) whole.sprite.showStatus( color, text, args );
			}

			@Override
			public void showStatusWithIcon( int color, String text, int icon, Object... args ) {
				if (whole.sprite != null) whole.sprite.showStatusWithIcon( color, text, icon, args );
			}

			//so hits on a big enemy still show
			@Override
			public void flash() {
				if (whole instanceof BigMob && whole.sprite != null && !whole.sprite.blocked) whole.sprite.flash();
			}

			@Override
			public void bloodBurstA( PointF from, int damage ) {
				if (whole instanceof BigMob && whole.sprite != null) whole.sprite.bloodBurstA( from, damage );
			}

			@Override
			public void update() {
				super.update();
				visible = false;
			}
		};
	}

}
