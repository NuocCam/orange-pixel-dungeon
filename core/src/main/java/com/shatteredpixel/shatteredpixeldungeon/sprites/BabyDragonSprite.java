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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.watabou.noosa.Game;

//laid out like the jungle animals, so it moves like one. a bigger second row has it flying
public class BabyDragonSprite extends JungleSprite {

	private boolean aloft = false;

	public BabyDragonSprite() {
		super( Assets.Sprites.BABY_DRAGON, 19, 11 );

		//12 to 17 are one wing beat, 18 to 20 bite. 23x18 so the wings fit
		for (int i = 0; i < 9; i++) {
			frames.add( 12 + i, 23*i, 11, 23*(i+1), 29 );
		}
	}

	//the sheet is picked once it knows which dragon it is
	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof BabyDragon) paint( ((BabyDragon) ch).kind );
	}

	//windows and the journal make a sprite without linking it, so the dragon calls this too
	public void paint( int kind ) {
		if (kind == BabyDragon.FIRE) return;
		texture( BabyDragon.sheet( kind, false ) );
		play( curAnim, true );
	}

	private float stopped = 0;

	@Override
	public void update() {
		super.update();
		//walking loops until told otherwise, so settle once its stopped getting anywhere
		if (curAnim == run && !isMoving) {
			stopped += Game.elapsed;
			if (stopped > 0.2f) idle();
		} else {
			stopped = 0;
		}
		//the whistle and levitation both just set flying, so watch for that
		if (ch != null && ch.isAlive() && ch.flying != aloft) {
			aloft = ch.flying;
			if (aloft) {
				idle.delay = 1/9f;
				idle.frames( frames, 12, 13, 14, 15, 16, 17 );
				run.delay = 1/13f;
				run.frames( frames, 12, 13, 14, 15, 16, 17 );
				attack.frames( frames, 18, 19, 20, 12 );
			} else {
				idle.delay = 1/2f;
				idle.frames( frames, 0, 0, 0, 1 );
				run.delay = 1/10f;
				run.frames( frames, 2, 3, 4, 5 );
				attack.frames( frames, 6, 7, 8, 0 );
			}
			//swap right away, and place it again since the size changed
			play( curAnim, true );
			if (!isMoving) place( ch.pos );
		}
	}
}
