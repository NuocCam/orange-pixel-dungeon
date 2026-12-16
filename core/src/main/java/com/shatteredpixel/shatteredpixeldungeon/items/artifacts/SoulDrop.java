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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

//left on the floor by a kill. it never goes in the bag, the soul jar takes it from there
public class SoulDrop extends Item {

	{
		image = ItemSpriteSheet.SOUL;
		unique = true;
	}

	public Class<? extends Mob> kind;
	public int champion = -1;
	public int left = 30;

	@Override
	public int image() {
		//eyes in sheet order: plain, the six champions, then rare
		int eyes = 1;
		if (champion >= 0)                                  eyes = 2 + champion;
		else if (Bestiary.RARE.entities().contains( kind )) eyes = 8;
		if (Game.timeTotal % 1.4f < 0.7f) return ItemSpriteSheet.SOUL;
		return ItemSpriteSheet.SOUL + eyes;
	}

	//how far off the floor it is right now
	public static float bob() {
		return 1.5f + 1.5f*(float)Math.sin( Game.timeTotal*3f );
	}

	public void gone() {
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			if (heap.items.remove( this )) {
				if (heap.items.isEmpty()) heap.destroy();
				else if (heap.sprite != null) heap.sprite.view( heap ).place( heap.pos );
				return;
			}
		}
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		GLog.i( Messages.get(this, "touch") );
		return false;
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
	public String name() {
		if (kind == null) return super.name();
		return Messages.get(this, "name_of", Messages.get(kind, "name"));
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", left);
	}

	private static final String KIND = "kind";
	private static final String CHAMPION = "champion";
	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( CHAMPION, champion );
		bundle.put( LEFT, left );
	}

	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		kind = bundle.getClass( KIND );
		champion = bundle.getInt( CHAMPION );
		left = bundle.getInt( LEFT );
	}
}
