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

package com.shatteredpixel.shatteredpixeldungeon.mayhem;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HandAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Reflection;

//what a class level gives, and where its ability points are. Only the warrior has one so far
public class ClassLevel {

	//the two roads
	public static final int CHARGE = 0, SEAL = 1;

	//steps 1 to 3 are the ranks, then one of these two
	public static final int WRECKING_BALL = 4, STAND_FAST = 5;
	public static final int VETERANS_BLADE = 4, SECOND_SEAL = 5;

	public static final Class[] BLADES = {Shortsword.class, HandAxe.class, Spear.class};

	//every third level gives a point instead
	private static int steps( int level ){
		return level - level/3;
	}

	//20 steps by level 30
	public static float health( int level ){
		return 0.05f * steps( level ) / 20;
	}

	public static float armor( int level ){
		return 0.02f * steps( level ) / 20;
	}

	public static float melee( int level ){
		return 0.02f * steps( level ) / 20;
	}

	//picks are packed in one number, 4 bits a road: two for the rank, two for which of the two
	public static int rank( int picks, int road ){
		return (picks >> 4*road) & 3;
	}

	private static int choice( int picks, int road ){
		return (picks >> (4*road + 2)) & 3;
	}

	public static boolean has( int picks, int road, int step ){
		if (step <= 3) return rank( picks, road ) >= step;
		return choice( picks, road ) == step - 3;
	}

	private static int spent( int picks ){
		int total = 0;
		for (int road = CHARGE; road <= SEAL; road++){
			total += rank( picks, road ) + (choice( picks, road ) == 0 ? 0 : 2);
		}
		return total;
	}

	//what is in the bank, none of it if that doesnt add up
	public static int picks( HeroClass cls ){
		Bank.load();
		int picks = Bank.ability[cls.ordinal()];
		if (picks < 0 || picks > 255) return 0;
		for (int road = CHARGE; road <= SEAL; road++){
			int choice = choice( picks, road );
			if (choice == 3 || (choice != 0 && rank( picks, road ) < 3)) return 0;
		}
		return spent( picks ) <= Bank.abilityPoints( cls ) ? picks : 0;
	}

	public static int spent( HeroClass cls ){
		return spent( picks( cls ) );
	}

	public static int left( HeroClass cls ){
		return Bank.abilityPoints( cls ) - spent( cls );
	}

	public static int cost( int step ){
		return step <= 3 ? 1 : 2;
	}

	public static boolean bought( HeroClass cls, int road, int step ){
		return has( picks( cls ), road, step );
	}

	public static boolean canBuy( HeroClass cls, int road, int step ){
		if (cls != HeroClass.WARRIOR || bought( cls, road, step )) return false;
		int picks = picks( cls );
		if (step <= 3) return step == rank( picks, road ) + 1 && left( cls ) >= 1;
		//swapping to the other one is free
		return rank( picks, road ) == 3 && (choice( picks, road ) != 0 || left( cls ) >= 2);
	}

	public static boolean buy( HeroClass cls, int road, int step ){
		if (!canBuy( cls, road, step )) return false;
		int picks = picks( cls );
		if (step <= 3)  picks += 1 << 4*road;
		else            picks = picks & ~(12 << 4*road) | (step - 3) << (4*road + 2);
		Bank.ability[cls.ordinal()] = picks;
		Bank.save();
		return true;
	}

	//it and everything after it, free
	public static boolean takeBack( HeroClass cls, int road, int step ){
		if (!bought( cls, road, step )) return false;
		int picks = picks( cls );
		if (step <= 3)  picks = picks & ~(15 << 4*road) | (step - 1) << 4*road;
		else            picks &= ~(12 << 4*road);
		Bank.ability[cls.ordinal()] = picks;
		Bank.save();
		return true;
	}

	public static String name( int road ){
		return Messages.get( ClassLevel.class, road == CHARGE ? "charge" : "seal" );
	}

	public static String name( int road, int step ){
		if (step <= 3) return Messages.get( ClassLevel.class, "rank", step );
		return Messages.get( ClassLevel.class, (road == CHARGE ? "charge_" : "seal_") + step + "_name" );
	}

	public static String desc( int road, int step ){
		return Messages.get( ClassLevel.class, (road == CHARGE ? "charge_" : "seal_") + step );
	}

	//veteran's blade, in place of the worn shortsword
	public static void startItem( Hero hero ){
		if (!has( RoomRun.ability, SEAL, VETERANS_BLADE )) return;
		MeleeWeapon blade = (MeleeWeapon) Reflection.newInstance( BLADES[Bank.blade] );
		blade.masteryPotionBonus = true;
		blade.identify( false );
		hero.belongings.weapon = blade;
	}

}
