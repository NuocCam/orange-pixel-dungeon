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

package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//your allies fight harder and hold out longer. no cap, it compounds like the other rings
public class RingOfKinship extends Ring {

	{
		icon = ItemSpriteSheet.Icons.RING_KINSHIP;
		buffClass = Kinship.class;
	}

	public static float damageDealt( float bonus ){
		return (float)Math.pow(1.05f, bonus);
	}

	public static float damageTaken( float bonus ){
		return (float)Math.pow(0.95f, bonus);
	}

	//for the hero's allies only, never the hero or an enemy
	public static boolean counts( Char ch ){
		return ch != null && !(ch instanceof Hero) && ch.alignment == Char.Alignment.ALLY
				&& Dungeon.hero != null && Dungeon.hero.isAlive();
	}

	public static float dealtBy( Char ally ){
		return counts( ally ) ? damageDealt( getBuffedBonusF( Dungeon.hero, Kinship.class ) ) : 1f;
	}

	public static float takenBy( Char ally ){
		return counts( ally ) ? damageTaken( getBuffedBonusF( Dungeon.hero, Kinship.class ) ) : 1f;
	}

	@Override
	protected RingBuff buff( ) {
		return new Kinship();
	}

	public class Kinship extends RingBuff {}

	@Override
	public String statsInfo() {
		if (isIdentified()){
			float bonus = soloBuffedBonus();
			String info = Messages.get(this, bonus >= 0 ? "stats" : "cursed_stats",
					Messages.decimalFormat("#.##", Math.abs(100f * (damageDealt(bonus) - 1f))),
					Messages.decimalFormat("#.##", Math.abs(100f * (1f - damageTaken(bonus)))));

			if (isEquipped(Dungeon.hero) && soloBuffedBonus() != combinedBuffedBonusF(Dungeon.hero)){
				float combined = combinedBuffedBonusF(Dungeon.hero);
				info += "\n\n" + Messages.get(this, "combined_stats",
						Messages.decimalFormat("#.##", 100f * (damageDealt(combined) - 1f)),
						Messages.decimalFormat("#.##", 100f * (1f - damageTaken(combined))));
			}

			return info;
		} else {
			return Messages.get(this, "typical_stats",
					Messages.decimalFormat("#.##", 100f * (damageDealt(1) - 1f)),
					Messages.decimalFormat("#.##", 100f * (1f - damageTaken(1))));
		}
	}

	@Override
	public String upgradeStat1(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return Messages.decimalFormat("#.##", 100f * (damageDealt(level+1)-1f)) + "%";
	}

	@Override
	public String upgradeStat2(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return Messages.decimalFormat("#.##", 100f * (1f - damageTaken(level+1))) + "%";
	}
}
