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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DelayedRockFall;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BloodShrine;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

//added on top of the normal special rooms, so it isn't in the list those are picked from
public class CollapsingVaultRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 9; }
	@Override
	public int minHeight() { return 9; }
	@Override
	public int maxWidth() { return 9; }
	@Override
	public int maxHeight() { return 9; }

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return false; //no wandering or teleporting in
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Door door = entrance();
		door.set( Door.Type.REGULAR );

		//the middle, and the two inside corners furthest from the door
		Point[] corners = { new Point(left+1, top+1), new Point(right-1, top+1),
				new Point(left+1, bottom-1), new Point(right-1, bottom-1) };
		Point[] far = new Point[2];
		for (int n = 0; n < 2; n++){
			for (Point p : corners){
				if (p != far[0] && (far[n] == null || Point.distance(p, door) > Point.distance(far[n], door))){
					far[n] = p;
				}
			}
		}

		//not from the item decks, so later floors keep their loot
		int[] prizes = { level.pointToCell(center()), level.pointToCell(far[0]), level.pointToCell(far[1]) };
		Item[] items = {
				Generator.randomUsingDefaults( Random.Int(2) == 0 ? Generator.Category.WAND : Generator.Category.RING ),
				Generator.randomUsingDefaults( Generator.Category.POTION ),
				Generator.randomUsingDefaults( Generator.Category.SCROLL ) };
		String[] kinds = new String[3];
		for (int i = 0; i < 3; i++){
			level.drop( items[i], prizes[i] );
			kinds[i] = items[i].getClass().getName();
		}

		Collapse c = null;
		for (int cell : prizes){
			Painter.set( level, cell, Terrain.PEDESTAL );
			c = Blob.seed( cell, 1, Collapse.class, level );
		}
		c.set( left+1, top+1, right-1, bottom-1, prizes, kinds );

		for (int y = top+1; y < bottom; y++){
			for (int x = left+1; x < right; x++){
				int cell = x + y*level.width();
				int hash = RoomDecor.hash( x, y );
				if (hash % 5 == 0 && level.map[cell] != Terrain.PEDESTAL){
					RoomDecor.add( level, cell, RoomDecor.CRACK + (hash/5) % 2 );
				}
			}
		}
	}

	//one floor per chapter at most, from the seed so it doesnt disturb level generation.
	//Gives 0 for no vault in that chapter, base is 0, 5, 10 or 15. Never in a chapter with a blood shrine,
	//two free prizes that early is too much
	//no Math.floorMod, the ios runtime doesnt have it
	public static int floor( int base ){
		long seed = Dungeon.seed;
		if ((seed / (37 + base) % 2 + 2) % 2 != 0) return 0;
		if (BloodShrine.floor(base) != 0) return 0;
		return base + 2 + (int)((seed / (19 + base) % 3 + 3) % 3);
	}

	public static boolean here(){
		int depth = Dungeon.depth;
		if (Dungeon.branch != 0 || depth > 19 || depth % 5 == 0) return false;
		return depth == floor((depth - 1) / 5 * 5);
	}

	public static void spawn( ArrayList<Room> initRooms ){
		if (here()){
			initRooms.add(new CollapsingVaultRoom());
		}
	}

	//true while the prize on this cell is still waiting to be taken, the grab spell checks it
	public static boolean isPrize( Level level, int cell ){
		Collapse c = (Collapse) level.blobs.get( Collapse.class );
		return c != null && c.waiting( cell );
	}

	//lives on the three prize cells. Waits until one is touched, then rocks fall for 8 turns
	public static class Collapse extends Blob {

		public static final int TURNS = 8;

		private int left, top, right, bottom; //the inside of the room
		private int turnsLeft = -1; //-1 while waiting
		private int[] prizes;
		private String[] kinds; //what each prize is, a foreign item on a pedestal is not a prize

		public void set( int left, int top, int right, int bottom, int[] prizes, String[] kinds ){
			this.left = left;
			this.top = top;
			this.right = right;
			this.bottom = bottom;
			this.prizes = prizes;
			this.kinds = kinds;
		}

		public int turnsLeft(){
			return turnsLeft;
		}

		@Override
		protected void evolve() {
			Level l = Dungeon.level;
			int hit = -1;
			if (turnsLeft < 0){
				for (int i = 0; i < prizes.length; i++){
					if (taken(i)){
						hit = prizes[i];
						start();
						break;
					}
				}
			}

			if (turnsLeft == 0){
				//time is up, whatever is left stays under the rubble
				boolean buried = false;
				for (int i = 0; i < prizes.length; i++){
					Heap h = l.heaps.get(prizes[i]);
					if (!taken(i)){
						for (Item item : h.items){
							if (item.getClass().getName().equals(kinds[i])){
								h.remove( item );
								break;
							}
						}
						CellEmitter.get(prizes[i]).burst( Speck.factory( Speck.ROCK ), 10 );
						buried = true;
					}
					off[prizes[i]] = 0;
				}
				rubble( l );
				if (buried) GLog.n( Messages.get(this, "buried") );
				return;
			}

			if (turnsLeft > 0){
				VaultRock rock = Buff.append( Dungeon.hero, VaultRock.class, 1f );
				rock.depth = Dungeon.depth;
				rock.branch = Dungeon.branch;
				rock.setRockPositions( wave( TURNS - turnsLeft, hit, Dungeon.hero.pos ) );
				turnsLeft--;

				//grit shakes loose all over
				for (int y = top; y <= bottom; y++){
					for (int x = left; x <= right; x++){
						int cell = x + y*l.width();
						if (l.heroFOV[cell] && RoomDecor.hash( x + 7*turnsLeft, y ) % 12 == 0){
							Emitter grit = CellEmitter.get( cell );
							grit.y -= 6;
							grit.height = 4;
							grit.burst( Speck.factory( Speck.DUST ), 2 );
						}
					}
				}
			}

			for (int cell : prizes){
				off[cell] = cur[cell];
				volume += off[cell];
			}
		}

		//the cracked floor is left covered in stones, only to look at
		private void rubble( Level l ){
			for (int y = top; y <= bottom; y++){
				for (int x = left; x <= right; x++){
					int cell = x + y*l.width();
					int hash = RoomDecor.hash( x, y );
					RoomDecor decor = RoomDecor.at( l, cell );
					if (decor != null){
						if (decor.cell == RoomDecor.CRACK || decor.cell == RoomDecor.CRACK+1){
							decor.set( RoomDecor.RUBBLE + hash % 2 );
						}
					} else if (hash % 3 == 0 && l.heaps.get( cell ) == null && l.map[cell] != Terrain.PEDESTAL){
						GameScene.add( RoomDecor.add( l, cell, RoomDecor.RUBBLE + (hash/3) % 2 ), false );
					}
				}
			}
		}

		//a prize counts as taken once its item is gone, other things lying on the pedestal don't matter
		private boolean taken( int i ){
			Heap h = Dungeon.level.heaps.get( prizes[i] );
			if (h == null) return true;
			for (Item item : h.items){
				if (item.getClass().getName().equals(kinds[i])) return false;
			}
			return true;
		}

		private boolean waiting( int cell ){
			if (turnsLeft == 0) return false;
			for (int i = 0; i < prizes.length; i++){
				if (prizes[i] == cell && !taken(i)) return true;
			}
			return false;
		}

		//wave k marks 16% of the floor, 59% on the last one. Your own cell is always marked, so standing
		//still costs a hit, and the first wave also covers the 3x3 around the prize that was touched
		public ArrayList<Integer> wave( int k, int disturbed, int heroPos ){
			int w = Dungeon.level.width();
			ArrayList<Integer> marks = new ArrayList<>();
			if (inside( heroPos % w, heroPos / w )) marks.add( heroPos );
			//not in mayhem, one step off the pedestal couldnt get out of it
			if (disturbed >= 0 && !Dungeon.rooms){
				for (int n : PathFinder.NEIGHBOURS9){
					int c = disturbed + n;
					if (inside( c % w, c / w ) && !marks.contains( c )) marks.add( c );
				}
			}
			ArrayList<Integer> cells = new ArrayList<>();
			for (int y = top; y <= bottom; y++){
				for (int x = left; x <= right; x++){
					cells.add( x + y * w );
				}
			}
			Random.shuffle( cells );
			for (int c : cells){
				if (marks.size() >= 8 + 3 * k) break;
				if (!marks.contains( c )) marks.add( c );
			}
			return marks;
		}

		private boolean inside( int x, int y ){
			return x >= left && x <= right && y >= top && y <= bottom;
		}

		private void start(){
			turnsLeft = TURNS;
			PixelScene.shake( 2, 0.5f );
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			GLog.w( Messages.get(this, "crack") );
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}

		private static final String LEFT = "left";
		private static final String TOP = "top";
		private static final String RIGHT = "right";
		private static final String BOTTOM = "bottom";
		private static final String TURNS_LEFT = "turns_left";
		private static final String PRIZES = "prizes";
		private static final String KINDS = "kinds";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LEFT, left);
			bundle.put(TOP, top);
			bundle.put(RIGHT, right);
			bundle.put(BOTTOM, bottom);
			bundle.put(TURNS_LEFT, turnsLeft);
			bundle.put(PRIZES, prizes);
			bundle.put(KINDS, kinds);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			left = bundle.getInt(LEFT);
			top = bundle.getInt(TOP);
			right = bundle.getInt(RIGHT);
			bottom = bundle.getInt(BOTTOM);
			turnsLeft = bundle.getInt(TURNS_LEFT);
			prizes = bundle.getIntArray(PRIZES);
			kinds = bundle.getStringArray(KINDS);
		}
	}

	//marks the cells a turn before they land
	public static class VaultRock extends DelayedRockFall {

		private int depth, branch;

		private boolean here(){
			return depth == Dungeon.depth && branch == Dungeon.branch;
		}

		@Override
		public boolean act() {
			//the hero left mid-wave, the rocks stay behind
			if (!here()){
				detach();
				return true;
			}
			return super.act();
		}

		@Override
		public void fx(boolean on) {
			super.fx( on && here() );
		}

		@Override
		public void affectChar( Char ch ) {
			//armor does nothing against a ceiling, and nobody gets stunned
			int d = Dungeon.scalingDepth();
			if (ch instanceof Mob){
				Buff.prolong( ch, Trap.HazardAssistTracker.class, Trap.HazardAssistTracker.DURATION );
			}
			ch.damage( Random.NormalIntRange( 2 + d, 4 + 2*d ), new Rubble() );
			if (ch == Dungeon.hero && !ch.isAlive()){
				Dungeon.fail( Rubble.class );
				GLog.n( Messages.get(Rubble.class, "ondeath") );
			}
		}

		private static final String DEPTH = "depth";
		private static final String BRANCH = "branch";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(DEPTH, depth);
			bundle.put(BRANCH, branch);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			depth = bundle.getInt(DEPTH);
			branch = bundle.getInt(BRANCH);
		}
	}

	//what gets the blame
	public static class Rubble {}
}
