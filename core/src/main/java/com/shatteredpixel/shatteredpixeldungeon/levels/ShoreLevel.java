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
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShoreKeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGate;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.Arrays;

//where the ferryman lets you off. Rebuilt on every visit and never saved
public class ShoreLevel extends Level {

	{
		color1 = 0x4a4a6a;
		color2 = 0x7a7aa0;
	}

	//# wall, b a torch, ~ the river, = planks, < your place in the boat, G the gate
	//S statue, B bookshelf, o pot, w weapon rack, c crate, s sacks, n candles, g gold, f fire, k skull
	//F ferryman, T thomas, I ivar, K kiana, R sigrun, A archibald, D dagna, J the journal on its stand
	private static final String[] MAP = {
			"###############",
			"##b###bGb###b##",
			"#ggsc#S.S#SnnS#",
			"#.A.........K.#",
			"#sgfc#...#c..n#",
			"#BbB##n.n###b##",
			"#...n#...#kn.o#",
			"#..R.......D.o#",
			"#n.cs#...#...k#",
			"##b###n.n###b##",
			"#wwws#J..#n..n#",
			"#.T...=<=..I..#",
			"#wwnc#==F#n.nS#",
			"######~=~######",
			"#~~~~~~~~~~~~~#",
			"#~~~~~~~~~~~~~#",
			"###############"
	};

