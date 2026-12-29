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
package com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

//a floor of grates, each flares every third turn by its own beat. An orange one flares after your
//next turn
public class FireWall extends RoomPuzzle {

	//the field of grates, its first row is two below the top wall
	private static final int WIDE = 7, DEEP = 5;
	//rows of beats tried before the ones by hand, a test sets it to 0 to see those
	public static int tries = 500;
	//the far row first
	private static final String BY_HAND = "00000000000000111111111111110000000";

	//of each grate, row by row from the far one. Empty in a room saved with its wall of fire
	public int[] beats = new int[0];
	//turns passed with you in the vault
	public int beat;

	@Override
	protected void fill() {
		int w = level.width();
		shell();
		door = (left+right)/2 + bottom*w;
		for (int x = left+1; x < right; x++){
			level.map[x + (top+1)*w] = Terrain.EMPTY_SP;
		}

		//two prizes past the grates, a honeypot only ever beside a real one
		int first = Random.Int( WIDE ), second = (first + 1 + Random.Int( WIDE-1 )) % WIDE;
		int[] spots = {left+1 + first + (top+1)*w, left+1 + second + (top+1)*w};
		level.drop( MagicalFireRoom.prize( level ), spots[0] );
		level.drop( Random.Int( 2 ) == 0 ? new Honeypot() : MagicalFireRoom.prize( level ), spots[1] );

		beats = new int[WIDE*DEEP];
		if (!roll( spots )){
			for (int i = 0; i < beats.length; i++) beats[i] = BY_HAND.charAt( i ) - '0';
		}

		for (int i = 0; i < beats.length; i++){
			int cell = grate( i );
			level.map[cell] = Terrain.INACTIVE_TRAP;
			Grate grate = new Grate();
			//orange glows, it is next
			grate.active = beats[i] == 1;
			level.setTrap( grate.reveal(), cell );
			if (beats[i] == 0) Blob.seed( cell, 1, Flames.class, level );
		}
	}

	//whole rows flaring together make you wait, so those are rolled first. Then single grates
	//are put out of step, for as long as it stays as hard
	private boolean roll( int[] spots ){
		for (int i = 0; i < tries; i++){
			for (int row = 0; row < DEEP; row++){
				Arrays.fill( beats, row*WIDE, (row+1)*WIDE, Random.Int( 3 ) );
			}
			if (score( spots ) > 0) continue;
			for (int n = 0; n < 30; n++){
				int grate = Random.Int( beats.length ), before = beats[grate];
				beats[grate] = Random.Int( 3 );
				if (score( spots ) > 0) beats[grate] = before;
			}
			return true;
		}
		return false;
	}

	//0 will do: whatever beat you come in on, running straight gets you burnt 3 times or more
	//and the harmless way takes 3 turns longer
	private int score( int[] spots ){
		for (int spot : spots){
			for (int start = 0; start < 3; start++){
				int[] straight = straight( spot, start );
				if (straight[1] < 3) return 1;
				ArrayList<Integer> way = way( spot, start );
				if (way == null || way.size()-1 < straight[0] + 3) return 1;
			}
		}
		return 0;
	}

	public int grate( int i ){
		return left+1 + i%WIDE + (top+2 + i/WIDE)*level.width();
	}

	//which grate is on this cell, -1 for none
	private int grateAt( int cell ){
		int x = cell % level.width() - left-1, y = cell / level.width() - top-2;
		return x >= 0 && x < WIDE && y >= 0 && y < DEEP ? x + y*WIDE : -1;
	}

	private boolean walks( int cell ){
		int x = cell % level.width(), y = cell / level.width();
		return cell == door || x > left && x < right && y > top && y < bottom;
	}

	//a turn which ends here, as the beat moves to this one
	private boolean burns( int cell, int now ){
		int i = grateAt( cell );
		return i != -1 && beats[i] == now % 3;
	}

