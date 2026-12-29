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

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.LockRunes;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ElementalLockRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;

import java.util.ArrayList;

public class Runes extends RoomPuzzle {

	@Override
	protected SpecialRoom room() {
		return new ElementalLockRoom();
	}

	//the vault only hints at one rune, here every rune has its answer outside and nothing else
	@Override
	protected void fill() {
		super.fill();
		ArrayList<Integer> hints = new ArrayList<>();
		for (Heap heap : level.heaps.valueList()){
			if (heap.type == Heap.Type.HEAP && offLimits( heap.pos )) hints.add( heap.pos );
		}
		for (int cell : hints) level.heaps.remove( cell );

		LockRunes runes = (LockRunes) level.blobs.get( LockRunes.class );
		for (int cell = 0; cell < level.length(); cell++){
			switch (runes.cur[cell]){
				case LockRunes.EMBER:   level.addItemToSpawn( new Firebloom.Seed() ); break;
				//not an icecap seed, the plant's frost never wakes a rune
				case LockRunes.RIME:    level.addItemToSpawn( new PotionOfFrost() ); break;
				case LockRunes.BLOOM:   level.addItemToSpawn( new Sungrass.Seed() ); break;
				case LockRunes.TIDE:    level.addItemToSpawn( new PotionOfStormClouds() ); break;
			}
		}
	}
}
