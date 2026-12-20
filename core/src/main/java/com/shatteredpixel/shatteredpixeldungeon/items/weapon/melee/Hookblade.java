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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

//a short blade with a hook on its back. what it catches at reach, it drags in
public class Hookblade extends MeleeWeapon {

	{
		image = ItemSpriteSheet.HOOKBLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 2;
		RCH = 2;    //one tile less than a whip, for the pull
	}

	@Override
	public int max(int lvl) {
		return  5*(tier) +      //10 base, down from 15
				lvl*(tier);     //+2 per level, down from +3
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int dmg = super.proc( attacker, defender, damage );
		//only a hit at reach, and only if the enemy is still standing after it
		if (attacker == Dungeon.hero && !Dungeon.level.adjacent( attacker.pos, defender.pos )
				&& dmg < defender.HP + defender.shielding()) {
			pull( defender, attacker );
		}
		return dmg;
	}

	public static boolean canPull( Char ch ){
		return !Char.hasProp( ch, Char.Property.BOSS ) && !Char.hasProp( ch, Char.Property.LARGE )
				&& !Char.hasProp( ch, Char.Property.IMMOVABLE ) && !ch.rooted;
	}

	//drags the enemy toward you, stopping at the first tile it can't go into
	public static boolean pull( Char enemy, Char toward ){
		if (!canPull( enemy )) return false;

		Ballistica path = new Ballistica( enemy.pos, toward.pos, Ballistica.STOP_TARGET );
		int dest = enemy.pos;
		for (int cell : path.subPath( 1, path.dist )) {
			if (cell == toward.pos) break;
			boolean open = Dungeon.level.passable[cell] || (enemy.flying && Dungeon.level.avoid[cell]);
			if (!open || Dungeon.level.solid[cell] || Actor.findChar( cell ) != null) break;
			dest = cell;
		}
		if (dest == enemy.pos) return false;

		int from = enemy.pos;
		enemy.pos = dest;
		Actor.add( new Pushing( enemy, from, dest ) );
		//sets off whatever is on the tile it lands on, like any push
		Dungeon.level.occupyCell( enemy );
		Dungeon.observe();
		return true;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;

		Char enemy = Actor.findChar( target );
		if (enemy == null || enemy == hero || hero.isCharmedBy( enemy ) || !Dungeon.level.heroFOV[target]) {
			GLog.w( Messages.get(this, "ability_no_target") );
			return;
		}
		Ballistica line = new Ballistica( hero.pos, target, Ballistica.PROJECTILE );
		hero.belongings.abilityWeapon = this;
		boolean inReach = hero.canAttack( enemy );
		hero.belongings.abilityWeapon = null;
		if (Dungeon.level.distance( hero.pos, target ) > 3 || line.collisionPos != target.intValue()
				|| (!inReach && !canPull( enemy ))) {
			GLog.w( Messages.get(this, "ability_target_range") );
			return;
		}

		hero.sprite.attack( enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed( hero, enemy );
				AttackIndicator.target( enemy );
				pull( enemy, hero );
				Sample.INSTANCE.play( Assets.Sounds.CHAINS );
				hero.belongings.abilityWeapon = Hookblade.this;
				if (hero.canAttack( enemy )) {
					hero.belongings.abilityWeapon = null;
					hero.attack( enemy, 1, 0, Char.INFINITE_ACCURACY );
					if (!enemy.isAlive()) onAbilityKill( hero, enemy );
				}
				hero.belongings.abilityWeapon = null;
				Invisibility.dispel();
				hero.spendAndNext( hero.attackDelay() );
				afterAbilityUsed( hero );
			}
		});
	}

	@Override
	public String abilityInfo() {
		if (levelKnown){
			return Messages.get(this, "ability_desc", augment.damageFactor(min()), augment.damageFactor(max()));
		} else {
			return Messages.get(this, "typical_ability_desc", min(0), max(0));
		}
	}

	public String upgradeAbilityStat(int level){
		return augment.damageFactor(min(level)) + "-" + augment.damageFactor(max(level));
	}
}
