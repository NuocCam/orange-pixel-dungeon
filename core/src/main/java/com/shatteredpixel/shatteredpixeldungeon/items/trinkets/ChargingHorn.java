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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class ChargingHorn extends Trinket {

	{
		image = ItemSpriteSheet.CHARGING_HORN;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 6(12) -> 8(20) -> 10(30)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", bonus(buffedLvl()));
		} else {
			return Messages.get(this, "typical_stats_desc", bonus(0));
		}
	}

	//25%, 40%, 55%, 70%
	private static int bonus( int level ){
		return 25 + 15*level;
	}

	//called after every step the hero walks, delta is the direction of it
	public static void onStep( Hero hero, int delta ){
		if (trinketLevel(ChargingHorn.class) == -1) return;

		Charge charge = Buff.affect(hero, Charge.class);
		if (delta == charge.delta && Actor.now() - charge.time <= 1.01f){
			charge.steps++;
		} else {
			charge.steps = 1;
		}
		charge.delta = delta;
		charge.time = Actor.now();

		if (charge.steps == 3){
			hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(ChargingHorn.class, "charge"));
		}
	}

	//what the next melee hit is multiplied by, and the charge is spent
	public static float charge( Hero hero ){
		int level = trinketLevel(ChargingHorn.class);
		Charge charge = hero.buff(Charge.class);
		if (level == -1 || charge == null || charge.steps < 3 || Actor.now() - charge.time > 1.01f){
			return 1f;
		}
		charge.steps = 0;
		return 1f + bonus(level) / 100f;
	}

	public static class Charge extends Buff {

		public int steps = 0;
		public int delta = 0;
		//not saved, the clock starts over with the game
		public float time = 0;
	}

}
