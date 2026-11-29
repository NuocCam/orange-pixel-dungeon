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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.watabou.utils.Callback;

public class DeadArcherSprite extends GhoulSprite {

	private final Animation shoot;

	public DeadArcherSprite() {
		super();
		texture( Assets.Sprites.DEAD_ARCHER );
		shoot = attack.clone();
		play( idle, true );
	}

	@Override
	public void attack( int cell ) {
		if (Dungeon.level.adjacent( cell, ch.pos )){
			super.attack( cell );
		} else {
			//the hit lands when the arrow does
			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, cell, new SpiritBow().knockArrow(), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
			turnTo( ch.pos, cell );
			play( shoot );
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == shoot) idle();
		super.onComplete( anim );
	}
}
