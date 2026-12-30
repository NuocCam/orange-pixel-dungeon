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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mageseeker;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.TaciteGlaive;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimeKnightSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;

import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class LastToll extends ArmorAbility {

	{
		baseChargeUse = 50f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		armor.charge -= chargeUse(hero);
		Item.updateQuickslot();

		ArrayList<Char> heard = new ArrayList<>();
		for (Char ch : Actor.chars()){
			Char body = MobPart.body(ch);
			if (body.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[ch.pos]
					&& Dungeon.level.distance(hero.pos, ch.pos) <= 6 && !heard.contains(body)){
				heard.add(body);
			}
		}

		hero.sprite.zap(hero.pos);
		WandOfBlastWave.BlastWave.blast(hero.pos, 6);
		RimeKnightSprite.Heave.land(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE, 1f, 0.5f);
		PixelScene.shake(3, 0.5f);

		int lingering = hero.pointsInTalent(Talent.LINGERING_TOLL);
		int silenced = 0;
		TaciteGlaive glaive = hero.belongings.getItem(TaciteGlaive.class);
		for (Char ch : heard){
			//4 turns and 2 on bosses, up to 8 and 4
			Buff.prolong(ch, Silence.class, Char.hasProp(ch, Char.Property.BOSS) ? 2 + lingering/2 : 4 + lingering);
			if (ch.buff(Silence.class) != null) silenced++;

			if (hero.hasTalent(Talent.SPELLBREAKER) && glaive != null){
				hero.belongings.abilityWeapon = glaive;
				int dmg = glaive.damageRoll(hero) - ch.drRoll();
				hero.belongings.abilityWeapon = null;
				//25/50/75/100% of what a strike would do
				ch.damage(Math.max(0, Math.round(dmg * 0.25f*hero.pointsInTalent(Talent.SPELLBREAKER))), hero);
			}
		}

		//3/6/9/12 shielding each, 3 of them at most
		int shield = 3*hero.pointsInTalent(Talent.CALM_AFTER) * Math.min(3, silenced);
		if (shield > 0){
			Buff.affect(hero, Barrier.class).setShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
		}

		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon() {
		return HeroIcon.LAST_TOLL;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.LINGERING_TOLL, Talent.SPELLBREAKER, Talent.CALM_AFTER, Talent.HEROIC_ENERGY};
	}
}
