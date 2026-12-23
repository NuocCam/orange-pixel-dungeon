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

package com.shatteredpixel.shatteredpixeldungeon.levels.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DeepWater;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

//which cells are ice, plain floor underneath
public class IceSheet implements Bundlable {

	private boolean[] ice = new boolean[0];

	private HeroAction order;
	private final HashSet<Integer> taken = new HashSet<>();

	public boolean at( int cell ){
		return cell >= 0 && cell < ice.length && ice[cell];
	}

	public void thaw( int cell ){
		if (at(cell)) ice[cell] = false;
	}

	//for a floor laid out by hand, the cells are plain floor already
	public void lay( Level level, ArrayList<Integer> cells ){
		ice = new boolean[level.length()];
		for (int cell : cells) ice[cell] = true;
	}

	public void freezeOver( Level level, ArrayList<Room> rooms ){
		ice = new boolean[level.length()];

		boolean[] open = new boolean[level.length()];
		for (int cell = 0; cell < level.length(); cell++){
			open[cell] = level.map[cell] == Terrain.WATER && level.heaps.get(cell) == null;
		}
		//rooms which made their water for a reason keep it
		for (Room room : rooms){
			if (!(room instanceof SpecialRoom || room instanceof SecretRoom || room instanceof BlacksmithRoom)) continue;
			for (Point p : room.getPoints()){
				open[level.pointToCell(p)] = false;
			}
		}

		int floor = 0;
		for (int terr : level.map){
			if ((Terrain.flags[terr] & Terrain.SOLID) == 0
					&& (Terrain.flags[terr] & (Terrain.PASSABLE | Terrain.LIQUID)) != 0) floor++;
		}

		ArrayList<ArrayList<Integer>> puddles = new ArrayList<>();
		for (int start = 0; start < level.length(); start++){
			if (!open[start]) continue;

			open[start] = false;
			ArrayList<Integer> puddle = new ArrayList<>();
			puddle.add(start);
			boolean fish = false;
			for (int i = 0; i < puddle.size(); i++){
				int cell = puddle.get(i);
				if (level.findMob(cell) instanceof Piranha) fish = true;
				for (int ofs : PathFinder.NEIGHBOURS4){
					if (level.insideMap(cell + ofs) && open[cell + ofs]){
						open[cell + ofs] = false;
						puddle.add(cell + ofs);
					}
				}
			}

			if (Random.Int(4) == 0 || fish) continue; //3 in 4 puddles freeze whole
			puddles.add(puddle);
		}

		Random.shuffle(puddles);
		int budget = floor*35/100;
		int left = budget;
		for (ArrayList<Integer> puddle : puddles){
			//huge ones freeze in part, the rest whole or not at all
			if (puddle.size() > left && puddle.size() <= budget) continue;
			for (int i = 0; i < puddle.size() && left > 0; i++, left--){
				level.map[puddle.get(i)] = Terrain.EMPTY;
				ice[puddle.get(i)] = true;
			}
		}
	}

	public void melt( Level level, int cell ){
		if (!at(cell)) return;
		Level.set(cell, Terrain.WATER, level);
		GameScene.updateMap(cell);
	}

	public void freeze( Level level, int cell ){
		if (level.map[cell] != Terrain.WATER) return;

		HashSet<Integer> fish = new HashSet<>();
		for (Mob m : level.mobs){
			if (m instanceof Piranha && m.isAlive()) fish.add(m.pos);
		}
		if (!fish.isEmpty()){
			HashSet<Integer> seen = new HashSet<>();
			ArrayList<Integer> pool = new ArrayList<>();
			pool.add(cell);
			seen.add(cell);
			for (int i = 0; i < pool.size(); i++){
				if (fish.contains(pool.get(i))) return;
				for (int ofs : PathFinder.NEIGHBOURS4){
					int next = pool.get(i) + ofs;
					if (level.insideMap(next) && level.map[next] == Terrain.WATER && seen.add(next)){
						pool.add(next);
					}
				}
			}
		}

		Level.set(cell, Terrain.EMPTY, level);
		ice[cell] = true;
		GameScene.updateMap(cell);
	}

	public ArrayList<Char> spreadFrost( Level level, ArrayList<Integer> hit ){
		//runs over joined ice like a shock over water, no falloff
		HashSet<Integer> seen = new HashSet<>(hit);
		ArrayList<Integer> reached = new ArrayList<>();
		for (int cell : hit){
			freeze(level, cell);
			if (at(cell)) reached.add(cell);
		}

		ArrayList<Char> caught = new ArrayList<>();
		int most = reached.size() + 30; //30 cells past what it hit
		for (int i = 0; i < reached.size(); i++){
			for (int ofs : PathFinder.NEIGHBOURS4){
				int next = reached.get(i) + ofs;
				if (reached.size() >= most || !level.insideMap(next) || seen.contains(next)) continue;

				freeze(level, next);
				if (!at(next)) continue;
				seen.add(next);
				reached.add(next);
				Char ch = Actor.findChar(next);
				if (ch != null) caught.add(ch);
			}
		}
		return caught;
	}

