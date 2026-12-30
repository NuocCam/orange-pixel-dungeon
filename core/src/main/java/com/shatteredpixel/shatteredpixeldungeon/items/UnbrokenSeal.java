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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//the mageseeker's seal. less magic damage instead of the warrior's shield, see Char.damage
public class UnbrokenSeal extends BrokenSeal {

	{
		image = ItemSpriteSheet.UNBROKEN_SEAL;
	}

	//percent, 15 to 35 by the armor's tier
	public static int magicReduction( int armTier ){
		return 10 + 5*armTier;
	}

	//it never carries a glyph, so armor upgrades can't protect one either
	@Override
	public boolean canTransferGlyph() {
		return false;
	}

	@Override
	public void setGlyph( Armor.Glyph glyph ){
		//do nothing
	}
}
