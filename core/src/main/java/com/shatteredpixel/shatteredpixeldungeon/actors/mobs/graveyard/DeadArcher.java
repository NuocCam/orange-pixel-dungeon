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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeadArcherSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class DeadArcher extends GraveMob {

	private int reload = 0;

	{
		spriteClass = DeadArcherSprite.class;
		properties.add(Property.INORGANIC);

		HP = HT = 24;
		defenseSkill = 9;

		EXP = 6;
		maxLvl = 13;

		loot = Generator.Category.SCROLL;
		lootChance = 0.3f;

		HUNTING = new Hunting();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 11 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected boolean act() {
		if (reload > 0) reload--;
		return super.act();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack(enemy) || (reload == 0
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos);
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (!Dungeon.level.adjacent(pos, enemy.pos)){
			reload = 2; //an arrow every other turn
		}
		return super.doAttack( enemy );
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			//holds its ground between arrows, melee is for whoever walks up
			if (enemyInFOV && reload > 0 && !isCharmedBy(enemy)
					&& !Dungeon.level.adjacent(pos, enemy.pos)
					&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos) {
				enemySeen = true;
				target = enemy.pos;
				spend( TICK );
				return true;
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}

	private static final String RELOAD = "reload";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(RELOAD, reload);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		reload = bundle.getInt(RELOAD);
	}
}
