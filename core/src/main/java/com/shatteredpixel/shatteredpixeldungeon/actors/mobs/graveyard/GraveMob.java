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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public abstract class GraveMob extends Mob {

	{
		properties.add(Property.UNDEAD);
	}

	public boolean inSoftLight(){
		Candlelight candles = candles();
		return candles != null && candles.softLight(pos);
	}

	public boolean inRealLight(){
		Candlelight candles = candles();
		return candles != null && candles.realLight(pos);
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		//anything attacking the hero in the dark gets seen
		if (enemy == Dungeon.hero) revealToHero();
		return super.attack( enemy, dmgMulti, dmgBonus, accMulti );
	}

	public static class Glimpse extends RevealedArea {
		//own class, so it never moves the huntress' seer shot
		private void lastFrom( float time ){
			postpone(time);
		}

		@Override
		public int icon() {
			return BuffIndicator.NONE;
		}
	}

	public void revealToHero(){
		Glimpse here = null;
		//an older glimpse doesn't count, it may be about to end
		boolean borrowed = false;
		for (Glimpse g : Dungeon.hero.buffs(Glimpse.class)){
			if (g.depth == Dungeon.depth && g.branch == Dungeon.branch
					&& Dungeon.level.distance(g.pos, pos) <= 1){
				borrowed = true;
				if (g.pos == pos) here = g;
			}
		}
		if (!borrowed && Dungeon.level.heroFOV[pos]) return;

		if (here == null){
			here = Buff.append(Dungeon.hero, Glimpse.class);
			here.pos = pos;
			here.depth = Dungeon.depth;
			here.branch = Dungeon.branch;
		}
		here.lastFrom(2f);
		Dungeon.observe();
		GameScene.updateFog(pos, 2);
	}

	protected static Candlelight candles(){
		return Dungeon.level == null ? null : Dungeon.level.candles();
	}
}
