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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PaleWatcher;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.RelicShard;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class StillGalleryLevel extends HiddenLevel {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
		//a few steps of light and no more
		viewDistance = Math.min( viewDistance, SIGHT );
	}

	//# wall, S pillar (blocks sight like a wall), a the alcove, d its doorway, g gold, r runestone, < in, > out
	public static final String[] MAP = {
		"#####################",
		"#         >         #",
		"# S S S S S S S S S #",
		"#                   #",
		"# S S S S S S S S S #",
		"#    S         S    #",
		"# S S S S S S S S S #",
		"#                   #",
		"# S S S S S S S #####",
		"#      S        daag#",
		"# S S S S S S S daar#",
		"#               #aag#",
		"# S S S S S S S #####",
		"#  S                #",
		"# S S S S S S S S S #",
		"#            S      #",
		"# S S S S S S S S S #",
		"#        S          #",
		"# S S S S S S S S S #",
		"#         <         #",
		"#####################"
	};

	public static final int W = 21;
	//all you see here, even with a light
	public static final int SIGHT = 3;
	public static final int EXIT = 1*W + 10;
	public static final int SHARD = 10*W + 18;

	//where the watcher may stand: plain floor, never the alcove or its doorway, the stairs
	//or right before the way out, so it can't shut you in or out
	private static final boolean[] STAND = new boolean[W*W];
	static {
		for (int cell = 0; cell < STAND.length; cell++) {
			STAND[cell] = at(cell) == ' '
					&& Math.max( Math.abs(cell % W - EXIT % W), Math.abs(cell / W - EXIT / W) ) > 2;
		}
	}

	public static boolean canStand( int cell ) {
		return STAND[cell];
	}

	//the watcher starts at least this many steps from the stairs you came in by
	public static final int SPAWN_DISTANCE = 12;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_GALLERY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public boolean sheetHasFeatures() {
		return true;
	}

	public static char at( int cell ) {
		return MAP[cell / W].charAt(cell % W);
	}

	@Override
	protected boolean build() {

		setSize(W, MAP.length);

		int entrance = 0, exit = 0;
		for (int cell = 0; cell < length(); cell++) {
			switch (at(cell)) {
				case '#': case 'S':
					map[cell] = Terrain.WALL;
					break;
				case '<':
					entrance = cell;
					map[cell] = Terrain.EMPTY;
					break;
				case '>':
					exit = cell;
					map[cell] = Terrain.EMPTY;
					break;
				default:
					map[cell] = Terrain.EMPTY;
			}
		}

		addStairs( entrance, exit );

		return true;
	}

	@Override
	protected void createMobs() {
		PathFinder.buildDistanceMap( entrance(), passable );
		ArrayList<Integer> spots = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (canStand(cell) && PathFinder.distance[cell] >= SPAWN_DISTANCE
					&& PathFinder.distance[cell] != Integer.MAX_VALUE) {
				spots.add(cell);
			}
		}
		PaleWatcher watcher = new PaleWatcher();
		watcher.pos = Random.element(spots);
		mobs.add(watcher);
	}

	@Override
	protected void createItems() {
		for (int cell = 0; cell < length(); cell++) {
			if (at(cell) == 'g') {
				drop( new Gold().random(), cell );
			} else if (at(cell) == 'r') {
				drop( Generator.random(Generator.Category.STONE), cell );
			}
		}
		RelicShard shard = takeShard();
		if (shard != null) drop( shard, SHARD );
	}

}
