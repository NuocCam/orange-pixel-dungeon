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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.BlessedTaper;
import com.shatteredpixel.shatteredpixeldungeon.journal.GraveyardRecords;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StoneAngelSprite;
import com.watabou.utils.Random;

public class StoneAngel extends GraveMob {

	{
		spriteClass = StoneAngelSprite.class;
		properties.add(Property.INORGANIC);

		HP = HT = 40;
		defenseSkill = 8;
		baseSpeed = 2f;

		EXP = 8;
		maxLvl = 14;

		loot = Generator.Category.ARMOR;
		lootChance = 1f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 16 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 14;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		//just a statue in any real light
		return !inRealLight() && super.canAttack(enemy);
	}

	@Override
	protected boolean getCloser( int target ) {
		return !inRealLight() && super.getCloser(target);
	}

	@Override
	protected boolean getFurther( int target ) {
		return !inRealLight() && super.getFurther(target);
	}

	@Override
	public void die( Object cause ) {
		if (alignment == Alignment.ENEMY){
			GraveyardRecords.rareSlain(StoneAngel.class);
			Badges.validateRareRemains();
		}
		super.die(cause);
	}

	@Override
	public Item createLoot() {
		//armor is guaranteed, but counts to the guard's limit
		Dungeon.LimitedDrops.GUARD_ARM.count++;
		return super.createLoot();
	}

	@Override
	public void rollToDropLoot() {
		super.rollToDropLoot();
		if (canDropLoot()){
			Dungeon.level.drop(new BlessedTaper().quantity(2), pos).sprite.drop();
		}
	}
}
