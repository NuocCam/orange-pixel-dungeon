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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

//from a cursed chest: you take half again as much damage until enough enemies have died to you and your allies
public class ChestCurse extends Buff {

	public static final int KILLS = 10;
	public static final float DAMAGE_TAKEN = 1.5f;

	{
		type = buffType.NEGATIVE;
		announced = true;
		revivePersists = true;
	}

	private int left = KILLS;

	public static void affect( Char ch ){
		ChestCurse curse = Buff.affect( ch, ChestCurse.class );
		curse.left = KILLS;
		ch.sprite.emitter().burst( ShadowParticle.CURSE, 8 );
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		GLog.n( Messages.get( ChestCurse.class, "opened", KILLS ) );
	}

	public static float damageFactor( Char ch ){
		return ch.buff( ChestCurse.class ) != null ? DAMAGE_TAKEN : 1f;
	}

	//an enemy went down to the hero or something on the hero's side
	public static void enemyKilled(){
		if (Dungeon.hero == null) return;
		ChestCurse curse = Dungeon.hero.buff( ChestCurse.class );
		if (curse == null) return;
		curse.left--;
		if (curse.left <= 0){
			curse.detach();
			GLog.p( Messages.get( ChestCurse.class, "lifted" ) );
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.6f, 0.2f, 0.9f );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( left );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", left );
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
