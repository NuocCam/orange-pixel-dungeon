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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bonus;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class Unseen {

	public static class LongShadow extends Augment {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.UNSEEN;
		}

		@Override
		public int value( int rank ) {
			return 5 + 5*rank;
		}
	}

	public static class CutAndRun extends Augment {

		{
			//right after your turn, the hit which killed would end it straight away
			actPriority = HERO_PRIO - 1;
		}

		//times this room, and if one is still to come
		private int used = 0;
		private boolean owed = false;

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.UNSEEN;
		}

		@Override
		public int value( int rank ) {
			return rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			used = 0;
			owed = false;
		}

		public void kill(){
			if (owed || used >= 2) return;
			used++;
			owed = true;
			timeToNow();
		}

		@Override
		public boolean act() {
			if (owed){
				owed = false;
				Buff.prolong( target, Invisibility.class, value( rank ) );
				Sample.INSTANCE.play( Assets.Sounds.MELD );
			}
			diactivate();
			return true;
		}

		private static final String USED = "used";
		private static final String OWED = "owed";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( USED, used );
			bundle.put( OWED, owed );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			used = bundle.getInt( USED );
			owed = bundle.getBoolean( OWED );
		}
	}

	public static class ColdRead extends Augment {

		private int dodged = 0;

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.UNSEEN;
		}

		@Override
		public int value( int rank ) {
			return rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			dodged = 0;
		}

		//true if this attack on you misses for sure
		public boolean dodge(){
			if (dodged >= value( rank )) return false;
			dodged++;
			return true;
		}

		private static final String DODGED = "dodged";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( DODGED, dodged );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			dodged = bundle.getInt( DODGED );
		}
	}

	public static class Ricochet extends Augment {

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.UNSEEN;
		}

		@Override
		public int value( int rank ) {
			return 20 + 20*rank;
		}

		@Override
		public boolean usable( Hero hero ) {
			return hero.belongings.getItem( MissileWeapon.class ) != null
					|| hero.belongings.getItem( SpiritBow.class ) != null;
		}

		//damage is what the throw does to the first one. It jumps only once, this is no hit of yours
		public void jump( Char first, int damage, Item thrown ){
			Char body = MobPart.body( first );
			Mob next = null;
			for (Mob mob : Dungeon.level.mobs){
				if (mob != body && !(mob instanceof MobPart) && mob.alignment == Char.Alignment.ENEMY
						&& Dungeon.level.heroFOV[mob.pos] && Dungeon.level.distance( body.pos, mob.pos ) <= 3
						&& (next == null || Dungeon.level.trueDistance( body.pos, mob.pos )
								< Dungeon.level.trueDistance( body.pos, next.pos ))){
					next = mob;
				}
			}
			int dmg = Bonus.round( damage * value( rank ) / 100f );
			if (next == null || dmg <= 0) return;

			if (target.sprite != null && target.sprite.parent != null && next.sprite != null){
				((MissileSprite) target.sprite.parent.recycle( MissileSprite.class ))
						.reset( body.pos, next.sprite, thrown, null );
			}
			next.damage( dmg, this );
		}
	}

	public static class EchoStep extends Augment {

		//steps since the last one, and strikes this room
		private int steps = 0;
		private int strikes = 0;

		@Override
		public int tier() {
			return RELIC;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.UNSEEN;
		}

		@Override
		public int value( int rank ) {
			return 8 - rank;
		}

		@Override
		public void onEnter( Hero hero, Level level ) {
			steps = strikes = 0;
		}

		public static void step( Hero hero ){
			EchoStep echo = hero.buff( EchoStep.class );
			if (echo != null) echo.walked( hero );
		}

		private void walked( Hero hero ){
			if (++steps < value( rank )) return;
			steps = 0;
			if (strikes >= 3) return;

			ArrayList<Char> foes = new ArrayList<>();
			for (int ofs : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar( hero.pos + ofs );
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && !foes.contains( MobPart.body( ch ) )){
					foes.add( MobPart.body( ch ) );
				}
			}
			//nobody there doesnt use one up
			if (foes.isEmpty()) return;
			strikes++;

			Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );
			for (int ofs : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.heroFOV[hero.pos + ofs]) CellEmitter.get( hero.pos + ofs ).burst( Speck.factory( Speck.STAR ), 1 );
			}
			Invisibility.dispel();
			for (Char foe : foes){
				int dmg = Bonus.round( hero.damageRoll() * (1 + Bonus.damage( hero, foe )) / 2f ) - foe.drRoll();
				foe.damage( Math.max( 0, dmg ), this );
			}
		}

		private static final String STEPS = "steps";
		private static final String STRIKES = "strikes";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STEPS, steps );
			bundle.put( STRIKES, strikes );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			steps = bundle.getInt( STEPS );
			strikes = bundle.getInt( STRIKES );
		}
	}
}
