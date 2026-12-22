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


package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class ChampionLaurel extends Trinket {

	{
		image = ItemSpriteSheet.CHAMPION_LAUREL;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 6(12) -> 8(20) -> 10(30)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", moreOften(buffedLvl()), Math.round(100*expBonus(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", moreOften(0), Math.round(100*expBonus(0)));
		}
	}

	//how much of the usual wait between champions is left, 1 without a laurel
	public static float gapMultiplier(){
		return gapMultiplier(trinketLevel(ChampionLaurel.class));
	}

	//75%, 60%, 50%, 40%
	public static float gapMultiplier( int level ){
		if (level == -1){
			return 1f;
		}
		switch (level){
			case 0: return .75f;
			case 1: return .6f;
			case 2: return .5f;
			default: return .4f;
		}
	}

	//the hunt pays: champions slain while carrying it give more experience and leave an extra drop.
	// the challenge already floods the dungeon with them, so there it does nothing at all
	public static boolean rewards(){
		return trinketLevel(ChampionLaurel.class) != -1 && !Dungeon.isChallenged(Challenges.CHAMPION_ENEMIES);
	}

	public static float expBonus(){
		return rewards() ? expBonus(trinketLevel(ChampionLaurel.class)) : 0f;
	}

	//50%, 75%, 100%, 125%
	public static float expBonus( int level ){
		if (level == -1) return 0f;
		return 0.5f + 0.25f*level;
	}

	//33%, 67%, 100%, 150%
	private static int moreOften( int level ){
		return Math.round(100f/gapMultiplier(level) - 100f);
	}

}
