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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//rust mite bites rust the hero's melee weapon: -10% damage per stack, up to 4 stacks
public class Rusted extends Buff {

	private static final float DURATION = 20f;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public int stacks = 0;
	public float left = 0;

	public void addStack(){
		stacks = Math.min(stacks + 1, 4);
		left = DURATION;
	}

	@Override
	public boolean act() {
		left -= TICK;
		if (left <= 0) detach();
		else spend(TICK);
		return true;
	}

	//a real melee hit: not unarmed, not thrown, not a ranged blade throw (reach counts, so spears and whips do)
	public static boolean melee(Hero hero, Char enemy){
		KindOfWeapon wep = hero.belongings.attackingWeapon();
		return !RingOfForce.fightingUnarmed(hero) && wep instanceof MeleeWeapon
				&& Dungeon.level.distance(hero.pos, enemy.pos) <= wep.reachFactor(hero);
	}

	public static int blunt(Char ch, int dmg){
		Rusted r = ch.buff(Rusted.class);
		if (r == null || dmg <= 0) return dmg;
		return Math.max(1, Math.round(dmg * (1 - 0.1f*r.stacks)));
	}

	@Override
	public int icon() {
		return BuffIndicator.VULNERABLE;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.85f, 0.45f, 0.1f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, 1 - left/DURATION);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", stacks*10, (int)left);
	}

	private static final String STACKS = "stacks";
	private static final String LEFT   = "left";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(STACKS, stacks);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		stacks = bundle.getInt(STACKS);
		left = bundle.getFloat(LEFT);
	}
}
