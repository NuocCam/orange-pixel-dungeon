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


package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

public class ChargingHorn extends Trinket {

	{
		image = ItemSpriteSheet.CHARGING_HORN;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 6(12) -> 8(20) -> 10(30)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", bonus(buffedLvl()), knockback(buffedLvl()));
		} else {
			return Messages.get(this, "typical_stats_desc", bonus(0), knockback(0));
		}
	}

	//20%, 30%, 40%, 50%
	public static int bonus( int level ){
		return 20 + 10*level;
	}

	//1, 1, 2, 2 tiles
	public static int knockback( int level ){
		return level >= 2 ? 2 : 1;
	}

	//called after every step the hero walks, delta is the direction of it
	public static void onStep( Hero hero, int delta ){
		if (trinketLevel(ChargingHorn.class) == -1) return;

		Charge charge = Buff.affect(hero, Charge.class);
		if (delta == charge.delta && Actor.now() - charge.time >= 0 && Actor.now() - charge.time <= 1.01f){
			charge.steps++;
		} else {
			charge.steps = 1;
		}
		charge.delta = delta;
		charge.time = Actor.now();

		if (charge.steps == 2 && hero.visibleEnemies() > 0){
			hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(ChargingHorn.class, "charge"));
		}
	}

	//a charge is ready after 2 steps in a line, with the enemy right ahead
	public static boolean ready( int steps, int delta, int heroPos, int enemyPos, float now, float time ){
		return steps >= 2 && enemyPos == heroPos + delta && now - time >= 0 && now - time <= 1.01f;
	}

	//marks the enemy of the hero's next attack when the charge is ready for it
	public static void begin( Hero hero, Char enemy ){
		int level = trinketLevel(ChargingHorn.class);
		Charge charge = hero.buff(Charge.class);
		if (level != -1 && charge != null && enemy.alignment != Char.Alignment.ALLY
				&& !(hero.belongings.attackingWeapon() instanceof MissileWeapon)
				&& ready(charge.steps, charge.delta, hero.pos, enemy.pos, Actor.now(), charge.time)){
			charge.target = enemy;
		}
	}

	//boosts the hit on the marked enemy, anything else (shockwave, combo) is left alone
	public static int gore( Hero hero, Char enemy, int damage ){
		Charge charge = hero.buff(Charge.class);
		if (charge == null || charge.target != enemy){
			return damage;
		}
		Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
		return Math.round(damage * (1 + bonus(trinketLevel(ChargingHorn.class)) / 100f));
	}

	//after the attack: the charge is spent, hit or miss, but only a hit knocks the enemy back
	public static void push( Hero hero, Char enemy, boolean hit ){
		Charge charge = hero.buff(Charge.class);
		if (charge == null || charge.target != enemy) return;
		charge.target = null;
		charge.steps = 0;

		if (hit && enemy.isAlive() && !Char.hasProp(enemy, Char.Property.BOSS) && !Char.hasProp(enemy, Char.Property.MINIBOSS)
				&& !Pushing.pushingExistsForChar(enemy)){
			int level = trinketLevel(ChargingHorn.class);
			//same as combo's clobber, shortened so they never land in a pit
			Ballistica trajectory = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
			trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size() - 1), Ballistica.PROJECTILE);
			int dist = knockback(level);
			if (!enemy.flying) {
				while (dist > trajectory.dist ||
						(dist > 0 && Dungeon.level.pit[trajectory.path.get(dist)])) {
					dist--;
				}
			}
			WandOfBlastWave.throwChar(enemy, trajectory, dist, true, level >= 2, hero);
		}
	}

	public static class Charge extends Buff {

		public int steps = 0;
		public int delta = 0;
		//the enemy of the attack in progress, not saved
		public Char target;
		//not saved, the clock starts over with the game
		public float time = 0;
	}

}
