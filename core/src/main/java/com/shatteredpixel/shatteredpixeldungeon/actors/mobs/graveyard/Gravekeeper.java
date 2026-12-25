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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.DeathMask;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vorpal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GravekeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RisenDeadSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Gravekeeper extends GraveMob {

	private static final int RAISE_WAIT = 16;
	private static final int FASTER_RAISE_WAIT = 12;
	private static final int GRAVE_WAIT = 7;

	private static final float STUN_TURNS = 8f;

	private int phase = 1;
	private int raiseLeft = RAISE_WAIT;
	private int graveLeft = GRAVE_WAIT;
	//marked now, opens a turn later
	private int[] markedGraves = new int[0];
	//until every candle in the hall burns
	private boolean guarded = true;
	private boolean blewOut = false;
	private boolean hitInDark = false;
	private boolean sawCandle = false;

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

	public boolean guarded(){
		return guarded;
	}

	public boolean sawCandle(){
		return sawCandle;
	}

	//called whenever a candle catches, from a tap, a beam, a bomb or anything else
	public static void onCandleLit(){
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof Gravekeeper)     ((Gravekeeper) mob).sawCandle = true;
			if (mob instanceof Gravekeeper && ((Gravekeeper) mob).guarded){
				Candlelight candles = Dungeon.level.candles();
				int dark = candles.cells().length - candles.litCells().size();
				if (dark == 0)  ((Gravekeeper) mob).strike();
				else            GLog.i(Messages.get(Gravekeeper.class, "candles_left", dark));
			}
		}
	}

	//all of the candles turn on him at once
	private void strike(){
		guarded = false;
		if (sprite != null && sprite.parent != null){
			for (int cell : candles().litCells()){
				sprite.parent.add(new Beam.LightRay(DungeonTilemap.raisedTileCenterToWorld(cell), sprite.center()));
			}
			sprite.flash();
			PixelScene.shake(2, 0.5f);
		}
		Sample.INSTANCE.play(Assets.Sounds.RAY);
		//the second time he's half ready for it
		float turns = blewOut ? STUN_TURNS/2 : STUN_TURNS;
		Buff.prolong(this, Vulnerable.class, turns);
		Buff.prolong(this, Exposed.class, turns);
		GLog.p(Messages.get(this, "struck"));
	}

	private boolean candleLit(){
		Candlelight candles = candles();
		//only candles, not torches, lanterns or the match
		return candles != null && candles.candleLit(pos);
	}

	@Override
	public int damageRoll() {
		if (guarded && candleLit()) return Random.NormalIntRange( 8, 11 );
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

		if (!candles.litCells().isEmpty()) sawCandle = true;
		//they could all be burning before he even shows up
		if (guarded && candles.allLit()) strike();

		Hero hero = Dungeon.hero;
		for (int cell : markedGraves){
			if (hero.pos == cell && hero.isAlive() && !hero.flying){
				Buff.prolong(hero, Roots.class, 3f);
				Statistics.qualifiedForBossChallengeBadge = false;
				Statistics.bossScores[1] -= 100;
				GLog.n(Messages.get(this, "trapped"));
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			}
		}
		markedGraves = new int[0];

		//stunned or frozen, he starts nothing new
		if (paralysed > 0) return;

		if (--raiseLeft <= 0){
			raise();
		}

		if (--graveLeft <= 0){
			graveLeft = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? GRAVE_WAIT - 2 : GRAVE_WAIT;
			//a cross, so walking straight on isn't enough
			ArrayList<Integer> cells = new ArrayList<>();
			cells.add(hero.pos);
			for (int n : PathFinder.NEIGHBOURS4){
				if (Dungeon.level.passable[hero.pos + n]) cells.add(hero.pos + n);
			}
			markedGraves = new int[cells.size()];
			for (int i = 0; i < markedGraves.length; i++){
				markedGraves[i] = cells.get(i);
				GameScene.targetedCell(markedGraves[i], 1f);
			}
			GLog.w(Messages.get(this, "grave_marked"));
		}
	}

	//the more he's hurt, the more of the dead come, and in more shapes
	private void raise(){
		int wait = phase == 1 ? RAISE_WAIT : FASTER_RAISE_WAIT;

		int alive = 0;
		for (Mob mob : Dungeon.level.mobs){
			//corrupted ones aren't his any more
			if (Char.hasProp(mob, Property.BOSS_MINION) && mob.alignment == Alignment.ENEMY) alive++;
		}
		if (alive >= phase) {
			raiseLeft = wait;
			return;
		}

		//they climb out beside the graves, never right next to the hero
		ArrayList<Integer> spots = new ArrayList<>();
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (Dungeon.level.map[i] != Terrain.REGION_DECO) continue;
			for (int n : PathFinder.NEIGHBOURS4){
				int cell = i + n;
				if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null
						&& Dungeon.level.distance(cell, Dungeon.hero.pos) > 2 && !spots.contains(cell)){
					spots.add(cell);
				}
			}
		}
		if (spots.isEmpty()) return;

		raiseLeft = wait;
		Mob dead;
		switch (Random.Int(phase)){
			case 0: default: dead = new RisenDead();    break;
			case 1:          dead = new RisenArcher();  break;
			case 2:          dead = new RisenMourner(); break;
		}
		dead.pos = Random.element(spots);
		GameScene.add(dead, 1);
		Dungeon.level.occupyCell(dead);
		if (dead.sprite != null) dead.sprite.emitter().burst(ShadowParticle.UP, 8);
		GLog.w(Messages.get(this, "raise"));
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!isInvulnerable(src.getClass()) && guarded){
			//hits that turn into bleeding get cut when they bleed instead
			if (!(src instanceof Char) || (((Char) src).buff(Sickle.HarvestBleedTracker.class) == null
					&& ((Char) src).buff(Vorpal.VorpalTracker.class) == null)){
				dmg = Math.round(dmg/5f);
			}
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

		//half health shakes him out of it, or a quarter if he's been struck twice
		Exposed stun = buff(Exposed.class);
		if (stun != null && HP <= HT*(blewOut ? 0.25f : 0.5f)){
			stun.detach();
		}

		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES) && !blewOut && HP*2 <= HT){
			blewOut = true;
			guarded = true;
			Candlelight candles = candles();
			if (candles != null && !candles.litCells().isEmpty()){
				for (int cell : candles.litCells()){
					candles.snuff(cell);
				}
				GLog.w(Messages.get(this, "candles_out"));
			}
		}

		//a big hit can skip a phase, and they never go back
		int reached = 1;
		if (HP*3 < HT)          reached = 3;
		else if (HP*3 <= HT*2)  reached = 2;
		if (reached <= phase) return;

		if (phase == 1) raiseLeft = Math.min(raiseLeft, FASTER_RAISE_WAIT);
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
			if (Char.hasProp(mob, Property.BOSS_MINION)){
				mob.die(null);
			}
		}
		Dungeon.level.unseal();

		Badges.validateBossSlain();
		Badges.validateGravekeeperSlain(hitInDark, sawCandle);
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.bossScores[1] += 2000;
		DragonWhistle.learnMove();

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
		if (beacon != null) {
			beacon.upgrade();
		}

		yell( Messages.get(this, "defeated") );
	}

	private static final String PHASE			= "phase";
	private static final String RAISE_LEFT		= "raise_left";
	private static final String GRAVE_LEFT		= "grave_left";
	private static final String MARKED_GRAVES	= "marked_graves";
	private static final String GUARDED			= "guarded";
	private static final String BLEW_OUT		= "blew_out";
	private static final String HIT_IN_DARK		= "hit_in_dark";
	private static final String SAW_CANDLE		= "saw_candle";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( RAISE_LEFT, raiseLeft );
		bundle.put( GRAVE_LEFT, graveLeft );
		bundle.put( MARKED_GRAVES, markedGraves );
		bundle.put( GUARDED, guarded );
		bundle.put( BLEW_OUT, blewOut );
		bundle.put( HIT_IN_DARK, hitInDark );
		bundle.put( SAW_CANDLE, sawCandle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		raiseLeft = bundle.getInt( RAISE_LEFT );
		graveLeft = bundle.getInt( GRAVE_LEFT );
		if (bundle.contains( MARKED_GRAVES )) markedGraves = bundle.getIntArray( MARKED_GRAVES );
		//saves from before 2.1.2
		guarded = !bundle.contains( GUARDED ) || bundle.getBoolean( GUARDED );
		blewOut = bundle.getBoolean( BLEW_OUT );
		hitInDark = bundle.getBoolean( HIT_IN_DARK );
		sawCandle = !bundle.contains( SAW_CANDLE ) || bundle.getBoolean( SAW_CANDLE );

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

	//stunned by the candles, damage wont shake him out of it early like it can with paralysis
	public static class Exposed extends FlavourBuff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )){
				target.paralysed++;
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			super.detach();
			if (target.paralysed > 0) target.paralysed--;
		}

		@Override
		public int icon() {
			return BuffIndicator.PARALYSIS;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (STUN_TURNS - visualcooldown()) / STUN_TURNS);
		}

		@Override
		public void fx(boolean on) {
			if (on){
				target.sprite.add(CharSprite.State.ILLUMINATED);
				target.sprite.add(CharSprite.State.PARALYSED);
			} else {
				target.sprite.remove(CharSprite.State.ILLUMINATED);
				if (target.paralysed <= 1) target.sprite.remove(CharSprite.State.PARALYSED);
			}
		}
	}

	//a body pulled out of its grave, frail and carrying a rusted sickle
	public static class RisenDead extends GraveMob {

		{
			spriteClass = RisenDeadSprite.class;
			properties.add(Property.INORGANIC);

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

	//a dead archer he has called back, weaker than one met in the halls
	public static class RisenArcher extends DeadArcher {

		{
			HP = HT = 16;

			EXP = 0;
			maxLvl = -2;
			lootChance = 0;

			state = HUNTING;

			properties.add(Property.BOSS_MINION);
		}
	}

	//veils the other dead
	public static class RisenMourner extends Mourner {

		{
			HP = HT = 20;

			EXP = 0;
			maxLvl = -2;
			lootChance = 0;

			state = HUNTING;

			properties.add(Property.BOSS_MINION);
		}
	}
}
