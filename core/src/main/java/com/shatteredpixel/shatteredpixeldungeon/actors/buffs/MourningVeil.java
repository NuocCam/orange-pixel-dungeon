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

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//harder to hit, and no "!" when they spot you
public class MourningVeil extends FlavourBuff {

	public static final float EVASION = 1.5f;
	//over a mourner's turn, so it doesn't blink off
	public static final float DURATION = 2f;

	{
		type = buffType.POSITIVE;
	}

	@Override
	public int icon() {
		return BuffIndicator.SHADOWS;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight(0.7f, 0.75f, 1f);
	}

	@Override
	public void fx( boolean on ) {
		if (on) target.sprite.add( CharSprite.State.VEILED );
		else    target.sprite.remove( CharSprite.State.VEILED );
	}
}
