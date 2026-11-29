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

package com.shatteredpixel.shatteredpixeldungeon.journal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Bundle;

import java.util.LinkedHashSet;

public class GraveyardRecords {

	//kamikazes killed before they went off
	private static int stopped = 0;
	private static final LinkedHashSet<Class<?>> rares = new LinkedHashSet<>();

	public static void kamikazeStopped(){
		//picked seeds don't count, same as badges
		if (!Dungeon.customSeedText.isEmpty()) return;
		stopped++;
		Journal.saveNeeded = true;
	}

	public static int stoppedCount(){
		return stopped;
	}

	public static void rareSlain( Class<?> rare ){
		if (!Dungeon.customSeedText.isEmpty()) return;
		if (rares.add(rare)) Journal.saveNeeded = true;
	}

	public static int rareKinds(){
		return rares.size();
	}

	private static final String STOPPED = "graveyard_stopped";
	private static final String RARES   = "graveyard_rares";

	public static void store( Bundle bundle ){
		bundle.put(STOPPED, stopped);
		bundle.put(RARES, rares.toArray(new Class[0]));
	}

	public static void restore( Bundle bundle ){
		stopped = bundle.getInt(STOPPED);
		rares.clear();
		if (bundle.contains(RARES)){
			for (Class<?> cls : bundle.getClassArray(RARES)){
				rares.add(cls);
			}
		}
	}
}
