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

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.nio.Buffer;

//takes over from a sprite as it dies or teleports and pulls it apart pixel by pixel
//the whole thing is one buffer and a draw per shade, so a room full of them is still cheap
public class Remains extends Image {

	public static final int ASH     = 0;
	public static final int ICE     = 1;
	public static final int POISON  = 2;
	public static final int OOZE    = 3;
	public static final int SHOCK   = 4;
	public static final int VANISH  = 5;
	public static final int APPEAR  = 6;

	//white, ice, blue, violet, dark violet
	private static final float[][] TELEPORT = { {1, 1, 1, 0, 0, 0}, {0, 0, 0, 1, 1, 1}, {0, 0, 0, .65f, .93f, 1}, {0, 0, 0, .38f, .78f, .96f},
			{0, 0, 0, .66f, .38f, 1}, {0, 0, 0, .3f, .15f, .67f} };

	//how each shade changes the sprites own colors, multiplier then flat color
	//the first one is always the untouched sprite
	private static final float[][][] SHADES = {
			//charred, orange, bright, light ash, dark ash
			{ {1, 1, 1, 0, 0, 0}, {.4f, .3f, .3f, .05f, .02f, 0}, {0, 0, 0, .91f, .38f, .1f}, {0, 0, 0, 1, .9f, .5f},
				{.12f, .12f, .12f, .5f, .48f, .5f}, {.12f, .12f, .12f, .26f, .24f, .27f} },
			//frosted, its edges, glint
			{ {1, 1, 1, 0, 0, 0}, {.45f, .5f, .5f, .12f, .32f, .5f}, {.2f, .2f, .2f, .5f, .75f, .85f}, {0, 0, 0, 1, 1, 1} },
			//sickly, goo, its shine
			{ {1, 1, 1, 0, 0, 0}, {.6f, .8f, .5f, .1f, .2f, .05f}, {.3f, .3f, .2f, .2f, .42f, .1f}, {0, 0, 0, .66f, .88f, .3f} },
			{ {1, 1, 1, 0, 0, 0}, {.6f, .55f, .6f, .06f, .04f, .08f}, {.25f, .25f, .25f, .12f, .09f, .16f}, {0, 0, 0, .45f, .38f, .55f} },
			//white, black, blue sparks
			{ {1, 1, 1, 0, 0, 0}, {0, 0, 0, 1, 1, 1}, {.15f, .15f, .18f, .04f, .04f, .07f}, {0, 0, 0, .55f, .85f, 1} },
			TELEPORT, TELEPORT
	};

	private static final float[] LENGTH = { 1.5f, 1.3f, 1.3f, 1.3f, 1.25f, 0.75f, 0.7f };

	private int type;
	private float time;

	//where a vanishing sprite went, if its close enough to see
	public PointF to;
	//an appearing one can already be walking off
	public CharSprite follow;

	//where each pixel started, two rolls of its own and the shard it breaks off with
	private int[] px, py;
	private float[] rnd, rnd2;
	private int[] shard;
	private boolean[] edge;
	private float[] vx, vy, land;

	private int shade;
	private float toX, toY;

	//what gets drawn this frame
	private int[] shades;
	private float[] xs, ys;
	private int[] count;

	public Remains( CharSprite sprite, int type ) {
		super();

		this.type = type;
		texture = sprite.texture;
		flipHorizontal = sprite.flipHorizontal;
		frame( sprite.frame() );
		x = sprite.x;
		y = sprite.y;
		scale.set( sprite.scale );
		origin.set( sprite.origin );

		int w = (int)width;
		int h = (int)height;
		int left = Math.round( frame.left * texture.width );
		int top = Math.round( frame.top * texture.height );

		int n = 0;
		px = new int[w * h];
		py = new int[w * h];
		for (int i = 0; i < w * h; i++) {
			if ((texture.getPixel( left + i % w, top + i / w ) >>> 24) != 0) {
				px[n] = i % w;
				py[n] = i / w;
				n++;
			}
		}

		rnd = new float[n];
		rnd2 = new float[n];
		for (int i = 0; i < n; i++) {
			rnd[i] = Random.Float();
			rnd2[i] = Random.Float();
		}

		if (type == ICE && n > 0) crack( n, w, h );

		vertices = new float[n * 16];
		verticesBuffer = Quad.createSet( Math.max( 1, n ) );
		count = new int[SHADES[type].length];
		shades = new int[n];
		xs = new float[n];
		ys = new float[n];
	}

