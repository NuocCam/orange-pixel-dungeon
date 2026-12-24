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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Halo;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

public class ShieldHalo extends Halo {
	
	private CharSprite target;
	
	private float phase;
	
	public ShieldHalo( CharSprite sprite ) {
		
		//rectangular sprite to circular radius. Pythagorean theorem
		super( (float)Math.sqrt(Math.pow(sprite.width()/2f, 2) + Math.pow(sprite.height()/2f, 2)), 0xBBAACC, 1f );
		
		am = -0.33f;
		aa = +0.33f;
		
		target = sprite;
		
		phase = 1;
	}
	
	@Override
	public void update() {
		super.update();
		
		if (phase < 1) {
			if ((phase -= Game.elapsed) <= 0) {
				killAndErase();
			} else {
				scale.set( (2 - phase) * radius / RADIUS );
				am = phase * (-1);
				aa = phase * (+1);
			}
		}
		
		if (visible = target.visible) {
			PointF p = target.center();
			point( p.x, p.y );
		}
	}
	
	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}
	
	public void putOut() {
		phase = 0.999f;
	}

	//from is null if the damage didn't come from anywhere in particular
	public static void hit( CharSprite sprite, PointF from, boolean broken ) {
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				PointF c = sprite.center();
				int row = broken ? 4 : 3;
				float angle = 0;
				if (from != null) {
					//eight ways, the other five are mirrored
					angle = Math.round( PointF.angle( c, from ) / (PointF.PI / 4) ) * (PointF.PI / 4);
					float dx = Math.abs( (float)Math.cos( angle ) );
					if (!broken) row = dx > 0.9f ? 0 : dx > 0.5f ? 1 : 2;
				}

				MovieClip clip = new MovieClip( Assets.Effects.SHIELD_HIT );
				TextureFilm film = new TextureFilm( clip.texture, 32, 32 );
				MovieClip.Animation anim = new MovieClip.Animation( 18, false );
				anim.frames( film, row * 8, row * 8 + 1, row * 8 + 2, row * 8 + 3, row * 8 + 4, row * 8 + 5, row * 8 + 6, row * 8 + 7 );
				clip.flipHorizontal = from != null && Math.cos( angle ) < -0.1f;
				clip.flipVertical = !broken && from != null && Math.sin( angle ) < -0.1f;
				clip.listener = new MovieClip.Listener() {
					@Override
					public void onComplete( MovieClip.Animation anim ) {
						clip.killAndErase();
						clip.destroy();
					}
				};
				clip.play( anim );
				//the big ones get a big one
				if (Math.max( sprite.width(), sprite.height() ) > 24) clip.scale.set( 2 );
				clip.x = Math.round( c.x - clip.width() / 2 );
				clip.y = Math.round( c.y - clip.height() / 2 );
				GameScene.effect( clip );
			}
		} );
	}
	
}
