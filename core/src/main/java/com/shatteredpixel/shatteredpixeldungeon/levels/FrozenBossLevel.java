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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BigMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Frostmane;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.frozen.IceSheet;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

//floor 15 of the frozen deep, an open hall of ice and water where frostmane waits
public class FrozenBossLevel extends FrozenLevel {

	private static final Rect HALL = new Rect(3, 2, 24, 21);
	private static final Rect WAY_IN = new Rect(10, 22, 17, 28);
	//a gap in the wall, ice closes it behind the hero
	private static final Point DOOR = new Point(13, 21);
	private static final Point EXIT = new Point(13, 3);
	//bottom left tile of where he waits
	private static final Point LAIR = new Point(12, 12);

	private boolean started = false;

	@Override
	public void playLevelMusic() {
		if (locked){
			Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
		} else if (!started){
			Music.INSTANCE.end();
		} else {
			super.playLevelMusic();
		}
	}

	@Override
	protected boolean build() {
		setSize(27, 30);
		rooms = new ArrayList<>();

		Painter.fillEllipse(this, HALL, Terrain.EMPTY);

		//single pillars with two clear tiles all round, so a 2x2 body always gets past
		int pillars = Random.IntRange(5, 6);
		for (int i = 0; i < 1000 && pillars > 0; i++){
			int cell = Random.IntRange(HALL.left, HALL.right-1) + Random.IntRange(HALL.top, HALL.bottom-1)*width();
			boolean clear = distance(cell, pointToCell(EXIT)) > 2
					&& distance(cell, pointToCell(LAIR)) > 3
					&& distance(cell, pointToCell(DOOR)) > 2;
			for (int y = -2; y <= 2; y++){
				for (int x = -2; x <= 2; x++){
					if (map[cell + x + y*width()] == Terrain.WALL) clear = false;
				}
			}
			if (clear){
				map[cell] = Terrain.WALL;
				pillars--;
			}
		}
		if (pillars > 0) return false;

		int exit = pointToCell(EXIT);
		Painter.set(this, exit, Terrain.EXIT);
		transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT));

		//about a quarter ice and a sixth water
		boolean[] grass = Patch.generate(width(), height(), 0.12f, 3, true);
		boolean[] water = Patch.generate(width(), height(), 0.25f, 4, true);
		boolean[] smooth = Patch.generate(width(), height(), 0.28f, 4, true);
		ArrayList<Integer> frozen = new ArrayList<>();
		for (int i = 0; i < length(); i++){
			if (map[i] != Terrain.EMPTY) continue;
			if (smooth[i]){
				frozen.add(i);
			} else if (water[i]){
				map[i] = Terrain.WATER;
			} else if (grass[i]){
				map[i] = Terrain.GRASS;
			} else if (Random.Int(8) == 0){
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		Painter.fill(this, WAY_IN, Terrain.EMPTY);
		Painter.set(this, DOOR, Terrain.EMPTY);
		Painter.set(this, 11, HALL.top-1, Terrain.WALL_DECO);
		Painter.set(this, 15, HALL.top-1, Terrain.WALL_DECO);

		int entrance = 13 + 26*width();
		Painter.set(this, entrance, Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

		ice().lay(this, frozen);
		IceSheet.Tiles tiles = new IceSheet.Tiles();
		tiles.setRect(0, 0, width(), height());
		customTiles.add(tiles);

		return true;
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
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])
					&& (!(ch instanceof BigMob) || ((BigMob) ch).fits(cell))){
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
			set(door, Terrain.WALL);
			GameScene.updateMap(door);

			//a beacon outside would be a way out with no way back
			WarpBeacon.WarpBeaconTracker beacon = Dungeon.hero.buff(WarpBeacon.WarpBeaconTracker.class);
			if (beacon != null && beacon.cellHere() != -1
					&& !HALL.inside(cellToPoint(beacon.cellHere()))){
				beacon.detach();
			}

			Mob.holdAllies(this, door);
			Mob.restoreAllies(this, Dungeon.hero.pos, door);

			Frostmane boss = new Frostmane();
			boss.state = boss.HUNTING;
			boss.pos = pointToCell(LAIR);
			//a ward or the like may be in the way
			if (!boss.fits(boss.pos)){
				boss.pos = randomRespawnCell(boss);
			}
			GameScene.add(boss, 1);
			boss.notice();

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
				}
			});
		}
	}

	@Override
	public void unseal() {
		if (locked) {

			super.unseal();

			set(pointToCell(DOOR), Terrain.EMPTY);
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
