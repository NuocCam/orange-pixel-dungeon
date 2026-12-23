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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Halvard;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class ColdForgeRoom extends BlacksmithRoom {

	@Override
	public void paint( Level level ) {

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
			Painter.drawInside( level, this, door, 1, Terrain.EMPTY );
		}

		Painter.fill( level, this, 2, Terrain.EMPTY_SP );

		//top doors are only ever in the corners, never above the furnace
		int furnace = left + (right - left)/2 + level.width()*(top+1);
		Painter.set( level, furnace, Terrain.CUSTOM_DECO );
		LastForge vis = new LastForge();
		vis.pos( furnace, level );
		level.customTiles.add( vis );

		Halvard npc = new Halvard();
		npc.pos = furnace + level.width();
		level.mobs.add( npc );

		pedestals( level );
		ladder( level, new ForgeEntrance() );
	}

	public static class ForgeEntrance extends QuestEntrance {
	}

	public static class LastForge extends FrozenLevel.FurnaceTile {

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get(this, "desc");
		}
	}

}
