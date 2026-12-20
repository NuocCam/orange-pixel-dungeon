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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//lets you send a shop item back for another of the same kind, a few times per shop
public class GamblersDie extends Trinket {

	{
		image = ItemSpriteSheet.GAMBLERS_DIE;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 6(12) -> 8(20) -> 10(30)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", rerollsPerShop(buffedLvl()));
		} else {
			return Messages.get(this, "typical_stats_desc", rerollsPerShop(0));
		}
	}

	public static int rerollsPerShop( int level ){
		return level < 0 ? 0 : 1 + level;
	}

	//shops are on main floors only, so the floor is enough to tell them apart
	private int[] usedDepths = new int[0];
	private int[] usedCounts = new int[0];

	private int usedHere(){
		for (int i = 0; i < usedDepths.length; i++){
			if (usedDepths[i] == Dungeon.depth) return usedCounts[i];
		}
		return 0;
	}

	private void useOneHere(){
		for (int i = 0; i < usedDepths.length; i++){
			if (usedDepths[i] == Dungeon.depth) {
				usedCounts[i]++;
				return;
			}
		}
		int n = usedDepths.length;
		int[] depths = new int[n+1];
		int[] counts = new int[n+1];
		System.arraycopy(usedDepths, 0, depths, 0, n);
		System.arraycopy(usedCounts, 0, counts, 0, n);
		depths[n] = Dungeon.depth;
		counts[n] = 1;
		usedDepths = depths;
		usedCounts = counts;
	}

	public static GamblersDie held(){
		return Dungeon.hero == null ? null : Dungeon.hero.belongings.getItem(GamblersDie.class);
	}

	public int rerollsLeft(){
		return Math.max(0, rerollsPerShop(trinketLevel(GamblersDie.class)) - usedHere());
	}

	public static boolean canReroll( Item item ){
		return item instanceof MeleeWeapon || item instanceof MissileWeapon
				|| (item instanceof Potion && !(item instanceof ExoticPotion))
				|| (item instanceof Scroll && !(item instanceof ExoticScroll))
				|| item instanceof Wand || item instanceof Ring || item instanceof Artifact
				|| item instanceof Bomb || item instanceof Honeypot;
	}

	//swaps the item for another of its kind from the shop's own stock list.
	//the floor's seed picks it, so reloading changes nothing
	public boolean reroll( Heap heap ){
		Item old = heap.peek();
		if (old == null || !canReroll(old) || rerollsLeft() <= 0) return false;

		Item fresh;
		Random.pushGenerator(Dungeon.seedCurDepth() + 7919L*(heap.pos+1) + 104729L*usedHere());
		fresh = sameKind(old);
		Random.popGenerator();
		if (fresh == null) return false;

		heap.replace(old, fresh);
		if (heap.sprite != null) heap.sprite.view(heap).place(heap.pos);
		useOneHere();
		return true;
	}

	private static Item sameKind( Item old ){
		//a few tries for something other than what is already there
		for (int i = 0; i < 5; i++){
			Item fresh = roll(old);
			if (fresh == null) return null;
			if (fresh.getClass() != old.getClass() || old instanceof TippedDart){
				return tidy(fresh, old);
			}
		}
		return null;
	}

	private static Item roll( Item old ){
		if (old instanceof TippedDart)      return TippedDart.randomTipped(old.quantity());
		if (old instanceof MeleeWeapon)     return Generator.random(Generator.wepTiers[((MeleeWeapon) old).tier-1]);
		if (old instanceof MissileWeapon)   return Generator.random(Generator.misTiers[((MissileWeapon) old).tier-1]);
		if (old instanceof Potion)          return Generator.randomUsingDefaults(Generator.Category.POTION);
		if (old instanceof Scroll)          return Generator.randomUsingDefaults(Generator.Category.SCROLL);
		if (old instanceof Wand)            return Generator.random(Generator.Category.WAND);
		if (old instanceof Ring)            return Generator.random(Generator.Category.RING);
		if (old instanceof Artifact)        return Generator.random(Generator.Category.ARTIFACT);
		if (old instanceof Bomb || old instanceof Honeypot){
			switch (Random.Int(4)){
				case 0:          return new Bomb();
				case 1: case 2:  return new Bomb.DoubleBomb();
				default:         return new Honeypot();
			}
		}
		return null;
	}

	//the same rules as the shop's own stock
	private static Item tidy( Item fresh, Item old ){
		if (fresh instanceof Weapon){
			((Weapon) fresh).enchant(null);
			fresh.level(0);
			fresh.identify(false);
		} else if (fresh instanceof Wand || fresh instanceof Ring){
			fresh.level(0);
		}
		if (!(old instanceof TippedDart)) fresh.quantity(old.quantity());
		fresh.cursed = false;
		fresh.cursedKnown = true;
		return fresh;
	}

	private static final String USED_DEPTHS = "used_depths";
	private static final String USED_COUNTS = "used_counts";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(USED_DEPTHS, usedDepths);
		bundle.put(USED_COUNTS, usedCounts);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(USED_DEPTHS)){
			usedDepths = bundle.getIntArray(USED_DEPTHS);
			usedCounts = bundle.getIntArray(USED_COUNTS);
		}
	}
}
