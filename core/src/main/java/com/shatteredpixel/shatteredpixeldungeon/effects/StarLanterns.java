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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

//purely cosmetic star lanterns hung on the walls during the Mid-Autumn festival
public class StarLanterns extends Group {

	private static final int LANTERNS = 6;
	//keeps them spread out instead of bunched in one room
	private static final int MIN_GAP = 6;

	public StarLanterns( Level level ){
		ArrayList<Integer> spots = new ArrayList<>();
		for (int cell = level.width(); cell < level.length() - level.width(); cell++){
			int t = level.map[cell];
			if ((t == Terrain.WALL || t == Terrain.WALL_DECO)
					&& level.passable[cell + level.width()]
					&& !level.solid[cell + level.width()]){
				spots.add(cell);
			}
		}

		//same lanterns in the same places every time the floor is loaded
		Random.pushGenerator(Dungeon.seedCurDepth() + 0x4D4F4F4EL);
		Random.shuffle(spots);
		Random.popGenerator();

		ArrayList<Integer> placed = new ArrayList<>();
		for (int cell : spots){
			if (placed.size() >= LANTERNS) break;
			boolean clear = true;
			for (int other : placed){
				if (level.distance(cell, other) < MIN_GAP){
					clear = false;
					break;
				}
			}
			if (clear){
				placed.add(cell);
				add(new Lantern(cell, placed.size()));
			}
		}
	}

	public static class Lantern extends Image {

		private static TextureFilm film;

		private float time;
		private float frameTime;
		private int frame;
		private final float baseX;

		public Lantern( int cell, int offset ){
			super(Assets.Effects.STAR_LANTERN);
			if (film == null) film = new TextureFilm(texture, 11, 13);
			frame(film.get(0));

			PointF p = DungeonTilemap.tileToWorld(cell);
			baseX = p.x + (DungeonTilemap.SIZE - width)/2f;
			x = baseX;
			//hangs from the top of the wall face
			y = p.y + 2;

			//so they don't all flicker in step
			time = offset * 0.7f;
			frameTime = offset * 0.13f;
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			frameTime += Game.elapsed;

			x = baseX + (float)Math.sin(time*1.6f) * 0.5f;

			if (frameTime >= 0.4f){
				frameTime = 0;
				frame = 1 - frame;
				frame(film.get(frame));
			}
		}
	}
}
