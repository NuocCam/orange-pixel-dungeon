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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class RimeCrystalSprite extends MobSprite {

	private TextureFilm frames;
	private Animation grow;
	private Animation warn;
	private float time;

	public RimeCrystalSprite() {
		super();

		texture( Assets.Sprites.RIME_CRYSTAL );

		frames = new TextureFilm( texture, 56, 64 );
		shape( 0 );

		perspectiveRaise = 0;
		renderShadow = false;

		play( idle );
	}

	//2 shapes, a row each
	private void shape( int row ){
		idle = new Animation( 1, true );
		idle.frames( frames, 5*row + 3 );

		grow = new Animation( 14, false );
		grow.frames( frames, 5*row, 5*row + 1, 5*row + 2 );

		warn = new Animation( 1, true );
		warn.frames( frames, 5*row + 4 );

		run = idle;
		//not idle itself, every loop of that would count as a finished attack and put its turn off
		attack = idle.clone();

		die = new Animation( 14, false );
		die.frames( frames, 5*row + 3 );
	}

	@Override
	public void link( Char ch ) {
		int w = Dungeon.level.width();
		shape( (ch.pos % w + ch.pos / w) % 2 );
		play( idle );
		super.link( ch );
		renderShadow = false;
		//its tall, same as the knight
		GameScene.effect( new RimeKnightSprite.OverWalls( this, 53 ) );
		int left = ((RimeCrystal) ch).left();
		if (left == 10){
			play( grow );
			if (Dungeon.level.heroFOV[ch.pos]){
				Emitter dust = GameScene.emitter();
				if (dust != null){
					dust.pos( x + 14, y + 46, 28, 6 );
					dust.burst( RimeKnightSprite.Dust.FACTORY, 12 );
				}
				RimeKnightSprite.Shard.burst( x + 28, y + 44, RimeKnightSprite.Shard.ICE, 14 );
			}
		} else {
			charge( left );
		}
	}

	//trembles on its last turn
	@Override
	public void draw() {
		float oldX = x;
		if (ch != null && curAnim == warn && ((RimeCrystal) ch).left() <= 1){
			x += (int)(time/0.07f) % 2 == 0 ? 1 : -1;
		}
		super.draw();
		x = oldX;
	}

	@Override
	public void update() {
		time += Game.elapsed;
		super.update();
	}

	//its foot is 3px above the bottom of the 2x2
	@Override
	public PointF worldToCamera( int cell ) {
		int size = DungeonTilemap.SIZE;
		return new PointF(
				PixelScene.align( Camera.main, (cell % Dungeon.level.width() + 1) * size - 28 ),
				PixelScene.align( Camera.main, (cell / Dungeon.level.width() + 1) * size - 53 ) );
	}

	//violet as it gets close to bursting
	public void charge( int left ) {
		if (left <= 3){
			play( warn );
			//or it flashes back to blue as it goes
			die.frames = warn.frames;
		}
	}

	//ice shards over everything it hits
	public void blast() {
		if (!visible) return;
		for (int cell : ((RimeCrystal) ch).around()){
			Splash.at( cell, 0xFF99DDFF, 5 );
			Splash.at( cell, 0xFFF1FEFF, 3 );
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == grow) idle();
		//gone as soon as it breaks, no body to fade out
		if (anim == die){
			if (visible){
				boolean violet = ((RimeCrystal) ch).left() <= 3;
				for (int i = 0; i < 3; i++){
					RimeKnightSprite.Shard.burst( x + 20 + 8*i, y + 24 + Random.Int(20),
							violet ? RimeKnightSprite.Shard.VIOLET : RimeKnightSprite.Shard.ICE, 10 );
				}
				Splash.at( center(), violet ? 0xFFBFA6F2 : 0xFF99DDFF, 12 );
			}
			killAndErase();
		} else {
			super.onComplete( anim );
		}
	}

	@Override
	public int blood() {
		return 0xFF99DDFF;
	}

}
