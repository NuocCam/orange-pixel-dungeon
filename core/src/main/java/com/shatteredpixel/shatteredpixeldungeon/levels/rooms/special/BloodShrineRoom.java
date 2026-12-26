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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BloodShrine;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

//added on top of the normal special rooms, so it isn't in the list those are picked from
public class BloodShrineRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	@Override
	public int minHeight() { return 7; }
	@Override
	public int maxWidth() { return 7; }
	@Override
	public int maxHeight() { return 7; }

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return false; //no wandering or teleporting in
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Point c = center();
		RoomDecor.addBig( level, level.pointToCell( c ), RoomDecor.BLOOD_CIRCLE );

		entrance().set( Door.Type.REGULAR );

		BloodShrine shrine = new BloodShrine();
		shrine.pos = level.pointToCell(c);
		shrine.offer = offer();
		level.mobs.add( shrine );
	}

	//never cursed and never below +0, and it says so. Not from the decks, so later floors keep their loot
	public static Item offer(){
		Item item = Random.Int(2) == 0
				? Generator.randomUsingDefaults(Generator.Category.WAND)
				: Generator.randomUsingDefaults(Generator.Category.RING);
		item.cursed = false;
		item.cursedKnown = true;
		if (item.level() < 0) item.level(0);
		return item;
	}
}
