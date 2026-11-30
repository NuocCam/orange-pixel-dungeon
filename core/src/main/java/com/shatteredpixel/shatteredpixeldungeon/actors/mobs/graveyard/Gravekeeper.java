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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.DeathMask;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GravekeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SlasherSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Gravekeeper extends GraveMob {

	private static final int SNUFF_WAIT = 6;
	private static final int RAISE_WAIT = 16;
	private static final int FASTER_RAISE_WAIT = 12;
	private static final int GRAVE_WAIT = 7;

	private int phase = 1;
	private int snuffLeft = SNUFF_WAIT;
	private int raiseLeft = RAISE_WAIT;
	private int graveLeft = GRAVE_WAIT;
	//marked now, happens a turn later
	private int[] markedCandles = new int[0];
	private int markedGrave = -1;
	private boolean hitInDark = false;

	{
		spriteClass = GravekeeperSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 250 : 200;
		defenseSkill = 15;

		EXP = 20;

		properties.add(Property.BOSS);
	}

	public int phase(){
		return phase;
	}

	public boolean hitInDark(){
		return hitInDark;
	}

	private boolean candleLit(){
		Candlelight candles = candles();
		//only candles, not torches, lanterns or the match
		return candles != null && candles.candleLit(pos);
	}

	@Override
	public int damageRoll() {
		if (candleLit()) return Random.NormalIntRange( 8, 11 );
		else             return Random.NormalIntRange( 13, 21 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	@Override
	protected boolean act() {
		if (buff(Rites.class) == null){
			Buff.affect(this, Rites.class).start();
		}
		//he always knows where the hero is
		if (state == WANDERING) target = Dungeon.hero.pos;
		return super.act();
	}

	private void rite(){
		Candlelight candles = candles();
		if (candles == null) return;

		for (int cell : markedCandles){
			candles.snuff(cell);
		}
		markedCandles = new int[0];

		if (markedGrave != -1){
			Hero hero = Dungeon.hero;
			if (hero.pos == markedGrave && hero.isAlive() && !hero.flying){
				Buff.prolong(hero, Roots.class, 2f);
				Statistics.qualifiedForBossChallengeBadge = false;
				Statistics.bossScores[1] -= 100;
				GLog.n(Messages.get(this, "trapped"));
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			}
			markedGrave = -1;
		}

		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES) && HP < HT && !candleLit()){
			int heal = Math.min(2, HT - HP);
			HP += heal;
			if (sprite != null) {
				sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
			LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
			if (lock != null) lock.removeTime(heal);
		}

		//stunned or frozen, he starts nothing new
		if (paralysed > 0) return;

		if (--snuffLeft <= 0){
			snuffLeft = SNUFF_WAIT;

			ArrayList<Integer> lit = candles.litCells();
			int wanted = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 2 : 1;
			markedCandles = new int[Math.min(wanted, lit.size())];
			for (int i = 0; i < markedCandles.length; i++){
				markedCandles[i] = lit.remove(Random.Int(lit.size()));
				GameScene.targetedCell(markedCandles[i], 1f);
			}
			if (markedCandles.length > 0){
				GLog.w(Messages.get(this, "candle_marked"));
			}
		}

		if (--raiseLeft <= 0){
			raise();
		}

		if (phase == 3 && --graveLeft <= 0){
			graveLeft = GRAVE_WAIT;
			markedGrave = Dungeon.hero.pos;
			GameScene.targetedCell(markedGrave, 1f);
			GLog.w(Messages.get(this, "grave_marked"));
		}
	}

	private void raise(){
		int wait = phase == 1 ? RAISE_WAIT : FASTER_RAISE_WAIT;

		int alive = 0;
		for (Mob mob : Dungeon.level.mobs){
			//corrupted ones aren't his any more
			if (mob instanceof RisenDead && mob.alignment == Alignment.ENEMY) alive++;
		}
		if (alive >= (phase == 1 ? 1 : 2)) {
			raiseLeft = wait;
			return;
		}

		ArrayList<Integer> spots = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			if (Dungeon.level.passable[pos+i] && Actor.findChar(pos+i) == null){
				spots.add(pos+i);
			}
		}
		if (spots.isEmpty()) return;

		raiseLeft = wait;
		RisenDead dead = new RisenDead();
		dead.pos = Random.element(spots);
		GameScene.add(dead, 1);
		Dungeon.level.occupyCell(dead);
		GLog.w(Messages.get(this, "raise"));
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!isInvulnerable(src.getClass()) && !candleLit()){
			//1/4 damage outside candlelight
			dmg = Math.round(dmg/4f);
			if (dmg > 0 && !isImmune(src.getClass())) hitInDark = true;
		}

		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}

		int before = HP;
		super.damage( dmg, src );

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass())){
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(2*(before - HP)/3f);
			else                                                    lock.addTime(before - HP);
		}

		if (!isAlive()) return;

		//a big hit can skip a phase, and they never go back
		int reached = 1;
		if (HP*3 < HT)          reached = 3;
		else if (HP*3 <= HT*2)  reached = 2;
		if (reached <= phase) return;

		if (phase == 1){
			Candlelight candles = candles();
			if (candles != null){
				for (int cell : candles.litCells()){
					candles.snuff(cell);
				}
			}
			markedCandles = new int[0];
			raiseLeft = Math.min(raiseLeft, FASTER_RAISE_WAIT);
			GLog.w(Messages.get(this, "candles_out"));
		}
		phase = reached;
		if (phase == 3) BossHealthBar.bleed(true);
	}

	@Override
	public void notice() {
		if (sprite != null) super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
		}
	}

	@Override
	public void die( Object cause ) {

		if (Dungeon.hero.subClass == HeroSubClass.NONE) {
			Dungeon.level.drop( new DeathMask(), pos ).sprite.drop();
		}

		GameScene.bossSlain();
		super.die( cause );

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof RisenDead){
				mob.die(null);
			}
		}
		Dungeon.level.unseal();

		Badges.validateBossSlain();
		Badges.validateGravekeeperSlain(hitInDark);
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.bossScores[1] += 2000;

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
		if (beacon != null) {
			beacon.upgrade();
		}

		yell( Messages.get(this, "defeated") );
	}

	private static final String PHASE			= "phase";
	private static final String SNUFF_LEFT		= "snuff_left";
	private static final String RAISE_LEFT		= "raise_left";
	private static final String GRAVE_LEFT		= "grave_left";
	private static final String MARKED_CANDLES	= "marked_candles";
	private static final String MARKED_GRAVE	= "marked_grave";
	private static final String HIT_IN_DARK		= "hit_in_dark";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( SNUFF_LEFT, snuffLeft );
		bundle.put( RAISE_LEFT, raiseLeft );
		bundle.put( GRAVE_LEFT, graveLeft );
		bundle.put( MARKED_CANDLES, markedCandles );
		bundle.put( MARKED_GRAVE, markedGrave );
		bundle.put( HIT_IN_DARK, hitInDark );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		snuffLeft = bundle.getInt( SNUFF_LEFT );
		raiseLeft = bundle.getInt( RAISE_LEFT );
		graveLeft = bundle.getInt( GRAVE_LEFT );
		markedCandles = bundle.getIntArray( MARKED_CANDLES );
		markedGrave = bundle.getInt( MARKED_GRAVE );
		hitInDark = bundle.getBoolean( HIT_IN_DARK );

		BossHealthBar.assignBoss(this);
		if (phase == 3) BossHealthBar.bleed(true);
	}

	public static class Rites extends Buff {

		public void start(){
			spend(TICK);
		}

		@Override
		public boolean act() {
			//game turns, after the hero, so warnings can be dodged
			((Gravekeeper)target).rite();
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.NONE;
		}
	}

	public static class RisenDead extends GraveMob {

		{
			spriteClass = SlasherSprite.class;
			properties.add(Property.INORGANIC);

			//much frailer than a slasher
			HP = HT = 12;
			defenseSkill = 10;

			//no xp or drops
			EXP = 0;
			maxLvl = -2;

			state = HUNTING;

			properties.add(Property.BOSS_MINION);
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 2, 8 );
		}

		@Override
		public int attackSkill( Char target ) {
			return 12;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 5);
		}
	}
}