	//each pixel goes with the closest of a few random ones
	private void crack( int n, int w, int h ) {
		int shards = Math.max( 5, n / 20 );
		int[] mid = new int[shards];
		vx = new float[shards];
		vy = new float[shards];
		land = new float[shards];
		for (int i = 0; i < shards; i++) {
			mid[i] = Random.Int( n );
			vx[i] = (px[mid[i]] - w / 2f) * 5 + Random.Float( -8, 8 );
			vy[i] = -Random.Float( 25, 70 );
			land[i] = h - 1 - py[mid[i]] + Random.Float( -2, 3 );
		}

		int[] map = new int[w * h];
		shard = new int[n];
		edge = new boolean[n];
		for (int i = 0; i < n; i++) {
			int best = Integer.MAX_VALUE;
			for (int s = 0; s < shards; s++) {
				int dx = px[i] - px[mid[s]];
				int dy = py[i] - py[mid[s]];
				if (dx * dx + dy * dy < best) {
					best = dx * dx + dy * dy;
					shard[i] = s;
				}
			}
			map[py[i] * w + px[i]] = shard[i] + 1;
		}
		for (int i = 0; i < n; i++) {
			int cell = py[i] * w + px[i];
			edge[i] = (px[i] == 0 || map[cell - 1] != shard[i] + 1) && (py[i] == 0 || map[cell - w] != 0)
					|| (py[i] > 0 && map[cell - w] != 0 && map[cell - w] != shard[i] + 1);
		}
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (follow != null) {
			x = follow.x;
			y = follow.y;
		}
		if (time >= LENGTH[type]) {
			killAndErase();
			destroy();
		}
	}

	private void ash( int i ) {
		//burns up from the feet with a ragged edge
		float burnt = (height - py[i] + rnd[i] * 4) / (height + 4) * 0.6f + 0.1f;
		float t = time - burnt;
		if (t < -0.18f)      shade = 0;
		else if (t < -0.08f) shade = 1;
		else if (t < -0.03f) shade = 2;
		else if (t < 0)      shade = 3;
		else {
			shade = t < 0.06f ? 2 : rnd2[i] < 0.5f ? 4 : 5;
			if (rnd2[i] < 0.35f) {
				//some of it drops in a pile
				toY = Math.min( height - 1 - (rnd[i] < 0.3f ? 1 : 0), py[i] + 130 * t * t );
				toX += (px[i] - width / 2) * 0.15f * Math.min( 1, t * 3 );
				if (time > 1.15f + rnd[i] * 0.33f) shade = -1;
			} else {
				toX += t * (4 + 18 * rnd[i]) + (float)Math.sin( t * 9 + rnd[i] * 6 );
				toY -= t * (10 + 22 * rnd2[i]);
				if (t > 0.2f + rnd[i] * 0.5f) shade = -1;
			}
		}
	}

	private void ice( int i ) {
		float frosted = (height - py[i] + rnd[i] * 2) / height * 0.2f;
		float t = time - 0.48f;
		if (time < frosted - 0.03f) shade = 0;
		else if (time < frosted)    shade = 3;
		else                        shade = edge[i] && time > 0.34f ? 2 : 1;

		//a shine runs over it before it goes
		float glint = (time - 0.22f) * 260 - (px[i] + py[i]);
		if (t < 0 && glint > 0 && glint < 3) shade = 3;

		if (t > 0) {
			int s = shard[i];
			if (t < 0.05f) shade = 3;
			//up, down to the floor and one small bounce
			float g = 420;
			float down = (-vy[s] + (float)Math.sqrt( vy[s] * vy[s] + 2 * g * Math.max( 1, land[s] ) )) / g;
			float fall = vy[s] * t + g / 2 * t * t;
			if (t > down) {
				float hop = t - down;
				fall = Math.max( 1, land[s] ) + Math.min( 0, -28 * hop + g / 2 * hop * hop );
			}
			toX += vx[s] * Math.min( t, down + 0.13f );
			toY += fall;
			if (t > 0.42f + rnd[i] * 0.38f) shade = -1;
		}
	}

