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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GoldThiefSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//a rare prison thief. It goes for your gold, and drops it again as you hit it
public class GoldThief extends Mob {

	//what's still on it, and what it first took
	private int carried;
	private int stolen;

	{
		spriteClass = GoldThiefSprite.class;

		HP = HT = 20;
		defenseSkill = 12;

		EXP = 5;
		maxLvl = 11;

		WANDERING = new Wandering();
		FLEEING = new Fleeing();

		properties.add(Property.UNDEAD);
	}

	public int carried(){
		return carried;
	}

	@Override
	public float speed() {
		if (carried > 0) return (5*super.speed())/6;
		else return super.speed();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 10 );
	}

	@Override
	public float attackDelay() {
		return super.attackDelay()*0.5f;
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
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );

		//only ever robs you the once
		if (alignment == Alignment.ENEMY && stolen == 0 && enemy instanceof Hero && Dungeon.gold > 0) {
			stolen = Math.min( Dungeon.gold, new Gold().random().quantity() );
			carried = stolen;
			Dungeon.gold -= stolen;

			enemy.sprite.showStatusWithIcon( CharSprite.NEGATIVE, Integer.toString(stolen), FloatingText.GOLD );
			GLog.w( Messages.get(this, "stole", stolen) );
			state = FLEEING;
		}

		return damage;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		if (state == FLEEING && carried > 0) {
			//a quarter of the haul, rounded up so four hits empty it
			dropCarried( Math.min( carried, (stolen + 3)/4 ) );
		}
		return super.defenseProc(enemy, damage);
	}

	private void dropCarried( int amount ){
		carried -= amount;
		//picking it back up counts it agian
		Statistics.goldCollected -= amount;
		Dungeon.level.drop( new Gold(amount), pos ).sprite.drop();
	}

	@Override
	public void rollToDropLoot() {
		if (carried > 0) dropCarried( carried );
		//its own bonus, half of an ordinary pile
		Dungeon.level.drop( new Gold( new Gold().random().quantity()/2 ), pos ).sprite.drop();
		super.rollToDropLoot();
	}

	@Override
	public String description() {
		String desc = super.description();

		if (carried > 0) {
			desc += "\n\n" + Messages.get(this, "carries", carried);
		}

		return desc;
	}

	private static final String CARRIED = "carried";
	private static final String STOLEN = "stolen";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CARRIED, carried );
		bundle.put( STOLEN, stolen );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		carried = bundle.getInt( CARRIED );
		stolen = bundle.getInt( STOLEN );
	}

	private class Wandering extends Mob.Wandering {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			super.act(enemyInFOV, justAlerted);

			//with a full purse it runs, it doesn't fight
			if (state == HUNTING && carried > 0){
				state = FLEEING;
			}

			return true;
		}
	}

	private class Fleeing extends Mob.Fleeing {
		@Override
		protected void escaped() {
			if (carried > 0
					&& !Dungeon.level.heroFOV[pos]
					&& Dungeon.level.distance(Dungeon.hero.pos, pos) >= 6) {

				GLog.n( Messages.get(GoldThief.class, "escapes", carried) );
				state = WANDERING;
				//neutral first, or leaving would count as a kill
				alignment = Alignment.NEUTRAL;
				destroy();
				if (sprite != null) sprite.killAndErase();

			} else {
				state = WANDERING;
			}
		}
	}
}
