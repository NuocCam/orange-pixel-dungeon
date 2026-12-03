/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Tempest extends Katana {

	{
		image = ItemSpriteSheet.TEMPEST;
		tier = 5;
		relic = true;
		DLY = 0.8f; //1.25x speed
	}

	@Override
	public int min(int lvl) {
		return  3 + lvl;
	}

	@Override
	public int max(int lvl) {
		return  21 +    //fast, so each hit is small
				lvl*(tier+1);
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //10 only
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		//a third of the time it arcs, half damage to every enemy next to the target
		if (storm || Random.Int(3) == 0) {
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			for (int ofs : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(defender.pos + ofs);
				if (ch != null && ch != attacker && ch.alignment != attacker.alignment) {
					ch.damage(Math.round(damage * 0.5f), new Shocking());
					arcs.add(new Lightning.Arc(defender.sprite.center(), ch.sprite.center()));
				}
			}
			if (!arcs.isEmpty() && defender.sprite.parent != null) {
				defender.sprite.parent.addToFront(new Lightning(arcs, null));
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			}
		}
		return damage;
	}

	//the lunge always arcs
	private boolean storm = false;

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		//+(4+lvl) damage, less than a katana as the arc comes with it
		int dmgBoost = augment.damageFactor(4 + buffedLvl());
		Rapier.lungeAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	protected void beforeAbilityUsed(Hero hero, Char target) {
		super.beforeAbilityUsed(hero, target);
		storm = true;
	}

	@Override
	protected void afterAbilityUsed(Hero hero) {
		storm = false;
		super.afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = 4 + buffedLvl();
		return Messages.get(this, "ability_desc", augment.damageFactor(min()+dmgBoost), augment.damageFactor(max()+dmgBoost));
	}

	public String upgradeAbilityStat(int level) {
		int dmgBoost = 4 + level;
		return augment.damageFactor(min(level)+dmgBoost) + "-" + augment.damageFactor(max(level)+dmgBoost);
	}

}
