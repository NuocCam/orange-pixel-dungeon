/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Tempest extends Katana {

	{
		image = ItemSpriteSheet.TEMPEST;
		tier = 5;
		relic = true;
	}

	@Override
	public int max(int lvl) {
		return  24 +    //a bit over a tier 4, the effect and the low strength req do the rest
				lvl*(tier+1);
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //10 only
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = Math.round(super.proc(attacker, defender, damage) * 1.25f);

		//a third of the time it arcs, half damage to every enemy next to the target
		if (Random.Int(3) == 0) {
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			for (int ofs : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(defender.pos + ofs);
				if (ch != null && ch != attacker && ch.alignment != attacker.alignment) {
					ch.damage(Math.round(damage * 0.5f), new Shocking());
					arcs.add(new Lightning.Arc(defender.sprite.center(), ch.sprite.center()));
				}
			}
			if (!arcs.isEmpty() && defender.sprite.parent != null) {
				defender.sprite.parent.addToFront(new Lightning(arcs, null));
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			}
		}
		return damage;
	}

}