	private void melt( int i ) {
		float slump = Math.min( 1, time / 0.85f );
		slump = slump * slump * (3 - 2 * slump);
		//columns sag at their own pace
		float col = (float)Math.sin( px[i] * 1.1f ) * 0.5f + 0.5f;
		float sag = Math.min( 0.92f, slump * (0.8f + 0.5f * col) );
		toY = height - 1 - (height - 1 - py[i]) * (1 - sag);
		toX = width / 2 + (px[i] - width / 2) * (1 + 0.45f * slump * slump);
		if (time < 0.05f + rnd[i] * 0.2f)     shade = 0;
		else if (time < 0.3f + rnd[i] * 0.3f) shade = 1;
		else                                  shade = rnd2[i] < 0.12f ? 3 : 2;
		//the puddle dries from the outside in
		float out = Math.abs( px[i] - width / 2 ) / (width / 2);
		if (time > 1.25f - 0.3f * out + (rnd[i] - 0.5f) * 0.1f) shade = -1;
	}

	private void shock( int i ) {
		if (time < 0.36f) {
			int step = (int)(time / 0.06f);
			shade = step % 2 == 0 ? 1 : 2;
			toX += step % 4 < 2 ? 1 : -1;
			if (shade == 2 && rnd[i] > 0.85f) shade = 3;
		} else {
			//stands there charred for a moment, then crumbles from the head down
			float t = time - 0.5f - py[i] / height * 0.25f - rnd[i] * 0.1f;
			shade = 2;
			if ((int)(time / 0.05f + rnd2[i] * 40) % 23 == 0) shade = 3;
			if (t > 0) {
				toY = Math.min( height - 1 - (int)(rnd2[i] * 2.5f), py[i] + 160 * t * t );
				toX += (rnd[i] - 0.5f) * 14 * Math.min( 0.3f, t );
				if (time > 1 + rnd[i] * 0.25f) shade = -1;
			}
		}
	}

	private void vanish( int i ) {
		//squeezed into a bright line first
		toX = width / 2 + (px[i] - width / 2) * (1 - 0.8f * Math.min( 1, time / 0.1f ));
		if (time < 0.1f) {
			shade = rnd[i] < 0.6f ? 1 : 2;
			return;
		}

		float t = time - 0.1f;
		if (i % 4 == 0 && to != null) {
			//shoots over to the other end
			t = (t - rnd[i] * 0.1f) / 0.18f;
			if (t < 0) shade = 1;
			else {
				float go = 1 - (float)Math.pow( 1 - Math.min( 1, t ), 3 );
				toX += (to.x - x) * go;
				toY = height / 2 + (rnd2[i] - 0.5f) * 3 + (to.y - y) * go;
				if (t >= 1)               shade = -1;
				else if (rnd2[i] < 0.4f)  shade = 1;
				else if (rnd2[i] < 0.8f)  shade = 2;
				else                      shade = 4;
			}
		} else if (i % 4 == 1) {
			ring( i, t );
		} else {
			float out = 1 - (float)Math.exp( -3 * t );
			toX += (px[i] - width / 2 + (rnd2[i] - 0.5f) * 6) * (1 + 2 * rnd[i]) * out;
			toY -= (6 + 22 * rnd2[i]) * out + 14 * t * t;
			spark( i, t / (0.25f + 0.4f * rnd[i]) );
		}
	}