	public static void spread( int center, int[] offsets, int max ){
		if (!(Dungeon.level instanceof FrozenLevel)) return;
		FrozenLevel level = (FrozenLevel) Dungeon.level;
		IceSheet sheet = level.ice();

		ArrayList<Integer> bare = new ArrayList<>();
		for (int ofs : offsets){
			int cell = center + ofs;
			if (level.insideMap(cell) && !sheet.at(cell)
					&& (level.map[cell] == Terrain.EMPTY || level.map[cell] == Terrain.EMPTY_DECO)){
				bare.add(cell);
			}
		}
		Random.shuffle(bare);

		for (int i = 0; i < Math.min(max, bare.size()); i++){
			int cell = bare.get(i);
			Level.set(cell, Terrain.EMPTY, level);
			sheet.ice[cell] = true;
			GameScene.updateMap(cell);
		}
	}

	private static boolean slips( Char ch ){
		return ch.isAlive() && !ch.flying && !ch.rooted
				&& !Char.hasProp(ch, Char.Property.ICY)
				&& !Char.hasProp(ch, Char.Property.IMMOVABLE)
				&& !(ch instanceof AdultDragon);
	}

	private static boolean room( Level level, Char ch, int cell ){
		return level.insideMap(cell) && !level.solid[cell] && Actor.findChar(cell) == null
				&& !(Char.hasProp(ch, Char.Property.LARGE) && !level.openSpace[cell])
				&& !DeepWater.blocks(ch, cell);
	}

	public int slide( Level level, Char ch, int from, int target ){
		int pos = ch.pos;
		if (!level.adjacent(from, pos)) return pos;

		int to = carry(level, ch, from, pos);
		if (to == pos) return pos;

		//nobody lets the ice carry them out of reach of what they came for
		if (target != -1 && level.distance(pos, target) <= 1
				&& level.distance(to, target) > level.distance(pos, target)) {
			return pos;
		}

		//same slide twice, he's going in circles
		if (ch == Dungeon.hero){
			if (order != Dungeon.hero.curAction){
				order = Dungeon.hero.curAction;
				taken.clear();
			}
			if (!taken.add(from * level.length() + pos)) return pos;
		}
		return to;
	}

	//where a step from one cell to the next ends up
	public int carry( Level level, Char ch, int from, int to ){
		if (!at(to) || !slips(ch)) return to;
		int on = to + (to - from);
		if (!room(level, ch, on) || !level.passable[on] || level.avoid[on] || level.pit[on]) return to;
		return on;
	}

	public int[] slideThrown( Level level, Char ch, Ballistica path, int dist ){
		if (!slips(ch) || !at(path.path.get(dist))) return null;

		int end = dist;
		int hit = 0;
		while (end - dist < 6 && at(path.path.get(end))){ //skates up to 6 extra tiles
			if (end+1 >= path.path.size() || !room(level, ch, path.path.get(end+1))){
				hit = 1;
				break;
			}
			end++;
		}
		return new int[]{ end, hit };
	}

	private static final String ICE = "ice";

	@Override
	public void restoreFromBundle( Bundle bundle ){
		ice = bundle.getBooleanArray(ICE);
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		bundle.put(ICE, ice);
	}

	public static class Tiles extends CustomTilemap {

		{
			texture = Assets.Environment.ICE;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			fill(data);
			v.map(data, tileW);
			return v;
		}

		@Override
		protected void updateAll( int[] data ){
			fill(data);
		}

		@Override
		protected boolean updateCell( int cell, int[] data ){
			return fill(data);
		}

		private boolean fill( int[] data ){
			IceSheet sheet = ((FrozenLevel) Dungeon.level).ice();
			boolean changed = false;
			for (int i = 0; i < data.length; i++){
				int frame = frame(sheet, i);
				if (data[i] != frame){
					data[i] = frame;
					changed = true;
				}
			}
			return changed;
		}

		public int frame( IceSheet sheet, int cell ){
			int[] map = Dungeon.level.map;
			if (!sheet.at(cell) && map[cell] != Terrain.WATER) return -1;

			//ice.png starts with 16 frames of ice, by which sides it runs on: 1 north, 2 east, 4 south, 8 west.
			//then 81 shores for water, 3 for each side: nothing, ground or ice
			int ice = 0, shore = 0, side = 1;
			boolean icy = false;
			for (int i = 0; i < 4; i++){
				int next = cell + PathFinder.CIRCLE4[i];
				if (sheet.at(next)){
					icy = true;
					ice += 1 << i;
					shore += 2*side;
				} else if (DungeonTileSheet.waterStitcheable(map[next])){
					shore += side;
				} else {
					ice += 1 << i;
				}
				side *= 3;
			}
			if (sheet.at(cell)) return ice;
			return icy ? 16 + shore : -1;
		}

		@Override
		public Image image( int tileX, int tileY ){
			//water with ice along it is still water
			if (!((FrozenLevel) Dungeon.level).ice().at(tileX + tileY*tileW)) return null;
			return super.image(tileX, tileY);
		}

		@Override
		public boolean allowWater( int tileX, int tileY ){
			//a geyser or aqua brew can still wet it
			return true;
		}

		@Override
		public String name( int tileX, int tileY ){
			return Messages.get(FrozenLevel.class, "ice_name");
		}

		@Override
		public String desc( int tileX, int tileY ){
			return Messages.get(FrozenLevel.class, "ice_desc");
		}
	}
}
