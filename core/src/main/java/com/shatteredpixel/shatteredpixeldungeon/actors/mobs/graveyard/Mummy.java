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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MummySprite;
import com.watabou.utils.Random;

//old wrappings and older grave goods. Its numbers follow how deep it was buried
public class Mummy extends GraveMob {

	public static final float WEAKEN_TURNS = 3f;

	{
		spriteClass = MummySprite.class;

		loot = Gold.class;
		lootChance = 0.5f;

		depthStats();
	}

	private void depthStats(){
		int d = Math.max(6, Dungeon.depth);
		HP = HT = 6 + 4*d;
		defenseSkill = d + 2;
		EXP = d/2 + 2;
		maxLvl = d + 6;
	}

	@Override
	public int damageRoll() {
		int d = Math.max(6, Dungeon.depth);
		return Random.NormalIntRange( 1 + d/3, 3 + d );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + Math.max(6, Dungeon.depth)/2;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		Buff.prolong( enemy, Weakness.class, WEAKEN_TURNS );
		return damage;
	}

	//dry linen and resin, it goes up like kindling
	@Override
	public void damage( int dmg, Object src ) {
		if (src instanceof Burning || src instanceof Fire || src instanceof WandOfFireblast){
			dmg *= 2;
		}
		super.damage( dmg, src );
	}
}
