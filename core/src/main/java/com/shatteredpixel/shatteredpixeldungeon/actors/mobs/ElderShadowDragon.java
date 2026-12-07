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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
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
	public static final float CLAW_DAMAGE = 0.25f, BREATH_DAMAGE = 0.3f;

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
	//turns it cant line anything up after it comes round
	private int blinded = 0;

	//turns until the next claw or breath is lined up, the cells it has marked and when it lands
	private int gap = 0;
	private ArrayList<Integer> marked = new ArrayList<>();
	private boolean claw = false;
	private int wait = 0;

	public ArrayList<Integer> marked() {
		return new ArrayList<>( marked );
	}

	public boolean clawing() {
		return claw;
	}

	//the last column the dark has reached
	public int front() {
		return front;
	}

	public void start( int column ) {
		front = column;
		pos = BOTTOM_ROW * Dungeon.level.width() + column;
		gap = Random.NormalIntRange( 4, 6 );
		for (int x = 1; x <= column; x++) cover( x );
	}

	public void stun( float turns ) {
		stunned = Math.max( stunned, Math.round( turns ) );
		marked.clear();
		if (sprite instanceof ElderShadowDragonSprite) ((ElderShadowDragonSprite) sprite).stunned();
	}

	public void blind( int turns ) {
		blinded = Math.max( blinded, turns );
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
			if (stunned == 0 && sprite instanceof ElderShadowDragonSprite) ((ElderShadowDragonSprite) sprite).calm();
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
			attack();
		}
		spend( TICK );
		return true;
	}

	//lines up a claw or a breath, and a turn or more later it lands
	private void attack() {
		Hero hero = Dungeon.hero;
		int width = Dungeon.level.width();
		if (!marked.isEmpty()) {
			if (--wait > 0) return;

			for (int cell : marked) {
				Char ch = Actor.findChar( cell );
				if (ch != null && ch != this) ch.damage( Math.round( ch.HT * (claw ? CLAW_DAMAGE : BREATH_DAMAGE) ), this );
				if (sprite != null) CellEmitter.get( cell ).burst( claw ? ShadowParticle.UP : MagicMissile.OrbParticle.BURST, 5 );
			}
			if (!claw && sprite != null && sprite.parent != null) {
				//one fast orb down each row of the breath, from its mouth to the far end
				ArrayList<Integer> ends = new ArrayList<>();
				for (int cell : marked) {
					boolean longest = true;
					for (int other : marked) {
						if (other / width == cell / width && other % width > cell % width) longest = false;
					}
					if (longest) ends.add( cell );
				}
				for (final int end : ends) {
					MagicMissile orb = (MagicMissile) sprite.parent.recycle( MagicMissile.class );
					orb.reset( MagicMissile.ENERGY_ORB, new PointF( sprite.x + 128, sprite.y + 82 ), DungeonTilemap.raisedTileCenterToWorld( end ), new Callback() {
						@Override
						public void call() {
							CellEmitter.center( end ).burst( MagicMissile.OrbParticle.BURST, 14 );
						}
					} );
					orb.setSpeed( 520f );
				}
			}
			if (sprite != null) PixelScene.shake( claw ? 3 : 2, 0.4f );
			marked.clear();
			gap = Random.NormalIntRange( 4, 6 );
			if (sprite instanceof ElderShadowDragonSprite) ((ElderShadowDragonSprite) sprite).calm();
			return;
		}

		if (blinded > 0) {
			blinded--;
			return;
		}

		if (--gap > 0 || !hero.isAlive() || hero.pos % width <= front) return;

		int hx = hero.pos % width, hy = hero.pos / width;
		claw = Random.Int( 2 ) == 0;
		if (claw) {
			//a patch of 3x3 right behind you with you on its edge, so you step on, or one in front of you to go round
			int cx = Random.Int( 2 ) == 0 ? hx - 1 : hx + 3;
			int cy = Math.max( TOP_ROW + 1, Math.min( BOTTOM_ROW - 1, hy + Random.IntRange( -1, 1 ) ) );
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					mark( cx + dx, cy + dy );
				}
			}
		} else {
			//two rows of it down the hall from where you stand, the second one towards the middle
			int other = hy < 5 ? hy + 1 : hy > 5 ? hy - 1 : hy + (Random.Int( 2 ) == 0 ? 1 : -1);
			for (int x = hx; x <= hx + 8; x++) {
				mark( x, hy );
				mark( x, other );
			}
		}
		wait = Math.max( 1, Math.min( 3, (int)Math.ceil( hero.cooldown() ) ) );
		for (int cell : marked) {
			GameScene.targetedCell( cell, wait * TICK );
		}
		if (Dungeon.level.heroFOV[hero.pos]) {
			GLog.w( Messages.get( this, claw ? "claw" : "breath" ) );
			hero.interrupt();
		}
		if (sprite instanceof ElderShadowDragonSprite) ((ElderShadowDragonSprite) sprite).open();
	}

	private void mark( int x, int y ) {
		int cell = y * Dungeon.level.width() + x;
		if (x >= 1 && x <= LAST + 1 && y >= TOP_ROW && y <= BOTTOM_ROW && Dungeon.level.passable[cell] && !marked.contains( cell )) {
			marked.add( cell );
		}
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
				marked.clear();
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
	private static final String BLINDED = "blinded";
	private static final String GAP     = "gap";
	private static final String MARKED  = "marked";
	private static final String CLAW    = "claw";
	private static final String WAIT    = "wait";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FRONT, front );
		bundle.put( PAUSE, pause );
		bundle.put( STUNNED, stunned );
		bundle.put( CATCHES, catches );
		bundle.put( BLINDED, blinded );
		bundle.put( GAP, gap );
		int[] cells = new int[marked.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = marked.get( i );
		bundle.put( MARKED, cells );
		bundle.put( CLAW, claw );
		bundle.put( WAIT, wait );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		front = bundle.getInt( FRONT );
		pause = bundle.getInt( PAUSE );
		stunned = bundle.getInt( STUNNED );
		catches = bundle.getInt( CATCHES );
		blinded = bundle.getInt( BLINDED );
		gap = bundle.getInt( GAP );
		for (int cell : bundle.getIntArray( MARKED )) marked.add( cell );
		claw = bundle.getBoolean( CLAW );
		wait = bundle.getInt( WAIT );
	}

}
