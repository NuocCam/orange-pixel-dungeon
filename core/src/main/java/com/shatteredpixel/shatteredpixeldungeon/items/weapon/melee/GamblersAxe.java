/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class GamblersAxe extends BattleAxe {

	{
		image = ItemSpriteSheet.GAMBLERS_AXE;
		tier = 5;
		relic = true;
		ACC = 1.15f; //a lucky swing
	}

	@Override
	public int min(int lvl) {
		return  1 + lvl;
	}

	@Override
	public int max(int lvl) {
		return  20 +    //wide, the best of 3 rolls is what counts
				lvl*(tier+1);
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //10 only
	}

	@Override
	public int damageRoll(Char owner) {
		//3 rolls, and it keeps the best
		int dmg = super.damageRoll(owner);
		dmg = Math.max(dmg, super.damageRoll(owner));
		return Math.max(dmg, super.damageRoll(owner));
	}

}
