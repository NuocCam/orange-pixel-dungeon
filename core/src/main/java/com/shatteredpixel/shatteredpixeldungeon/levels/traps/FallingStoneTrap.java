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


package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.utils.Bundle;

public class FallingStoneTrap extends DenTrap {

	{
		color = GREY;
		shape = WAVES;
	}

	//turns left before the stone lands
	private int countdown = 0;

	public boolean pending() {
		return countdown > 0;
	}

	@Override
	public void activate() {
		countdown = 2;
		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.get(pos).start(Speck.factory(Speck.ROCK), 0.07f, 3);
		}
	}

	public void tick() {
		if (countdown == 0) return;
		countdown--;
		if (countdown == 0) {
			if (Dungeon.level.heroFOV[pos]) {
				CellEmitter.bottom(pos).burst(Speck.factory(Speck.ROCK), 8);
			}
			hurt(Actor.findChar(pos), 0.15f);
		}
	}

	private static final String COUNTDOWN = "countdown";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(COUNTDOWN, countdown);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		countdown = bundle.getInt(COUNTDOWN);
	}
}
