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

import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//run from cover to cover: two steps in the sentry's sight are free, the third is a shot
public class SentryGate extends RoomPuzzle {

	//the sentry counts this down by the hero's own time, so it fires on the third step. Not much
	//under 3, or armor a little too heavy for him would bring the shot on the second
	private static final float DELAY = 2.9f;
	//pillar layouts tried before the one by hand, a test sets it to 0 to see that one
	public static int tries = 1000;

	//the vault within its walls, D is its door
	private static final String[] BY_HAND = {
			"#..#CS.",
			".##....",
			"....#..",
			"#......",
			".....#.",
			"...#...",
			"...#...",
			"#####D#"
	};

	//only needed while it is built
	private int sentry, chest, reached;

	//pillars start at random, then one or two are moved about while it gets no worse
	@Override
	protected void fill() {
		int best = Integer.MAX_VALUE, age = 0;
		int[] kept = new int[level.length()];
		for (int i = 0; i < tries && best > 0; i++){
			//stuck, so a fresh start
			if (i == 0 || ++age > 40){
				roll();
				best = score();
				age = 0;
				continue;
			}
			System.arraycopy( level.map, 0, kept, 0, kept.length );
			for (int moves = Random.IntRange( 1, 2 ); moves > 0; moves--){
				int from, to;
				do from = inside(); while (level.map[from] != Terrain.WALL);
				do to = inside(); while (!takesPillar( to ));
				level.map[from] = Terrain.EMPTY;
				level.map[to] = Terrain.WALL;
			}
			int score = score();
			if (score > best){
				System.arraycopy( kept, 0, level.map, 0, kept.length );
			} else {
				if (score < best) age = 0;
				best = score;
			}
		}
		if (best > 0){
			byHand();
			score();
		}

		SentryRoom.Sentry mob = new SentryRoom.Sentry();
		mob.pos = sentry;
		mob.guard( left, top, right, bottom, DELAY );
		level.mobs.add( mob );
		level.drop( SentryRoom.prize( level ), chest ).type = Heap.Type.CHEST;
	}

	private int inside(){
		return left+1 + Random.Int( 7 ) + (top+1 + Random.Int( 7 ))*level.width();
	}

	//never on the sentry, the chest or right in the doorway
	private boolean takesPillar( int cell ){
		return cell != door - level.width() && (level.map[cell] == Terrain.EMPTY || level.map[cell] == Terrain.EMPTY_SP);
	}

	//the sentry at the far wall with the chest beside it
	private void roll(){
		int w = level.width(), x = left+2 + Random.Int( 5 );
		shell();
		sentry = x + (top+1)*w;
		chest = sentry + (Random.Int( 2 ) == 0 ? -1 : 1);
		door = left+1 + Random.Int( 7 ) + bottom*w;
		level.map[sentry] = level.map[chest] = Terrain.PEDESTAL;
		level.map[door] = Terrain.DOOR;
		for (int pillars = Random.IntRange( 10, 15 ); pillars > 0; ){
			int cell = inside();
			if (takesPillar( cell )){
				level.map[cell] = Terrain.WALL;
				pillars--;
			}
		}
	}

	private void byHand(){
		shell();
		for (int y = 0; y < BY_HAND.length; y++){
			for (int x = 0; x < 7; x++){
				int cell = left+1 + x + (top+1 + y)*level.width();
				char c = BY_HAND[y].charAt( x );
				if (c == '#')      level.map[cell] = Terrain.WALL;
				else if (c == 'S') level.map[sentry = cell] = Terrain.PEDESTAL;
				else if (c == 'C') level.map[chest = cell] = Terrain.PEDESTAL;
				else if (c == 'D') level.map[door = cell] = Terrain.DOOR;
			}
		}
	}

