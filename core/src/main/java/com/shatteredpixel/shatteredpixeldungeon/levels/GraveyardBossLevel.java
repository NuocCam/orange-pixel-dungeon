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
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Gravekeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.GravelightMatch;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class GraveyardBossLevel extends GraveyardLevel {

	private static final Rect HALL = new Rect(3, 6, 16, 19);
	private static final Rect WAY_IN = new Rect(6, 20, 13, 25);
	private static final Point DOOR = new Point(9, 19);
	private static final Point[] CANDLE_SPOTS = new Point[]{
			new Point(4, 8), new Point(14, 8), new Point(4, 13),
			new Point(14, 13), new Point(7, 17), new Point(11, 17)};

	private boolean started = false;

	@Override
	public void playLevelMusic() {
		if (locked){
			Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true);
		} else if (!started){
			Music.INSTANCE.end();
		} else {
			super.playLevelMusic();
		}
	}

	@Override
	protected boolean build() {
		setSize(19, 26);
		rooms = new ArrayList<>();

		Painter.fill(this, HALL, Terrain.EMPTY);
		for (int y = 9; y <= 15; y += 3){
			for (int x = 5; x <= 13; x += 2){
				if (x != 9) Painter.set(this, x, y, Terrain.REGION_DECO);
			}
		}
		for (int x = 5; x <= 13; x += 4){
			Painter.set(this, x, HALL.top-1, Terrain.WALL_DECO);
		}

		Painter.fill(this, WAY_IN, Terrain.EMPTY);
		Painter.set(this, DOOR, Terrain.DOOR);

		int entrance = 9 + 23*width();
		Painter.set(this, entrance, Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

		//stairs are in the hall, so the fight can't be skipped
		int exit = 9 + 7*width();
		Painter.set(this, exit, Terrain.EXIT);
		transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT));

		return true;
	}

	@Override
	protected void placeCandles() {
		for (Point p : CANDLE_SPOTS){
			candles().add(pointToCell(p), false);
		}
	}

	@Override
	protected void createMobs() {
		//he only shows up once the hero walks in
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = randomRespawnCell(null);
				} while (pos == entrance());
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();

		if (Dungeon.hero.belongings.getItem(GravelightMatch.class) == null){
			drop(new GravelightMatch(), entrance()-1);
		}
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		Rect area = locked ? HALL : WAY_IN;
		ArrayList<Integer> candidates = new ArrayList<>();
		for (Point p : area.getPoints()){
			int cell = pointToCell(p);
			if (passable[cell]
					&& cell != exit()
					&& Actor.findChar(cell) == null
					&& area.inside(p)
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}

		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	@Override
	public int randomDestination( Char ch ) {
		return randomRespawnCell(ch);
	}

	@Override
	public void occupyCell( Char ch ) {
		if (ch == Dungeon.hero && !started && HALL.inside(cellToPoint(ch.pos))){
			seal();
		}
		super.occupyCell(ch);
	}

	@Override
	public void seal() {
		if (!locked) {

			super.seal();
			started = true;

			Statistics.qualifiedForBossChallengeBadge = true;

			int door = pointToCell(DOOR);
			Heap heap = heaps.get(door);
			if (heap != null){
				for (Item i : heap.items){
					drop(i, door - width()).sprite.drop(door);
				}
				heap.destroy();
			}
			set(door, Terrain.LOCKED_DOOR);
			GameScene.updateMap(door);

			//a beacon outside would be a way out with no way back
			WarpBeacon.WarpBeaconTracker beacon = Dungeon.hero.buff(WarpBeacon.WarpBeaconTracker.class);
			if (beacon != null && beacon.cellHere() != -1
					&& !HALL.inside(cellToPoint(beacon.cellHere()))){
				beacon.detach();
			}

			//so they can't get locked in without one
			if (Dungeon.hero.belongings.getItem(GravelightMatch.class) == null){
				for (Heap h : heaps.valueList().toArray(new Heap[0])){
					for (Item i : h.items.toArray(new Item[0])){
						if (i instanceof GravelightMatch) h.remove(i);
					}
				}
				GravelightMatch match = new GravelightMatch();
				if (!match.collect()){
					drop(match, Dungeon.hero.pos);
				}
				GLog.i(Messages.get(this, "spare_match"));
			}

			Mob.holdAllies(this, door);
			Mob.restoreAllies(this, Dungeon.hero.pos, door);

			Gravekeeper boss = new Gravekeeper();
			boss.state = boss.HUNTING;
			boss.pos = 9 + 10*width();
			if (Actor.findChar(boss.pos) != null){
				boss.pos = randomRespawnCell(boss);
			}
			GameScene.add(boss, 1);
			boss.notice();

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true);
				}
			});
		}
	}

	@Override
	public void unseal() {
		if (locked) {

			super.unseal();

			set(pointToCell(DOOR), Terrain.DOOR);
			GameScene.updateMap(pointToCell(DOOR));

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.fadeOut(5f, new Callback() {
						@Override
						public void call() {
							Music.INSTANCE.end();
						}
					});
				}
			});
		}
	}

	@Override
	public ArrayList<Item> getItemsToPreserveFromSealedResurrect() {
		ArrayList<Item> items = super.getItemsToPreserveFromSealedResurrect();
		//the new floor lays out its own match
		for (Item i : items.toArray(new Item[0])){
			if (i instanceof GravelightMatch){
				items.remove(i);
			}
		}
		return items;
	}

	@Override
	public String ghostBossWarnings() {
		return "seen_gravekeeper_";
	}

	private static final String STARTED = "started";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STARTED, started );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
	}
}
