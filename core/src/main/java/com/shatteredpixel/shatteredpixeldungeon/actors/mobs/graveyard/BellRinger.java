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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BellRingerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//once it has seen you it keeps ringing, and the sleeping dead get up and come to the bell
public class BellRinger extends GraveMob {

	public static final int RING_EVERY = 6;
	public static final int RADIUS = 8;

	{
		spriteClass = BellRingerSprite.class;

		HP = HT = 30;
		defenseSkill = 10;

		EXP = 6;
		maxLvl = 14;

		loot = Generator.Category.SCROLL;
		lootChance = 0.2f;
	}

	//turns until the next ring, counting starts once it has seen the hero
	private int ringIn = -1;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 13;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected boolean act() {
		if (ringIn < 0 && enemySeen && enemy == Dungeon.hero){
			//the first ring comes as soon as it spots you
			ringIn = 0;
		}
		if (ringIn >= 0 && alignment == Alignment.ENEMY && paralysed <= 0){
			if (ringIn == 0){
				ring();
				ringIn = RING_EVERY - 1;
			} else {
				ringIn--;
			}
		}
		return super.act();
	}

	private void ring(){
		int woken = 0;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob != this && mob.alignment == Alignment.ENEMY && mob.state == mob.SLEEPING
					&& Dungeon.level.distance( pos, mob.pos ) <= RADIUS){
				//to the bell, not to whoever it rang for
				mob.beckon( pos );
				woken++;
			}
		}
		if (sprite != null && Dungeon.level.heroFOV[pos]){
			sprite.centerEmitter().burst( Speck.factory( Speck.NOTE ), 3 );
		}
		if (Dungeon.level.distance( pos, Dungeon.hero.pos ) <= 2*RADIUS){
			Sample.INSTANCE.play( Assets.Sounds.ALERT, 0.5f, 1.3f );
			//a line only when it matters, it rings often
			if (woken > 0) GLog.w( Messages.get( this, "rings", woken ) );
		}
	}

	private static final String RING_IN = "ring_in";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RING_IN, ringIn );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ringIn = bundle.contains( RING_IN ) ? bundle.getInt( RING_IN ) : -1;
	}
}
