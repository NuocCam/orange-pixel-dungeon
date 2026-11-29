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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MourningVeil;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MournerSprite;
import com.watabou.utils.Random;

public class Mourner extends GraveMob {

	public static final int RADIUS = 5;

	{
		spriteClass = MournerSprite.class;

		HP = HT = 35;
		defenseSkill = 12;

		EXP = 7;
		maxLvl = 14;

		loot = PotionOfHealing.class;
		lootChance = 0.2f;
	}

	@Override
	protected boolean act() {
		//veils even while asleep, and through walls
		for (Mob mob : Dungeon.level.mobs){
			if (!(mob instanceof Mourner) && mob.alignment == alignment
					&& !mob.properties().contains(Property.BOSS)
					&& Dungeon.level.distance(pos, mob.pos) <= RADIUS){
				Buff.prolong(mob, MourningVeil.class, MourningVeil.DURATION);
			}
		}
		return super.act();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	@Override
	public int damageRoll() {
		return 0;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (6f - Dungeon.LimitedDrops.NECRO_HP.count) / 6f;
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.NECRO_HP.count++;
		return super.createLoot();
	}
}
