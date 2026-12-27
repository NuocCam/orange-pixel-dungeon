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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.ProvingPitLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class LongHunt {

	private static boolean champion( Level level ){
		//one champion even with the crown and the gladiator, both counters go down
		ArrayList<Mob> foes = new ArrayList<>();
		for (Mob mob : level.mobs){
			if (!mob.buffs( ChampionEnemy.class ).isEmpty()) return true;
			if (mob.alignment == Char.Alignment.ENEMY && ProvingPitLevel.canLead( mob )) foes.add( mob );
		}
		if (foes.isEmpty()) return false;
		ChampionEnemy.makeChampion( Random.element( foes ) );
		return true;
	}

	public static class OpenDoor extends Augment.OnceARoom {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.LONG_HUNT;
		}

		@Override
		public int value( int rank ) {
			return rank;
		}

		@Override
		public int iconIndex() {
			return 22;
		}
	}

	public static class TrophyBelt extends Augment {

		@Override
		public int tier() {
			return IRON;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.LONG_HUNT;
		}

		//the most it gives
		@Override
		public int value( int rank ) {
			return 4 + 4*rank;
		}

		@Override
		public int iconIndex() {
			return 10;
		}
	}

	//does its thing in the next two battle rooms of a region
	public abstract static class TwiceARegion extends Augment {

		public int left = 2;

		@Override
		public void onEnter( Hero hero, Level level ) {
			if (Dungeon.room % 10 == 1) left = 2;
			if (RoomRun.type == RoomRun.BATTLE && left > 0 && mark( level )) left--;
		}

		//false if the room has nobody for it
		protected abstract boolean mark( Level level );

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

	public static class Bounty extends TwiceARegion {

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.LONG_HUNT;
		}

		//each rank has its own text, with no numbers
		@Override
		public Object[] numbers( int rank ) {
			return new Object[0];
		}

		@Override
		public String desc( int rank ) {
			return Messages.get( this, "desc_" + rank );
		}

		@Override
		public int iconIndex() {
			return 77;
		}

		@Override
		protected boolean mark( Level level ) {
			ArrayList<Mob> foes = new ArrayList<>();
			for (Mob mob : level.mobs){
				//canLead as it turns champion if it gets away
				if (mob.alignment == Char.Alignment.ENEMY && ProvingPitLevel.canLead( mob )
						&& mob.EXP > 0 && mob.maxLvl >= 0
						&& mob.buffs( ChampionEnemy.class ).isEmpty()
						&& !Char.hasProp( mob, Char.Property.BOSS ) && !Char.hasProp( mob, Char.Property.MINIBOSS )){
					foes.add( mob );
				}
			}
			if (foes.isEmpty()) return false;
			Buff.affect( Random.element( foes ), Mark.class );
			GLog.p( Messages.get( Bounty.class, "marked" ) );
			return true;
		}

		@Override
		public void onLose( Hero hero ) {
			for (Mob mob : Dungeon.level.mobs){
				//a spent mark stays, it says that one pays nothing
				Mark mark = mob.buff( Mark.class );
				if (mark != null && mark.left > 0) mark.detach();
			}
		}

		public static class Mark extends Buff {

			public int left = 40;

			@Override
			public boolean act() {
				if (left <= 0){
					diactivate();
					return true;
				}
				if (--left <= 0){
					Mob mob = (Mob) target;
					diactivate();
					if (mob.isAlive()){
						Buff.affect( mob, ChampionForm.KINDS[Random.Int( ChampionForm.KINDS.length )] );
						mob.beckon( Dungeon.hero.pos );
						GLog.w( Messages.get( this, "escaped" ) );
					}
					return true;
				}
				spend( TICK );
				return true;
			}

			public static void claim( Mob mob ){
				Mark mark = mob.buff( Mark.class );
				Bounty bounty = Dungeon.hero.buff( Bounty.class );
				if (mark == null || mark.left <= 0 || bounty == null) return;

				ArrayList<Item> pay = new ArrayList<>();
				pay.add( Generator.random( Generator.Category.POTION ) );
				if (bounty.rank > 1) pay.add( Generator.random( Generator.Category.SCROLL ) );
				if (bounty.rank > 2) pay.add( new Gold( 50 ) );
				for (Item item : pay){
					Heap heap = Dungeon.level.drop( item, mob.pos );
					if (heap.sprite != null) heap.sprite.drop();
				}
				GLog.p( Messages.get( mark, "claimed" ) );
			}

			@Override
			public int icon() {
				return left > 0 ? BuffIndicator.CHALLENGE : BuffIndicator.NONE;
			}

			@Override
			public void tintIcon( Image icon ) {
				icon.hardlight( 2f, 1.7f, 0.2f );
			}

			@Override
			public String iconTextDisplay() {
				return Integer.toString( left );
			}

			@Override
			public String desc() {
				return Messages.get( this, "desc", left );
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

	public static class Gladiator extends TwiceARegion {

		//max health from the champions so far
		public int health = 0;

		@Override
		public int tier() {
			return GOLD;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.LONG_HUNT;
		}

		@Override
		public int value( int rank ) {
			return rank;
		}

		@Override
		public int iconIndex() {
			return 16;
		}

		@Override
		protected boolean mark( Level level ) {
			return champion( level );
		}

		private static final String HEALTH = "health";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( HEALTH, health );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			health = bundle.getInt( HEALTH );
		}
	}

	public static class CrownOfThorns extends TwiceARegion {

		@Override
		public int tier() {
			return RELIC;
		}

		@Override
		public AugmentSet set() {
			return AugmentSet.LONG_HUNT;
		}

		@Override
		public int value( int rank ) {
			return 25 + 25*rank;
		}

		@Override
		public boolean costly() {
			return true;
		}

		@Override
		public int iconIndex() {
			return 111;
		}

		@Override
		public void onPick( Hero hero ) {
			if (rank > 1) return;
			hero.STR++;
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, "1", FloatingText.STRENGTH );
		}

		@Override
		public void onLose( Hero hero ) {
			hero.STR--;
		}

		@Override
		protected boolean mark( Level level ) {
			return champion( level );
		}
	}
}
