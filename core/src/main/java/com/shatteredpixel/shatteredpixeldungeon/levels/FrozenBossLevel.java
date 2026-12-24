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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Frostmane;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.frozen.IceSheet;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

//floor 15 of the frozen deep, an open hall of ice and water where frostmane waits
public class FrozenBossLevel extends FrozenLevel {

	private static final Rect HALL = new Rect(3, 5, 24, 24);
	private static final Rect WAY_IN = new Rect(10, 25, 17, 31);
	//a gap in the wall, ice closes it behind the hero
	private static final Point DOOR = new Point(13, 24);
	//left of the 3 tiles of the city gate, the stairs are behind it
	private static final Point GATE = new Point(12, 4);
	private static final Point EXIT = new Point(13, 1);
	//bottom left tile of where he waits
	private static final Point LAIR = new Point(12, 15);

	private boolean started = false;
	//the picture only, while he comes through it
	public boolean gateUp = false;

	@Override
	public Group addVisuals() {
		//his sheets are big, loading them mid fight stutters
		TextureCache.get(Assets.Sprites.RIME_KNIGHT);
		TextureCache.get(Assets.Sprites.RIME_ARMOR);
		TextureCache.get(Assets.Sprites.RIME_CRASH);
		TextureCache.get(Assets.Sprites.RIME_QUAKE);
		return super.addVisuals();
	}

	@Override
	public void playLevelMusic() {
		if (locked){
			boolean knight = false;
			for (Mob mob : mobs) knight |= mob instanceof RimeKnight && !((RimeKnight) mob).entering;
			Music.INSTANCE.play(knight ? Assets.Music.FROZEN_BOSS_KNIGHT : Assets.Music.FROZEN_BOSS_FROSTMANE, true);
		} else if (!started){
			Music.INSTANCE.end();
		} else {
			super.playLevelMusic();
		}
	}

	@Override
	protected boolean build() {
		setSize(27, 33);
		rooms = new ArrayList<>();

		Painter.fillEllipse(this, HALL, Terrain.EMPTY);

		//single pillars with two clear tiles all round, so a 2x2 body always gets past
		int pillars = Random.IntRange(5, 6);
		for (int i = 0; i < 1000 && pillars > 0; i++){
			int cell = Random.IntRange(HALL.left, HALL.right-1) + Random.IntRange(HALL.top, HALL.bottom-1)*width();
			//none where hed charge out of the gate
			boolean clear = Math.abs(cell % width() - EXIT.x) > 1
					&& (Math.abs(cell % width() - EXIT.x) > 3 || cell / width() > GATE.y + 2)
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

		//its stairs show once the gate opens
		int exit = pointToCell(EXIT);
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

		//the gate and all thats behind it, solid so nothing gets in there
		Painter.fill(this, GATE.x, 1, 3, GATE.y, Terrain.CUSTOM_DECO);

		Painter.fill(this, WAY_IN, Terrain.EMPTY);
		Painter.set(this, DOOR, Terrain.EMPTY);
		Painter.set(this, 9, HALL.top-1, Terrain.WALL_DECO);
		Painter.set(this, 17, HALL.top-1, Terrain.WALL_DECO);

		int entrance = 13 + 29*width();
		Painter.set(this, entrance, Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

		ice().lay(this, frozen);
		IceSheet.Tiles tiles = new IceSheet.Tiles();
		tiles.setRect(0, 0, width(), height());
		customTiles.add(tiles);

		Gate gate = new Gate();
		gate.setRect(GATE.x - 1, 0, 5, 5);
		customWalls.add(gate);

		return true;
	}

	//bottom left tile of where the knight stands in the gate
	public int gateway(){
		return pointToCell(GATE);
	}

	//where crystals may come up, not right in front of the gate
	public boolean crystalGround( int cell ){
		Point p = cellToPoint(cell);
		return HALL.inside(p) && (p.y >= HALL.top + 2 || p.x < GATE.x || p.x > GATE.x + 2);
	}

	//the fog would hide the top of it
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView(c, fieldOfView);
		if (c != Dungeon.hero) return;

		int gate = gateway();
		if (fieldOfView[gate] || fieldOfView[gate+1] || fieldOfView[gate+2]){
			for (int y = 0; y < 5; y++){
				for (int x = GATE.x - 1; x < GATE.x + 4; x++){
					fieldOfView[x + y*width()] = visited[x + y*width()] = true;
				}
			}
		}
		//it reaches past what gets redrawn after looking around
		GameScene.updateFog(GATE.x - 1, 0, 5, 5);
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
					Music.INSTANCE.play(Assets.Music.FROZEN_BOSS_FROSTMANE, true);
				}
			});
		}
	}

	@Override
	public void unseal() {
		if (locked) {

			super.unseal();

			set(pointToCell(DOOR), Terrain.EMPTY);
			//and the gate stays open for good
			for (int y = 1; y <= GATE.y; y++){
				for (int x = GATE.x; x < GATE.x + 3; x++){
					set(x + y*width(), Terrain.EMPTY);
				}
			}
			set(pointToCell(EXIT), Terrain.EXIT);
			GameScene.updateMap();
			Dungeon.observe();

			PixelScene.shake(3, 0.7f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);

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

	//the city gate, drawn over whoever is coming through it
	public static class Gate extends CustomTilemap {

		{
			texture = Assets.Environment.FROZEN_GATE;
			tileW = tileH = 5;
		}

		//0 shut to 4 open
		private float shown;

		//drawn every frame, so it mustn't go through the mobs
		private boolean open(){
			FrozenBossLevel level = (FrozenBossLevel) Dungeon.level;
			return level.gateUp || level.map[level.gateway()] != Terrain.CUSTOM_DECO;
		}

		@Override
		public Tilemap create() {
			shown = open() ? 4 : 0;
			vis = new Tilemap(texture, new TextureFilm( texture, SIZE, SIZE )){
				private int drawn = (int)shown;

				//the game hands this level cells, which run off a 5x5
				@Override
				public void updateMapCell(int cell) {
				}

				@Override
				public void update() {
					super.update();
					//a drawing every 0.1s
					if (open()) shown = Math.min(4, shown + 10*Game.elapsed);
					else        shown = Math.max(0, shown - 10*Game.elapsed);
					if ((int)shown != drawn){
						drawn = (int)shown;
						map( mapSimpleImage(5*drawn, 0, 400), tileW );
					}
				}
			};
			vis.x = tileX*SIZE;
			vis.y = tileY*SIZE;
			vis.map( mapSimpleImage(5*(int)shown, 0, 400), tileW );
			return vis;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(FrozenBossLevel.class, "gate_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			if (open()) return Messages.get(FrozenBossLevel.class, "gate_desc_open");
			return Messages.get(FrozenBossLevel.class, "gate_desc");
		}
	}

	private static final String STARTED = "started";
	private static final String GATE_UP = "gate_up";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STARTED, started );
		bundle.put( GATE_UP, gateUp );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
		gateUp = bundle.getBoolean( GATE_UP );
	}
}
