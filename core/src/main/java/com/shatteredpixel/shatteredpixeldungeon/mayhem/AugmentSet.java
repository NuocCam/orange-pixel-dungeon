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

package com.shatteredpixel.shatteredpixeldungeon.mayhem;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//augments of one set add up to steps at 2, 3 and 4 owned
public enum AugmentSet {
	WILDFIRE( 0xFF7033 ),
	BLOOD_DEBT( 0xE03C46 ),
	LONG_HUNT( 0xFFC84A );

	public final int color;

	AugmentSet( int color ){
		this.color = color;
	}

	public int owned( Hero hero ){
		int count = 0;
		for (Augment augment : RoomTracker.augments( hero )){
			if (augment.set() == this) count++;
		}
		return count;
	}

	public boolean has( Hero hero, int step ){
		return owned( hero ) >= step;
	}

	public String title(){
		return Messages.get( AugmentSet.class, name() );
	}

	public String desc( int step ){
		return Messages.get( AugmentSet.class, name() + "_" + step );
	}
}
