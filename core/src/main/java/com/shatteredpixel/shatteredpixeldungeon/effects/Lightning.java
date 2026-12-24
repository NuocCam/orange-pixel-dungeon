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
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Lightning extends Group {

	private static final float DURATION = 0.3f;
	
	private float life;

	private List<Arc> arcs;
	
	private Callback callback;

	public Lightning(int from, int to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}

	public Lightning(PointF from, int to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}

	public Lightning(int from, PointF to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}

	public Lightning(PointF from, PointF to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}
	
	public Lightning( List<Arc> arcs, Callback callback ) {
		
		super();

		this.arcs = arcs;
		for (Arc arc : this.arcs)
			add(arc);

		this.callback = callback;
		
		life = DURATION;
	}
	
	private static final double A = 180 / Math.PI;
	
	@Override
	public void update() {
		if ((life -= Game.elapsed) < 0) {
			
			killAndErase();
			//a bolt is a lot of small images, dont keep them all until the next floor
			destroy();
			if (callback != null) {
				callback.call();
			}
			
		} else {
			
			float alpha = life / DURATION;
			
			for (Arc arc : arcs) {
				arc.alpha(alpha);
			}

			super.update();
		}
	}
	
	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}

	//A lightning object is meant to be loaded up with arcs.
	//these act as a means of easily expressing lighting between two points.
	public static class Arc extends Group {

		//thin white bits, each with a wider blue one behind it
		private ArrayList<Image> bits = new ArrayList<>();
		private Image spark;
		private float bend = 0;

		//starting and ending x/y values
		private PointF start, end;

		//these cross over something instead of hitting it, so no spark at the end
		public Arc(int from, int to){
			this( DungeonTilemap.tileCenterToWorld(from),
					DungeonTilemap.tileCenterToWorld(to), false );
		}

		public Arc(PointF from, int to){
			this( from, DungeonTilemap.tileCenterToWorld(to));
		}

		public Arc(int from, PointF to){
			this( DungeonTilemap.tileCenterToWorld(from), to);
		}

		public Arc(PointF from, PointF to){
			this( from, to, true );
		}

		public Arc(PointF from, PointF to, boolean hits){
			start = from;
			end = to;

			int count = 2*Math.max( 3, Math.round( PointF.distance( start, end )/9 ) ) + 4;
			for (int i = 0; i < count; i++){
				Image bit = new Image( TextureCache.createSolid( 0xFFFFFFFF ) );
				if (i % 2 == 0) bit.hardlight( 0x4A86E8 );
				bit.origin.set( 0, 0.5f );
				bits.add( bit );
				add( bit );
			}

			spark = new Image( Assets.Effects.SPARK_HIT );
			spark.frame( 0, 0, 48, 48 );
			spark.x = end.x - 24;
			spark.y = end.y - 24;
			spark.visible = hits;
			add( spark );

			update();
		}

		public void alpha(float alpha) {
			for (Image bit : bits) bit.am = alpha;
			spark.frame( 48*Math.min( 5, (int)(6*(1 - alpha)) ), 0, 48, 48 );
		}

		@Override
		public void update() {
			super.update();
			if ((bend -= Game.elapsed) > 0) return;
			bend = 0.05f;

			//the last 2 are small forks, off the first joints
			int steps = bits.size()/2 - 2;
			float fromX = start.x, fromY = start.y;
			for (int i = 0; i < steps; i++){
				float toX = start.x + (end.x - start.x)*(i+1)/steps;
				float toY = start.y + (end.y - start.y)*(i+1)/steps;
				if (i < steps-1){
					toX += Random.Float( -5, 5 );
					toY += Random.Float( -5, 5 );
				}
				stretch( i, fromX, fromY, toX, toY );
				if (i < 2){
					stretch( steps + i, toX, toY, toX + Random.Float( -10, 10 ), toY + Random.Float( -10, 10 ) );
				}
				fromX = toX;
				fromY = toY;
			}
		}

		private void stretch( int i, float fromX, float fromY, float toX, float toY ){
			for (int j = 2*i; j < 2*i + 2; j++){
				Image bit = bits.get( j );
				bit.x = fromX;
				bit.y = fromY - 0.5f;
				bit.angle = (float)(Math.atan2( toY - fromY, toX - fromX ) * A);
				bit.scale.set( (float)Math.hypot( toX - fromX, toY - fromY ) + 0.5f, j % 2 == 0 ? 3 : 1 );
			}
		}
	}
}
