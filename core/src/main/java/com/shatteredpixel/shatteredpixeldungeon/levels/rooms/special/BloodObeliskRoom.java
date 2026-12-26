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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BloodObelisk;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

//a dark stone that drinks blood, in a small quiet room, added by OrangeRooms
public class BloodObeliskRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 5; }
	@Override
	public int minHeight() { return 5; }
	@Override
	public int maxWidth() { return 7; }
	@Override
	public int maxHeight() { return 7; }

	@Override
	public boolean canPlaceTrap( Point p ) {
		return false;
	}

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Point c = center();
		RoomDecor.addBig( level, level.pointToCell( c ), RoomDecor.BLOOD_CIRCLE );

		entrance().set( Door.Type.REGULAR );

		BloodObelisk obelisk = new BloodObelisk();
		obelisk.pos = level.pointToCell( c );
		level.mobs.add( obelisk );
	}
}
