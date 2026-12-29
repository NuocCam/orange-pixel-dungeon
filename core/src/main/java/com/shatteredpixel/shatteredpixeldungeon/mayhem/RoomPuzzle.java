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
package com.shatteredpixel.shatteredpixeldungeon.mayhem;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.VaultGate;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.DarkSlabs;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.FallingVault;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.FireWall;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.GasChamber;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.Lambs;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.Pool;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.Runes;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.SentryGate;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.SmallPit;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

//a quiet room with something locked in a vault in the middle. Walking past is fine
public abstract class RoomPuzzle extends RoomEvent {

	//the class is saved, so new ones can go anywhere
	public static final Class[] ALL = {Pool.class, SentryGate.class, GasChamber.class, FireWall.class,
			FallingVault.class, Runes.class, DarkSlabs.class, Lambs.class, SmallPit.class};

	private static final int WIDTH = 15, TOP = 3;

	//the vault with its walls
	protected int left, top, right, bottom;
	//the vault's own door
	public int door;
	//where its prizes lie, and as what
	public int[] prizes = new int[0];
	private int[] types = new int[0];
	private Class[] kinds = new Class[0];

	//what the vault lends, its answers and bait, and how many of each
	private Class[] lent = new Class[0];
	private int[] given = new int[0];
	//how many of those you carried when you came in, null until counted
	private int[] had;

	protected int wide(){
		return 9;
	}

	protected int high(){
		return 9;
	}

	//the game's own room for the vault, one which has none overrides fill()
	protected SpecialRoom room(){
		return null;
	}

	//wall, doors, a free row, the vault, a free row, the entrance, wall
	@Override
	public String[] map() {
		String[] map = new String[high() + 6];
		map[0] = map[map.length-1] = "###############";
		map[1] = "##b#########b##";
		map[2] = "#c,.d.....d,.s#";
		for (int y = TOP; y < map.length-2; y++){
			int row = y - TOP;
			map[y] = row == 1 ? "#,...........d#" : row == high()-2 ? "#d...........,#"
					: row == high() ? "#.,..d...d..,.#" : "#.............#";
		}
		map[map.length-2] = "#n,....<....,n#";
		return map;
	}

	@Override
	public void build( char c, int cell ) {
	}

	@Override
	public void paint() {
		left = (WIDTH - wide()) / 2;
		right = left + wide() - 1;
		top = TOP;
		bottom = TOP + high() - 1;

		ArrayList<Item> answers = new ArrayList<>();
		//all of it from the room's own generator, so a reload can't change a prize
		seeded( 1 );
		try {
			fill();
			//whatever the vault wants spawned on the floor is its answer
			for (Item item = level.findPrizeItem(); item != null; item = level.findPrizeItem()){
				answers.add( item );
			}
		} finally {
			Random.popGenerator();
		}
		//a painter would set this from the door's type
		level.map[door] = Terrain.DOOR;

		//the answers lie in front of the vault
		int front = door + level.width();
		int[] spots = {front, front - 1, front + 1};
		for (int i = 0; i < answers.size(); i++){
			lend( answers.get( i ), spots[i] );
		}

		ArrayList<Heap> inside = new ArrayList<>();
		for (Heap heap : level.heaps.valueList()){
			if (offLimits( heap.pos ) && !Arrays.asList( lent ).contains( heap.peek().getClass() )) inside.add( heap );
		}
		prizes = new int[inside.size()];
		types = new int[inside.size()];
		kinds = new Class[inside.size()];
		for (int i = 0; i < prizes.length; i++){
			Heap heap = inside.get( i );
			//won from a vault, not found
			for (int n = 0; n < heap.items.size(); n++){
				Item item = heap.items.get( n );
				if (item.getClass() == Gold.class) heap.items.set( n, new PrizeGold().quantity( item.quantity() ) );
			}
			prizes[i] = heap.pos;
			types[i] = heap.type.ordinal();
			kinds[i] = heap.peek().getClass();
		}
	}

	//lays something which is only yours while you are here
	protected void lend( Item item, int cell ){
		level.drop( item.identify( false ), cell );
		int i = Arrays.asList( lent ).indexOf( item.getClass() );
		if (i == -1){
			i = lent.length;
			lent = Arrays.copyOf( lent, i+1 );
			given = Arrays.copyOf( given, i+1 );
			lent[i] = item.getClass();
		}
		given[i] += item.quantity();
	}

	private int[] carried(){
		int[] count = new int[lent.length];
		for (Item item : Dungeon.hero.belongings){
			int i = Arrays.asList( lent ).indexOf( item.getClass() );
			if (i != -1) count[i] += item.quantity();
		}
		return count;
	}

	//as you walk in, or come back to a room you were in
	public void enter(){
		if (had == null) had = carried();
	}

	//through a door: what is left of them goes back, never more than came from here
	public void keep(){
		if (had == null) return;
		int[] now = carried();
		boolean took = false;
		for (int i = 0; i < lent.length; i++){
			for (int n = Math.min( given[i], now[i] - had[i] ); n > 0; n--){
				for (Item item : Dungeon.hero.belongings){
					if (item.getClass() == lent[i]){
						item.detach( Dungeon.hero.belongings.backpack );
						took = true;
						//the bag has changed, so the walk over it starts again
						break;
					}
				}
			}
			given[i] = 0;
		}
		if (took) GLog.i( Messages.get( RoomPuzzle.class, "keeps" ) );
	}