	//each room has its own floor, borrowed from all over the dungeon: x, y of its corner
	private static final int[][] ROOMS = { {1, 10}, {1, 6}, {1, 2}, {10, 10}, {10, 6}, {10, 2} };

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_FERRYMAN;
	}

	@Override
	public String waterTex() {
		//dark, the halls one looks like lava
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	public boolean sheetHasFeatures() {
		return true;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks(new String[]{Assets.Music.THEME_2, Assets.Music.THEME_1},
				new float[]{1, 1}, false);
	}

	@Override
	protected boolean build() {

		setSize(MAP[0].length(), MAP.length);

		//thomas, sigrun, archibald, ivar, dagna, kiana
		String[] floors = {Assets.Environment.TILES_SEWERS, Assets.Environment.CARPET, Assets.Environment.TILES_CAVES,
				Assets.Environment.TILES_SEWERS, Assets.Environment.TILES_CITY, Assets.Environment.TILES_PRISON};
		//a blue carpet for sigrun, and boards for ivar
		int[] tiles = {0, 16, 0, 4, 0, 0};
		for (int i = 0; i < ROOMS.length; i++) {
			Floor floor = new Floor(floors[i], tiles[i]);
			floor.setRect(ROOMS[i][0], ROOMS[i][1], 4, 3);
			customTiles.add(floor);
		}
		//boards for the quay and the boat, and a runner up to the gate
		Floor boards = new Floor(Assets.Environment.TILES_SEWERS, DungeonTileSheet.FLOOR_SP);
		boards.setRect(6, 11, 3, 3);
		customTiles.add(boards);
		Floor runner = new Floor(Assets.Environment.CARPET, 48);
		runner.setRect(7, 2, 1, 9);
		customTiles.add(runner);

		int entrance = 0, gate = 0;
		for (int cell = 0; cell < length(); cell++) {
			char c = MAP[cell / width()].charAt(cell % width());
			switch (c) {
				case '#':
					map[cell] = Terrain.WALL;
					break;
				case 'b':
					map[cell] = Terrain.WALL_DECO;
					break;
				case '~':
					map[cell] = Terrain.WATER;
					break;
				case '=':
					map[cell] = Terrain.EMPTY_SP;
					break;
				case '<':
					entrance = cell;
					map[cell] = Terrain.EMPTY_SP;
					break;
				case 'F':
					map[cell] = Terrain.EMPTY_SP;
					break;
				case 'G':
					gate = cell;
					map[cell] = Terrain.UNLOCKED_EXIT;
					break;
				case 'S':
					map[cell] = Terrain.STATUE;
					break;
				case 'B':
					map[cell] = Terrain.BOOKSHELF;
					break;
				case 'o':
					map[cell] = Terrain.REGION_DECO;
					break;
				case 'w':
					map[cell] = Terrain.PEDESTAL;
					break;
				case 'c': case 's': case 'n': case 'g': case 'f': case 'k':
					map[cell] = Terrain.CUSTOM_DECO;
					break;
				default:
					map[cell] = Terrain.EMPTY;
			}
		}

		//the big ones first, the small things stand on them
		RoomDecor.addBig(this, 11 + 11*width(), RoomDecor.SHADOW_CIRCLE);
		RoomDecor.addBig(this, 11 + 7*width(), RoomDecor.RUG);
		for (int cell = 0; cell < length(); cell++) {
			switch (MAP[cell / width()].charAt(cell % width())) {
				case 'c':   furnish(cell, RoomDecor.CRATE);     break;
				case 's':   furnish(cell, RoomDecor.SACKS);     break;
				case 'n':   furnish(cell, RoomDecor.CANDLES);   break;
				case 'g':   picture(cell, Assets.Environment.JUNGLE_DECOR, 41);                         break;
				case 'f':   picture(cell, Assets.Environment.JUNGLE_DECOR, 42);                         break;
				case 'k':   picture(cell, Assets.Environment.JUNGLE_DECOR, 40);                         break;
				case 'w':
				case 'J':   picture(cell, Assets.Environment.TILES_SEWERS, DungeonTileSheet.PEDESTAL);  break;
			}
		}
		furnish(gate, RoomDecor.GATE);

		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		transitions.add(new LevelTransition(this, gate, LevelTransition.Type.REGULAR_EXIT,
				1, 0, LevelTransition.Type.REGULAR_ENTRANCE));

		Arrays.fill(visited, true);

		//nothing to use or lose here, the run brings its own
		Dungeon.hero.belongings.backpack.items.clear();
		Dungeon.quickslot.reset();

		return true;
	}

	//not RoomDecor.add, that lays boards under a crate
	private void furnish( int cell, int decor ) {
		RoomDecor art = new RoomDecor();
		art.set(decor);
		art.pos(cell, this);
		customTiles.add(art);
	}

	private void picture( int cell, String sheet, int tile ) {
		Floor art = new Floor(sheet, tile);
		art.pos(cell, this);
		customTiles.add(art);
	}

	//you dont wade in this river
	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		for (int cell = 0; cell < length(); cell++) {
			if (water[cell]) passable[cell] = false;
		}
	}

	@Override
	protected void createMobs() {
		for (int cell = 0; cell < length(); cell++) {
			Mob keeper;
			switch (MAP[cell / width()].charAt(cell % width())) {
				case 'F':   keeper = new ShoreKeeper.Ferryman();    break;
				case 'T':   keeper = new ShoreKeeper.Thomas();      break;
				case 'I':   keeper = new ShoreKeeper.Ivar();        break;
				case 'K':   keeper = new ShoreKeeper.Kiana();       break;
				case 'R':   keeper = new ShoreKeeper.Sigrun();      break;
				case 'A':   keeper = new ShoreKeeper.Archibald();   break;
				case 'D':   keeper = new ShoreKeeper.Dagna();       break;
				case 'J':   keeper = new ShoreKeeper.Book();        break;
				default:    continue;
			}
			keeper.pos = cell;
			mobs.add(keeper);
		}
	}

	@Override
	protected void createItems() {
		//nothing to pick up
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	//no fog here, its all in view
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		if (c == Dungeon.hero)  Arrays.fill(fieldOfView, true);
		else                    super.updateFieldOfView(c, fieldOfView);
	}

	//lies on thomas's racks, one set each
	private Group racks;

	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (int cell = 0; cell < length(); cell++) {
			if (map[cell] == Terrain.WALL_DECO || MAP[cell / width()].charAt(cell % width()) == 'f') {
				visuals.add(new PrisonLevel.Torch(cell));
			}
			if (map[cell] == Terrain.WATER) {
				visuals.add(new FerrymanLevel.Fog(cell));
			}
		}
		racks = new Group();
		visuals.add(racks);
		showRacks();

		//the ferryman speaks first, the very first time
		for (Mob mob : mobs) {
			if (mob instanceof ShoreKeeper.Ferryman && !((ShoreKeeper) mob).met()) {
				((ShoreKeeper) mob).open();
			}
		}
		return visuals;
	}

	public void showRacks() {
		if (racks == null) return;
		Bank.load();
		racks.clear();
		int set = 0;
		for (int cell = 0; cell < length(); cell++) {
			if (map[cell] != Terrain.PEDESTAL) continue;
			if (Bank.owned.contains("set_" + RoomRun.SET_NAMES[set])) {
				ItemSprite weapon = new ItemSprite((Item) Reflection.newInstance(RoomRun.WEAPON_SETS[set][0]));
				racks.add(weapon);
				weapon.place(cell);
			}
			set++;
		}
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.REGULAR_EXIT) return false;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (!(ShatteredPixelDungeon.scene() instanceof GameScene)) return;
				if (GamesInProgress.firstEmpty() == -1) {
					GameScene.show(new WndMessage(Messages.get(TitleScene.class, "alt_mode_full")));
				} else {
					GameScene.show(new WndGate());
				}
			}
		});
		return false;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.UNLOCKED_EXIT)  return Messages.get(this, "gate_name");
		if (tile == Terrain.PEDESTAL)       return Messages.get(this, "rack_name");
		if (tile == Terrain.WATER)          return Messages.get(this, "river_name");
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.UNLOCKED_EXIT)  return Messages.get(this, "gate_desc");
		if (tile == Terrain.PEDESTAL)       return Messages.get(this, "rack_desc");
		if (tile == Terrain.WATER)          return Messages.get(this, "river_desc");
		return super.tileDesc(tile);
	}

	//a floor of its own for a room, or one small picture on it
	public static class Floor extends CustomTilemap {

		private int tile;

		public Floor() {
		}

		public Floor( String sheet, int tile ) {
			texture = sheet;
			this.tile = tile;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			for (int y = 0; y < tileH; y++) {
				for (int x = 0; x < tileW; x++) {
					int cell = tileX+x + (tileY+y)*Dungeon.level.width();
					int ground = Dungeon.level.map[cell];
					int i = x + y*tileW;
					data[i] = tile;
					if (texture == Assets.Environment.CARPET) {
						//same edge bits as Carpet
						if (y == 0)         data[i] += 1;
						if (x == tileW-1)   data[i] += 2;
						if (y == tileH-1)   data[i] += 4;
						if (x == 0)         data[i] += 8;
					}
					//a whole floor leaves alone the things which are part of the ground tiles
					if (data.length > 1 && ground != Terrain.EMPTY && ground != Terrain.EMPTY_SP
							&& ground != Terrain.CUSTOM_DECO) data[i] = -1;
				}
			}
			v.map(data, tileW);
			return v;
		}

		//tapping a floor says what the ground under it is, a small picture shows itself
		@Override
		public Image image( int tileX, int tileY ) {
			return tileW*tileH == 1 ? super.image(tileX, tileY) : null;
		}
	}
}
