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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.IceBlock;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

//items frozen in ice. The middle block has the best of them
public class FrozenCacheRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	@Override
	public int minHeight() { return 7; }
	@Override
	public int maxWidth() { return 9; }
	@Override
	public int maxHeight() { return 9; }

	@Override
	public boolean canPlaceWater( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceGrass( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceTrap( Point p ) {
		return false;
	}

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );
		entrance().set( Door.Type.REGULAR );

		for (int y = top+1; y < bottom; y++){
			for (int x = left+1; x < right; x++){
				int hash = RoomDecor.hash( x, y );
				if (hash % 2 == 0) RoomDecor.add( level, x + y*level.width(), RoomDecor.FROST + (hash/2) % 2 );
			}
		}

		Point c = center();
		freeze( level, c, Generator.random( Random.oneOf( Generator.Category.WAND, Generator.Category.RING ) ) );
		int[][] around = { {-2, 0}, {2, 0}, {0, -2}, {0, 2} };
		for (int[] o : around){
			Item item = Generator.random( Random.oneOf( Generator.Category.POTION, Generator.Category.SCROLL,
					Generator.Category.POTION, Generator.Category.SCROLL, Generator.Category.STONE ) );
			freeze( level, new Point( c.x + o[0], c.y + o[1] ), item );
		}
	}

	private void freeze( Level level, Point p, Item item ){
		if (item.cursed && item.isUpgradable()) item.cursed = false;
		IceBlock block = new IceBlock().hold( item );
		block.pos = level.pointToCell( p );
		level.mobs.add( block );
	}
}
