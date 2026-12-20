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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.BlackMarketRoom;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//orange's own special rooms. They come on top of the normal ones, at most one a floor,
// rolled from the seed so a reload or the normal room deck never changes them
public class OrangeRooms {

	//about one floor in three gets one
	private static final float CHANCE = 1/3f;

	public static void spawn( ArrayList<Room> initRooms, Level.Feeling feeling ){
		int depth = Dungeon.depth;
		if (Dungeon.branch != 0 || Dungeon.bossLevel() || depth < 3 || depth > 24) return;

		Random.pushGenerator( Dungeon.seedCurDepth() ^ 0x4F52414E4745L );
			float roll = Random.Float();
			ArrayList<Class<? extends SpecialRoom>> options = new ArrayList<>();
			options.add( CounterweightVaultRoom.class );
			options.add( BloodObeliskRoom.class );
			if (depth >= 6){
				options.add( ElementalLockRoom.class );
				options.add( ShadowPactRoom.class );
				options.add( FrozenCacheRoom.class );
			}
			if (depth >= 11) options.add( BellowsGalleryRoom.class );
			//it would undo a feeling the floor already has
			if (feeling != Level.Feeling.NONE) options.remove( BloodObeliskRoom.class );
			Class<? extends SpecialRoom> pick = Random.element( options );
			boolean market = BlackMarketRoom.rollFor( depth );
		Random.popGenerator();

		if (roll < CHANCE) initRooms.add( Reflection.newInstance( pick ) );
		if (market) initRooms.add( new BlackMarketRoom() );
	}
}
