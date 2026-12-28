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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RoomLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DeepWater;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bonus;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class Anvil {

	//a hit on you has landed and your armor took some of it
	public static void struck( Hero hero, Char attacker, int blocked ){
		if (blocked <= 0 || !hero.isAlive() || !attacker.isAlive()) return;

		Backlash backlash = hero.buff( Backlash.class );
		if (backlash != null) backlash.blocked( attacker );

		if (AugmentSet.ANVIL.has( hero, 2 ) && Dungeon.level.adjacent( hero.pos, attacker.pos )){
			int dmg = Bonus.round( blocked * (AugmentSet.ANVIL.has( hero, 3 ) ? 0.35f : 0.2f) );
			if (dmg > 0) attacker.damage( dmg, AugmentSet.ANVIL );
		}
	}

	public static class StoneSkin extends Augment {

		//where you were a turn ago, and if you were there the turn before too
		private int cell = -1;
		private boolean still = false;

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.ANVIL;
		}

		@Override
		public int value( int rank ) {
			return 1 + rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			cell = -1;
			still = false;
		}

		@Override
		public boolean act() {
			still = target.pos == cell;
			cell = target.pos;
			spend( TICK );
			return true;
		}

		public boolean holds(){
			return still && target.pos == cell;
		}

		private static final String CELL = "cell";
		private static final String STILL = "still";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( CELL, cell );
			bundle.put( STILL, still );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			cell = bundle.getInt( CELL );
			still = bundle.getBoolean( STILL );
		}
	}

	public static class EmptyHands extends Augment {

		//your hits this room
		private int hits = 0;

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.ANVIL;
		}

		@Override
		public int value( int rank ) {
			return rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			hits = 0;
		}

		public boolean canThrow( Char enemy ){
			Thrown thrown = MobPart.body( enemy ).buff( Thrown.class );
			return !Char.hasProp( enemy, Char.Property.BOSS ) && (thrown == null || thrown.times < 2);
		}

		public void hit( Hero hero, Char enemy ){
			hits++;
			if ((hits % 4 != 0 && !RingOfForce.fightingUnarmed( hero )) || !canThrow( enemy )) return;

			//straight on, away from you
			Ballistica line = new Ballistica( hero.pos, enemy.pos, Ballistica.STOP_TARGET );
			line = new Ballistica( line.collisionPos, line.path.get( line.path.size()-1 ), Ballistica.MAGIC_BOLT );
			//nowhere to go, so this one doesnt count
			if (line.dist <= 0 || enemy.rooted) return;
			Buff.affect( MobPart.body( enemy ), Thrown.class ).times++;
			//no stun, a wall costs it 3-6
			WandOfBlastWave.throwChar( enemy, line, value( rank ), true, true, EmptyHands.class, false );
		}

		private static final String HITS = "hits";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( HITS, hits );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			hits = bundle.getInt( HITS );
		}

		//on the enemy, so it goes when it does
		public static class Thrown extends Buff {

			public int times = 0;

			private static final String TIMES = "times";

			@Override
			public void storeInBundle( Bundle bundle ) {
				super.storeInBundle( bundle );
				bundle.put( TIMES, times );
			}

			@Override
			public void restoreFromBundle( Bundle bundle ) {
				super.restoreFromBundle( bundle );
				times = bundle.getInt( TIMES );
			}
		}
	}

	public static class Backlash extends Augment {

		private int hits = 0;
		private int stuns = 0;

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.ANVIL;
		}

		@Override
		public int value( int rank ) {
			return 6 - rank;
		}

		//english wants 3rd, not 3th
		@Override
		public String desc( int rank ) {
			return value( rank ) == 3 ? Messages.get( this, "desc_3", value( rank ) ) : super.desc( rank );
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			hits = stuns = 0;
		}

		private void blocked( Char attacker ){
			if (stuns >= 3 || Char.hasProp( attacker, Char.Property.BOSS ) || ++hits < value( rank )) return;
			hits = 0;
			stuns++;
			Buff.prolong( attacker, Paralysis.class, 1f );
		}

		private static final String HITS = "hits";
		private static final String STUNS = "stuns";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( HITS, hits );
			bundle.put( STUNS, stuns );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			hits = bundle.getInt( HITS );
			stuns = bundle.getInt( STUNS );
		}
	}

	public static class GlassArmor extends Augment {

		private int blocked = 0;

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.ANVIL;
		}

		@Override
		public int value( int rank ) {
			return rank;
		}

		@Override
		public boolean costly() {
			return true;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			blocked = 0;
		}

		//takes the whole hit while it lasts
		public boolean block(){
			if (blocked >= value( rank )) return false;
			blocked++;
			return true;
		}

		private static final String BLOCKED = "blocked";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( BLOCKED, blocked );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			blocked = bundle.getInt( BLOCKED );
		}
	}

	public static class GravityWell extends Augment {

		//turns of fighting since the last pull, and pulls this room
		private int turns = 0;
		private int pulls = 0;

		@Override
		public int tier() {
			return RELIC;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.ANVIL;
		}

		@Override
		public int value( int rank ) {
			return 14 - 2*rank;
		}

		@Override
		public boolean costly() {
			return true;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			turns = pulls = 0;
		}

		@Override
		public boolean act() {
			if (pulls < 3 && target.isAlive() && Dungeon.level instanceof RoomLevel){
				boolean fight = false;
				ArrayList<Mob> near = new ArrayList<>();
				for (Mob mob : Dungeon.level.mobs){
					if (mob.alignment != Char.Alignment.ENEMY || mob.state != mob.HUNTING || !mob.isTargeting( target )) continue;
					fight = true;
					int away = Dungeon.level.distance( target.pos, mob.pos );
					if (away > 1 && away <= 4 && !mob.rooted && target.invisible == 0
							&& mob.fieldOfView != null && mob.fieldOfView[target.pos]
							&& !(mob instanceof MobPart) && !Char.hasProp( mob, Char.Property.BOSS )
							&& !Char.hasProp( mob, Char.Property.IMMOVABLE )){
						near.add( mob );
					}
				}
				if (fight && ++turns >= value( rank )){
					turns = 0;
					boolean pulled = false;
					for (Mob mob : near) pulled |= pull( mob );
					if (pulled){
						pulls++;
						Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
					}
				}
			}
			spend( TICK );
			return true;
		}

		private boolean pull( Mob mob ){
			int to = -1;
			for (int ofs : PathFinder.NEIGHBOURS8){
				int cell = target.pos + ofs;
				if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null && !DeepWater.blocks( mob, cell )
						&& (!Char.hasProp( mob, Char.Property.LARGE ) || Dungeon.level.openSpace[cell])
						&& (to == -1 || Dungeon.level.trueDistance( mob.pos, cell ) < Dungeon.level.trueDistance( mob.pos, to ))){
					to = cell;
				}
			}
			if (to == -1) return false;

			int from = mob.pos;
			if (Dungeon.level.map[from] == Terrain.OPEN_DOOR) Door.leave( from );
			if (mob.sprite != null) mob.sprite.move( from, to );
			mob.pos = to;
			if (Dungeon.level.heroFOV[from]) CellEmitter.get( from ).burst( Speck.factory( Speck.LIGHT ), 4 );
			Dungeon.level.occupyCell( mob );
			return true;
		}

		private static final String TURNS = "turns";
		private static final String PULLS = "pulls";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( TURNS, turns );
			bundle.put( PULLS, pulls );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			turns = bundle.getInt( TURNS );
			pulls = bundle.getInt( PULLS );
		}
	}
}
