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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite.Glowing;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class Rage extends Weapon.Enchantment {

	private static ItemSprite.Glowing ORANGE = new ItemSprite.Glowing( 0xFF6600 );

	private static final float PER_STACK = 0.06f;

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {

		int level = Math.max( 0, weapon.buffedLvl() );
		Stacks stacks = Buff.affect( attacker, Stacks.class );

		//6% a stack, up to 4 stacks and one more every 5 levels
		damage = Math.round( damage * (1f + PER_STACK * stacks.count * procChanceMultiplier( attacker )) );
		stacks.add( 4 + level / 5 );

		return damage;
	}

	@Override
	public Glowing glowing() {
		return ORANGE;
	}

	public static class Stacks extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public int count = 0;
		protected float left = 0;

		public void add( int cap ) {
			count = Math.min( cap, count + 1 );
			left = 3;
		}

		@Override
		public boolean act() {
			left -= TICK;
			if (left <= 0) {
				detach();
			}
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.FURY;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( count );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( count * PER_STACK * 100 ), (int)Math.ceil( left ) );
		}

		private static final String COUNT	= "count";
		private static final String LEFT	= "left";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( COUNT, count );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			count = bundle.getInt( COUNT );
			left = bundle.getFloat( LEFT );
		}
	}
}
