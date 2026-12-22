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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//a heavy lance. walking builds up a charge, and the next blow spends it
public class Lance extends MeleeWeapon {

	public static final int MAX_CHARGE = 3;
	public static final float DMG_PER_CHARGE = 0.15f;
	public static final float ACC_PER_CHARGE = 0.10f;

	{
		image = ItemSpriteSheet.LANCE;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 0.9f;

		tier = 4;
	}

	@Override
	public int max(int lvl) {
		return  4*(tier+1) +    //20 base, down from 25
				lvl*(tier);     //+4 per level, down from +5
	}

	//called for every tile the hero walks
	public static void onStep( Hero hero ){
		if (hero.belongings.weapon() instanceof Lance){
			Buff.affect( hero, Charge.class ).add();
		}
	}

	private float chargeFactor( Char owner, float per ){
		Charge charge = owner.buff( Charge.class );
		if (charge == null || !(owner instanceof Hero) || ((Hero) owner).belongings.attackingWeapon() != this) return 1f;
		return 1f + per * charge.stacks;
	}

	@Override
	public int damageRoll( Char owner ) {
		return Math.round( super.damageRoll( owner ) * chargeFactor( owner, DMG_PER_CHARGE ) );
	}

	@Override
	public float accuracyFactor( Char owner, Char target ) {
		return super.accuracyFactor( owner, target ) * chargeFactor( owner, ACC_PER_CHARGE );
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		//+(8+2*lvl) damage on top of a full charge
		int dmgBoost = augment.damageFactor(8 + 2*buffedLvl());
		Rapier.lungeAbility(hero, target, 1, dmgBoost, this);
	}

	//the lunge always lands with a full charge
	@Override
	protected void beforeAbilityUsed( Hero hero, Char target ) {
		super.beforeAbilityUsed( hero, target );
		Charge charge = Buff.affect( hero, Charge.class );
		charge.stacks = MAX_CHARGE;
		charge.moved = true;
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 8 + 2*buffedLvl() : 8;
		float full = 1f + DMG_PER_CHARGE*MAX_CHARGE;
		if (levelKnown){
			return Messages.get(this, "ability_desc", Math.round(augment.damageFactor(min())*full)+dmgBoost, Math.round(augment.damageFactor(max())*full)+dmgBoost);
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*full)+dmgBoost, Math.round(max(0)*full)+dmgBoost);
		}
	}

	public String upgradeAbilityStat(int level){
		int dmgBoost = 8 + 2*level;
		float full = 1f + DMG_PER_CHARGE*MAX_CHARGE;
		return (Math.round(augment.damageFactor(min(level))*full)+dmgBoost) + "-" + (Math.round(augment.damageFactor(max(level))*full)+dmgBoost);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", MAX_CHARGE, Math.round(100*DMG_PER_CHARGE), Math.round(100*ACC_PER_CHARGE));
	}

	//one stack per tile walked. A turn spent without moving, attacking included, empties it
	public static class Charge extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public int stacks = 0;
		boolean moved = false;

		void add(){
			stacks = Math.min( MAX_CHARGE, stacks + 1 );
			moved = true;
		}

		@Override
		public boolean act() {
			if (!moved || !(target instanceof Hero) || !(((Hero) target).belongings.weapon() instanceof Lance)){
				detach();
				return true;
			}
			moved = false;
			//a slowed step takes more than a turn, so wait as long as the hero does
			spend( Math.max( TICK, target.cooldown() ) );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.MOMENTUM;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 1f, 0.6f, 0.2f );
		}

		@Override
		public float iconFadePercent() {
			return (MAX_CHARGE - stacks) / (float) MAX_CHARGE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( stacks );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", stacks, Math.round(100*DMG_PER_CHARGE*stacks), Math.round(100*ACC_PER_CHARGE*stacks) );
		}

		private static final String STACKS = "stacks";
		private static final String MOVED = "moved";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STACKS, stacks );
			bundle.put( MOVED, moved );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( STACKS );
			moved = bundle.getBoolean( MOVED );
		}
	}
}
