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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DelayedRockFall;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.BArray;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//icicles shaken off the roof by a heavy crash. They sit on the boss which shook them,
//which they never hurt
public class IcicleFall extends DelayedRockFall {

	//marks tiles around someone, the icicles drop on them the turn after
	public static void shake( Char boss, Char at ){
		//one step is always left open
		ArrayList<Integer> steps = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS8){
			if (Dungeon.level.passable[at.pos + ofs] && Actor.findChar(at.pos + ofs) == null){
				steps.add(at.pos + ofs);
			}
		}
		int safe = steps.isEmpty() ? at.pos : Random.element(steps);
		//ice may carry that step a tile further
		int end = safe == at.pos ? safe : Dungeon.level.stepEnd(at, at.pos, safe);

		//not on the far side of a wall
		PathFinder.buildDistanceMap(at.pos, BArray.not(Dungeon.level.solid, null), 4);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (Dungeon.level.insideMap(cell) && PathFinder.distance[cell] != Integer.MAX_VALUE
					&& cell != safe && cell != end){
				cells.add(cell);
			}
		}
		Random.shuffle(cells);
		int count = Random.IntRange(10, 14);
		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) count += 4;
		while (cells.size() > count) cells.remove(cells.size()-1);

		float delay = GameMath.gate(TICK, (float)Math.ceil(at.cooldown()), 3*TICK);
		for (int cell : cells){
			GameScene.targetedCell(cell, delay);
		}
		Buff.append(boss, IcicleFall.class, delay).setRockPositions(cells);

		PixelScene.shake(2, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.6f);
		Dungeon.hero.interrupt();
	}

	@Override
	public void affectChar( Char ch ){
		if (ch instanceof MobPart) ch = ((MobPart) ch).whole;
		if (ch == target) return;

		if (cut(ch, this)){
			Dungeon.fail(target);
			GLog.n(Messages.get(this, "kill"));
		}
	}

	//a cut, and it sets off some bifrost. true if that was the end of the hero
	public static boolean cut( Char ch, Object src ){
		if (!ch.isImmune(Bleeding.class)){
			Buff.affect(ch, Bleeding.class).set(7);
		}
		int burst = Bifrost.burst(ch, 7);
		if (burst <= 0) return false;
		ch.damage(burst, src);
		return !ch.isAlive() && ch == Dungeon.hero;
	}

	@Override
	protected void crash( int cell ){
		if (Dungeon.level.heroFOV[cell]){
			CellEmitter.get(cell).burst(SnowParticle.FACTORY, 8);
		}
	}

	@Override
	protected void rumble(){
		PixelScene.shake(2, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
	}

	@Override
	protected Emitter.Factory falling(){
		return SnowParticle.FACTORY;
	}
}
