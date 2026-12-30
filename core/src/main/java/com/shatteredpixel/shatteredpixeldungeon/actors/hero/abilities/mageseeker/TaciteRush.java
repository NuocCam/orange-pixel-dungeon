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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.TaciteGlaive;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DeepWater;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class TaciteRush extends ArmorAbility {

	{
		baseChargeUse = 25f;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int targetedPos(Char user, int dst) {
		return dst;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		if (target == null){
			return;
		}

		TaciteGlaive glaive = hero.belongings.getItem(TaciteGlaive.class);
		if (glaive == null){
			GLog.w(Messages.get(this, "no_glaive"));
			return;
		}

		//slashing where he stands works rooted too
		if (target != hero.pos){
			if (hero.rooted){
				PixelScene.shake(1, 1f);
				return;
			}
			if (!Dungeon.level.adjacent(hero.pos, target) || Actor.findChar(target) != null
					|| (!Dungeon.level.passable[target] && !Dungeon.level.avoid[target])
					|| (Dungeon.level.pit[target] && !hero.flying) || DeepWater.blocks(hero, target)){
				GLog.w(Messages.get(this, "bad_target"));
				return;
			}
		}

		armor.charge -= chargeUse(hero);
		Item.updateQuickslot();

		int dest = target;
		hero.busy();
		hero.sprite.jump(hero.pos, dest, new Callback() {
			@Override
			public void call() {
				if (dest != hero.pos){
					hero.move(dest);
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
					GameScene.updateFog();
				}

				boolean[] open = BArray.not(Dungeon.level.solid, null);
				HoldTheGate.Gate.open(open);
				PathFinder.buildDistanceMap(hero.pos, open, 2);
				//the near ones first. a big one is hit once, on its closest tile
				ArrayList<Char> targets = new ArrayList<>();
				ArrayList<Char> far = new ArrayList<>();
				ArrayList<Char> bodies = new ArrayList<>();
				for (int dist = 1; dist <= 2; dist++){
					for (Char ch : Actor.chars()){
						if (ch.alignment == Char.Alignment.ENEMY && PathFinder.distance[ch.pos] == dist
								&& !hero.isCharmedBy(ch) && !bodies.contains(MobPart.body(ch))){
							bodies.add(MobPart.body(ch));
							targets.add(ch);
							if (dist == 2) far.add(ch);
						}
					}
				}

				WandOfBlastWave.BlastWave.blast(hero.pos, 2.5f);
				Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 1f, 0.8f);

				glaive.rushing = true;
				hero.belongings.abilityWeapon = glaive;
				boolean hit = false, killed = false;
				for (Char ch : targets){
					if (!hero.isAlive()) break;
					//the ripple may have got there first
					if (ch.isAlive()){
						//15/30/45/60% more at the edge
						float multi = far.contains(ch) ? 1f + 0.15f*hero.pointsInTalent(Talent.OUTER_EDGE) : 1f;
						Wound.hit(MobPart.body(ch));
						if (hero.attack(ch, multi, 0, 1f)){
							hit = true;
							glaive.spent = true;
						}
					}
					if (!ch.isAlive()) killed = true;
				}
				hero.belongings.abilityWeapon = null;
				glaive.rushing = glaive.spent = false;
				TaciteGlaive.refill(hero);

				//one strike as far as follow through goes
				if (hit && hero.hasTalent(Talent.FOLLOW_THROUGH)){
					Buff.affect(hero, Talent.FollowThroughTracker.class);
				}

				//10/20/30/40% of the charge back, once
				if (killed && hero.hasTalent(Talent.PRESS_ON)){
					armor.charge += chargeUse(hero) * 0.1f*hero.pointsInTalent(Talent.PRESS_ON);
					Item.updateQuickslot();
				}

				int pulls = hero.pointsInTalent(Talent.REEL_IN);
				for (Char ch : far){
					if (pulls <= 0) break;
					if (!ch.isAlive() || ch.rooted || Char.hasProp(ch, Char.Property.BOSS)
							|| Char.hasProp(ch, Char.Property.IMMOVABLE)){
						continue;
					}
					int best = -1;
					for (int i : PathFinder.NEIGHBOURS8){
						int cell = hero.pos + i;
						if (Dungeon.level.adjacent(cell, ch.pos) && Dungeon.level.passable[cell] && Actor.findChar(cell) == null
								&& (!Char.hasProp(ch, Char.Property.LARGE) || Dungeon.level.openSpace[cell])
								&& !DeepWater.blocks(ch, cell)
								&& (best == -1 || Dungeon.level.trueDistance(cell, ch.pos) < Dungeon.level.trueDistance(best, ch.pos))){
							best = cell;
						}
					}
					if (best != -1){
						Actor.add(new Pushing(ch, ch.pos, best));
						ch.pos = best;
						Dungeon.level.occupyCell(ch);
						pulls--;
					}
				}

				Invisibility.dispel();
				hero.spendAndNext(Actor.TICK);
			}
		});
	}

	@Override
	public int icon() {
		return HeroIcon.TACITE_RUSH;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.OUTER_EDGE, Talent.PRESS_ON, Talent.REEL_IN, Talent.HEROIC_ENERGY};
	}
}
