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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

public class ChampionSpoils extends Item {

	{
		image = ItemSpriteSheet.CHAMPION_SPOILS;

		stackable = true;
	}

	//same order as the roll in ChampionEnemy
	public static final String[] NAMES = {"blazing", "projecting", "antimagic", "giant", "blessed", "growing"};

	public int kind = 0;

	public ChampionSpoils kind(int kind){
		this.kind = kind;
		image = ItemSpriteSheet.CHAMPION_SPOILS + kind;
		return this;
	}

	@Override
	public boolean isSimilar(Item item) {
		return super.isSimilar(item) && ((ChampionSpoils) item).kind == kind;
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + NAMES[kind]);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc_" + NAMES[kind]) + "\n\n" + Messages.get(this, "desc");
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 75 * quantity;
	}

	//a crystal full of a champion's power, worth more than a potion in the alchemy pot
	@Override
	public int energyVal() {
		return 8 * quantity;
	}

	//stands in for any kind in the alchemy guide
	public static class PlaceHolder extends ChampionSpoils {

		@Override
		public boolean isSimilar(Item item) {
			return item instanceof ChampionSpoils;
		}

		@Override
		public String name() {
			return Messages.get(ChampionSpoils.class, "name_any");
		}

		@Override
		public String info() {
			return "";
		}
	}

	private static final String KIND = "kind";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		kind(bundle.getInt(KIND));
	}
}
