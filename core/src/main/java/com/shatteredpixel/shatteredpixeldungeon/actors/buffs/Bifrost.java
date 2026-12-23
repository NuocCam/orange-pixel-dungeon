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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

//frost damage which hasn't hurt yet. the next hit shatters half of it, the rest melts away
public class Bifrost extends Buff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private int left;

	public int left(){
		return left;
	}

	//returns the part of the hit which hurts now
	public static int frost( Char ch, int dmg ){
		if (ch.isImmune(Bifrost.class) || ch.isInvulnerable(Bifrost.class) || !ch.isAlive()){
			return dmg;
		}
		int amount = (int)(dmg/2 * ch.resist(Bifrost.class));
		if (amount > 0){
			Bifrost bifrost = Buff.affect(ch, Bifrost.class);
			if (bifrost.left == 0){
				//nothing melts until a full turn has passed
				bifrost.postpone(TICK);
			}
			bifrost.left += amount;
		}
		return dmg - dmg/2;
	}

	public static int burst( Char ch ){
		Bifrost bifrost = ch.buff(Bifrost.class);
		if (bifrost == null) return 0;

		int amount = (bifrost.left + 1)/2;
		bifrost.left -= amount;
		if (bifrost.left <= 0){
			bifrost.detach();
		}
		if (ch.sprite != null && ch.sprite.visible){
			ch.sprite.emitter().burst( PurpleParticle.BURST, 6 );
			Sample.INSTANCE.play( Assets.Sounds.SHATTER, 0.4f );
		}
		return amount;
	}

	@Override
	public boolean act() {
		if (target.isAlive()){
			spend(TICK);
			left -= 1;
			if (left <= 0){
				detach();
			}
		} else {
			detach();
		}
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.BIFROST;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(left);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", left);
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		left = bundle.getInt(LEFT);
	}
}
