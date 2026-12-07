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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class FlamethrowerTrap extends DenTrap {

	{
		color = RED;
		shape = CROSSHAIR;
	}

	//4 turns a cycle, the line shows red on the third and burns on the fourth
	private int phase = 0;

	public int phase() {
		return phase;
	}

	public FlamethrowerTrap phase( int phase ) {
		this.phase = phase;
		return this;
	}

	public boolean telling() {
		return phase == 2;
	}

	//6 tiles across the hall, away from the wall it sits in
	public ArrayList<Integer> line() {
		ArrayList<Integer> cells = new ArrayList<>();
		int w = Dungeon.level.width();
		int step = pos / w <= Dungeon.level.height() / 2 ? w : -w;
		for (int i = 1; i <= 6; i++) {
			if (!Dungeon.level.passable[pos + step*i]) break;
			cells.add(pos + step*i);
		}
		return cells;
	}

	public void tick() {
		phase = (phase + 1) % 4;
		if (phase == 2) {
			for (int cell : line()) {
				GameScene.targetedCell(cell, 1f);
			}
		} else if (phase == 3) {
			activate();
		}
	}

	@Override
	public void activate() {
		ArrayList<Integer> cells = line();
		cells.add(pos);
		for (int cell : cells) {
			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.get(cell).burst(FlameParticle.FACTORY, 6);
			}
			Char ch = Actor.findChar(cell);
			hurt(ch, 0.1f);
			if (ch != null && ch.isAlive() && !ch.isInvulnerable(getClass())) {
				Buff.affect(ch, Burning.class).reignite(ch);
			}
		}
	}

	private static final String PHASE = "phase";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(PHASE, phase);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt(PHASE);
	}
}
