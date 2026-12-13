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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpike;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Caltrops extends Item {

	{
		image = ItemSpriteSheet.CALTROPS;

		defaultAction = AC_THROW;
		usesTargeting = true;

		stackable = true;
	}

	//called when a char moves onto a cell, one set of the heap is used per victim
	public static void step( Level level, Char ch ) {
		//heap check first, it is far cheaper than hasProp (which builds a set)
		Heap h = level.heaps.get( ch.pos );
		if (h == null || h.type != Heap.Type.HEAP) return;

		if (ch == Dungeon.hero || ch.alignment == Char.Alignment.ALLY || ch.flying || ch.alignment == Char.Alignment.NEUTRAL || Char.hasProp( ch, Char.Property.IMMOVABLE )) return;

		for (Item i : h.items) {
			if (i instanceof Caltrops) {
				if (i.quantity() > 1) {
					i.quantity( i.quantity() - 1 );
				} else {
					h.remove( i );
				}
				Catalog.countUse( Caltrops.class );
				((Caltrops) i).trigger( ch );
				return;
			}
		}
	}

	private void trigger( Char ch ) {
		int dmg = Random.NormalIntRange( 2 + Dungeon.scalingDepth()/2, 5 + Dungeon.scalingDepth() ) - ch.drRoll();
		if (dmg > 0) ch.damage( dmg, this );

		//bosses shrug off the cripple
		if (ch.isAlive() && !Char.hasProp( ch, Char.Property.BOSS ) && !Char.hasProp( ch, Char.Property.MINIBOSS )) {
			Buff.prolong( ch, Cripple.class, 5f );
		}

		Sample.INSTANCE.play( Assets.Sounds.HIT );
		if (Dungeon.level.heroFOV[ch.pos]) {
			GLog.i( Messages.get( this, "step", Messages.capitalize( ch.name() ) ) );
		}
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
		return quantity;
	}

	@Override
	public int energyVal() {
		return 0;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		{
			inputs = new Class[]{ThrowingSpike.class};
			inQuantity = new int[]{1};

			cost = 2;

			output = Caltrops.class;
			outQuantity = 3;
		}

	}

}