	//lays the floor the sentry sees, which is also how it picks whom to shoot. 0 for a layout
	//which will do: the harmless way is a detour and the straight one gets you shot 3 or 4 times
	private int score(){
		int w = level.width();
		boolean[] blocking = new boolean[level.length()], sees = new boolean[level.length()];
		for (int i = 0; i < blocking.length; i++){
			blocking[i] = (Terrain.flags[level.map[i]] & Terrain.LOS_BLOCKING) != 0;
		}
		ShadowCaster.castShadow( sentry % w, sentry / w, w, sees, blocking, 8 );
		for (int y = top+1; y < bottom; y++){
			for (int x = left+1; x < right; x++){
				int cell = x + y*w;
				if (level.map[cell] == Terrain.EMPTY || level.map[cell] == Terrain.EMPTY_SP){
					level.map[cell] = sees[cell] ? Terrain.EMPTY_SP : Terrain.EMPTY;
				}
			}
		}

		int[] straight = straight( sentry, chest );
		if (straight == null) return Integer.MAX_VALUE;
		ArrayList<Integer> way = way( sentry, chest );
		//the further the solver got, the nearer it is to a way
		if (way == null) return 1000 - reached;
		return 10*Math.max( 0, straight[0]+4 - (way.size()-1) )
				+ Math.max( 0, 3 - straight[1] ) + Math.max( 0, straight[1] - 4 );
	}

	//the vault's floor, its door and the cell in front of that
	private boolean walks( int cell, int sentry ){
		return cell == door + level.width()
				|| offLimits( cell ) && cell != sentry && level.map[cell] != Terrain.WALL;
	}

	//turns in its sight after one more on this cell
	private int seen( int cell, int before ){
		return level.map[cell] == Terrain.EMPTY_SP ? before+1 : 0;
	}

	//turns and shots of someone who goes straight in and out, null if he cant get there
	public int[] straight( int sentry, int chest ){
		int front = door + level.width();
		boolean[] open = new boolean[level.length()];
		for (int i = 0; i < open.length; i++) open[i] = walks( i, sentry );

		PathFinder.Path in = PathFinder.find( front, chest, open );
		if (in == null) return null;
		int turns = in.size(), shots = 0, count = 0, last = front;
		for (int cell : in){
			if (cell == chest) break;
			count = seen( cell, count );
			if (count > 2) shots++;
			last = cell;
		}
		//opening the chest is a turn too. Stepping onto it and picking up are safe
		if (seen( last, count ) > 2) shots++;
		turns += 2;

		PathFinder.Path out = PathFinder.find( chest, front, open );
		turns += out.size();
		count = 0;
		for (int cell : out){
			count = seen( cell, count );
			if (count > 2) shots++;
		}
		return new int[]{turns, shots};
	}

	//the shortest way in and out without a shot, from in front of the door and back. A state is
	//cell*9 + what was done with the chest*3 (shut, open, taken) + turns in sight
	public ArrayList<Integer> way( final int sentry, final int chest ){
		final int front = door + level.width();
		Search search = new Search(){
			@Override
			protected int[] next( int state ) {
				int cell = state/9, done = state/3 % 3, count = state % 3;
				int[] next = new int[9];
				for (int i = 0; i < 8; i++){
					int to = cell + PathFinder.NEIGHBOURS8[i];
					boolean fits = walks( to, sentry ) && (done > 0 || to != chest);
					next[i] = fits ? state( to, done, count ) : -1;
				}
				if (done == 0 && level.adjacent( cell, chest )) next[8] = state( cell, 1, count );
				else if (done == 1 && cell == chest)            next[8] = state( cell, 2, count );
				else                                            next[8] = -1;
				return next;
			}

			private int state( int cell, int done, int count ){
				int now = seen( cell, count );
				return now > 2 ? -1 : cell*9 + done*3 + now;
			}

			@Override
			protected boolean goal( int state ) {
				return state/9 == front && state/3 % 3 == 2;
			}
		};
		ArrayList<Integer> way = search.way( front*9, level.length()*9 );
		reached = search.reached;
		return way;
	}

	@Override
	public String tileName( int tile ) {
		return tile == Terrain.EMPTY_SP ? Messages.titleCase( Messages.get( this, "floor_name" ) ) : null;
	}

	@Override
	public String tileDesc( int tile ) {
		return tile == Terrain.EMPTY_SP ? Messages.get( this, "floor_desc" ) : null;
	}
}
