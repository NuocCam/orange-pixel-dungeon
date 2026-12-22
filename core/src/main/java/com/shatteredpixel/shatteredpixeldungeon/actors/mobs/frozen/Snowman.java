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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DeepWater;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Snowman extends Mob {

	public static final int RISE = 6;

	{
		spriteClass = SnowmanSprite.class;

		//30, and 15 more when it gets back up
		HP = HT = 30;
		defenseSkill = 15;

		EXP = 7;
		maxLvl = 16;

		lootChance = 0;

		properties.add(Property.ICY);
	}

	private boolean collapsed = false;
	//lying as a heap it sits in SnowHeap, not with the mobs
	private boolean down = false;
	private int left;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 7, 13 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	public void die( Object cause ) {
		//the wand hits before it sets anything alight
		boolean fire = cause instanceof Burning || cause instanceof WandOfFireblast
				|| buff(Burning.class) != null;

		if (!collapsed && !fire && alignment == Alignment.ENEMY
				&& cause != Chasm.class && !Dungeon.level.pit[pos]){
			collapsed = down = true;
			left = RISE;
			HP = 0;
			Actor.remove(this);
			Dungeon.level.mobs.remove(this);
			rooted = true;

			SnowHeap heaps = Blob.seed(pos, 1, SnowHeap.class);
			heaps.snowmen.add(this);
			GameScene.add(heaps);
			return;
		}

		if (down){
			down = false;
			SnowHeap heaps = (SnowHeap) Dungeon.level.blobs.get(SnowHeap.class);
			heaps.snowmen.remove(this);
			heaps.cur[pos]--;
			heaps.volume--;
		}
		super.die(cause);

		//leaves a puddle, but not in chasms or shops
		if (cause != Chasm.class && !Dungeon.level.pit[pos] && Dungeon.level.map[pos] != Terrain.EMPTY_SP){
			if (Dungeon.level instanceof FrozenLevel) ((FrozenLevel) Dungeon.level).ice().melt(Dungeon.level, pos);
			Dungeon.level.setCellToWater(false, pos);
		}
	}

	private void rise(){
		int cell = pos;
		if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.passable[pos+n] && Actor.findChar(pos+n) == null
						&& !DeepWater.blocks(this, pos+n)){
					candidates.add(pos+n);
				}
			}
			if (candidates.isEmpty()) return;
			cell = Random.element(candidates);
		}

		SnowHeap heaps = (SnowHeap) Dungeon.level.blobs.get(SnowHeap.class);
		heaps.snowmen.remove(this);
		heaps.cur[pos]--;
		heaps.volume--;

		if (cell != pos) Actor.add(new Pushing(this, pos, cell));
		pos = cell;
		down = rooted = false;
		HP = HT/2;

		Dungeon.level.mobs.add(this);
		Actor.add(this);
		//no swinging the moment it stands up
		timeToNow();
		spend(TICK);
		Dungeon.level.occupyCell(this);
		sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(HP), FloatingText.HEALING);
	}

	@Override
	public boolean isAlive() {
		return super.isAlive() || down;
	}

	@Override
	public boolean isActive() {
		return !down && isAlive();
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!down) super.damage( dmg, src );
	}

	@Override
	public synchronized boolean add( Buff buff ) {
		return !down && super.add( buff );
	}

	@Override
	protected synchronized void onRemove() {
		//same as a downed ghoul
		if (down) {
			for (Buff buff : buffs()) {
				if (buff instanceof SacrificialFire.Marked){
					Buff.prolong(this, SacrificialFire.Marked.class, RISE+1);
				} else if (!buff.revivePersists) {
					buff.detach();
				}
			}
		} else {
			super.onRemove();
		}
	}

	private static final String COLLAPSED = "collapsed";
	private static final String DOWN = "down";
	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COLLAPSED, collapsed );
		bundle.put( DOWN, down );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		collapsed = bundle.getBoolean( COLLAPSED );
		down = rooted = bundle.getBoolean( DOWN );
		left = bundle.getInt( LEFT );
	}

	public static class SnowHeap extends Blob {

		private ArrayList<Snowman> snowmen = new ArrayList<>();

		@Override
		public boolean act() {
			spend( TICK );
			for (Snowman s : snowmen.toArray(new Snowman[0])){
				if (s.left > 0) s.left--;
				else            s.rise();
			}
			return true;
		}

		public void scatter( int cell ){
			//trampled or melted, either way it's the hero's kill
			for (Snowman s : snowmen.toArray(new Snowman[0])){
				if (s.pos == cell) s.die( Dungeon.hero );
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			for (Snowman s : snowmen){
				if (s.sprite == null || s.sprite.parent == null) GameScene.addSprite(s);
			}
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}

		private static final String SNOWMEN = "snowmen";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( SNOWMEN, snowmen );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			for (Bundlable s : bundle.getCollection( SNOWMEN )){
				snowmen.add((Snowman) s);
			}
		}
	}

	public static class SnowmanSprite extends MobSprite {

		private Animation collapse;
		private Animation heap;
		private Animation rise;
		private Animation thaw;

		public SnowmanSprite() {
			super();

			texture( Assets.Sprites.SNOWMAN );

			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 2, true );
			idle.frames( frames, 0, 0, 0, 1 );

			run = new Animation( 12, true );
			run.frames( frames, 2, 3, 4 );

			attack = new Animation( 12, false );
			attack.frames( frames, 5, 6, 7, 0 );

			collapse = new Animation( 12, false );
			collapse.frames( frames, 8, 9, 10, 11 );

			heap = new Animation( 4, true );
			heap.frames( frames, 12, 12, 12, 12, 12, 12, 12, 13 );

			rise = new Animation( 8, false );
			rise.frames( frames, 14, 15 );

			die = new Animation( 10, false );
			die.frames( frames, 16, 17, 18, 19, 20, 21, 22, 23 );

			thaw = new Animation( 10, false );
			thaw.frames( frames, 12, 20, 21, 22, 23 );

			play( idle );
		}

		@Override
		public void link( Char ch ) {
			super.link( ch );
			if (((Snowman)ch).down) play( heap );
		}

		@Override
		public void update() {
			if (ch != null && ch.isAlive()){
				boolean down = ((Snowman)ch).down;
				boolean piled = curAnim == collapse || curAnim == heap;
				if (down && !piled){
					hideEmo();
					play( collapse );
				} else if (!down && piled){
					play( rise );
				}
				//a heap isnt with the other mobs, so it minds the fog itself
				if (down) visible = Dungeon.level.heroFOV[ch.pos];
			}
			super.update();
		}

		@Override
		public synchronized void onComplete( Animation anim ) {
			super.onComplete( anim );
			if (anim == collapse)  play( heap );
			else if (anim == rise) idle();
		}

		@Override
		public void die() {
			if (curAnim == collapse || curAnim == heap) die = thaw;
			super.die();
		}

		@Override
		public int blood() {
			return 0xFFC4E4F2;
		}
	}
}