	//turns and hits of someone who runs from the door to a prize and back
	public int[] straight( int prize, int from ){
		boolean[] open = new boolean[level.length()];
		for (int i = 0; i < open.length; i++) open[i] = walks( i );
		int turns = 0, hits = 0, now = from;
		for (int cell : PathFinder.find( door, prize, open )){
			turns++;
			if (burns( cell, ++now )) hits++;
		}
		//picking it up
		turns++;
		now++;
		for (int cell : PathFinder.find( prize, door, open )){
			turns++;
			if (burns( cell, ++now )) hits++;
		}
		return new int[]{turns, hits};
	}

	//the quickest way from the door to a prize and back without a flare, waiting where it helps.
	//A state is cell*6 + the beat*2 + whether you have the prize
	public ArrayList<Integer> way( final int prize, int from ){
		Search search = new Search(){
			@Override
			protected int[] next( int state ) {
				int cell = state/6, now = state/2 % 3 + 1, got = state % 2;
				int[] next = new int[10];
				for (int i = 0; i < 9; i++){
					int to = cell + PathFinder.NEIGHBOURS9[i];
					next[i] = walks( to ) && !burns( to, now ) ? to*6 + now%3*2 + got : -1;
				}
				next[9] = got == 0 && cell == prize ? cell*6 + now%3*2 + 1 : -1;
				return next;
			}

			@Override
			protected boolean goal( int state ) {
				return state/6 == door && state % 2 == 1;
			}
		};
		return search.way( door*6 + from%3*2, level.length()*6 );
	}

	//the flares only go while you are inside
	@Override
	public void turn() {
		super.turn();
		Hero hero = Dungeon.hero;
		if (beats.length == 0 || !offLimits( hero.pos )) return;
		beat++;

		Blob flames = level.blobs.get( Flames.class );
		for (int i = 0; i < beats.length; i++){
			int cell = grate( i );
			Trap grate = level.traps.get( cell );
			//washed away by a storm cloud, it is back
			if (grate == null) grate = level.setTrap( new Grate().reveal(), cell );
			grate.active = beats[i] == (beat+1) % 3;
			GameScene.updateMap( cell );
			if (flames != null) flames.clear( cell );
			//the room starts without one if nothing was burning
			if (beats[i] == beat % 3) GameScene.add( flames = Blob.seed( cell, 1, Flames.class, level ) );
		}
		//or the emitter would miss some of them
		flames.area.setEmpty();
		flames.setupArea();

		if (burns( hero.pos, beat )){
			//armor is no help against it
			hero.damage( Random.NormalIntRange( 2, 4 + Dungeon.depth ), new GrateFire() );
			if (!hero.isAlive()){
				Dungeon.fail( GrateFire.class );
				GLog.n( Messages.get( GrateFire.class, "ondeath" ) );
			}
		}
	}

	private static final String BEATS	= "beats";
	private static final String BEAT	= "beat";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BEATS, beats );
		bundle.put( BEAT, beat );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//a room saved with its wall of fire
		if (bundle.contains( BEATS )){
			beats = bundle.getIntArray( BEATS );
			beat = bundle.getInt( BEAT );
		}
	}

	//black is dark, orange flares next. Only a picture, the flare is the puzzle's
	public static class Grate extends Trap {

		{
			color = ORANGE;
			shape = GRILL;

			canBeHidden = false;
			canBeSearched = false;
		}

		@Override
		public void activate() {
		}
	}

	//the fire over the grates which just flared, to be seen and nothing else
	public static class Flames extends Blob {

		{
			alwaysVisible = true;
		}

		@Override
		protected void evolve() {
			for (int cell = 0; cell < cur.length; cell++){
				off[cell] = cur[cell];
				volume += off[cell];
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			emitter.pour( FlameParticle.FACTORY, 0.08f );
		}
	}

	//only there to take the blame
	public static class GrateFire {}
}
