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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.watabou.utils.PathFinder;

public class Venomtail extends Flail {

	{
		image = ItemSpriteSheet.VENOMTAIL;
		tier = 5;
		relic = true;
		ACC = 1f;
		RCH = 2;    //the chain reaches 2 tiles
	}

	@Override
	public int min(int lvl) {
		return  4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return  20 +    //poison does the rest
				lvl*(tier+1);
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //10 only
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		//the target and everyone next to it
		float turns = 4 + buffedLvl()/2;
		Buff.affect(defender, Poison.class).set(turns);
		for (int ofs : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar(defender.pos + ofs);
			if (ch != null && ch != attacker && ch.alignment != attacker.alignment) {
				Buff.affect(ch, Poison.class).set(turns);
			}
		}
		return damage;
	}

}
