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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfSacrifice;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RoomLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DeepWater;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bonus;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//the augments without a set, they never add to a ladder
public class Lone {

	//something an augment hands you, at your feet if the bag is full
	private static void give( Hero hero, Item item ){
		if (item.collect( hero.belongings.backpack )){
			GLog.i( Messages.get( Hero.class, "you_now_have", item.name() ) );
		} else {
			Heap heap = Dungeon.level.drop( item, hero.pos );
			if (heap.sprite != null) heap.sprite.drop();
		}
	}

	public static class RunningStart extends Augment {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 1 + 2*rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			if (level instanceof RoomLevel && !((RoomLevel) level).cleared){
				Buff.prolong( hero, Haste.class, value( rank ) );
			}
		}
	}

	public static class Frostbite extends Augment {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 10 + 5*rank;
		}
	}

	public static class SecondGuess extends Augment {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 1 + rank;
		}

		@Override
		public void onPick( Hero hero ) {
			Buff.affect( hero, RoomTracker.class ).rerolls += value( rank );
		}
	}

	public static class PowderBag extends Augment {

		//fights won since the last bomb
		private int wins = 0;

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 5 - rank;
		}

		@Override
		public void onPick( Hero hero ) {
			give( hero, new Bomb() );
		}

		public void won( Hero hero ){
			if (++wins < value( rank )) return;
			wins = 0;
			give( hero, new Bomb() );
		}

		private static final String WINS = "wins";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( WINS, wins );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			wins = bundle.getInt( WINS );
		}
	}

	public static class WideSwing extends Augment {

		//your melee hits this room
		private int hits = 0;

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 5 + 15*rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			hits = 0;
		}

		//damage is what the hit does to its target. This is no hit of yours
		public void swing( Char enemy, int damage ){
			if (((Hero) target).belongings.attackingWeapon() instanceof MissileWeapon || ++hits % 3 != 0) return;
			int dmg = Bonus.round( damage * value( rank ) / 100f );
			if (dmg <= 0) return;

			ArrayList<Char> others = new ArrayList<>();
			for (int ofs : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar( target.pos + ofs );
				if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
				ch = MobPart.body( ch );
				if (ch != MobPart.body( enemy ) && !others.contains( ch )) others.add( ch );
			}
			for (Char other : others){
				//one of them may have blown up the next
				if (!other.isAlive()) continue;
				if (other.sprite != null && other.sprite.parent != null){
					other.sprite.emitter().burst( Speck.factory( Speck.STAR ), 3 );
				}
				other.damage( dmg, this );
			}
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
	}

	public static class CarefulReader extends Augment {

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 5 + 10*rank;
		}

		//called once for every scroll of yours which gets used up, it may come straight back
		public static void keep( Scroll scroll ){
			Hero hero = Dungeon.hero;
			CarefulReader reader = hero.buff( CarefulReader.class );
			//borrowed ones were never in the bag
			if (reader == null || scroll.isAnonymouse() || scroll instanceof ScrollOfUpgrade
					|| scroll instanceof ScrollOfEnchantment || scroll instanceof ScrollOfMetamorphosis
					|| scroll instanceof ScrollOfSacrifice
					|| Random.Int( 100 ) >= reader.value( reader.rank )) return;

			Scroll copy = Reflection.newInstance( scroll.getClass() );
			if (!copy.collect( hero.belongings.backpack )){
				Heap heap = Dungeon.level.drop( copy, hero.pos );
				if (heap.sprite != null) heap.sprite.drop();
			}
			GLog.p( Messages.get( CarefulReader.class, "kept" ) );
		}
	}

	public static class GrabBag extends Augment {

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int most() {
			return 1;
		}

		@Override
		public int value( int rank ) {
			return 2;
		}

		@Override
		public boolean usable( Hero hero ) {
			//it takes a place itself, and what is inside needs two
			return RoomTracker.augments( hero ).size() < 8;
		}

		@Override
		public void onPick( Hero hero ) {
			Buff.affect( hero, RoomTracker.class ).grab( value( rank ) );
		}
	}

	public static class Flawless extends Augment {

		//health lost in this room
		private int lost = 0;

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 5*rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			lost = 0;
		}

		public static void hurt( Hero hero, int health ){
			Flawless flawless = hero.buff( Flawless.class );
			if (flawless != null && health > 0) flawless.lost += health;
		}

		public void won( Hero hero ){
			if (lost * 100 > hero.HT * value( rank )) return;
			//neither deck has strength or upgrade in it
			give( hero, Generator.randomUsingDefaults( Random.Int( 2 ) == 0
					? Generator.Category.POTION : Generator.Category.SCROLL ) );
		}

		private static final String LOST = "lost";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LOST, lost );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			lost = bundle.getInt( LOST );
		}
	}

	public static class Overkill extends Augment {

		@Override
		public int tier() {
			return RELIC;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 25 + 25*rank;
		}

		//what it kills doesnt pass anything on, its no hit of yours
		public void spill( Mob dead, int damage ){
			Char body = MobPart.body( dead );
			Mob next = null;
			for (Mob mob : Dungeon.level.mobs){
				if (mob != body && !(mob instanceof MobPart) && mob.alignment == Char.Alignment.ENEMY && mob.isAlive()
						&& Dungeon.level.heroFOV[mob.pos] && Dungeon.level.distance( body.pos, mob.pos ) <= 3
						&& (next == null || Dungeon.level.trueDistance( body.pos, mob.pos )
								< Dungeon.level.trueDistance( body.pos, next.pos ))){
					next = mob;
				}
			}
			int dmg = Bonus.round( damage * value( rank ) / 100f );
			if (next == null || dmg <= 0) return;

			if (next.sprite != null && next.sprite.parent != null){
				next.sprite.emitter().burst( Speck.factory( Speck.STAR ), 6 );
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
			}
			next.damage( dmg, this );
		}
	}

	public static class BreathingRoom extends Augment.OnceARoom {

		@Override
		public int tier() {
			return RELIC;
		}

		@Override
		public AugmentSet set() {
			return null;
		}

		@Override
		public int value( int rank ) {
			return 1 + rank;
		}

		@Override
		public boolean act() {
			if (!used && target.isAlive() && Dungeon.level instanceof RoomLevel) push();
			spend( TICK );
			return true;
		}

		private void push(){
			ArrayList<Char> foes = new ArrayList<>();
			ArrayList<Ballistica> lines = new ArrayList<>();
			for (int ofs : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar( target.pos + ofs );
				if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
				ch = MobPart.body( ch );
				if (foes.contains( ch ) || ch.rooted || Char.hasProp( ch, Char.Property.BOSS )
						|| Char.hasProp( ch, Char.Property.IMMOVABLE )) continue;

				//straight on, away from you
				Ballistica line = new Ballistica( target.pos, ch.pos, Ballistica.STOP_TARGET );
				line = new Ballistica( line.collisionPos, line.path.get( line.path.size()-1 ), Ballistica.MAGIC_BOLT );
				//one with its back to something cant move, it doesnt count
				if (line.dist <= 0) continue;
				int next = line.path.get( 1 );
				if (Actor.findChar( next ) != null || DeepWater.blocks( ch, next )
						|| (Char.hasProp( ch, Char.Property.LARGE ) && !Dungeon.level.openSpace[next])) continue;

				foes.add( ch );
				lines.add( line );
			}
			if (foes.size() < 2) return;
			used = true;

			if (target.sprite != null && target.sprite.parent != null) WandOfBlastWave.BlastWave.blast( target.pos );
			Sample.INSTANCE.play( Assets.Sounds.BLAST );
			for (int i = 0; i < foes.size(); i++){
				WandOfBlastWave.throwChar( foes.get( i ), lines.get( i ), value( rank ), true, true, BreathingRoom.class, false );
			}
		}
	}
}
