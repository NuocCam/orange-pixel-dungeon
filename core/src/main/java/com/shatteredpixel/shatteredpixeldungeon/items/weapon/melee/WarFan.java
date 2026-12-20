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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

//light and quick. every hit you land makes you a little harder to hit, until something lands on you
public class WarFan extends MeleeWeapon {

	{
		image = ItemSpriteSheet.WAR_FAN;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.3f;

		tier = 3;
		DLY = 0.8f; //1.25x speed
	}

	@Override
	public int max(int lvl) {
		return  Math.round(3f*(tier+1)) +   //12 base, down from 20
				lvl*tier;                   //+3 per level, down from +4
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker == Dungeon.hero) {
			Buff.affect( attacker, Flutter.class ).hit();
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		final ArrayList<Char> close = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( hero.pos + ofs );
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && !hero.isCharmedBy( ch )) {
				close.add( ch );
			}
		}
		if (close.isEmpty()) {
			GLog.w( Messages.get(this, "ability_no_target") );
			return;
		}

		hero.sprite.attack( hero.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed( hero, close.get(0) );
				for (Char ch : close) {
					//a sweep of air, one tile straight out from you
					Ballistica away = new Ballistica( ch.pos, 2*ch.pos - hero.pos, Ballistica.MAGIC_BOLT );
					WandOfBlastWave.throwChar( ch, away, 1, false, false, hero );
				}
				hero.sprite.centerEmitter().burst( Speck.factory( Speck.JET ), 8 );
				Sample.INSTANCE.play( Assets.Sounds.PUFF );
				Invisibility.dispel();
				hero.spendAndNext( hero.attackDelay() );
				afterAbilityUsed( hero );
			}
		});
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc");
	}

	public String upgradeAbilityStat(int level){
		return null;
	}

	//up to 3 stacks of 6% evasion. a hit on you, or 5 turns without landing one, ends it
	public static class Flutter extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final int MAX_STACKS = 3;
		public static final float DURATION = 5f;

		private int stacks = 0;

		public void hit() {
			stacks = Math.min( MAX_STACKS, stacks + 1 );
			spend( DURATION - cooldown() );
		}

		public float evasionBoost() {
			return 1f + 0.06f * stacks;
		}

		@Override
		public int icon() {
			return BuffIndicator.HASTE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight( 1f, 0.6f, 0.2f );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( stacks );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", 6*stacks, dispTurns() );
		}

		private static final String STACKS = "stacks";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle( bundle );
			bundle.put( STACKS, stacks );
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( STACKS );
		}
	}
}
