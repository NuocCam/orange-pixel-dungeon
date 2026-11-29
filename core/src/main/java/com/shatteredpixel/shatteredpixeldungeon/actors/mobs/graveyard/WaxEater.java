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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.journal.GraveyardRecords;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WaxEaterSprite;
import com.watabou.utils.Bundle;
import java.util.Arrays;

public class WaxEater extends Snuffer {

	//+2 dmg and +10 HP for each of the first 4 flames
	private static final int MOST_FLAMES = 4;

	private int[] eaten = new int[0];

	{
		spriteClass = WaxEaterSprite.class;

		EXP = 8;

		lootChance = 1f;
	}

	@Override
	public int damageRoll() {
		return super.damageRoll() + 2*Math.min(eaten.length, MOST_FLAMES);
	}

	@Override
	protected void putOut( int candle ) {
		super.putOut(candle);
		if (eaten.length < MOST_FLAMES){
			HT += 10;
			HP += 10;
		}
		eaten = Arrays.copyOf(eaten, eaten.length+1);
		eaten[eaten.length-1] = candle;
	}

	@Override
	public void die( Object cause ) {
		if (alignment == Alignment.ENEMY){
			GraveyardRecords.rareSlain(WaxEater.class);
			Badges.validateRareRemains();
		}
		super.die(cause);
	}

	@Override
	public void destroy() {
		super.destroy();
		Candlelight candles = candles();
		if (candles != null){
			for (int candle : eaten){
				candles.light(candle);
			}
		}
	}

	@Override
	public float lootChance() {
		return 1f; //guaranteed, whatever the thieves have dropped
	}

	private static final String EATEN = "eaten";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(EATEN, eaten);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		eaten = bundle.getIntArray(EATEN);
	}
}
