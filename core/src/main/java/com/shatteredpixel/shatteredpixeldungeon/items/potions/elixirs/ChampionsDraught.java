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

package com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.ChampionSpoils;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class ChampionsDraught extends Elixir {

	{
		image = ItemSpriteSheet.CHAMPION_DRAUGHT;

		unique = true;
	}

	//only potions whose effect wears off, so nothing permanent gets wasted in here
	public static final Class[] BASES = {PotionOfHealing.class, PotionOfHaste.class, PotionOfLevitation.class,
			PotionOfInvisibility.class, PotionOfMindVision.class};

	//the colours of the champion auras
	private static final int[] COLORS = {0xFF8800, 0x8800FF, 0x00FF00, 0x0088FF, 0xFFFF00, 0xFF2222};

	public int kind = 0;
	public int base = 0;

	public ChampionsDraught set(int kind, int base){
		this.kind = kind;
		this.base = base;
		return this;
	}

	@Override
	public void apply(Hero hero) {
		identify();

		Buff.affect(hero, ChampionForm.class).set(kind);
		Potion potion = (Potion) Reflection.newInstance(BASES[base]);
		potion.apply(hero);
		GLog.p(Messages.get(this, "msg_" + ChampionSpoils.NAMES[kind]));
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(COLORS[kind]);
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + ChampionSpoils.NAMES[kind]);
	}

	@Override
	public String desc() {
		Potion potion = (Potion) Reflection.newInstance(BASES[base]);
		return Messages.get(this, "desc_" + ChampionSpoils.NAMES[kind], ChampionForm.TURNS[kind])
				+ "\n\n" + Messages.get(this, "desc", Messages.titleCase(potion.name()));
	}

	@Override
	public int value() {
		return quantity * 80;
	}

	@Override
	public boolean isSimilar(Item item) {
		return super.isSimilar(item) && ((ChampionsDraught) item).kind == kind && ((ChampionsDraught) item).base == base;
	}

	private static final String KIND = "kind";
	private static final String BASE = "base";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
		bundle.put(BASE, base);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		kind = bundle.getInt(KIND);
		base = bundle.getInt(BASE);
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

		private ChampionSpoils spoils;
		private Potion potion;

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			spoils = null;
			potion = null;
			if (ingredients.size() != 2) return false;
			for (Item i : ingredients){
				if (i instanceof ChampionSpoils) spoils = (ChampionSpoils) i;
				else if (i instanceof Potion && i.isIdentified()) potion = (Potion) i;
			}
			if (spoils == null || potion == null) return false;
			for (Class c : BASES){
				if (potion.getClass() == c) return true;
			}
			return false;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 6;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			if (!testIngredients(ingredients)) return null;
			Item result = sampleOutput(ingredients);
			spoils.quantity(spoils.quantity() - 1);
			potion.quantity(potion.quantity() - 1);
			return result;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			if (!testIngredients(ingredients)) return null;
			int base = 0;
			for (int i = 0; i < BASES.length; i++){
				if (BASES[i] == potion.getClass()) base = i;
			}
			return new ChampionsDraught().set(spoils.kind, base);
		}
	}
}
