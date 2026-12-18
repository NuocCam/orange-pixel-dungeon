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

package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor.Glyph;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Sanguine extends Glyph {

	private static ItemSprite.Glowing CRIMSON = new ItemSprite.Glowing( 0xCC1133 );

	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage ) {

		//a tracker so it can heal from what got through the armor, after the hit lands
		Buff.affect( defender, SanguineTracker.class ).level = armor.buffedLvl();

		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return CRIMSON;
	}

	public static class SanguineTracker extends Buff {

		{
			actPriority = Actor.VFX_PRIO;
		}

		private int level = 0;

		public void heal( int dmg ) {
			int level = Math.max( 0, this.level );

			// lvl 0 - 15%
			// lvl 5 - 22.5%
			int amount = Math.round( dmg * (0.15f + 0.015f * level) * genericProcChanceMultiplier( target ) );
			amount = Math.min( amount, target.HT - target.HP );

			if (amount > 0 && target.isAlive()) {
				target.HP += amount;
				target.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING );
			}
			detach();
		}

		@Override
		public boolean act() {
			detach();
			return true;
		}
	}
}
