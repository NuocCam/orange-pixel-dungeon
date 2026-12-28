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

package com.shatteredpixel.shatteredpixeldungeon.mayhem;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Anvil;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.BloodDebt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Lone;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.LongHunt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Unseen;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Wildfire;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.Arrays;

public abstract class Augment extends Buff {

	{
		revivePersists = true;
	}

	public static final int IRON	= 0;
	public static final int GOLD	= 1;
	public static final int RELIC	= 2;

	//iron, gold and relic, for names and card edges
	public static final int[] TIER_COLORS = { 0x9AA5AD, 0xFFC84A, 0xB55CFF };

	//offers save the index, so new ones only go on the end
	public static final Class[] ALL = {
			Wildfire.KindledBlade.class, Wildfire.AshCloak.class, Wildfire.ChainReaction.class,
			Wildfire.Firestorm.class, Wildfire.EmberTrail.class,
			BloodDebt.Bloodthirst.class, BloodDebt.BorrowedTime.class, BloodDebt.LastStand.class,
			BloodDebt.SecondWind.class, BloodDebt.GlassFang.class,
			LongHunt.OpenDoor.class, LongHunt.TrophyBelt.class, LongHunt.Bounty.class,
			LongHunt.Gladiator.class, LongHunt.CrownOfThorns.class,
			Anvil.StoneSkin.class, Anvil.EmptyHands.class, Anvil.Backlash.class,
			Anvil.GlassArmor.class, Anvil.GravityWell.class,
			Unseen.LongShadow.class, Unseen.CutAndRun.class, Unseen.ColdRead.class,
			Unseen.Ricochet.class, Unseen.EchoStep.class,
			Lone.RunningStart.class, Lone.Frostbite.class, Lone.SecondGuess.class, Lone.PowderBag.class,
			Lone.WideSwing.class, Lone.CarefulReader.class, Lone.GrabBag.class, Lone.Flawless.class,
			Lone.Overkill.class, Lone.BreathingRoom.class
	};

	//no art for the ones without a set yet, buff icons stand in. Goes once augments.png has rows 8 and 9
	private static final int[] STAND_INS = {
			BuffIndicator.HASTE, BuffIndicator.FROST, BuffIndicator.FORESIGHT, BuffIndicator.FIRE,
			BuffIndicator.DUEL_SPIN, BuffIndicator.MIND_VISION, BuffIndicator.AMULET, BuffIndicator.HEART,
			BuffIndicator.FURY, BuffIndicator.LEVITATION
	};

	public int rank = 1;

	public abstract int tier();

	public abstract AugmentSet set(); //null for the ones without one

	//the highest rank
	public int most(){
		return 3;
	}

	public Class[] halves(){
		return null; //only a duo needs some
	}

	public int value( int rank ){
		return 0; //the one number which grows with the rank
	}

	public Object[] numbers( int rank ){
		return new Object[]{ value( rank ) };
	}

	public String desc( int rank ){
		return Messages.get( this, "desc", numbers( rank ) );
	}

	public boolean costly(){
		return false;
	}

	//false while the hero has nothing it works with, so it isnt offered
	public boolean usable( Hero hero ){
		return true;
	}

	public String cost( int rank ){
		return costly() ? Messages.get( this, "cost" ) : null;
	}

	public void onPick( Hero hero ){
	}

	public void onLose( Hero hero ){
	}

	public void onEnter( Hero hero, Level level ){
		//level is the new room, before it is switched to
	}

	//the frame on the augment sheet, 8 to a row and a row for each set
	public int iconIndex(){
		int index = Arrays.asList( ALL ).indexOf( getClass() );
		//the ones without a set come after the sets, rows 8 and 9
		if (set() == null) return 64 + (index - 25)/5*8 + index % 5;
		return set().ordinal()*8 + index % 5;
	}

	public Image image(){
		if (set() == null) return new BuffIcon( STAND_INS[Arrays.asList( ALL ).indexOf( getClass() ) - 25], true );

		int frame = iconIndex();
		return new Image( Assets.Interfaces.AUGMENTS, frame % 8 * 16, frame / 8 * 16, 16, 16 );
	}

	//good for one time in every room
	public abstract static class OnceARoom extends Augment {

		//a new one starts working in the next room
		public boolean used = true;

		@Override
		public void onEnter( Hero hero, Level level ){
			used = false;
		}

		private static final String USED = "used";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( USED, used );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			used = bundle.getBoolean( USED );
		}
	}

	private static final String RANK = "rank";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RANK, rank );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		rank = bundle.getInt( RANK );
	}
}
