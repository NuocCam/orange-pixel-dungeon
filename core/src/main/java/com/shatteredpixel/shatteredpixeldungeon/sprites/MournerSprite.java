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

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Mourner;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

public class MournerSprite extends NecromancerSprite {

	private static final Object RING = MournerSprite.class;
	private static final int RING_RADIUS = Mourner.RADIUS*DungeonTilemap.SIZE + DungeonTilemap.SIZE/2;

	private Image ring;

	public MournerSprite() {
		super();
		texture( Assets.Sprites.MOURNER );
		play( idle, true );
	}

	@Override
	public void draw() {
		//drawn here so it only shows when the mourner does
		if (ch != null && ch.isAlive()){
			if (ring == null){
				//a round ring, though the veil reaches a square
				if (!TextureCache.contains( RING )){
					Pixmap pixmap = TextureCache.create( RING, 2*RING_RADIUS+1, 2*RING_RADIUS+1 ).bitmap;
					pixmap.setColor( 0x00000000 );
					pixmap.fill();
					pixmap.setColor( 0xFFFFFFFF );
					pixmap.drawCircle( RING_RADIUS, RING_RADIUS, RING_RADIUS );
					pixmap.drawCircle( RING_RADIUS, RING_RADIUS, RING_RADIUS-1 );
				}
				ring = new Image( TextureCache.get( RING ) );
				ring.hardlight( 0x99AADD );
				ring.alpha( 0.25f );
			}
			PointF mid = center();
			ring.x = mid.x - ring.width()/2f;
			ring.y = mid.y - ring.height()/2f;
			ring.camera = camera();
			ring.draw();
		}
		super.draw();
	}
}
