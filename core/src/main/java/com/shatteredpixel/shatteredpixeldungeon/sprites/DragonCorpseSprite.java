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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonCorpse;

//the dragon's own sprite, lying where its death animation ends and greyed out
public class DragonCorpseSprite {

	public static class Young extends BabyDragonSprite {
		@Override
		public void link( Char ch ) {
			super.link( ch );
			paint( ((DragonCorpse) ch).dead.kind );
			Animation down = new Animation( 1, true );
			down.frames( die.frames[die.frames.length-1] );
			idle = run = attack = down;
			play( idle, true );
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight( 0.55f, 0.55f, 0.6f );
		}
	}

	public static class Grown extends AdultDragonSprite {
		@Override
		public void link( Char ch ) {
			super.link( ch );
			BabyDragon dead = ((DragonCorpse) ch).dead;
			paint( dead.kind, dead.subclass );
			Animation down = new Animation( 1, true );
			down.frames( die.frames[die.frames.length-1] );
			idle = run = attack = down;
			play( idle, true );
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight( 0.55f, 0.55f, 0.6f );
		}
	}
}
