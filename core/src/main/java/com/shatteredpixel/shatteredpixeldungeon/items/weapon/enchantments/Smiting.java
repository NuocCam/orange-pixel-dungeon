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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite.Glowing;

public class Smiting extends Weapon.Enchantment {

	private static ItemSprite.Glowing GOLD = new ItemSprite.Glowing( 0xFFDD66 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {

		//no chance to miss, but only the unholy feel it
		if (Char.hasProp( defender, Char.Property.UNDEAD ) || Char.hasProp( defender, Char.Property.DEMONIC )) {
			damage = Math.round( damage * (1f + 0.4f * procChanceMultiplier( attacker )) );
		}

		return damage;
	}

	@Override
	public Glowing glowing() {
		return GOLD;
	}
}
