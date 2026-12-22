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

package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

//every time you buy from a shop the die is rolled, and sometimes the shopkeeper lets you keep your gold
public class GamblersDie extends Trinket {

	{
		image = ItemSpriteSheet.GAMBLERS_DIE;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 6(12) -> 8(20) -> 10(30)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", Math.round(100*freeChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", Math.round(100*freeChance(0)));
		}
	}

	//15%, 25%, 35%, 45%
	public static float freeChance( int level ){
		return level < 0 ? 0f : 0.15f + 0.1f*level;
	}

	public static float chance(){
		return freeChance(trinketLevel(GamblersDie.class));
	}

	//each item for sale gets its own roll from the floor's seed and where it sits,
	// so reloading before buying it changes nothing
	public static boolean comesUpFree( Heap heap ){
		float chance = chance();
		if (chance <= 0) return false;

		Random.pushGenerator(Dungeon.seedCurDepth() + 7919L*(heap.pos+1));
		boolean free = Random.Float() < chance;
		Random.popGenerator();
		return free;
	}

}
