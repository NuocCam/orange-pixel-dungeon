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

public class Savage extends Weapon.Enchantment {

	private static ItemSprite.Glowing DARK_RED = new ItemSprite.Glowing( 0xAA2222 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {

		//30% harder, and 5% of what it deals comes back on you
		damage = Math.round( damage * (1f + 0.3f * procChanceMultiplier( attacker )) );

		//never takes the last hp, so it cant kill you
		int cost = Math.min( Math.round( damage * 0.05f ), attacker.HP - 1 );
		if (cost > 0 && attacker.isAlive()) {
			attacker.damage( cost, this );
		}

		return damage;
	}

	@Override
	public Glowing glowing() {
		return DARK_RED;
	}
}
