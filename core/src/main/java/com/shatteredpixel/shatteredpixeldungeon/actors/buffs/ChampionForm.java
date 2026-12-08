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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.items.ChampionSpoils;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class ChampionForm extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	//same order as the roll in ChampionEnemy
	public static final Class[] KINDS = {ChampionEnemy.Blazing.class, ChampionEnemy.Projecting.class,
			ChampionEnemy.AntiMagic.class, ChampionEnemy.Giant.class, ChampionEnemy.Blessed.class,
			ChampionEnemy.Growing.class};

	//the giant takes a quarter of every hit, so it runs out the soonest
	public static final int[] TURNS = {40, 50, 40, 20, 30, 40};

	private int kind;
	private float left, total;

	public static int kindOf(ChampionEnemy buff){
		for (int i = 0; i < KINDS.length; i++){
			if (KINDS[i] == buff.getClass()) return i;
		}
		return 0;
	}

	public void set(int kind){
		this.kind = kind;
		left = total = TURNS[kind];
		for (ChampionEnemy b : target.buffs(ChampionEnemy.class)){
			b.detach();
		}
		Buff.affect(target, KINDS[kind]);
	}

	@Override
	public boolean act() {
		left--;
		if (left <= 0) detach();
		else spend(TICK);
		return true;
	}

	@Override
	public void detach() {
		for (ChampionEnemy b : target.buffs(ChampionEnemy.class)){
			b.detach();
		}
		super.detach();
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon(Image icon) {
		ChampionEnemy b = (ChampionEnemy) target.buff(KINDS[kind]);
		if (b != null) icon.hardlight(b.color());
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (total - left) / total);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString((int) left);
	}

	@Override
	public String name() {
		return Messages.get(KINDS[kind], "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc_" + ChampionSpoils.NAMES[kind]) + "\n\n" + Messages.get(this, "desc", (int) left);
	}

	private static final String KIND = "kind";
	private static final String LEFT = "left";
	private static final String TOTAL = "total";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
		bundle.put(LEFT, left);
		bundle.put(TOTAL, total);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		kind = bundle.getInt(KIND);
		left = bundle.getFloat(LEFT);
		total = bundle.getFloat(TOTAL);
	}
}
