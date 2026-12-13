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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LeechSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Leech extends Mob {

	{
		spriteClass = LeechSprite.class;

		HP = HT = 12;
		defenseSkill = 4;

		EXP = 3;
		maxLvl = 6;

		//lurks in place until something steps next to it or hits it
		state = PASSIVE;
		rooted = true;
	}

	private boolean bitten, placed;

	private static final String BITTEN = "bitten";
	private static final String PLACED = "placed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BITTEN, bitten );
		bundle.put( PLACED, placed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		bitten = bundle.getBoolean( BITTEN );
		placed = bundle.getBoolean( PLACED );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 4 );
	}

	@Override
	public int attackSkill( Char target ) {
		//the first bite at the hero never misses
		if (!bitten && target == Dungeon.hero) return INFINITE_ACCURACY;
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 1 );
	}

	@Override
	protected boolean act() {
		//a root that wears off would let it walk
		rooted = true;

		//moves to a shallow water cell out of sight once, if the floor has any
		if (!placed) {
			placed = true;
			Level level = Dungeon.level;
			if (level.map[pos] != Terrain.WATER) {
				ArrayList<Integer> cells = new ArrayList<>();
				for (int i = 0; i < level.length(); i++) {
					if (level.map[i] == Terrain.WATER && level.passable[i]
							&& Actor.findChar( i ) == null && level.heaps.get( i ) == null) {
						cells.add( i );
					}
				}
				Random.shuffle( cells );
				int spot = -1;
				for (int i : cells) {
					if (spot == -1) spot = i;
					if (!level.heroFOV[i]) {
						spot = i;
						break;
					}
				}
				if (spot != -1) {
					pos = spot;
					sprite.place( pos );
					level.occupyCell( this );
				}
			}
		}

		if (state == PASSIVE && Dungeon.level.adjacent( pos, Dungeon.hero.pos )) {
			state = HUNTING;
		}
		return super.act();
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (state == PASSIVE) state = HUNTING;
		super.damage( dmg, src );
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		if (!bitten && enemy == Dungeon.hero) dmgBonus += 2;
		boolean hit = super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		if (enemy == Dungeon.hero) bitten = true;
		return hit;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );

		int reg = Math.min( damage, HT - HP );
		if (reg > 0) {
			HP += reg;
			sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( reg ), FloatingText.HEALING );
		}

		return damage;
	}

}
