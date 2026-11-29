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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.DeadKeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Mourner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.WardenGhost;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.GravelightMatch;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.GuidePage;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.CandleVisual;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.GraveyardPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.graveyard.ChapelRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class GraveyardLevel extends PrisonLevel {

	//lit cells show this far, even with into darkness
	private static final int NORMAL_SIGHT = 8;
	private static final long CANDLE_SEED = 0xCA4D1EL;

	{
		viewDistance = NORMAL_SIGHT;
	}

	private Candlelight candles = new Candlelight();
	private ArrayList<Mob> rolled;

	@Override
	public Candlelight candles() {
		return candles;
	}

	@Override
	protected ArrayList<Room> residentRooms(ArrayList<Room> rooms){
		//no wandmaker down here, the warden's ghost stands in for him
		return rooms;
	}

	@Override
	protected void spawnResidents(){
		WardenGhost.Quest.spawnGhost(this, roomEntrance);
	}

	@Override
	public void create() {
		super.create();
		viewDistance = NORMAL_SIGHT;

		if (Dungeon.branch == 0 && Dungeon.depth == WardenGhost.Quest.floor()) {
			Random.pushGenerator(Dungeon.seedCurDepth() + CANDLE_SEED);
				//secret doors can be the only way around a floor. Just enough of them get
				// shown for her four candles, secret rooms stay hidden
				while (vigilSpots().size() < WardenGhost.Quest.CANDLES) {
					int door = -1;
					for (int cell = 0; cell < length() && door == -1; cell++) {
						if (map[cell] != Terrain.SECRET_DOOR || secretRoomAt(cellToPoint(cell))) continue;
						for (int i : PathFinder.NEIGHBOURS4) {
							if (PathFinder.distance[cell + i] != Integer.MAX_VALUE) door = cell;
						}
					}
					if (door == -1) break;
					Level.set(door, Terrain.DOOR, this);
				}
			Random.popGenerator();
		}

		//own generator, so nothing else on the floor moves
		Random.pushGenerator(Dungeon.seedCurDepth() + CANDLE_SEED);
			placeCandles();
		Random.popGenerator();
	}

	@Override
	protected void createMobs() {
		rolled = new ArrayList<>();
		super.createMobs();
		rolled = null;
	}

	@Override
	public Mob createMob() {
		Mob mob = super.createMob();
		//at most 2 dead keepers or 2 mourners a floor
		while ((mob instanceof DeadKeeper || mob instanceof Mourner)
				&& howMany(mob.getClass()) >= 2) {
			mob = super.createMob();
		}
		if (rolled != null) rolled.add(mob);
		return mob;
	}

	private int howMany(Class<?> kind) {
		HashSet<Mob> all = new HashSet<>(mobs);
		if (rolled != null) all.addAll(rolled);
		int n = 0;
		for (Mob m : all) {
			if (m.getClass() == kind) n++;
		}
		return n;
	}

	protected void placeCandles() {
		PathFinder.buildDistanceMap(entrance(), passable);

		for (Room room : rooms) {
			if (!(room instanceof StandardRoom)) continue;

			ArrayList<Integer> spots = new ArrayList<>();
			for (Point p : room.getPoints()) {
				int cell = pointToCell(p);
				if (room.inside(p) && candleFits(cell)
						&& (!room.isEntrance() || PathFinder.distance[cell] != Integer.MAX_VALUE)) {
					spots.add(cell);
				}
			}

			int wanted;
			if (room.isEntrance()) {
				wanted = 1;
			} else if (spots.size() < 9) {
				wanted = 0;
			} else if (((StandardRoom) room).sizeCat == StandardRoom.SizeCategory.NORMAL) {
				wanted = 1;
			} else {
				wanted = 2;
			}

			//water still counts above, or wet floors would be way too dark
			ArrayList<Integer> dry = new ArrayList<>();
			//tall grass hides a candle, so that's the last choice
			ArrayList<Integer> clear = new ArrayList<>();
			for (int cell : spots) {
				if (map[cell] == Terrain.WATER) continue;
				dry.add(cell);
				if (map[cell] != Terrain.HIGH_GRASS && map[cell] != Terrain.FURROWED_GRASS) {
					clear.add(cell);
				}
			}

			//nothing but water, so it gets a stone to stand on
			if (wanted > 0 && dry.isEmpty()) {
				int stone = Random.element(spots);
				Level.set(stone, Terrain.EMPTY, this);
				dry.add(stone);
				clear.add(stone);
			}

			ArrayList<Integer> favoured = new ArrayList<>();
			if (room instanceof ChapelRoom) {
				for (Point p : ((ChapelRoom) room).altar()) {
					favoured.add(pointToCell(p));
				}
			}

			for (int i = 0; i < wanted && !dry.isEmpty(); i++) {
				Integer cell = null;
				while (cell == null && !favoured.isEmpty()) {
					int altar = favoured.remove(0);
					if (dry.contains(altar)) cell = altar;
				}
				if (cell == null) {
					//away from the next room's candle too, if there's space for that
					ArrayList<Integer> choices = clear.isEmpty() ? dry : clear;
					ArrayList<Integer> apart = new ArrayList<>();
					for (int choice : choices) {
						boolean near = false;
						for (int other : candles.cells()) {
							if (distance(choice, other) <= Candlelight.RADIUS) near = true;
						}
						if (!near) apart.add(choice);
					}
					cell = Random.element(apart.isEmpty() ? choices : apart);
				}
				candles.add(cell, false);
				//two in one room never share the same light
				for (int j = dry.size()-1; j >= 0; j--) {
					if (distance(cell, dry.get(j)) <= Candlelight.RADIUS) dry.remove(j);
				}
				clear.retainAll(dry);
			}
		}

		if (Dungeon.branch == 0 && Dungeon.depth == WardenGhost.Quest.floor()) {
			ArrayList<Integer> spots = vigilSpots();
			for (int i = 0; i < WardenGhost.Quest.CANDLES && i < spots.size(); i++) {
				candles.add(spots.get(i), true);
			}
		}
	}

	private boolean secretRoomAt(Point p) {
		for (Room room : rooms) {
			if (room instanceof SecretRoom && p.x >= room.left && p.x <= room.right
					&& p.y >= room.top && p.y <= room.bottom) {
				return true;
			}
		}
		return false;
	}

	private ArrayList<Integer> vigilSpots() {
		//traps can still be walked over, immovable npcs can't be passed
		boolean[] open = passable.clone();
		for (int cell = 0; cell < length(); cell++) {
			if (map[cell] == Terrain.TRAP) open[cell] = true;
		}
		for (Mob mob : mobs) {
			if (Char.hasProp(mob, Char.Property.IMMOVABLE)) open[mob.pos] = false;
		}
		PathFinder.buildDistanceMap(entrance(), open);

		ArrayList<Integer> lent = new ArrayList<>();
		ArrayList<Integer> added = new ArrayList<>();
		ArrayList<Integer> byEntrance = new ArrayList<>();
		for (Room room : rooms) {
			if (!(room instanceof StandardRoom)) continue;

			ArrayList<Integer> own = new ArrayList<>();
			ArrayList<Integer> free = new ArrayList<>();
			for (Point p : room.getPoints()) {
				int cell = pointToCell(p);
				if (!room.inside(p) || PathFinder.distance[cell] == Integer.MAX_VALUE) continue;
				if (candles.has(cell))        own.add(cell);
				else if (candleFits(cell) && map[cell] != Terrain.WATER) free.add(cell);
			}
			if (own.isEmpty() && free.isEmpty()) continue;

			int pick = Random.element(own.isEmpty() ? free : own);
			if (room.isEntrance())  byEntrance.add(pick);
			else if (own.isEmpty()) added.add(pick);
			else                    lent.add(pick);
		}

		//rooms with a candle lend theirs first, the entrance goes last
		Random.shuffle(lent);
		Random.shuffle(added);
		lent.addAll(added);
		lent.addAll(byEntrance);
		return lent;
	}

	private boolean candleFits(int cell) {
		if (!passable[cell] || solid[cell] || pit[cell]
				|| map[cell] == Terrain.ENTRANCE || map[cell] == Terrain.EXIT || map[cell] == Terrain.WELL
				//the wandmaker's ritual marker
				|| map[cell] == Terrain.CUSTOM_DECO_EMPTY) {
			return false;
		}
		for (int i : PathFinder.NEIGHBOURS9) {
			switch (map[cell + i]) {
				case Terrain.DOOR: case Terrain.OPEN_DOOR: case Terrain.SECRET_DOOR:
				case Terrain.LOCKED_DOOR: case Terrain.HERO_LKD_DR: case Terrain.CRYSTAL_DOOR:
					return false;
			}
		}
		for (LevelTransition transition : transitions) {
			if (transition.inside(cellToPoint(cell))) return false;
		}
		return traps.get(cell) == null && plants.get(cell) == null
				&& heaps.get(cell) == null && findMob(cell) == null;
	}

	@Override
	protected void createItems() {
		super.createItems();
		//match and note, down before the candles so they keep clear
		if (Dungeon.depth == 6) {
			dropByEntrance(new GravelightMatch());
			GuidePage note = new GuidePage();
			note.page(Document.GUIDE_CANDLES);
			dropByEntrance(note);
		}
	}

	private void dropByEntrance(Item item) {
		PathFinder.buildDistanceMap(entrance(), passable);
		int best = -1;
		for (int cell = 0; cell < length(); cell++) {
			if (cell != entrance() && PathFinder.distance[cell] != Integer.MAX_VALUE
					&& (best == -1 || PathFinder.distance[cell] < PathFinder.distance[best])
					&& bareFloor(cell)) {
				best = cell;
			}
		}
		//better under their feet than lost
		if (best == -1) best = entrance();
		if (map[best] == Terrain.HIGH_GRASS || map[best] == Terrain.FURROWED_GRASS) {
			map[best] = Terrain.GRASS;
			losBlocking[best] = false;
		}
		drop(item, best);
	}

	private boolean bareFloor(int cell) {
		switch (map[cell]) {
			case Terrain.EMPTY: case Terrain.EMPTY_DECO: case Terrain.EMPTY_SP: case Terrain.GRASS:
			case Terrain.HIGH_GRASS: case Terrain.FURROWED_GRASS: case Terrain.EMBERS: case Terrain.WATER:
				return traps.get(cell) == null && plants.get(cell) == null
						&& heaps.get(cell) == null && findMob(cell) == null;
			default:
				return false;
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (int cell : candles.cells()) {
			visuals.add(new CandleVisual(cell));
		}
		return visuals;
	}

	private static final String CANDLES = "candles";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CANDLES, candles);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(CANDLES)) {
			candles = (Candlelight) bundle.get(CANDLES);
		}
	}

	@Override
	protected Painter painter() {
		return new GraveyardPainter()
				.setWater(feeling == Feeling.WATER ? 0.90f : 0.30f, 4)
				.setGrass(feeling == Feeling.GRASS ? 0.80f : 0.20f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_GRAVEYARD;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.REGION_DECO:
				return Messages.get(GraveyardLevel.class, "region_deco_name");
			case Terrain.REGION_DECO_ALT:
				return Messages.get(GraveyardLevel.class, "region_deco_alt_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO:
				return Messages.get(GraveyardLevel.class, "empty_deco_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(GraveyardLevel.class, "bookshelf_desc");
			case Terrain.REGION_DECO:
				return Messages.get(GraveyardLevel.class, "region_deco_desc");
			case Terrain.REGION_DECO_ALT:
				return Messages.get(GraveyardLevel.class, "region_deco_alt_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	protected void spawnVisitors() {
		//no gold thief down here
	}
}