	private void appear( int i ) {
		if (time < 0.3f) {
			if (i % 4 == 0) {
				//a line opens up where its going to stand
				toX = width / 2;
				toY = height / 2 + (py[i] - height / 2) * Math.min( 1, time / 0.15f );
				shade = 1;
				return;
			}
			float in = (time - rnd[i] * 0.12f) / (0.3f - rnd[i] * 0.12f);
			if (in < 0) {
				shade = -1;
				return;
			}
			float left = (float)Math.pow( 1 - in, 3 );
			toX += Math.cos( rnd2[i] * 6.28f ) * (12 + 16 * rnd[i]) * left;
			toY += (Math.sin( rnd2[i] * 6.28f ) * (12 + 16 * rnd[i]) - 6) * left;
			shade = in > 0.75f ? 1 : 2 + i % 3;
			return;
		}

		float t = time - 0.3f;
		if (i % 4 == 1) {
			ring( i, t );
		} else if (i % 9 == 0) {
			float out = 1 - (float)Math.exp( -4 * t );
			toX += Math.cos( rnd2[i] * 6.28f ) * 18 * out;
			toY += Math.sin( rnd2[i] * 6.28f ) * 14 * out - 5 * out;
			spark( i, t / 0.4f );
		} else {
			//the light falls off it from the feet up
			shade = t < 0.05f ? 1 : 2;
			if (t > 0.04f + (height - py[i]) / height * 0.1f + rnd[i] * 0.05f) shade = -1;
		}
	}

	private void ring( int i, float t ) {
		//lies flat on the ground around its feet
		float r = 3 + (width / 2 + 5) * (1 - (float)Math.pow( 1 - Math.min( 1, t / 0.35f ), 3 ));
		toX = width / 2 + (float)Math.cos( rnd[i] * 6.28f ) * r;
		toY = height - 1 + (float)Math.sin( rnd[i] * 6.28f ) * r * 0.35f;
		spark( i, t / (0.25f + 0.12f * rnd2[i]) );
	}

	private void spark( int i, float t ) {
		if (t < 0.25f)      shade = 1;
		else if (t < 0.5f)  shade = 2;
		else if (t < 0.75f) shade = i % 3 == 0 ? 4 : 3;
		else if (t < 1)     shade = 5;
		else                shade = -1;
	}

	@Override
	public void draw() {
		if (rnd.length == 0) return;

		int n = 0;
		for (int i = 0; i < rnd.length; i++) {
			toX = px[i];
			toY = py[i];
			switch (type) {
				case ASH: default:          ash( i ); break;
				case ICE:                   ice( i ); break;
				case POISON: case OOZE:     melt( i ); break;
				case SHOCK:                 shock( i ); break;
				case VANISH:                vanish( i ); break;
				case APPEAR:                appear( i ); break;
			}
			shades[i] = shade;
			xs[i] = Math.round( toX );
			ys[i] = Math.round( toY );
		}

		//wider pixels once its spread out, so there are no gaps
		int wide = (type == POISON || type == OOZE) && time > 0.45f ? 2 : 1;
		for (int s = 0; s < count.length; s++) {
			count[s] = 0;
			for (int i = 0; i < rnd.length; i++) {
				if (shades[i] != s) continue;
				float u = (flipHorizontal ? width - 1 - px[i] : px[i]) / texture.width;
				float v = py[i] / (float)texture.height;
				quad( n++, xs[i], ys[i], wide, frame.left + u, frame.top + v );
				count[s]++;
			}
		}
		((Buffer)verticesBuffer).position( 0 );
		verticesBuffer.put( vertices );
		if (buffer == null) buffer = new Vertexbuffer( verticesBuffer );
		else                buffer.updateVertices( verticesBuffer );

		updateMatrix();
		NoosaScript script = NoosaScript.get();
		texture.bind();
		script.camera( camera() );
		script.uModel.valueM4( matrix );
		int from = 0;
		for (int s = 0; s < count.length; s++) {
			float[] c = SHADES[type][s];
			script.lighting( c[0], c[1], c[2], 1, c[3], c[4], c[5], 0 );
			script.drawQuadSet( buffer, count[s], from );
			from += count[s];
		}
	}

	private void quad( int n, float x, float y, float w, float u, float v ) {
		n *= 16;
		float u2 = u + 1f / texture.width;
		float v2 = v + 1f / texture.height;
		vertices[n]     = vertices[n + 12] = x;
		vertices[n + 4] = vertices[n + 8]  = x + w;
		vertices[n + 1] = vertices[n + 5]  = y;
		vertices[n + 9] = vertices[n + 13] = y + 1;
		vertices[n + 2] = vertices[n + 14] = u;
		vertices[n + 6] = vertices[n + 10] = u2;
		vertices[n + 3] = vertices[n + 7]  = v;
		vertices[n + 11] = vertices[n + 15] = v2;
	}
}
