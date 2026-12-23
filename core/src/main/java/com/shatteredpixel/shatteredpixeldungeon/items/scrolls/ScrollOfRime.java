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

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.RimeChitin;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Rimed;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

//only ever made in the pot, so its written plainly instead of in runes
public class ScrollOfRime extends InventoryScroll {

	//there's no rune to learn, and the handler never hears about it
	@Override
	public void reset() {
		super.reset();
		image = ItemSpriteSheet.SCROLL_RIME;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	protected boolean usableOnItem( Item item ) {
		return item instanceof Weapon && ScrollOfEnchantment.enchantable(item);
	}

	@Override
	protected void onItemSelected( Item item ) {
		((Weapon)item).enchant( new Rimed() );

		curUser.sprite.emitter().start( Speck.factory( Speck.LIGHT ), 0.1f, 5 );
		Enchanting.show( curUser, item );
		GLog.p( Messages.get(StoneOfEnchantment.class, "weapon") );
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (30 + 50);
	}

	@Override
	public int energyVal() {
		return quantity * 12;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{ScrollOfRecharging.class, RimeChitin.class};
			inQuantity = new int[]{1, 1};

			cost = 12;

			output = ScrollOfRime.class;
			outQuantity = 1;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			Catalog.countUse(RimeChitin.class);
			return super.brew(ingredients);
		}

	}

}
