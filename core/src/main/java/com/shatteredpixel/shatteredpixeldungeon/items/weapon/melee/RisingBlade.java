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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Rage;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class RisingBlade extends Longsword {

	{
		image = ItemSpriteSheet.RISING_BLADE;
		tier = 5;
		relic = true;
	}

	@Override
	public int min(int lvl) {
		return  4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return  19 +    //the stacks do the rest
				lvl*(tier+1);
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //10 only
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		//10% a stack, up to 5
		Rising rising = Buff.affect(attacker, Rising.class);
		damage = Math.round(damage * (1f + 0.1f * rising.count));
		rising.add(5);
		return damage;
	}

	//same stacks as rage, just stronger
	public static class Rising extends Rage.Stacks {

		@Override
		public String desc() {
			return Messages.get(this, "desc", count * 10, (int)Math.ceil(left));
		}
	}

}
