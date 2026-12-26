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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.IceBlock;
import com.watabou.noosa.TextureFilm;

public class IceBlockSprite extends MobSprite {

	//what is frozen inside
	private ItemSprite held;

	public IceBlockSprite() {
		super();

		texture( Assets.Sprites.ICE_BLOCK );
		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = idle.clone();
		attack = idle.clone();

		die = new Animation( 12, false );
		die.frames( frames, 2, 3, 4 );

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof IceBlock && ((IceBlock) ch).item() != null){
			held = new ItemSprite( ((IceBlock) ch).item().image() );
		}
	}

	@Override
	public void draw() {
		super.draw();
		if (held != null && curAnim != die){
			held.camera = camera();
			//whole pixels only
			held.x = x + (int)((width() - held.width()) / 2);
			held.y = y + (int)((height() - held.height()) / 2);
			held.am = 0.55f;
			held.draw();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (held != null) held.destroy();
	}
}
