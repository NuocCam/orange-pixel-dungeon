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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BifrostParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class BifrostBomb extends Bomb {

	{
		image = ItemSpriteSheet.BIFROST_BOMB;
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
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );

		ArrayList<Integer> cells = new ArrayList<>();
		ArrayList<Char> caught = new ArrayList<>();
		HashSet<Char> bodies = new HashSet<>();
		PathFinder.buildDistanceMap( cell, BArray.not( Dungeon.level.solid, null ), explosionRange() );
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
			cells.add(i);
			//each ring goes off a moment after the one inside it
			if (Dungeon.level.heroFOV[i]) {
				CellEmitter.get(i).startDelayed( BifrostParticle.BURST, 0.01f, 8, 0.1f*PathFinder.distance[i] );
			}
			Char ch = Actor.findChar(i);
			//a big monster is only caught once
			if (ch != null && bodies.add(MobPart.body(ch))) caught.add(ch);
		}

		Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
		for (int i : cells){
			if (fire != null) fire.clear(i);
			Heap heap = Dungeon.level.heaps.get(i);
			if (heap != null) heap.freeze();
		}

		int depth = Dungeon.scalingDepth();
		for (Char ch : caught){
			if (!ch.isAlive()) continue;

			//half a bomb, and armor counts
			int dmg = Random.NormalIntRange(4 + depth, 12 + 3*depth)/2 - ch.drRoll();
			if (dmg > 0) ch.damage(dmg, this);
			Bifrost.add(ch, 10 + 2*depth);

			if (ch == Dungeon.hero && !ch.isAlive()){
				Badges.validateDeathFromFriendlyMagic();
				GLog.n(Messages.get(this, "ondeath"));
				Dungeon.fail(this);
			}
		}

		WandOfFrost.freezeGround(cells, 3);
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (20 + 50);
	}
}
