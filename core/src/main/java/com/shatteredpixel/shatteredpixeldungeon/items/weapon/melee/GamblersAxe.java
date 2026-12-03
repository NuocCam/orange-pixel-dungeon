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

import com.watabou.utils.Random;
import com.watabou.utils.Callback;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class GamblersAxe extends BattleAxe {

	{
		image = ItemSpriteSheet.GAMBLERS_AXE;
		tier = 5;
		relic = true;
		ACC = 1.15f; //a lucky swing
	}

	@Override
	public int min(int lvl) {
		return  1 + lvl;
	}

	@Override
	public int max(int lvl) {
		return  20 +    //wide, the best of 3 rolls is what counts
				lvl*(tier+1);
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //10 only
	}

	@Override
	public int damageRoll(Char owner) {
		//3 rolls, and it keeps the best
		int dmg = super.damageRoll(owner);
		dmg = Math.max(dmg, super.damageRoll(owner));
		return Math.max(dmg, super.damageRoll(owner));
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;

		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		hero.belongings.abilityWeapon = this;
		if (!hero.canAttack(enemy)) {
			GLog.w(Messages.get(this, "ability_target_range"));
			hero.belongings.abilityWeapon = null;
			return;
		}
		hero.belongings.abilityWeapon = null;

		//heads or tails
		boolean heads = Random.Int(2) == 0;
		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				hero.sprite.showStatus(heads ? CharSprite.POSITIVE : CharSprite.WARNING, Messages.get(GamblersAxe.class, heads ? "heads" : "tails"));
				if (hero.attack(enemy, heads ? 1.8f : 0.8f, 0, Char.INFINITE_ACCURACY)) {
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
				if (!enemy.isAlive()) onAbilityKill(hero, enemy);
			}
		});
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc");
	}

	public String upgradeAbilityStat(int level) {
		return null;
	}

}
