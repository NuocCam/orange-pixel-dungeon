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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.TaciteGlaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.BArray;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

//the truthseeker's ripple, also the source of its damage. It never attacks,
//so it sets off no enchantments, recharges nothing and starts no other ripple
public class Ripple {

	//a strike ripples from any enemy, a plain melee hit only from a magic user
	public static void onHit( Hero hero, Char enemy, int damage ){
		if (enemy.alignment != Char.Alignment.ENEMY) return;
		if (hero.belongings.abilityWeapon instanceof TaciteGlaive){
			//tacite rush ripples once for the whole swing
			if (((TaciteGlaive) hero.belongings.abilityWeapon).spent) return;
		} else {
			Char body = MobPart.body(enemy);
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon
					|| !(body instanceof Mob) || !((Mob) body).usesMagic()){
				return;
			}
		}

		//from tile to tile, so a big one can pass it on from any of its own
		ArrayList<Integer> from = new ArrayList<>();
		ArrayList<Char> touched = new ArrayList<>();
		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		from.add(enemy.pos);
		boolean[] open = BArray.not(Dungeon.level.solid, null);
		for (int i = 0; i < from.size(); i++){
			//2 tiles, or 3/4/5 with long wave
			PathFinder.buildDistanceMap(from.get(i), open, 2 + hero.pointsInTalent(Talent.LONG_WAVE));
			for (Char ch : Actor.chars()){
				if (ch.alignment == Char.Alignment.ENEMY && PathFinder.distance[ch.pos] != Integer.MAX_VALUE
						&& !from.contains(ch.pos)){
					from.add(ch.pos);
					Char body = MobPart.body(ch);
					if (body != MobPart.body(enemy) && !touched.contains(body)){
						touched.add(body);
						arcs.add(new Lightning.Arc(DungeonTilemap.tileCenterToWorld(from.get(i)),
								DungeonTilemap.tileCenterToWorld(ch.pos)));
					}
				}
			}
		}
		if (touched.isEmpty()) return;

		hero.sprite.parent.addToFront(new Lightning(arcs, null));
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);

		//30%, or 40/50/60% with resonance
		int dmg = Math.round(damage * (0.3f + 0.1f*hero.pointsInTalent(Talent.RESONANCE)));
		int dissonance = hero.pointsInTalent(Talent.DISSONANCE);
		for (Char ch : touched){
			ch.damage(dmg, new Ripple());
			if (!ch.isAlive()) continue;
			if (dissonance >= 1) Buff.prolong(ch, Weakness.class, 3f);
			if (dissonance >= 2) Buff.prolong(ch, Vulnerable.class, 3f);
			if (dissonance >= 3) Buff.prolong(ch, Silence.class, 3f);
			if (hero.hasTalent(Talent.UNMASKED)){
				Buff.prolong(ch, Talent.UnmaskedTracker.class, 2f*hero.pointsInTalent(Talent.UNMASKED));
			}
		}

		if (hero.hasTalent(Talent.ANSWERING_CALL)){
			int shield = hero.pointsInTalent(Talent.ANSWERING_CALL) * touched.size();
			Buff.affect(hero, Barrier.class).setShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
		}
	}

}
