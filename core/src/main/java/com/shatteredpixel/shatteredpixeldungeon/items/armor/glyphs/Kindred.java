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

package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//standing shoulder to shoulder. one ally beside you takes a sliver of the blow
public class Kindred extends Armor.Glyph {

	private static ItemSprite.Glowing GREEN = new ItemSprite.Glowing( 0x55AA44 );

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		if (damage <= 0) return damage;

		ArrayList<Char> beside = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( defender.pos + ofs );
			if (ch != null && ch != attacker && ch != defender && ch.alignment == defender.alignment && ch.isAlive()) {
				beside.add( ch );
			}
		}
		if (beside.isEmpty()) return damage;

		int level = Math.max( 0, armor.buffedLvl() );
		//10% at +0, 1% more each level, 25% at most
		float cut = Math.min( 0.25f, 0.10f + 0.01f * level ) * procChanceMultiplier( defender );
		cut = Math.min( 0.25f, cut );

		//one of them takes a sliver of the original blow, but it never drops them under 1 health
		Char ally = Random.element( beside );
		int share = Math.min( Math.round( damage * 0.05f ), ally.HP - 1 );
		if (share > 0) ally.damage( share, this );

		return Math.round( damage * (1f - cut) );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GREEN;
	}
}
