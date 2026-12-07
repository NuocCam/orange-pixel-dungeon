/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ShadowWall;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ElderShadowDragonSprite;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//a dragon as big as the den. All you see is its head coming down the hall with the dark behind it,
//and you can't fight it, only get away
public class ElderShadowDragon extends Mob {

	//how far behind the line it starts, and how long it rests after catching you
	public static final int START_BEHIND = 6;
	public static final int PAUSE_AFTER_CATCH = 2;
	public static final float CATCH_DAMAGE = 0.4f;
	public static final int THROW_AHEAD = 6;

	//the hall is 64 wide with 9 open rows, 1 to 9. its head is on the bottom one, which puts the
	//tall sprite over all of them
	public static final int LAST = 61, TOP_ROW = 1, BOTTOM_ROW = 9;

	{
		spriteClass = ElderShadowDragonSprite.class;

		HP = HT = 1000;
		EXP = 0;
		alignment = Alignment.NEUTRAL;
		state = PASSIVE;

		properties.add(Property.OBJECT);
		properties.add(Property.IMMOVABLE);
	}

	private int front = 0;
	private int pause = 0;
	private int stunned = 0;
	private int catches = 0;

	//the last column the dark has reached
	public int front() {
		return front;
	}

	public void start( int column ) {
		front = column;
		pos = BOTTOM_ROW * Dungeon.level.width() + column;
		for (int x = 1; x <= column; x++) cover( x );
	}

	public void stun( float turns ) {
		stunned = Math.max( stunned, Math.round( turns ) );
	}

	private void cover( int column ) {
		for (int row = TOP_ROW; row <= BOTTOM_ROW; row++) {
			GameScene.add( Blob.seed( row * Dungeon.level.width() + column, 1, ShadowWall.class ) );
		}
	}

	@Override
	protected boolean act() {
		if (stunned > 0) {
			stunned--;
		} else if (pause > 0) {
			pause--;
		} else {
			if (front < LAST) {
				front++;
				int from = pos;
				pos = BOTTOM_ROW * Dungeon.level.width() + front;
				cover( front );
				if (sprite != null) moveSprite( from, pos );
			}
			catchAll();
		}
		spend( TICK );
		return true;
	}

	//everyone in the dark gets hurt and thrown out in front of it. only the hero makes it rest
	private void catchAll() {
		int width = Dungeon.level.width();
		ArrayList<Char> caught = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			int row = ch.pos / width;
			if (ch != this && ch.isAlive() && row >= TOP_ROW && row <= BOTTOM_ROW && ch.pos % width <= front) {
				caught.add( ch );
			}
		}
		for (Char ch : caught) {
			int dmg = Math.round( ch.HT * CATCH_DAMAGE );
			if (ch == Dungeon.hero) {
				//the first time you get caught it can't be the end of you
				if (catches == 0 && dmg >= ch.HP) dmg = Math.max( 0, ch.HP - 1 );
				catches++;
				pause = PAUSE_AFTER_CATCH;
			}
			ch.damage( dmg, this );
			if (!ch.isAlive()) continue;

			int landing = landing( ch );
			if (landing != -1) {
				if (ch.sprite != null) ch.sprite.interruptMotion();
				ch.move( landing, false );
				if (ch.sprite != null) ch.sprite.place( landing );
			}
		}
	}

	//6 columns on from the dark, as near to the same row as it can be, and closer if the hall runs out
	private int landing( Char ch ) {
		int width = Dungeon.level.width();
		int row = ch.pos / width;
		for (int column = Math.min( front + THROW_AHEAD, LAST ); column > front; column--) {
			for (int step = 0; step <= BOTTOM_ROW - TOP_ROW; step++) {
				for (int sign = -1; sign <= 1; sign += 2) {
					int y = row + sign * step;
					if (y < TOP_ROW || y > BOTTOM_ROW) continue;
					int cell = y * width + column;
					if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null
							&& Dungeon.level.traps.get( cell ) == null) {
						return cell;
					}
				}
			}
		}
		return -1;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean interact( Char c ) {
		return true;
	}

	private static final String FRONT   = "front";
	private static final String PAUSE   = "pause";
	private static final String STUNNED = "stunned";
	private static final String CATCHES = "catches";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FRONT, front );
		bundle.put( PAUSE, pause );
		bundle.put( STUNNED, stunned );
		bundle.put( CATCHES, catches );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		front = bundle.getInt( FRONT );
		pause = bundle.getInt( PAUSE );
		stunned = bundle.getInt( STUNNED );
		catches = bundle.getInt( CATCHES );
	}

}
