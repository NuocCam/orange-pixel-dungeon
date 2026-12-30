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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.Masterwork;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import java.util.ArrayList;

public class TaciteGlaive extends MeleeWeapon {

	public static final String AC_STRIKE = "STRIKE";

	{
		image = ItemSpriteSheet.TACITE_GLAIVE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;

		tier = 1;
		RCH = 2;    //extra reach

		unique = true;
		bones = false;
	}

	//attacks still needed before the next strike
	public int recharge = 0;

	//set while tacite rush swings it: no level bonus, and after the first hit no more ripples or echoes
	public boolean rushing, spent;

	@Override
	public int max(int lvl) {
		return  8 +     //8 base, down from 10
				2*lvl;  //scaling unchanged
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (!isEquipped(hero)){
			actions.add(AC_STRIKE);
		}
		return actions;
	}

	@Override
	public String defaultAction() {
		if (Dungeon.hero != null && !isEquipped(Dungeon.hero)){
			return AC_STRIKE;
		}
		return super.defaultAction();
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_STRIKE) && !isEquipped(hero)){
			usesTargeting = false;
			if (!(hero.belongings.weapon() instanceof MeleeWeapon)){
				GLog.w(Messages.get(this, "no_weapon"));
			} else if (recharge > 0){
				GLog.w(Messages.get(this, "not_ready", recharge));
			} else {
				usesTargeting = true;
				GameScene.selectCell(new CellSelector.Listener() {
					@Override
					public void onSelect(Integer cell) {
						strike(hero, cell);
					}

					@Override
					public String prompt() {
						return Messages.get(TaciteGlaive.class, "prompt");
					}
				});
			}
		}
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		return dst; //a thrust, not a projectile
	}

	public void strike(Hero hero, Integer target){
		if (target == null) {
			return;
		}

		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		hero.belongings.abilityWeapon = this;
		if (!hero.canAttack(enemy)){
			GLog.w(Messages.get(this, "out_of_reach"));
			hero.belongings.abilityWeapon = null;
			return;
		}
		hero.belongings.abilityWeapon = null;

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				hero.belongings.abilityWeapon = TaciteGlaive.this;
				AttackIndicator.target(enemy);
				//3 attacks, 2 from level 10, 1 from level 20
				recharge = hero.lvl >= 20 ? 1 : hero.lvl >= 10 ? 2 : 3;
				//restless blade rolls before the blow, so a kill can't refund twice
				if (hero.heroClass == HeroClass.MAGESEEKER && hero.hasTalent(Talent.RESTLESS_BLADE)
						&& Random.Float() < 0.15f*hero.pointsInTalent(Talent.RESTLESS_BLADE)){
					recharge = 0;
				}
				if (hero.attack(enemy, 1f, 0, 1f)) {
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				}
				if (recharge > 0 && !enemy.isAlive()
						&& hero.heroClass == HeroClass.MAGESEEKER && hero.hasTalent(Talent.ONE_CUT)
						&& Random.Float() < 0.5f*hero.pointsInTalent(Talent.ONE_CUT)){
					recharge = 0;
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				hero.belongings.abilityWeapon = null;
				updateQuickslot();
			}
		});
	}

	//a strike hits like the better of the two weapons, plus half the hero's level
	@Override
	public int damageRoll(Char owner) {
		if (!(owner instanceof Hero) || ((Hero) owner).belongings.abilityWeapon != this){
			return super.damageRoll(owner);
		}
		Hero hero = (Hero) owner;

		MeleeWeapon best = this;
		KindOfWeapon held = hero.belongings.weapon();
		if (held instanceof MeleeWeapon && held.min() + held.max() > min() + max()){
			best = (MeleeWeapon) held;
		}

		int damage = best.augment.damageFactor(Hero.heroDamageIntRange(best.min(), best.max()));
		int exStr = hero.STR() - STRReq();
		if (exStr > 0) {
			damage += Hero.heroDamageIntRange(0, exStr);
		}
		return Math.round(damage * Masterwork.damageMulti(best)) + (rushing ? 0 : hero.lvl/2);
	}

	//one off the first glaive in the bag, or off the one in hand if there is none there
	public static void onWeaponAttack(Hero hero){
		TaciteGlaive glaive = null;
		for (Item item : hero.belongings.backpack){
			if (item instanceof TaciteGlaive){
				glaive = (TaciteGlaive) item;
				break;
			}
		}
		if (glaive == null && hero.belongings.weapon() instanceof TaciteGlaive){
			glaive = (TaciteGlaive) hero.belongings.weapon();
		}
		if (glaive != null && glaive.recharge > 0){
			glaive.recharge--;
			updateQuickslot();
		}
	}

	//every strike he carries is ready again
	public static void refill(Hero hero){
		for (TaciteGlaive glaive : hero.belongings.getAllItems(TaciteGlaive.class)){
			glaive.recharge = 0;
		}
		updateQuickslot();
	}

	@Override
	public String status() {
		if (recharge > 0){
			return Integer.toString(recharge);
		}
		return super.status();
	}

	private static final String RECHARGE = "recharge";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RECHARGE, recharge);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		recharge = bundle.getInt(RECHARGE);
	}

}
