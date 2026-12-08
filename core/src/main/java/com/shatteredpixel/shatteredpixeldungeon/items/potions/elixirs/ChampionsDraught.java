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
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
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

	//the colours of the champion auras
	private static final int[] COLORS = {0xFF8800, 0x8800FF, 0x00FF00, 0x0088FF, 0xFFFF00, 0xFF2222};

	public int kind = 0;
	public Class<? extends Potion> base = PotionOfHealing.class;

	public ChampionsDraught set(int kind, Class<? extends Potion> base){
		this.kind = kind;
		this.base = base;
		return this;
	}

	@Override
	public void apply(Hero hero) {
		identify();

		Buff.affect(hero, ChampionForm.class).set(kind);
		//drinking it does what drinking the potion would, bad ones too
		Reflection.newInstance(base).drinkInside(hero);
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
		return Messages.get(this, "desc_" + ChampionSpoils.NAMES[kind], ChampionForm.TURNS[kind])
				+ "\n\n" + Messages.get(this, "desc", Messages.titleCase(Reflection.newInstance(base).name()));
	}

	@Override
	public int value() {
		return quantity * 80;
	}

	@Override
	public boolean isSimilar(Item item) {
		return super.isSimilar(item) && ((ChampionsDraught) item).kind == kind && ((ChampionsDraught) item).base == base;
	}

	//the guide shows this one, whatever kind and potion it ends up as
	public static class PlaceHolder extends ChampionsDraught {

		@Override
		public String name() {
			return Messages.get(ChampionsDraught.class, "name_any");
		}

		@Override
		public String desc() {
			return Messages.get(ChampionsDraught.class, "desc_any");
		}
	}

	private static final String KIND = "kind";
	private static final String BASE = "base";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
		bundle.put(BASE, base.getName());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		kind = bundle.getInt(KIND);
		String saved = bundle.getString(BASE);
		//the first build saved a number here, 0 to 4 for healing, haste, levitation, invisibility, mind vision
		if (saved.contains(".")) {
			base = (Class<? extends Potion>) Reflection.forName(saved);
		} else {
			Class[] old = {PotionOfHealing.class, PotionOfHaste.class, PotionOfLevitation.class,
					PotionOfInvisibility.class, PotionOfMindVision.class};
			int i = saved.isEmpty() ? 0 : Integer.parseInt(saved);
			base = old[i >= 0 && i < old.length ? i : 0];
		}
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
			//any potion will do, only the elixirs and brews are left out, they are potions in name only
			return spoils != null && potion != null && !(potion instanceof Elixir) && !(potion instanceof Brew);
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
			return new ChampionsDraught().set(spoils.kind, potion.getClass());
		}
	}
}
