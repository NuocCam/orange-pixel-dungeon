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

package com.shatteredpixel.shatteredpixeldungeon.mayhem.augments;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

public class Wildfire {

	private static void light( int cell, int turns ){
		//not on water, walls or loot, and a shopkeeper would run off with the stock
		if (Dungeon.level.water[cell] || Dungeon.level.solid[cell] || Dungeon.level.heaps.get( cell ) != null) return;
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof Shopkeeper && Dungeon.level.distance( mob.pos, cell ) <= 4) return;
		}
		GameScene.add( Blob.seed( cell, turns, Fire.class ) );
	}

	public static class KindledBlade extends Augment {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.WILDFIRE;
		}

		@Override
		public int value( int rank ) {
			return 5 + 5*rank;
		}

		@Override
		public int iconIndex() {
			return 13;
		}
	}

	public static class AshCloak extends Augment {

		{
			immunities.add( Burning.class );
		}

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.WILDFIRE;
		}

		@Override
		public int value( int rank ) {
			return 1 + rank;
		}

		@Override
		public int iconIndex() {
			return 88;
		}
	}

	public static class ChainReaction extends Augment {

		private float last = -1;
		private int blasts = 0;

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.WILDFIRE;
		}

		@Override
		public int value( int rank ) {
			return 10 + 10*rank;
		}

		@Override
		public boolean costly() {
			return true;
		}

		@Override
		public int iconIndex() {
			return 49;
		}

		public void blast( Mob dead ){
			//a blast that kills goes off again, all at the same moment
			if (last != Actor.now()){
				last = Actor.now();
				blasts = 0;
			}
			if (blasts >= 6) return;
			blasts++;

			int centre = dead.pos;
			int dmg = Math.round( dead.HT * value( rank ) / 100f );

			Firestorm storm = target.buff( Firestorm.class );
			if (storm != null && (dead.buff( Burning.class ) != null || Blob.volumeAt( centre, Fire.class ) > 0)){
				for (int ofs : PathFinder.NEIGHBOURS8) light( centre + ofs, storm.value( storm.rank ) );
			}

			if (Dungeon.level.heroFOV[centre]){
				CellEmitter.center( centre ).burst( BlastParticle.FACTORY, 12 );
				Sample.INSTANCE.play( Assets.Sounds.BLAST );
			}
			for (int ofs : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar( centre + ofs );
				if (ch == null || ch == dead || !ch.isAlive()) continue;
				//a shopkeeper would pack up and leave
				if (ch instanceof NPC && ch.alignment == Char.Alignment.NEUTRAL) continue;
				ch.damage( dmg, this );
				if (ch == Dungeon.hero && !ch.isAlive()){
					Dungeon.fail( ChainReaction.class );
					GLog.n( Messages.get( ChainReaction.class, "ondeath" ) );
				}
			}
		}
	}

	public static class Firestorm extends Augment {

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.WILDFIRE;
		}

		@Override
		public Class[] halves() {
			return new Class[]{ EmberTrail.class, ChainReaction.class };
		}

		@Override
		public int value( int rank ) {
			return 2 + 2*rank;
		}

		@Override
		public int iconIndex() {
			return 53;
		}
	}

	public static class EmberTrail extends Augment {

		{
			immunities.add( Burning.class );
		}

		//left in this room
		private int tiles = 0;

		@Override
		public int tier() {
			return RELIC;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.WILDFIRE;
		}

		@Override
		public int value( int rank ) {
			return 4 + 2*rank;
		}

		@Override
		public int iconIndex() {
			return 71;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			tiles = value( rank );
		}

		public static void step( Hero hero, int from ){
			EmberTrail trail = hero.buff( EmberTrail.class );
			if (trail == null || trail.tiles <= 0) return;
			trail.tiles--;
			light( from, 4 );
		}

		private static final String TILES = "tiles";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( TILES, tiles );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			tiles = bundle.getInt( TILES );
		}
	}

	//what a burning enemy leaves behind, a fire elemental on your side for 10 turns
	public static class Flame extends SummonElemental.InvisAlly {

		private int left = 10;

		//only one at a time
		public static void leave( int cell ){
			for (Mob mob : Dungeon.level.mobs){
				if (mob.buff( Flame.class ) != null) return;
			}
			if (!Dungeon.level.passable[cell]){
				for (int ofs : PathFinder.NEIGHBOURS8){
					if (Dungeon.level.passable[cell + ofs] && Actor.findChar( cell + ofs ) == null){
						cell += ofs;
						break;
					}
				}
			}

			Elemental flame = new Elemental.FireElemental();
			flame.setSummonedALly();
			flame.HP = flame.HT;
			flame.pos = cell;
			flame.state = flame.HUNTING;
			GameScene.add( flame );
			Buff.affect( flame, Flame.class );
		}

		@Override
		public boolean act() {
			if (left-- <= 0) target.die( null );
			else             spend( TICK );
			return true;
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			left = bundle.getInt( LEFT );
		}
	}
}
