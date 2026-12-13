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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

//shed by your dragon, twice in a run. worth energy and the base of its gear
public class DragonScale extends Item {

	{
		image = ItemSpriteSheet.DRAGON_SCALE;

		stackable = true;
	}

	//the colour of the dragon that shed it, only for looks
	public int colour = BabyDragon.FIRE;

	@Override
	public int image() {
		return ItemSpriteSheet.dragonGear( ItemSpriteSheet.DRAGON_SCALE, colour );
	}

	@Override
	public String name() {
		if (colour == BabyDragon.FIRE) return super.name();
		return Messages.get(this, "name_" + colour);
	}

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((DragonScale) item).colour == colour;
	}

	private static final String COLOUR = "colour";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COLOUR, colour );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//older ones are fire
		if (bundle.contains( COLOUR )) colour = bundle.getInt( COLOUR );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	//not for sale
	@Override
	public int value() {
		return 0;
	}

	@Override
	public int energyVal() {
		return 5 * quantity;
	}

}
