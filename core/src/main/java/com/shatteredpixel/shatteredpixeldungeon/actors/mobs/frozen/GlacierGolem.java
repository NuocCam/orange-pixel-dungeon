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
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GlacierGolemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class GlacierGolem extends DM200 {

	public static final int EVERY = 6;

	{
		spriteClass = GlacierGolemSprite.class;
		properties.add(Property.ICY);
		HUNTING = new Gusting();
	}

	@Override
	public boolean usesMagic() {
		return true;
	}

	private int gustWait = 0;

	public static class Gust{}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 11, 27 );
	}

	private static final String GUST_WAIT = "gust_wait";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GUST_WAIT, gustWait );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		gustWait = bundle.getInt( GUST_WAIT );
	}

	@Override
	protected boolean act() {
		gustWait--;
		return super.act();
	}

	@Override
	public void onZapComplete() {
		gust();
		next();
	}

	private void gust(){
		spend( TICK );
		gustWait = EVERY;
		Invisibility.dispel( this );

		Char ch = enemy;
		int dmg = Math.round(Random.NormalIntRange( 4, 10 ) * AscensionChallenge.statModifier(this));
		ch.damage( dmg + Bifrost.burst( ch, dmg ), new Gust() );
		if (!ch.isAlive()){
			if (ch == Dungeon.hero){
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "gust_kill" ) );
			}
			return;
		}
		Buff.prolong( ch, Chill.class, 2f );

		Ballistica line = new Ballistica(pos, ch.pos, Ballistica.STOP_TARGET);
		line = new Ballistica(ch.pos, line.path.get(line.path.size()-1), Ballistica.PROJECTILE);

		int power = Math.min(2, line.dist);
		if (!ch.flying){
			//it never blows anyone down a chasm
			boolean chasm = false;
			for (int i = 1; i <= power; i++){
				if (Dungeon.level.pit[line.path.get(i)]){
					chasm = true;
					power = i-1;
					break;
				}
			}
			if (!chasm && power > 0){
				int[] slid = Dungeon.level.slideOn( ch, line, power );
				if (slid != null && Dungeon.level.pit[line.path.get(slid[0])]) power = 0;
			}
		}
		WandOfBlastWave.throwChar( ch, line, power, false, false, this );
	}

	private boolean canGust( Char ch ){
		return gustWait <= 0 && buff(Silence.class) == null && Dungeon.level.distance(pos, ch.pos) <= 5
				&& new Ballistica(pos, ch.pos, Ballistica.PROJECTILE).collisionPos == ch.pos;
	}

	private class Gusting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && !isCharmedBy( enemy ) && canGust( enemy )){
				enemySeen = true;
				target = enemy.pos;
				if (sprite != null && (sprite.visible || enemy.sprite.visible)){
					sprite.zap( enemy.pos );
					return false;
				}
				gust();
				return true;
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}
}
