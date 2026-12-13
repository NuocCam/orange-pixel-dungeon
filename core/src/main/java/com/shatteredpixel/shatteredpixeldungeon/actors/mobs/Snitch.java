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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnitchSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Snitch extends Mob {

	{
		spriteClass = SnitchSprite.class;

		HP = HT = 10;
		defenseSkill = 10;
		baseSpeed = 1f;

		EXP = 4;
		maxLvl = 12;

		lootChance = 0;
	}

	public boolean fled, squealed;
	public int turns;

	private static final String FLED = "fled";
	private static final String SQUEALED = "squealed";
	private static final String TURNS = "turns";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FLED, fled );
		bundle.put( SQUEALED, squealed );
		bundle.put( TURNS, turns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fled = bundle.getBoolean( FLED );
		squealed = bundle.getBoolean( SQUEALED );
		turns = bundle.getInt( TURNS );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 4 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 1);
	}

	@Override
	protected boolean act() {
		if (alignment == Alignment.ENEMY && !squealed && buff(Amok.class) == null && buff(Charm.class) == null) {
			//keeps running until it has squealed, even if something turns it around
			if (state == HUNTING) {
				if (!fled) yell( Messages.get(this, "alarm") );
				fled = true;
				state = FLEEING;
			}
			//frozen, paralysed and magically asleep mobs all have paralysed above 0
			//the squeal waits until it can see the hero (fieldOfView is null on a freshly loaded mob)
			if (fled && state != SLEEPING && paralysed <= 0 && ++turns >= 6
					&& fieldOfView != null && fieldOfView[Dungeon.hero.pos] && Dungeon.hero.invisible <= 0) {
				squeal();
			}
		}
		return super.act();
	}

	private void squeal() {
		squealed = true;
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
			if (m != this && m.alignment == Alignment.ENEMY && m.state != m.SLEEPING && m.state != m.PASSIVE
					&& Dungeon.level.distance( pos, m.pos ) <= 30) {
				m.beckon( Dungeon.hero.pos );
			}
		}
		yell( Messages.get(this, "squeal") );
		Sample.INSTANCE.play( Assets.Sounds.ALERT );
		GLog.w( Messages.get(this, "heard") );
	}

}
