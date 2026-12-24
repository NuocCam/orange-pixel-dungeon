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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DelayedRockFall;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimeKnightSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

//icicles shaken off the roof by a heavy crash. They sit on the boss which shook them,
//which they never hurt
public class IcicleFall extends DelayedRockFall {

	private final ArrayList<Icicle> icicles = new ArrayList<>();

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
		Icicle.drop(icicles, cell);
	}

	@Override
	protected void rumble(){
		PixelScene.shake(2, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
	}

	@Override
	public void fx( boolean on ){
		Icicle.melt(icicles);
		if (on && rockPositions != null){
			for (int cell : rockPositions) Icicle.hang(icicles, cell, target);
		}
	}

	//hangs shaking over a tile until its dropped on it
	public static class Icicle extends Image {

		private final int cell;
		private final Char owner;
		private final Image shadow;
		private float time;
		//counts up once its let go, -1 until then
		private float fell = -1;
		private boolean melting = false;

		private Icicle( int cell, Char owner ){
			super(Assets.Sprites.ICICLES);
			this.cell = cell;
			this.owner = owner;
			flipHorizontal = cell % 2 == 0;
			//they dont all come out at once
			time = -0.07f*(cell*7 % 4);
			shadow = new Image(Assets.Sprites.ICICLES, 33, 0, 11, 5);
			visible = false;
		}

		public static void hang( ArrayList<Icicle> icicles, int cell, Char owner ){
			if (!(ShatteredPixelDungeon.scene() instanceof GameScene)) return;
			Icicle icicle = new Icicle(cell, owner);
			GameScene.effect(icicle);
			icicles.add(icicle);
		}

		public static void drop( ArrayList<Icicle> icicles, int cell ){
			for (Icicle icicle : icicles){
				if (icicle.cell == cell && icicle.parent != null){
					icicle.fell = 0;
					return;
				}
			}
			//none are left up there after loading a save or resizing
			if (Dungeon.level.heroFOV[cell]){
				PointF p = DungeonTilemap.tileCenterToWorld(cell);
				RimeKnightSprite.Shard.burst(p.x, p.y + 3, RimeKnightSprite.Shard.ICE, 8);
			}
		}

		//the ones still hanging
		public static void melt( ArrayList<Icicle> icicles ){
			for (Icicle icicle : icicles) icicle.melting = icicle.fell < 0;
			icicles.clear();
		}

		@Override
		public void update(){
			super.update();
			time += Game.elapsed;
			//dead, or taken off the floor
			melting |= fell < 0 && (!owner.isAlive() || Actor.findById(owner.id()) != owner);
			if (melting && (am -= 3*Game.elapsed) <= 0){
				killAndErase();
				return;
			}

			int w = Dungeon.level.width();
			visible = time > 0 && Dungeon.level.heroFOV[cell];
			int tick = (int)(time/0.07f);
			frame(11*(cell % 3), 0, 11, (int)GameMath.gate(3, 3 + 2*tick, 15));
			x = cell % w * DungeonTilemap.SIZE + 2;
			y = cell / w * DungeonTilemap.SIZE - 9;
			shadow.x = x;
			shadow.y = y + 18;

			if (fell >= 0){
				fell += Game.elapsed;
				y += 11*Math.min(1, fell*fell/0.01f);
				if (fell > 0.1f){
					if (visible) RimeKnightSprite.Shard.burst(x + 6, y + 11, RimeKnightSprite.Shard.ICE, 8);
					killAndErase();
				}
			} else if (tick % 14 > 8){
				x += (tick + cell) % 2;
			}
			//so it doesnt hide the hero behind it
			if (!melting) am = cell == Dungeon.hero.pos || cell - w == Dungeon.hero.pos ? 0.6f : 1;
		}

		@Override
		public void draw(){
			shadow.camera = camera();
			shadow.am = am;
			shadow.draw();
			super.draw();
		}
	}
}
