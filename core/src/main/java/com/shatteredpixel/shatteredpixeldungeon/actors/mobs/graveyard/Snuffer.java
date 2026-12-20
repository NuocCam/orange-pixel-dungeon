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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnufferSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Snuffer extends GraveMob {

	private boolean backingOff = false;
	//after putting a candle out it hangs about for a while before going for the next
	private static final int SNUFF_REST = 20;
	private int snuffRest = 0;

	{
		spriteClass = SnufferSprite.class;

		HP = HT = 16;
		defenseSkill = 14;
		baseSpeed = 1.5f;

		EXP = 5;
		maxLvl = 11;

		loot = Random.oneOf(Generator.Category.RING, Generator.Category.ARTIFACT);
		lootChance = 0.03f;

		WANDERING = new Wandering();
		HUNTING = new Hunting();
	}

	@Override
	public float speed() {
		//ijiraqs read speed from one which isnt on a floor
		if (pos <= 0) return super.speed();
		//1.5 in the dark, 0.75 in light so the hero can walk away
		return inSoftLight() ? super.speed()*0.5f : super.speed();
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
		return super.drRoll() + Random.NormalIntRange(0, 3);
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		backingOff = true;
		return super.doAttack( enemy );
	}

	private int nearestCandle(){
		Candlelight candles = candles();
		if (candles == null || alignment != Alignment.ENEMY || buff(Amok.class) != null){
			return -1;
		}
		int best = -1;
		boolean mapped = false;
		for (int cell : candles.litCells()){
			//vigils are left alone
			if (candles.isVigil(cell)) continue;
			if (!mapped){
				PathFinder.buildDistanceMap(pos, Dungeon.level.passable);
				mapped = true;
			}
			if (PathFinder.distance[cell] != Integer.MAX_VALUE
					&& (best == -1 || PathFinder.distance[cell] < PathFinder.distance[best])){
				best = cell;
			}
		}
		return best;
	}

	protected void putOut( int candle ){
		candles().snuff(candle);
	}

	@Override
	protected boolean act() {
		if (snuffRest > 0) snuffRest--;
		return super.act();
	}

	private Boolean tendCandle(){
		//null if no candle can be put out or walked to, or it's still resting
		if (snuffRest > 0) return null;
		int candle = nearestCandle();
		if (candle == -1) return null;

		if (Dungeon.level.distance(pos, candle) <= 1){
			if (sprite instanceof SnufferSprite) ((SnufferSprite)sprite).snuff(candle);
			putOut(candle);
			snuffRest = SNUFF_REST;
			spend( TICK );
			return true;
		}

		int oldPos = pos;
		if (getCloser( candle )){
			spend( moveTime(1) );
			return moveSprite( oldPos, pos );
		}
		return null;
	}

	private class Wandering extends Mob.Wandering {
		@Override
		protected boolean continueWandering() {
			enemySeen = false;
			Boolean done = tendCandle();
			return done != null ? done : super.continueWandering();
		}
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			Boolean done = tendCandle();
			if (done != null) return done;

			if (backingOff){
				backingOff = false;
				if (enemyInFOV && Dungeon.level.adjacent(pos, enemy.pos)){
					int oldPos = pos;
					if (getFurther( enemy.pos )){
						spend( moveTime(1) );
						return moveSprite( oldPos, pos );
					}
				}
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.THEIF_MISC.count);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.THEIF_MISC.count++;
		return super.createLoot();
	}

	private static final String BACKING_OFF = "backing_off";
	private static final String SNUFF_REST_KEY = "snuff_rest";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(BACKING_OFF, backingOff);
		bundle.put(SNUFF_REST_KEY, snuffRest);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		backingOff = bundle.getBoolean(BACKING_OFF);
		snuffRest = bundle.getInt(SNUFF_REST_KEY);
	}
}
