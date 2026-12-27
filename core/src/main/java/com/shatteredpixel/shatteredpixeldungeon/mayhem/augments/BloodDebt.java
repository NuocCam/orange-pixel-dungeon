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

package com.shatteredpixel.shatteredpixeldungeon.mayhem.augments;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RoomLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.watabou.utils.Bundle;

public class BloodDebt {

	public static class Bloodthirst extends Augment {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.BLOOD_DEBT;
		}

		@Override
		public int value( int rank ) {
			return new int[]{5, 8, 12}[rank-1];
		}

		@Override
		public int iconIndex() {
			return 47;
		}
	}

	public static class BorrowedTime extends Augment {

		//health due, less than a point
		private float owed = 0;

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.BLOOD_DEBT;
		}

		@Override
		public int value( int rank ) {
			return new int[]{2, 3, 5}[rank-1];
		}

		@Override
		public boolean costly() {
			return true;
		}

		@Override
		public int iconIndex() {
			return 80;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			//at least 1, or a small hero only ever pays the price
			RoomTracker.grantHeal( hero, Math.max( 1, hero.HT * value( rank ) / 100f ) );
		}

		@Override
		public boolean act() {
			if (target.isAlive() && Dungeon.level instanceof RoomLevel && !((RoomLevel) Dungeon.level).cleared){
				//1% every 10 turns, straight from health
				owed += target.HT * 0.001f;
				int lost = (int)(owed + 0.001f);
				owed -= lost;
				target.HP = Math.max( 1, target.HP - lost );
			}
			spend( TICK );
			return true;
		}

		private static final String OWED = "owed";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( OWED, owed );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			owed = bundle.getFloat( OWED );
		}
	}

	public static class LastStand extends Augment.OnceARoom {

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.BLOOD_DEBT;
		}

		@Override
		public int value( int rank ) {
			return rank + 1;
		}

		@Override
		public int iconIndex() {
			return 12;
		}
	}

	public static class SecondWind extends Augment.OnceARoom {

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.BLOOD_DEBT;
		}

		@Override
		public int value( int rank ) {
			return 2 + 2*rank;
		}

		@Override
		public int iconIndex() {
			return 35;
		}

		@Override
		public boolean act() {
			if (!used){
				for (Mob mob : Dungeon.level.mobs){
					if (mob.alignment == Char.Alignment.ENEMY && mob.state == mob.HUNTING && mob.isTargeting( target )){
						used = true;
						RoomTracker.grantShield( (Hero) target, Math.max( 1, target.HT * value( rank ) / 100f ) );
						break;
					}
				}
			}
			spend( TICK );
			return true;
		}
	}

	public static class GlassFang extends Augment {

		@Override
		public int tier() {
			return RELIC;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.BLOOD_DEBT;
		}

		@Override
		public int value( int rank ) {
			return 15 + 5*rank;
		}

		@Override
		public boolean costly() {
			return true;
		}

		@Override
		public int iconIndex() {
			return 14;
		}
	}
}
