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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HailcallerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Hailcaller extends Shaman {

	public static final int WAIT = 3;

	{
		spriteClass = HailcallerSprite.class;
		properties.add(Property.ICY);
	}

	private int wait = 0;
	private int[] marked = null;
	private final ArrayList<IcicleFall.Icicle> icicles = new ArrayList<>();

	//so anti magic armor works on it
	public static class Hail{}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 14 );
	}

	@Override
	protected boolean act() {
		if (paralysed > 0 || buff(Silence.class) != null){
			if (marked != null){
				marked = null;
				wait = WAIT;
				IcicleFall.Icicle.melt( icicles );
			}
			return super.act();
		}

		if (marked != null){
			int[] cells = marked;
			marked = null;
			//one extra, this turn's tick comes off first
			wait = WAIT + 1;

			boolean seen = false;
			for (int cell : cells){
				if (Dungeon.level.heroFOV[cell]){
					IcicleFall.Icicle.drop( icicles, cell );
					seen = true;
				}
				Char ch = Actor.findChar( cell );
				if (ch == null || !ch.isAlive() || Char.hasProp( ch, Property.ICY )) continue;
				//one out of a soul jar knows its friends
				if (alignment == Alignment.ALLY && ch.alignment == alignment) continue;

				int dmg = Math.round(Random.NormalIntRange( 8, 16 ) * AscensionChallenge.statModifier(this));
				int burst = Bifrost.burst( ch, dmg );
				ch.damage( Bifrost.frost( ch, dmg ) + burst, new Hail() );
				if (!ch.isAlive() && ch == Dungeon.hero){
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "hail_kill" ) );
				}
			}
			IcicleFall.Icicle.melt( icicles );
			if (seen) Sample.INSTANCE.play( Assets.Sounds.SHATTER );
			spend( TICK );
			return true;
		}

		if (wait > 0) wait--;
		return super.act();
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos ) || buff(Silence.class) != null){
			return super.doAttack( enemy );
		}
		if (wait > 0){
			spend( TICK );
			return true;
		}
		if (sprite != null && (sprite.visible || enemy.sprite.visible)){
			sprite.zap( enemy.pos );
			return false;
		}
		mark( enemy.pos );
		return true;
	}

	@Override
	public void onZapComplete() {
		mark( enemy.pos );
		next();
	}

	private void mark( int target ){
		spend( TICK );
		Invisibility.dispel( this );

		ArrayList<Integer> around = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS8){
			if (Dungeon.level.insideMap(target + ofs) && !Dungeon.level.solid[target + ofs]){
				around.add(target + ofs);
			}
		}
		Random.shuffle(around);

		marked = new int[1 + Math.min(4, around.size())];
		marked[0] = target;
		for (int i = 1; i < marked.length; i++) marked[i] = around.get(i-1);

		for (int cell : marked){
			if (Dungeon.level.heroFOV[cell]) GameScene.targetedCell( cell, 1f );
			IcicleFall.Icicle.hang( icicles, cell, this );
		}
		if (Dungeon.level.heroFOV[target]){
			Dungeon.hero.interrupt();
			GLog.w( Messages.get( this, "hail" ) );
		}
	}

	@Override
	protected void debuff( Char enemy ) {
		//hailcallers don't hex anyone
	}

	private static final String HAIL_WAIT = "hail_wait";
	private static final String MARKED = "marked";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HAIL_WAIT, wait );
		if (marked != null) bundle.put( MARKED, marked );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		wait = bundle.getInt( HAIL_WAIT );
		if (bundle.contains( MARKED )) marked = bundle.getIntArray( MARKED );
	}
}
