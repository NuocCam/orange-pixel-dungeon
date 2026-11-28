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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FakePastySprite;

import java.util.ArrayList;

//a mimic dressed up as a pasty. It fights like the chest ones, and holds just a real pasty
public class FakePasty extends Mimic {

	{
		spriteClass = FakePastySprite.class;
	}

	//the real one is asked, so holiday names and text mach too
	@Override
	public String name() {
		if (alignment == Alignment.NEUTRAL){
			return new Pasty().name();
		}
		return Messages.get(this, "name");
	}

	@Override
	public String description() {
		if (alignment == Alignment.NEUTRAL){
			String desc = new Pasty().desc();
			if (!stealthy()){
				desc += "\n\n" + Messages.get(this, "hidden_hint");
			}
			return desc;
		}
		return Messages.get(this, "desc");
	}

	@Override
	protected void generatePrize( boolean useDecks ) {
		//the pasty it was given is the whole reward
	}

	@Override
	protected void onAdd() {
		//one made without spawnAt wasn't given a pasty either
		if (HT == 0 && items == null){
			items = new ArrayList<>();
			items.add(new Pasty());
		}
		super.onAdd();
	}

}
