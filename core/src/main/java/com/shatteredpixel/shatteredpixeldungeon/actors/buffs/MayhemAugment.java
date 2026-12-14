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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

//the things you pick in mayhem descent. Each one is a buff on the hero, with an upside and a cost.
//The tracker adds up the numbers, so these only say what theirs are
public abstract class MayhemAugment extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	//new ones go on the end
	public static final Class[] ALL = {BattleTrance.class, IronHide.class, GildedGreed.class, WyrmBlood.class,
			CrownOfThorns.class, BloodPrice.class, SecondWind.class, Warband.class,
			GlassFang.class, DragonsTithe.class, Unbowed.class, SeersEye.class,
			WanderersToll.class, Gladiator.class, Scavenger.class, WyrmPact.class,
			Dragonheart.class, DoomPact.class};

	//the last two in the list are rare
	public static boolean isRare( int index ){
		return index >= 16;
	}

	//how much stronger every enemy gets, on top of the floor
	public float enemyCost(){
		return 0f;
	}

	//multiplies the hero's accuracy, evasion, damage and armour
	public float heroFactor(){
		return 1f;
	}

	//the same for allies. The best one counts
	public float allyFactor(){
		return 1f;
	}

	//max health it costs, it isnt offered if that would leave under 10
	public int hpCost(){
		return 0;
	}

	//the moment it is picked
	public void onPick( Hero hero ){
	}

	//every time the hero comes to a new floor of the main dungeon
	public void onArrive( Hero hero ){
	}

	//nothing to do each turn, unless a subclass says so
	@Override
	public boolean act() {
		diactivate();
		return true;
	}

	//max health can go down, but never under 10
	protected static void changeHT( Hero hero, int amount ){
		hero.HTBoost += amount;
		hero.updateHT( true );
		if (hero.HT < 10){
			hero.HTBoost += 10 - hero.HT;
			hero.updateHT( true );
		}
	}

	//extra hunger every turn, on top of the usual one
	protected void starve( float extra ){
		Hunger hunger = target.buff( Hunger.class );
		if (hunger != null && !hunger.isStarving() && !Dungeon.level.locked){
			hunger.affectHunger( -extra );
		}
		spend( TICK );
	}

	protected static void give( Hero hero, Item item ){
		if (!item.collect()){
			Heap heap = Dungeon.level.drop( item, hero.pos );
			if (heap.sprite != null) heap.sprite.drop();
		}
	}

	public static class BattleTrance extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 1.15f;
		}

		@Override
		public int hpCost() {
			return 10;
		}

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, -hpCost() );
		}
	}

	public static class IronHide extends MayhemAugment {

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, +20 );
		}

		//a bit of hunger on top of the usual one every turn, 1.6 times as fast in all
		@Override
		public boolean act() {
			starve( 0.6f );
			return true;
		}
	}

	public static class GildedGreed extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.06f;
		}

		@Override
		public void onPick( Hero hero ) {
			give( hero, new ScrollOfUpgrade().identify() );
			Dungeon.gold += 250;
			Statistics.goldCollected += 250;
		}
	}

	public static class WyrmBlood extends MayhemAugment {

		{
			immunities.add( Burning.class );
			resistances.add( ToxicGas.class );
			resistances.add( Corrosion.class );
		}

		@Override
		public float heroFactor() {
			return 0.96f;
		}
	}

	public static class CrownOfThorns extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.04f;
		}

		@Override
		public void onPick( Hero hero ) {
			hero.STR++;
			if (hero.sprite != null) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, "1", FloatingText.STRENGTH );
			Dungeon.mobsToChampion = 0;
		}

		//the next enemy to be made is a champion, once on each floor
		@Override
		public void onArrive( Hero hero ) {
			Dungeon.mobsToChampion = 0;
		}
	}

	public static class BloodPrice extends MayhemAugment {

		@Override
		public void onPick( Hero hero ) {
			ScrollOfUpgrade scrolls = new ScrollOfUpgrade();
			scrolls.quantity( 2 );
			give( hero, scrolls.identify() );
			changeHT( hero, -hpCost() );
		}

		@Override
		public int hpCost() {
			return 15;
		}
	}

	public static class SecondWind extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.08f;
		}

		//also right away, so the floor you pick it on counts
		@Override
		public void onPick( Hero hero ) {
			onArrive( hero );
		}

		@Override
		public void onArrive( Hero hero ) {
			Buff.affect( hero, Barrier.class ).setShield( Math.round( hero.HT * 0.3f ) );
		}
	}

	public static class Warband extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 0.96f;
		}

		@Override
		public float allyFactor() {
			return 1.25f;
		}
	}

	public static class GlassFang extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 1.30f;
		}

		@Override
		public int hpCost() {
			return 25;
		}

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, -hpCost() );
		}
	}

	public static class DragonsTithe extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.05f;
		}

		@Override
		public void onPick( Hero hero ) {
			give( hero, new PotionOfStrength().identify() );
			Dungeon.gold = 0;
		}
	}

	public static class Unbowed extends MayhemAugment {

		{
			immunities.add( Paralysis.class );
			immunities.add( Vertigo.class );
		}

		@Override
		public boolean act() {
			starve( 0.3f );
			return true;
		}
	}

	public static class SeersEye extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.06f;
		}

		@Override
		public void onPick( Hero hero ) {
			onArrive( hero );
		}

		@Override
		public void onArrive( Hero hero ) {
			Buff.prolong( hero, MindVision.class, 30f );
			Dungeon.observe();
		}
	}

	//the extra picks are handed out by the tracker
	public static class WanderersToll extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.07f;
		}
	}

	public static class Gladiator extends MayhemAugment {

		//one champion a floor, even with the crown as well
		@Override
		public void onArrive( Hero hero ) {
			changeHT( hero, +3 );
			Dungeon.mobsToChampion = 0;
		}
	}

	public static class Scavenger extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.05f;
		}

		@Override
		public void onArrive( Hero hero ) {
			give( hero, Generator.random( Generator.Category.POTION ) );
		}
	}

	public static class WyrmPact extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 0.90f;
		}

		@Override
		public float allyFactor() {
			return 1.40f;
		}
	}

	public static class Dragonheart extends MayhemAugment {

		{
			immunities.add( Burning.class );
			immunities.add( Frost.class );
			immunities.add( Chill.class );
		}

		@Override
		public float enemyCost() {
			return 0.15f;
		}

		@Override
		public float heroFactor() {
			return 1.10f;
		}

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, +30 );
		}
	}

	public static class DoomPact extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.08f;
		}

		@Override
		public void onPick( Hero hero ) {
			ScrollOfUpgrade scrolls = new ScrollOfUpgrade();
			scrolls.quantity( 3 );
			give( hero, scrolls.identify() );
			changeHT( hero, -hpCost() );
		}

		@Override
		public int hpCost() {
			return 30;
		}
	}

}
