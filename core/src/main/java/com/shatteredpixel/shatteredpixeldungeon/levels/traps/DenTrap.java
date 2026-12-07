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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//the traps of the Elder Dragon Den stay set and are always in plain sight
public abstract class DenTrap extends Trap {

	{
		canBeHidden = false;
		disarmedByActivation = false;
	}

	//share is a part of their max HP
	protected void hurt( Char ch, float share ) {
		if (ch == null || !ch.isAlive() || ch.isInvulnerable(getClass())) return;
		ch.damage(Math.round(ch.HT * share), this);
		if (!ch.isAlive() && ch == Dungeon.hero) {
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "ondeath"));
		}
	}
}
