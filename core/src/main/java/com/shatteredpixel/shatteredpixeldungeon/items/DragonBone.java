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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

//left by a dragon that died. cursed from your own, clean from someone elses grave
public class DragonBone extends Item {

	{
		image = ItemSpriteSheet.DRAGON_BONE;
		unique = true;
		bones = false; //graves handle it on their own
	}

	//your own is cursed and stays with you, one from a grave can be sold or energized.
	//In rooms it comes from a given egg, so it is worth nothing either
	@Override
	public int value() {
		return cursed || Dungeon.rooms ? 0 : 400;
	}

	@Override
	public int energyVal() {
		return cursed || Dungeon.rooms ? 0 : 20;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>(); //no dropping or throwing it
	}

	@Override
	public String desc() {
		String text = super.desc();
		if (cursed) text += "\n\n" + Messages.get(this, "cursed");
		return text;
	}

	@Override
	public boolean keptThroughLostInventory() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

}
