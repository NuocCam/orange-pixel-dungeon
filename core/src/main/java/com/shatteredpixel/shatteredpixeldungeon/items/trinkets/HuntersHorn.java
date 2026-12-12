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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class HuntersHorn extends Trinket {

	{
		image = ItemSpriteSheet.HUNTERS_HORN;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 6(12) -> 8(20) -> 10(30)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", moreOften(buffedLvl()));
		} else {
			return Messages.get(this, "typical_stats_desc", moreOften(0));
		}
	}

	//how much of the usual wait between champions is left, 1 without one
	public static float intervalMultiplier(){
		return intervalMultiplier(trinketLevel(HuntersHorn.class));
	}

	public static float intervalMultiplier( int level ){
		if (level == -1){
			return 1f;
		} else {
			return .65f - .1f*level;
		}
	}

	//54%, 82%, 122%, 186%
	private static int moreOften( int level ){
		return Math.round(100f/intervalMultiplier(level) - 100f);
	}

}
