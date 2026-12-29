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
package com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GasChamber extends RoomPuzzle {

	@Override
	protected SpecialRoom room() {
		return new ToxicGasRoom();
	}

	//its own room only has gold, so there is one more chest against the far wall
	@Override
	protected void fill() {
		super.fill();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int row = top+1; cells.isEmpty(); row++){
			for (int x = left+1; x < right; x++){
				int cell = x + row*level.width();
				if (level.map[cell] == Terrain.EMPTY && level.heaps.get( cell ) == null) cells.add( cell );
			}
		}
		Item prize;
		do {
			prize = Generator.randomUsingDefaults( Random.Int( 2 ) == 0
					? Generator.Category.POTION : Generator.Category.SCROLL );
		} while (prize instanceof PotionOfStrength || prize instanceof ScrollOfUpgrade);
		level.drop( prize, Random.element( cells ) ).type = Heap.Type.CHEST;
	}
}
