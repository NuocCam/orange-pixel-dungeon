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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Rusted;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RustMiteSprite;
import com.watabou.utils.Random;

public class RustMite extends Mob {

	{
		spriteClass = RustMiteSprite.class;

		HP = HT = 35;
		defenseSkill = 18;
		baseSpeed = 1f;

		EXP = 7;
		maxLvl = 16;

		lootChance = 0;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 12 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		//thrown weapons and ranged blades do not count
		if (enemy == Dungeon.hero && damage > 0 && Rusted.melee(Dungeon.hero, this)){
			Buff.affect(Dungeon.hero, Rusted.class).addStack();
		}
		return super.defenseProc( enemy, damage );
	}

}
