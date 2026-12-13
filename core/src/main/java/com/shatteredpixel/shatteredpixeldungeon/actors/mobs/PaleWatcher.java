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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Shadows;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.StillGalleryLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PaleWatcherSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PaleWatcher extends Mob {

	//a fifth of your health per grab, and it lets go at least this far away
	public static final float GRAB = 0.2f;
	public static final int FAR = 10;

	{
		spriteClass = PaleWatcherSprite.class;

		HP = HT = 1;
		EXP = 0;
		state = HUNTING;

		//can't be corrupted or dreaded, and wands and bombs that push or swap bosses skip it
		properties.add( Property.BOSS );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public boolean isImmune( Class effect ) {
		//no buff gets to stick, good or bad
		return Buff.class.isAssignableFrom( effect ) || super.isImmune( effect );
	}

	@Override
	protected boolean act() {
		Hero hero = Dungeon.hero;

		//frozen while you can see it
		if (!hero.isAlive() || seenBy( hero )) {
			spend( TICK );
			return true;
		}

		int oldPos = pos;
		boolean[] open = null;
		for (int i = 0; i < 2 && !Dungeon.level.adjacent( pos, hero.pos ); i++) {
			if (open == null) open = openCells();
			int step = PathFinder.getStep( pos, hero.pos, open );
			if (step == -1 || step == pos || Actor.findChar( step ) != null) break;
			move( step );
		}
		spend( TICK );

		if (Dungeon.level.adjacent( pos, hero.pos )) {
			grab( hero, oldPos );
			return true;
		}
		return moveSprite( oldPos, pos );
	}

	private boolean[] sight;

	//your own eyes only, within the hall's 3 tiles. Mind vision, a dragon's sight or a light don't count
	private boolean seenBy( Hero hero ) {
		if (hero.buff( Blindness.class ) != null || hero.buff( Shadows.class ) != null) return false;
		int range = Math.min( StillGalleryLevel.SIGHT, Math.round( hero.viewDistance ) );
		if (Dungeon.level.distance( pos, hero.pos ) > range) return false;
		int w = Dungeon.level.width();
		if (sight == null || sight.length != Dungeon.level.length()) sight = new boolean[Dungeon.level.length()];
		ShadowCaster.castShadow( hero.pos % w, hero.pos / w, w, sight, Dungeon.level.losBlocking, range );
		return sight[pos];
	}

	//floor it may end a step on, going around anyone else who is standing in the way
	private boolean[] openCells() {
		boolean[] open = new boolean[Dungeon.level.length()];
		for (int cell = 0; cell < open.length; cell++) {
			open[cell] = Dungeon.level.passable[cell] && StillGalleryLevel.canStand( cell );
		}
		for (Char ch : Actor.chars()) {
			if (ch != this && ch != Dungeon.hero) open[ch.pos] = false;
		}
		return open;
	}

	private void grab( Hero hero, int oldPos ) {
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		GLog.n( Messages.get( this, "grab" ) );

		//straight off your health, armor never gets a say
		hero.damage( Math.max( 1, Math.round( hero.HT * GRAB ) ), this );
		if (!hero.isAlive()) {
			moveSprite( oldPos, pos );
			if (sprite.visible) sprite.attack( hero.pos );
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "grab_kill" ) );
			return;
		}
		letGo( hero );
	}

	//somewhere far away, so one grab can't turn into three
	private void letGo( Hero hero ) {
		PathFinder.buildDistanceMap( hero.pos, Dungeon.level.passable );
		ArrayList<Integer> spots = new ArrayList<>();
		int farthest = pos, most = 0;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			int distance = PathFinder.distance[cell];
			if (distance == Integer.MAX_VALUE || !Dungeon.level.passable[cell] || !StillGalleryLevel.canStand( cell )
					|| Actor.findChar( cell ) != null) continue;
			if (distance >= FAR) {
				spots.add( cell );
			} else if (distance > most) {
				most = distance;
				farthest = cell;
			}
		}
		int to = spots.isEmpty() ? farthest : Random.element( spots );

		if (Dungeon.level.heroFOV[pos]) CellEmitter.get( pos ).burst( Speck.factory( Speck.LIGHT ), 6 );
		move( to, false );
		sprite.place( to );
	}

}
