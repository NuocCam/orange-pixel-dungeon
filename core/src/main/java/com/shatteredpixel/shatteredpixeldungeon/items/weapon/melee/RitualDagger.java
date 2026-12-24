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
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BigMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class RitualDagger extends MeleeWeapon {

	{
		image = ItemSpriteSheet.RITUAL_DAGGER;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 0.9f;

		tier = 3;
	}

	@Override
	public int min(int lvl) {
		return  2 +     //base
				lvl;    //level scaling
	}

	@Override
	public int max(int lvl) {
		//poor until +3, a little over a sword after
		return  15 +
				5*lvl +
				Math.max(0, Math.min(lvl, 3));
	}

	//only enemies worth exp feed it, so it can't be farmed
	public static void onKill( Mob mob ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || mob.EXP <= 0 || hero.lvl > mob.maxLvl + 2
				|| !(Dungeon.level.heroFOV[mob.pos]
					|| mob instanceof BigMob && ((BigMob) mob).inSight(Dungeon.level.heroFOV))) {
			return;
		}

		RitualDagger dagger;
		if (hero.belongings.weapon() instanceof RitualDagger) {
			dagger = (RitualDagger) hero.belongings.weapon();
		} else if (hero.belongings.secondWep() instanceof RitualDagger) {
			dagger = (RitualDagger) hero.belongings.secondWep();
		} else {
			return;
		}

		if (Random.Float() < 0.1f / (Math.max(0, dagger.level()) + 1)) {
			dagger.feed();
			GLog.p( Messages.get(RitualDagger.class, "upgraded") );
			Splash.at( hero.pos, hero.sprite.blood(), 8 );
			Sample.INSTANCE.play( Assets.Sounds.EVOKE );
		}
	}

	//not upgrade(), which can strip an enchantment, hardening or curse
	private void feed(){
		level( trueLevel() + 1 );
		Badges.validateItemLevelAquired( this );
	}

	@Override
	protected void duelistAbility(final Hero hero, Integer target) {
		//the ability is the default quickslot action, one tap shouldn't end the run
		GameScene.show(new WndOptions(new ItemSprite(this),
				Messages.titleCase(name()),
				Messages.get(this, "confirm"),
				Messages.get(InventoryScroll.class, "yes"),
				Messages.get(InventoryScroll.class, "no") ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) sacrifice(hero);
			}
		});
	}

	public void sacrifice( Hero hero ){
		beforeAbilityUsed(hero, null);

		//before the stab, so it's kept whatever brings them back. Nothing for a stab which can't hurt
		if (!hero.isInvulnerable(getClass())) feed();
		//and the bleed before the damage, so that reviving clears it
		Buff.affect(hero, Bleeding.class).set(666);
		hero.damage(666, this);

		Sample.INSTANCE.play( Assets.Sounds.HIT_STAB );
		Splash.at( hero.pos, hero.sprite.blood(), 20 );
		if (hero.isAlive()) {
			hero.sprite.operate(hero.pos);
		} else {
			Badges.validateDeathFromFriendlyMagic();
			Dungeon.fail( this );
			GLog.n( Messages.get(this, "ondeath") );
		}

		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

}
