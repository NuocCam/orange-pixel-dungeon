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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//a dragon cursed treasure. The real item stays locked inside so nothing can use it
public class SealedTreasure extends Item {

	{
		//bombs and thieves leave it alone
		unique = true;
	}

	private Item treasure;
	private int reads = 2;

	//only for loading a save
	public SealedTreasure() {
	}

	public SealedTreasure( Item treasure ) {
		this.treasure = treasure;
		//gold isnt worth two scrolls
		if (treasure instanceof Gold) reads = 1;
	}

	public Item treasure() {
		return treasure;
	}

	public int reads() {
		return reads;
	}

	public Item cleanse( Hero hero ) {
		//each call is one scroll of remove curse
		reads--;
		if (reads > 0) {
			updateQuickslot();
			return null; //the curse still holds
		}

		detachAll( hero.belongings.backpack );
		if (treasure instanceof Gold) {
			Catalog.setSeen( Gold.class );
			Statistics.itemTypesDiscovered.add( Gold.class );
			Dungeon.gold += treasure.quantity();
			Statistics.goldCollected += treasure.quantity();
			Badges.validateGoldCollected();
		} else if (!treasure.collect( hero.belongings.backpack )) {
			Dungeon.level.drop( treasure, hero.pos ).sprite.drop();
		}
		return treasure;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_DROP );
		return actions;
	}

	@Override
	public int image() {
		//the little type icon would give away an unknown potion or scroll
		//set here as slots draw the sprite right before they check the icon
		icon = treasure.isIdentified() ? treasure.icon : -1;
		return treasure.image();
	}

	@Override
	public String name() {
		return Messages.get( this, "name", treasure.name() );
	}

	@Override
	public String desc() {
		return treasure.info() + "\n\n" + Messages.get( this, "desc", reads );
	}

	@Override
	public String status() {
		//so you can tell how much gold it is
		return treasure instanceof Gold ? treasure.status() : null;
	}

	@Override
	public int visiblyUpgraded() {
		return treasure.visiblyUpgraded();
	}

	@Override
	public int buffedVisiblyUpgraded() {
		return treasure.visiblyUpgraded();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing( 0x8800FF );
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	private static final String TREASURE	= "treasure";
	private static final String READS		= "reads";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TREASURE, treasure );
		bundle.put( READS, reads );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		treasure = (Item) bundle.get( TREASURE );
		reads = bundle.getInt( READS );
	}
}
