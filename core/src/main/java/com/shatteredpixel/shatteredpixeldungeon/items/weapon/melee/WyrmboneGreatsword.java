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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonPart;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;

//a greatsword cut from dragon bone, it bites deeper with your dragon beside the target
public class WyrmboneGreatsword extends Greatsword {

	{
		image = ItemSpriteSheet.WYRMBONE_GREATSWORD;
	}

	@Override
	public int max(int lvl) {
		return  5*(tier+1) - 2 +    //28 base, down from 30
				lvl*(tier+1);       //scaling unchanged
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker == Dungeon.hero && dragonBeside( defender )) {
			damage = Math.round( damage * 1.2f );
		}
		return super.proc( attacker, defender, damage );
	}

	//your own dragon, any part of it, right next to the target
	public static boolean dragonBeside( Char target ) {
		for (int ofs : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( target.pos + ofs );
			if (ch instanceof BabyDragon || (ch instanceof DragonPart && ((DragonPart) ch).dragon != null)) {
				return ch.alignment == Char.Alignment.ALLY;
			}
		}
		return false;
	}

}
