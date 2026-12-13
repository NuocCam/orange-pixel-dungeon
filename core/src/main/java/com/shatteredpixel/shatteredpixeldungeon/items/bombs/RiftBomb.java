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

package com.shatteredpixel.shatteredpixeldungeon.items.bombs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Leech;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class RiftBomb extends Bomb {

	{
		image = ItemSpriteSheet.RIFT_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	@Override
	public void explode(int cell) {
		super.explode(cell);

		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 8);
		}

		//everyone is picked first, so a spot left empty can't be taken by someone later
		ArrayList<Char> caught = new ArrayList<>();
		PathFinder.buildDistanceMap( cell, BArray.not( Dungeon.level.solid, null ), explosionRange() );
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
			Char ch = Actor.findChar(i);
			if (ch != null && ch.isAlive() && canMove(ch)) {
				caught.add(ch);
			}
		}

		for (Char ch : caught) {
			ScrollOfTeleportation.teleportChar(ch);
		}
	}

	//bosses and anything nailed down stay, and so do townsfolk, but allies are npcs too
	private static boolean canMove(Char ch) {
		if (Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS)
				|| Char.hasProp(ch, Char.Property.IMMOVABLE)) {
			return false;
		}
		//piranhas die on dry land and leeches would be stuck there for good
		if (ch instanceof Piranha || ch instanceof Leech) {
			return false;
		}
		//a statue or mimic that hasn't woken up belongs where it was put
		if ((ch instanceof Statue || ch instanceof Mimic) && ((Mob) ch).state == ((Mob) ch).PASSIVE) {
			return false;
		}
		return !(ch instanceof NPC) || ch.alignment == Char.Alignment.ALLY;
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (20 + 30);
	}
}
