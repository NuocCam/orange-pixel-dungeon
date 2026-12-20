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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.levels.HiddenLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMayhemPick;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMayhemWin;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;
import com.watabou.utils.Callback;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//keeps the run of mayhem descent: the ten floors, the augment picks and the win.
//It also holds the enemy factor, which AscensionChallenge.statModifier hands out
public class MayhemTracker extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	//deepest floor of the main dungeon seen, and the one we are on now
	private int deepest = 0;
	private int lastDepth = 0;
	//picks that have not been made yet, and how many were made
	public int pending = 0;
	public int picks = 0;
	//rerolls of the offers taken this run, the first one is free
	public int rerolls = 0;
	public static final int REROLL_STEP = 50;
	//the boss of floor 5 has been paid for, and the boss of floor 10 is dead
	private boolean bossPaid = false;
	public boolean won = false;
	//hidden floors already entered, one bit for each depth
	private int hiddenSeen = 0;

	//floors where you get a pick on arriving
	private static boolean pickFloor( int depth ){
		return depth == 3 || depth == 5 || depth == 7 || depth == 9;
	}

	@Override
	public boolean attachTo( Char target ) {
		dirty();
		return super.attachTo( target );
	}

	@Override
	public boolean act() {
		Hero hero = (Hero) target;

		int depth = Dungeon.depth;
		if (Dungeon.branch == 0 && depth != lastDepth){
			lastDepth = depth;
			//floors can get skipped by falling, so count every one we passed
			for (int d = deepest + 1; d <= depth; d++){
				if (pickFloor( d )) pending++;
			}
			//going up and down the stairs must not give the arrival effects again
			boolean deeper = depth > deepest;
			if (deeper) deepest = depth;
			if (deeper){
				for (MayhemAugment a : augments( hero )){
					a.onArrive( hero );
				}
			}
		}

		if (Dungeon.branch == HiddenLevel.BRANCH && (hiddenSeen & 1 << depth) == 0){
			hiddenSeen |= 1 << depth;
			if (hero.buff( MayhemAugment.WanderersToll.class ) != null) pending++;
		}

		//one window at a time, the others wait until it is gone
		if ((won || pending > 0) && ShatteredPixelDungeon.scene() instanceof GameScene){
			//windows and the seeded roll belong on the render thread, and by then another
			//turn may already have queued one, so look again before building anything
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (!(ShatteredPixelDungeon.scene() instanceof GameScene) || GameScene.showingWindow()) return;
					if (won) GameScene.show( new WndMayhemWin() );
					else if (pending > 0) GameScene.show( new WndMayhemPick( MayhemTracker.this ) );
				}
			});
		}

		spend( TICK );
		return true;
	}

	//all the augments the hero has taken
	public static ArrayList<MayhemAugment> augments( Hero hero ){
		ArrayList<MayhemAugment> result = new ArrayList<>();
		for (Class c : MayhemAugment.ALL){
			MayhemAugment a = (MayhemAugment) hero.buff( c );
			if (a != null) result.add( a );
		}
		return result;
	}

	public boolean owns( int index ){
		return target.buff( MayhemAugment.ALL[index] ) != null;
	}

	//three different augments, none taken yet, the third is sometimes a duo or a rare one. The same seed, number of
	//picks and number of rerolls always gives the same three, so saving and loading can't be used to reroll
	public static int[] offers( boolean[] owned, int picks, int rerolls ){
		ArrayList<Integer> pool = new ArrayList<>();
		ArrayList<Integer> rares = new ArrayList<>();
		ArrayList<Integer> duos = new ArrayList<>();
		for (int i = 0; i < owned.length; i++){
			if (owned[i]) continue;
			if (MayhemAugment.isDuo( i ))       duos.add( i );
			else if (MayhemAugment.isRare( i )) rares.add( i );
			else                                pool.add( i );
		}

		int[] result = new int[Math.min( 3, pool.size() )];
		//its own little generator, so this can run on any thread without touching the shared one
		//seedForDepth pushes onto the shared generator stack, which the game thread could be drawing from
		long state = Dungeon.seed * 31L + Dungeon.depth * 1000003L + 7919L * picks + 104729L * rerolls;
		for (int i = 0; i < result.length; i++){
			//a few xorshift rounds from a mixed start, a zero start would never move
			state = state * 6364136223846793005L + 1442695040888963407L;
			for (int round = 0; round < 3; round++){
				state ^= state << 13;
				state ^= state >>> 7;
				state ^= state << 17;
			}
			//the last slot is a duo half the time once you can have one, else a rare 1 in 5
			ArrayList<Integer> from = pool;
			if (i == 2 && !duos.isEmpty() && (state >>> 24) % 2 == 0)        from = duos;
			else if (i == 2 && !rares.isEmpty() && (state >>> 20) % 5 == 0) from = rares;
			result[i] = from.remove( (int) ((state >>> 33) % from.size()) );
		}
		return result;
	}

	public int[] offers(){
		boolean[] owned = new boolean[MayhemAugment.ALL.length];
		for (int i = 0; i < owned.length; i++){
			//one you cant pay for is left out, the floor of 10 would make it nearly free
			MayhemAugment augment = (MayhemAugment) Reflection.newInstance( MayhemAugment.ALL[i] );
			owned[i] = owns( i ) || MayhemAugment.retired( i ) || (augment.hpCost() > 0 && ((Hero) target).HT - augment.hpCost() < 10)
					|| (augment instanceof MayhemAugment.WanderersToll && !HiddenLevel.anyAhead( Dungeon.depth ))
					|| (MayhemAugment.isDuo( i ) && !hasHalves( i ))
					|| (augment instanceof MayhemAugment.WyrmTithe && !MayhemAugment.WyrmTithe.dragonAround());
		}
		return offers( owned, picks, rerolls );
	}

	private boolean hasHalves( int index ){
		for (Class half : MayhemAugment.halvesOf( index )){
			if (target.buff( half ) == null) return false;
		}
		return true;
	}

	public int rerollCost(){
		return REROLL_STEP * rerolls;
	}

	public boolean canReroll(){
		return Dungeon.gold >= rerollCost();
	}

	//new offers for the same pick. Seeded by the count, so it costs the same after a reload
	public void reroll(){
		if (pending <= 0 || !canReroll()) return;
		Dungeon.gold -= rerollCost();
		Item.updateQuickslot();
		rerolls++;
	}

	public void pick( int index ){
		if (pending <= 0 || owns( index )) return;

		pending--;
		picks++;
		MayhemAugment augment = (MayhemAugment) Buff.affect( target, MayhemAugment.ALL[index] );
		dirty();
		augment.onPick( (Hero) target );
		GLog.p( Messages.get( this, "picked", augment.name() ) );
		BuffIndicator.refreshHero();
	}

	//called by every boss when it dies, nothing in here may touch the screen
	public static void bossSlain(){
		if (Dungeon.hero == null || Dungeon.branch != 0) return;
		MayhemTracker tracker = Dungeon.hero.buff( MayhemTracker.class );
		if (tracker == null) return;

		if (Dungeon.depth == 5 && !tracker.bossPaid){
			//no subclass in a ten floor run otherwise, the mask only comes from the last boss
			tracker.bossPaid = true;
			tracker.pending++;
			Heap heap = Dungeon.level.drop( new TengusMask(), Dungeon.hero.pos );
			if (heap.sprite != null) heap.sprite.drop();
		} else if (Dungeon.depth == 10){
			tracker.won = true;
		}
	}

	//the best run so far, shown in the mode list. 11 means it was won
	public static void record( boolean win ){
		int floor = win ? 11 : Math.min( Statistics.deepestFloor, 10 );
		if (floor > SPDSettings.mayhemBest()) SPDSettings.mayhemBest( floor );

		if (win){
			int turns = (int) (Statistics.duration + Actor.now());
			int best = SPDSettings.mayhemBestTurns();
			if (best == 0 || turns < best) SPDSettings.mayhemBestTurns( turns );
		}
	}

	// **** stat factors ****

	//the current floor the numbers were worked out for. Worked out again when it changes
	//or an augment is taken, so each call is a single compare
	private static int factorDepth = Integer.MIN_VALUE;
	private static float enemyFactor = 1f;
	private static float heroFactor = 1f;
	private static float allyFactor = 1f;

	private static void dirty(){
		factorDepth = Integer.MIN_VALUE;
	}

	private static void work(){
		factorDepth = Dungeon.depth;

		float cost = 0f;
		heroFactor = 1f;
		allyFactor = 1f;
		if (Dungeon.hero != null){
			for (MayhemAugment a : augments( Dungeon.hero )){
				cost += a.enemyCost();
				heroFactor *= a.heroFactor();
				allyFactor = Math.max( allyFactor, a.allyFactor() );
			}
		}
		//bosses too, 1.20 on floor 5 and 1.30 on floor 10
		enemyFactor = 1.10f + 0.02f * Dungeon.depth + cost;
	}

	public static float statModifier( Char ch ){
		if (factorDepth != Dungeon.depth) work();

		if (ch instanceof Hero) return heroFactor;
		if (ch.alignment == Char.Alignment.ALLY) return allyFactor;
		if (ch.alignment != Char.Alignment.ENEMY) return 1f;
		return enemyFactor;
	}

	// **** the buff itself ****

	@Override
	public int icon() {
		return BuffIndicator.CHALLENGE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 2f, 1.1f, 0.4f );
	}

	@Override
	public String iconTextDisplay() {
		return pending > 0 ? Integer.toString( pending ) : "";
	}

	@Override
	public String desc() {
		String list = "";
		for (MayhemAugment a : augments( (Hero) target )){
			list += "\n_" + a.name() + "_: " + a.desc();
		}
		if (list.isEmpty()) list = "\n" + Messages.get( this, "none" );
		return Messages.get( this, "desc", list );
	}

	private static final String DEEPEST = "deepest";
	private static final String LAST_DEPTH = "last_depth";
	private static final String PENDING = "pending";
	private static final String PICKS = "picks";
	private static final String REROLLS = "rerolls";
	private static final String BOSS_PAID = "boss_paid";
	private static final String WON = "won";
	private static final String HIDDEN_SEEN = "hidden_seen";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DEEPEST, deepest );
		bundle.put( LAST_DEPTH, lastDepth );
		bundle.put( PENDING, pending );
		bundle.put( PICKS, picks );
		bundle.put( REROLLS, rerolls );
		bundle.put( BOSS_PAID, bossPaid );
		bundle.put( WON, won );
		bundle.put( HIDDEN_SEEN, hiddenSeen );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		deepest = bundle.getInt( DEEPEST );
		lastDepth = bundle.getInt( LAST_DEPTH );
		pending = bundle.getInt( PENDING );
		picks = bundle.getInt( PICKS );
		rerolls = bundle.getInt( REROLLS );
		bossPaid = bundle.getBoolean( BOSS_PAID );
		won = bundle.getBoolean( WON );
		hiddenSeen = bundle.getInt( HIDDEN_SEEN );
		dirty();
	}

}