	//paints the vault, its door faces the entrance
	protected void fill(){
		SpecialRoom room = room();
		room.set( left, top, right, bottom );
		//in the middle, or anywhere the room can have one
		Point spot = new Point( (left + right) / 2, bottom );
		if (!room.canConnect( spot )){
			ArrayList<Point> fit = new ArrayList<>();
			for (int x = left+1; x < right; x++){
				if (room.canConnect( new Point( x, bottom ) )) fit.add( new Point( x, bottom ) );
			}
			spot = Random.element( fit );
		}
		door = spot.x + spot.y * level.width();
		room.connected.put( new EmptyRoom(), new Room.Door( spot.x, spot.y ) );
		room.paint( level );
	}

	//bare walls and floor, for a vault laid out here
	protected void shell(){
		for (int y = top; y <= bottom; y++){
			for (int x = left; x <= right; x++){
				boolean wall = x == left || x == right || y == top || y == bottom;
				level.map[x + y*level.width()] = wall ? Terrain.WALL : Terrain.EMPTY;
			}
		}
	}

	@Override
	public boolean offLimits( int cell ) {
		int x = cell % level.width(), y = cell / level.width();
		return x >= left && x <= right && y >= top && y <= bottom;
	}

	@Override
	public void turn() {
		if (!done && taken()){
			done = true;
			obols( 2 );
		}
		if (stuck()) release();
	}

	//a prize picked up, or its chest opened
	private boolean taken(){
		for (int i = 0; i < prizes.length; i++){
			Heap heap = level.heaps.get( prizes[i] );
			if (heap == null || heap.type.ordinal() != types[i]) return true;
			boolean there = false;
			for (Item item : heap.items) there |= item.getClass() == kinds[i];
			if (!there) return true;
		}
		return false;
	}

	//there's no walking back to the entrance from where you are
	public boolean stuck(){
		boolean[] open = new boolean[level.length()];
		for (int i = 0; i < open.length; i++){
			open[i] = level.passable[i] || level.avoid[i] || level.map[i] == Terrain.DOOR;
		}
		PathFinder.buildDistanceMap( Dungeon.hero.pos, open );
		return PathFinder.distance[level.entrance()] == Integer.MAX_VALUE;
	}

	//nobody gets shut in, whatever holds him opens by itself
	protected void release(){
		VaultGate.open( level );
		Blob fire = level.blobs.get( MagicalFireRoom.EternalFire.class );
		if (fire != null && fire.volume > 0) fire.fullyClear();
	}

	@Override
	public void use( int cell ) {
	}

	@Override
	public void choose( int option ) {
	}

	//the shortest way from one state to a goal, breadth first. A state is a cell and a few
	//small numbers packed into one int, a solver says what a turn does to it
	public abstract static class Search {

		//the states one turn on, -1 for a move which isn't one
		protected abstract int[] next( int state );

		protected abstract boolean goal( int state );

		//states got to when there was no way, how near it came
		public int reached;

		//every state is under size. Null if there is no way
		public ArrayList<Integer> way( int start, int size ){
			int[] from = new int[size];
			Arrays.fill( from, -1 );
			from[start] = start;
			ArrayList<Integer> queue = new ArrayList<>();
			queue.add( start );
			for (int i = 0; i < queue.size(); i++){
				int state = queue.get( i );
				if (goal( state )){
					ArrayList<Integer> way = new ArrayList<>();
					for (; state != start; state = from[state]) way.add( 0, state );
					way.add( 0, start );
					return way;
				}
				for (int next : next( state )){
					if (next != -1 && from[next] == -1){
						from[next] = state;
						queue.add( next );
					}
				}
			}
			reached = queue.size();
			return null;
		}
	}

	//gold out of a vault, a run's bank doesn't count it
	public static class PrizeGold extends Gold {
		@Override
		public boolean doPickUp( Hero hero, int pos ) {
			fromSale = true;
			return super.doPickUp( hero, pos );
		}
	}

	private static final String RECT	= "rect";
	private static final String DOOR	= "door";
	private static final String PRIZES	= "prizes";
	private static final String TYPES	= "types";
	private static final String KINDS	= "kinds";
	private static final String LENT	= "lent";
	private static final String GIVEN	= "given";
	private static final String HAD		= "had";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RECT, new int[]{left, top, right, bottom} );
		bundle.put( DOOR, door );
		bundle.put( PRIZES, prizes );
		bundle.put( TYPES, types );
		bundle.put( KINDS, kinds );
		bundle.put( LENT, lent );
		bundle.put( GIVEN, given );
		if (had != null) bundle.put( HAD, had );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		int[] rect = bundle.getIntArray( RECT );
		left = rect[0];
		top = rect[1];
		right = rect[2];
		bottom = rect[3];
		door = bundle.getInt( DOOR );
		prizes = bundle.getIntArray( PRIZES );
		types = bundle.getIntArray( TYPES );
		kinds = bundle.getClassArray( KINDS );
		//a room saved before the vault kept its own takes nothing
		if (bundle.contains( LENT )){
			lent = bundle.getClassArray( LENT );
			given = bundle.getIntArray( GIVEN );
		}
		if (bundle.contains( HAD )) had = bundle.getIntArray( HAD );
	}
}
