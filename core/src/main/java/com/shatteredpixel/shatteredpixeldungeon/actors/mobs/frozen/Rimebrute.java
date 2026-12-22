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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimebruteSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Rimebrute extends Brute {


	{
		spriteClass = RimebruteSprite.class;
		HP = HT = 50;
		properties.add(Property.ICY);
		hasRaged = true;
	}

	private boolean iced = false;

	@Override
	public int damageRoll() {
		//never rages, tops out at 30, a hero here has 75-95 hp
		return Random.NormalIntRange( 14, 30 );
	}

	@Override
	public void damage( int dmg, Object src ) {
		//the wand hits before it sets anything alight
		boolean fire = src instanceof Burning || src instanceof WandOfFireblast;
		RimeShell shell = buff(RimeShell.class);
		if (shell != null){
			if (fire) shell.detach();
			else      dmg = Math.round(dmg / 4f);
		}

		super.damage( dmg, src );

		//once a life. Already alight means the ice never takes
		if (!iced && isAlive() && HP <= HT/2){
			iced = true;
			if (!fire && buff(Burning.class) == null){
				shell = Buff.affect(this, RimeShell.class);
				shell.hold();
				if (Dungeon.level.heroFOV[pos]) GLog.w(Messages.get(this, "encase"));
			}
		}
	}

	@Override
	public synchronized boolean add( Buff buff ) {
		boolean added = super.add( buff );
		if (added && buff instanceof Burning){
			RimeShell shell = buff(RimeShell.class);
			if (shell != null) shell.detach();
		}
		return added;
	}

	private static final String ICED = "iced";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ICED, iced );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		iced = bundle.getBoolean( ICED );
	}

	public static class RimeShell extends Buff {

		{
			type = buffType.POSITIVE;
		}

		private int left = 4;

		private void hold(){
			//first mending comes a turn after it closes
			postpone( TICK );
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
			if (target.paralysed > 0) target.paralysed--;
			super.detach();
		}

		@Override
		public boolean act() {
			int healed = Math.min( 5, target.HT - target.HP );
			if (healed > 0){
				target.HP += healed;
				if (target.sprite != null) target.sprite.showStatusWithIcon( CharSprite.POSITIVE,
						Integer.toString(healed), FloatingText.HEALING );
			}
			if (--left <= 0) detach();
			else             spend( TICK );
			return true;
		}

		@Override
		public void fx( boolean on ) {
			if (on){
				target.sprite.add(CharSprite.State.FROZEN);
				target.sprite.add(CharSprite.State.PARALYSED);
			} else {
				target.sprite.remove(CharSprite.State.FROZEN);
				if (target.buff(Paralysis.class) == null) target.sprite.remove(CharSprite.State.PARALYSED);
			}
		}

		@Override
		public int icon() {
			return BuffIndicator.FROST;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", left);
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
