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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ijiraq;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChampionLaurel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public abstract class ChampionEnemy extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	protected int color;
	protected int rays;

	@Override
	public int icon() {
		//on the hero the draught timer shows the icon
		return target instanceof Hero ? BuffIndicator.NONE : BuffIndicator.CORRUPT;
	}

	public int color() {
		return color;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(color);
	}

	@Override
	public void fx(boolean on) {
		if (on) target.sprite.aura( color, rays );
		else target.sprite.clearAura();
	}

	public void onAttackProc(Char enemy ){

	}

	public boolean canAttackWithExtraReach( Char enemy ){
		return false;
	}

	public float meleeDamageFactor(){
		return 1f;
	}

	public float damageTakenFactor(){
		return 1f;
	}

	public float evasionAndAccuracyFactor(){
		return 1f;
	}

	{
		immunities.add(AllyBuff.class);
	}

	public static boolean canBeChampion(Mob m){
		//ijiraq never become champions, the next enemy gets it instead
		if (m instanceof Ijiraq) return false;

		//we block certain standout enemies on floor <10 from becoming champions
		if (m instanceof Crab  && Dungeon.scalingDepth() <= 3) return false;
		if (m instanceof Thief && Dungeon.scalingDepth() <= 4) return false;
		if (m instanceof Guard && Dungeon.scalingDepth() <= 7) return false;
		if (m instanceof Bat   && Dungeon.scalingDepth() <= 9) return false;
		return true;
	}

	public static void rollForChampion(Mob m){
		//a laurel counts every enemy for more, so the wait already running gets shorter at once
		if (Dungeon.isChallenged(Challenges.CHAMPION_ENEMIES)) Dungeon.mobsToChampion--;
		else Dungeon.mobsToChampion -= 1f / ChampionLaurel.gapMultiplier();

		//we roll for a champion enemy even if we aren't spawning one to ensure that
		//mobsToChampion does not affect levelgen RNG (number of calls to Random.Int() is constant)
		Class<?extends ChampionEnemy> buffCls;
		switch (Random.Int(6)){
			case 0: default:    buffCls = Blazing.class;      break;
			case 1:             buffCls = Projecting.class;   break;
			case 2:             buffCls = AntiMagic.class;    break;
			case 3:             buffCls = Giant.class;        break;
			case 4:             buffCls = Blessed.class;      break;
			case 5:             buffCls = Growing.class;      break;
		}

		//outside the challenge a champion is rare, from floor 3, and always leaves spoils
		boolean challenged = Dungeon.isChallenged(Challenges.CHAMPION_ENEMIES);
		if (!challenged && Dungeon.scalingDepth() < 3) {
			Dungeon.mobsToChampion = Math.max(Dungeon.mobsToChampion, 30);
			return;
		}

		if (Dungeon.mobsToChampion <= 0) {

			if (!canBeChampion(m)) return;

			Buff.affect(m, buffCls);
			//deep on the omen road a champion can carry a second form, it drops spoils for each
			if (Dungeon.omenRoad && Dungeon.scalingDepth() >= 16) {
				Buff.affect(m, secondForm(buffCls));
			}
			//numbers of mobs until a champion scales from 1/8 to 1/6 as depths increases
			//and about 1 in 60 down to 1 in 45 for the random ones
			if (challenged) Dungeon.mobsToChampion += 8 - Math.min(20, Dungeon.scalingDepth()-1)/10f;
			else Dungeon.mobsToChampion += 60 - Math.min(20, Dungeon.scalingDepth()-1)*0.75f;
			if (m.state != m.PASSIVE) {
				m.state = m.WANDERING;
			}
		}
	}

	//a champion picked by the floor, not the usual count, such as on the omen road's elite floors
	public static void makeChampion(Mob m){
		if (!canBeChampion(m)) return;
		Class<?extends ChampionEnemy> buffCls;
		switch (Random.Int(6)){
			case 0: default:    buffCls = Blazing.class;      break;
			case 1:             buffCls = Projecting.class;   break;
			case 2:             buffCls = AntiMagic.class;    break;
			case 3:             buffCls = Giant.class;        break;
			case 4:             buffCls = Blessed.class;      break;
			case 5:             buffCls = Growing.class;      break;
		}
		Buff.affect(m, buffCls);
		if (Dungeon.omenRoad && Dungeon.scalingDepth() >= 16) {
			Buff.affect(m, secondForm(buffCls));
		}
	}

	//never the same form twice, never giant with projecting as both change how far it reaches,
	// and never giant with antimagic as together they barely take any damage
	private static Class<? extends ChampionEnemy> secondForm( Class<? extends ChampionEnemy> first ){
		ArrayList<Class<? extends ChampionEnemy>> forms = new ArrayList<>(Arrays.asList(
				Blazing.class, Projecting.class, AntiMagic.class, Giant.class, Blessed.class, Growing.class));
		forms.remove(first);
		if (first == Giant.class)       forms.remove(Projecting.class);
		if (first == Giant.class)       forms.remove(AntiMagic.class);
		if (first == Projecting.class)  forms.remove(Giant.class);
		if (first == AntiMagic.class)   forms.remove(Giant.class);
		return Random.element(forms);
	}

	public static class Blazing extends ChampionEnemy {

		{
			color = 0xFF8800;
			rays = 4;
		}

		@Override
		public void onAttackProc(Char enemy) {
			if (!Dungeon.level.water[enemy.pos]) {
				Buff.affect(enemy, Burning.class).reignite(enemy);
			}
		}

		@Override
		public void detach() {
			//don't trigger when killed by being knocked into a pit, or when a draught runs out on the hero
			if (!(target instanceof Hero) && (target.flying || !Dungeon.level.pit[target.pos])) {
				for (int i : PathFinder.NEIGHBOURS9) {
					if (!Dungeon.level.solid[target.pos + i] && !Dungeon.level.water[target.pos + i]) {
						GameScene.add(Blob.seed(target.pos + i, 2, Fire.class));
					}
				}
			}
			super.detach();
		}

		@Override
		public float meleeDamageFactor() {
			return 1.25f;
		}

		{
			immunities.add(Burning.class);
		}
	}

	public static class Projecting extends ChampionEnemy {

		{
			color = 0x8800FF;
			rays = 4;
		}

		@Override
		public float meleeDamageFactor() {
			//the hero gets no extra reach, so a bit more damage instead
			return target instanceof Hero ? 1.4f : 1.25f;
		}

		@Override
		public boolean canAttackWithExtraReach(Char enemy) {
			if (Dungeon.level.distance( target.pos, enemy.pos ) > 4){
				return false;
			} else {
				boolean[] passable = BArray.not(Dungeon.level.solid, null);
				for (Char ch : Actor.chars()) {
					//our own tile is always passable
					passable[ch.pos] = ch == target;
				}

				PathFinder.buildDistanceMap(enemy.pos, passable, 4);

				return PathFinder.distance[target.pos] <= 4;
			}
		}
	}

	public static class AntiMagic extends ChampionEnemy {

		{
			color = 0x00FF00;
			rays = 5;
		}

		@Override
		public float damageTakenFactor() {
			return 0.5f;
		}

		{
			immunities.addAll(com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic.RESISTS);
		}

		@Override
		public HashSet<Class> immunities() {
			HashSet<Class> all = super.immunities();
			//the chalice is the hero's own, pricking it would cost nothing and still level it
			if (target instanceof Hero) {
				all.remove(ChaliceOfBlood.class);
				//the hero's own blast and weakness stay as they are
				all.remove(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast.class);
				all.remove(Weakness.class);
			}
			return all;
		}

	}

	//Also makes target large, see Char.properties()
	public static class Giant extends ChampionEnemy {

		{
			color = 0x0088FF;
			rays = 5;
		}

		@Override
		public float damageTakenFactor() {
			return 0.25f;
		}

		@Override
		public boolean canAttackWithExtraReach(Char enemy) {
			if (Dungeon.level.distance( target.pos, enemy.pos ) > 2){
				return false;
			} else {
				boolean[] passable = BArray.not(Dungeon.level.solid, null);
				for (Char ch : Actor.chars()) {
					//our own tile is always passable
					passable[ch.pos] = ch == target;
				}

				PathFinder.buildDistanceMap(enemy.pos, passable, 2);

				return PathFinder.distance[target.pos] <= 2;
			}
		}
	}

	public static class Blessed extends ChampionEnemy {

		{
			color = 0xFFFF00;
			rays = 6;
		}

		@Override
		public float evasionAndAccuracyFactor() {
			return 4f;
		}
	}

	public static class Growing extends ChampionEnemy {

		{
			color = 0xFF2222; //a little white helps it stick out from background
			rays = 6;
		}

		private float multiplier = 1.19f;

		@Override
		public boolean act() {
			multiplier += 0.01f;
			//4/5/6/7/8 turns at 1.2/1.5/1.83/2.17/2.5, etc.
			spend(Math.round(3f*multiplier));
			return true;
		}

		@Override
		public float meleeDamageFactor() {
			return multiplier;
		}

		@Override
		public float damageTakenFactor() {
			return 1f/multiplier;
		}

		@Override
		public float evasionAndAccuracyFactor() {
			return multiplier;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", (int)(100*(multiplier-1)), (int)(100*(1 - 1f/multiplier)));
		}

		private static final String MULTIPLIER = "multiplier";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(MULTIPLIER, multiplier);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			multiplier = bundle.getFloat(MULTIPLIER);
		}
	}

}
