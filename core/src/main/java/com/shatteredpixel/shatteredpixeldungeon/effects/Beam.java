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
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimeKnightSprite;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.utils.PointF;

public class Beam extends Image {
	
	private static final double A = 180 / Math.PI;
	
	private  float duration;
	
	private float timeLeft;

	//some rays have a solid one running along the middle of the glow
	protected String solid;
	private SkinnedBlock core;
	private final PointF end;
	private final float length;

	private Beam(PointF s, PointF e, Effects.Type asset, float duration) {
		super( Effects.get( asset ) );
		
		origin.set( 0, height / 2 );
		
		x = s.x - origin.x;
		y = s.y - origin.y;
		
		float dx = e.x - s.x;
		float dy = e.y - s.y;
		angle = (float)(Math.atan2( dy, dx ) * A);
		scale.x = (float)Math.sqrt( dx * dx + dy * dy ) / width;
		
		timeLeft = this.duration = duration;
		end = e;
		length = (float)Math.sqrt( dx * dx + dy * dy );
	}

	public static class DeathRay extends Beam{

		public DeathRay(PointF s, PointF e){
			super(s, e, Effects.Type.DEATH_RAY, 0.5f);
			solid = Assets.Effects.DEATH_RAY;
		}
	}

	public static class LightRay extends Beam{
		public LightRay(PointF s, PointF e){
			super(s, e, Effects.Type.LIGHT_RAY, 1f);
			solid = Assets.Effects.LIGHT_RAY;
		}
	}

	public static class SunRay extends Beam{
		public SunRay(PointF s, PointF e){
			super(s, e, Effects.Type.LIGHT_RAY, 1f);
			tint(1, 1, 0.25f, 1);
			solid = Assets.Effects.LIGHT_RAY;
		}
	}

	//sunray and its like, cast from a dark tome
	public static class DarkRay extends Beam{
		public DarkRay(PointF s, PointF e){
			super(s, e, Effects.Type.LIGHT_RAY, 1f);
			tint(0.55f, 0.2f, 0.85f, 1);
			solid = Assets.Effects.DEATH_RAY;
		}
	}

	public static class HealthRay extends Beam{
		public HealthRay(PointF s, PointF e){
			super(s, e, Effects.Type.HEALTH_RAY, 0.75f);
		}
	}
	
	@Override
	public void update() {
		super.update();
		
		float p = timeLeft / duration;
		alpha( p );
		scale.set( scale.x, p );

		//not in the constructor, rays get made by actors and repeating textures cant be set up there
		if (solid != null && core == null){
			core = new SkinnedBlock( length, 16, solid );
			core.autoAdjust = true;
			core.origin.set( 0, 8 );
			core.x = x + origin.x;
			core.y = y + origin.y - 8;
			core.angle = angle;

			RimeKnightSprite.Flick burst = new RimeKnightSprite.Flick( Assets.Effects.RAY_HIT, 48, 48, solid.equals( Assets.Effects.LIGHT_RAY ) ? 1 : 0, 8, 0, 0, 0, 0 );
			burst.x = end.x - 24;
			burst.y = end.y - 24;
			//a crystal wisp's is in its own color, tinted ones have these at 0
			if (rm + gm + bm > 0){
				core.hardlight( rm, gm, bm );
				burst.hardlight( rm, gm, bm );
			}
			GameScene.effect( burst );
		}
		if (core != null){
			core.offset( -200*Game.elapsed, 0 );
			//full for the first half, then it closes up
			core.scale.y = Math.min( 1, 2*p );
			core.update();
		}
		
		if ((timeLeft -= Game.elapsed) <= 0) {
			killAndErase();
			destroy();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (core != null) core.destroy();
	}
	
	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
		if (core != null){
			core.camera = camera();
			core.draw();
		}
	}
}
