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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Frostmane;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

public class FrostmaneSprite extends MobSprite {

	private Animation lift;
	private Animation prep;
	private Animation leap;
	private Animation landing;
	private Animation shove;

	public FrostmaneSprite() {
		super();

		texture( Assets.Sprites.FROSTMANE );

		TextureFilm frames = new TextureFilm( texture, 40, 34 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 1, 2, 3 );

		run = new Animation( 8, true );
		run.frames( frames, 4, 5, 6, 7 );

		attack = new Animation( 12, false );
		attack.frames( frames, 8, 9, 10 );

		//same swing as the attack, without it landing a hit after
		shove = new Animation( 12, false );
		shove.frames( frames, 8, 9, 10 );

		//the ball held up, then thrown
		lift = new Animation( 6, false );
		lift.frames( frames, 11, 12 );

		zap = new Animation( 10, false );
		zap.frames( frames, 13, 13, 13 );

		prep = new Animation( 1, true );
		prep.frames( frames, 14 );

		leap = new Animation( 1, true );
		leap.frames( frames, 15 );

		landing = new Animation( 8, false );
		landing.frames( frames, 16, 16, 0 );

		die = new Animation( 8, false );
		die.frames( frames, 17, 18, 19, 20, 21 );

		shadowWidth = 0.9f;

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof Frostmane && ((Frostmane) ch).leaping()) play( prep );
	}

	//it fills the tile its on, the one to the right and the two above those
	@Override
	public PointF worldToCamera( int cell ) {
		int size = DungeonTilemap.SIZE;
		return new PointF(
				PixelScene.align( Camera.main, (cell % Dungeon.level.width() + 1) * size - width() * 0.5f ),
				PixelScene.align( Camera.main, (cell / Dungeon.level.width() + 1) * size - height() - size * perspectiveRaise ) );
	}

	public void lift( int cell ) {
		turnTo( ch.pos, cell );
		play( lift );
	}

	public void toss( int cell ) {
		turnTo( ch.pos, cell );
		play( zap );
	}

	public void crouch( int cell ) {
		turnTo( ch.pos, cell );
		play( prep );
	}

	public void shove( int cell ) {
		turnTo( ch.pos, cell );
		play( shove );
	}

	public void landed() {
		play( landing );
	}

	@Override
	public void jump( int from, int to, float height, float duration, Callback callback ) {
		super.jump( from, to, height, duration, callback );
		play( leap );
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
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap || anim == landing || anim == shove) idle();
		super.onComplete( anim );
	}

	@Override
	public int blood() {
		return 0xFF99DDFF;
	}

}
