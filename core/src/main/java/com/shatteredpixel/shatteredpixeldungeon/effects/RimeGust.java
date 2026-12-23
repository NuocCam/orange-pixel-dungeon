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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.Random;

//the freezing wind out of the rimecrawler's jaws, and out of a rimebreath brew
public class RimeGust extends Group {

	//drawn in whole pixels, after docs/superpowers/art/rimecrawler_gust.py
	private static final int WHITE = 0xF1FEFF, ICE = 0x9BE4FB, BLUE = 0x4FA3E0,
			DEEP = 0x2D5FAE, VIOLET = 0x7A56C8, LILAC = 0xB592F0, SNOW = 0xE2EAF2;
	//half the width of the cone, in radians
	private final float half;

	//set while the breath is drawn
	public boolean drawing = false;
	public float drawn = 0;
	private PointF from;

	private float blown = -1;
	private float angle;
	//how far the wind gets along each of 17 rays across the cone
	private final float[] reach = new float[17];

	private final ArrayList<ColorBlock> blocks = new ArrayList<>();
	private int used = 0;

	//each streak, curl and speck as start frame, ray, speed, then length or size
	private final float[][] streaks = new float[150][];
	private final float[][] curls = new float[10][];
	private final float[][] snow = new float[40][];

	public RimeGust( float half ){
		this.half = half;
		Random rnd = new Random(9);
		for (int i = 0; i < streaks.length; i++){
			float ray = rnd.nextFloat()*2 - 1;
			if (i % 3 == 0) ray *= 0.35f;
			streaks[i] = new float[]{ rnd.nextFloat()*14 - 1, ray, 17 + rnd.nextFloat()*11, 10 + rnd.nextInt(24) };
		}
		for (int i = 0; i < curls.length; i++){
			float ray = (i % 2 == 0 ? -1 : 1) * (0.75f + rnd.nextFloat()*0.3f);
			curls[i] = new float[]{ 1 + rnd.nextFloat()*11, ray, 11 + rnd.nextFloat()*4, 5 + rnd.nextFloat()*3 };
		}
		for (int i = 0; i < snow.length; i++){
			snow[i] = new float[]{ rnd.nextFloat()*13, rnd.nextFloat()*2 - 1, 9 + rnd.nextFloat()*6, 1 + rnd.nextInt(2) };
		}
	}

	public boolean blowing(){
		return blown >= 0;
	}

	public void aimFrom( PointF mouth, int aim ){
		from = mouth;
		PointF to = DungeonTilemap.tileCenterToWorld( aim );
		angle = (float)Math.atan2( to.y - from.y, to.x - from.x );
	}

	public void blow( PointF mouth, int aim, ArrayList<Integer> cells, int[] head ){
		aimFrom( mouth, aim );
		//each ray stops at the last tile the breath really hits
		for (int i = 0; i < reach.length; i++){
			float a = angle + half * (i - 8)/8f;
			reach[i] = 0;
			for (int d = 4; d <= 110; d += 4){
				int cell = DungeonTilemap.worldToTile( from.x + d*(float)Math.cos(a), from.y + d*(float)Math.sin(a), Dungeon.level.width() );
				boolean open = cells.contains(cell);
				for (int tile : head) open |= tile == cell;
				if (open)        reach[i] = d;
				else if (d > 20) break;
			}
		}
		blown = 0;
	}

	private float reach( float ray ){
		return reach[Math.max(0, Math.min(16, Math.round(ray*8) + 8))];
	}

	@Override
	public void update() {
		used = 0;
		if (drawing){
			drawn += Game.elapsed / 0.085f;
			inward( drawn );
		}
		if (blown >= 0){
			blown += Game.elapsed * 18;
			if (blown > 20) blown = -1;
			else            outward( (int)blown );
		}
		for (int i = used; i < blocks.size(); i++){
			blocks.get(i).visible = false;
		}
		super.update();
	}

	//x along the way it blows, y across it
	private PointF at( PointF start, float way, float x, float y ){
		float cos = (float)Math.cos(way), sin = (float)Math.sin(way);
		return new PointF( start.x + x*cos - y*sin, start.y + x*sin + y*cos );
	}

	//air and snow pulled into its jaws, and a glow growing there
	private void inward( float k ){
		int[] colors = { ICE, WHITE, BLUE, LILAC };
		Random rnd = new Random(3);
		for (int i = 0; i < 34; i++){
			float slope = (float)Math.tan(half * (rnd.nextFloat()*3 - 1.5f));
			float p = (rnd.nextFloat() + k*0.13f) % 1;
			float x = 62*(float)Math.pow(1 - p, 1.3) + 3;
			float length = 3 + 18*p*(1 - p);
			line(at(from, angle, x, x*slope), at(from, angle, x+length, (x+length)*slope), 1, colors[i%4]);
		}
		//it stops growing and throbs while the hero takes their turn
		float size = 1 + 0.45f * (k < 8 ? k : 7.5f + 0.5f*(float)Math.sin(k));
		dot(from, size, ICE);
		dot(from, size/2, WHITE);
	}

	private void block( float x, float y, float w, float h, int color ){
		ColorBlock block;
		if (used < blocks.size()){
			block = blocks.get(used);
		} else {
			block = new ColorBlock( 1, 1, 0xFFFFFFFF );
			blocks.add( block );
			add( block );
		}
		used++;
		block.visible = true;
		block.color( color );
		block.x = x;
		block.y = y;
		block.size( w, h );
	}

	//a line of whole pixels, one block for each straight run of them
	private void line( PointF a, PointF b, int thick, int color ){
		boolean flat = Math.abs(b.x - a.x) >= Math.abs(b.y - a.y);
		int u0 = Math.round(flat ? a.x : a.y), u1 = Math.round(flat ? b.x : b.y);
		float v0 = flat ? a.y : a.x, v1 = flat ? b.y : b.x;
		if (u1 < u0){
			int u = u0; u0 = u1; u1 = u;
			float v = v0; v0 = v1; v1 = v;
		}
		int start = u0;
		int run = Math.round(v0);
		for (int u = u0+1; u <= u1+1; u++){
			int v = u > u1 ? run+1 : Math.round(v0 + (v1-v0)*(u-u0)/(u1-u0));
			if (v != run){
				if (flat) block( start, run, u-start, thick, color );
				else      block( run, start, thick, u-start, color );
				start = u;
				run = v;
			}
		}
	}

	private void outward( int k ){
		float slope = (float)Math.tan(half);

		for (float[] s : streaks){
			float t0 = s[0], ray = s[1];
			if (t0 > k) continue;
			float far = reach(ray);
			float x1 = (k - t0)*s[2];
			float x0 = Math.max(0, x1 - s[3]);
			x1 = Math.min(x1, far);
			if (x0 >= x1) continue;

			boolean core = Math.abs(ray) < 0.3f;
			int color = WHITE, shade = ICE;
			if (!core && Math.abs(ray) < 0.6f){
				color = ICE; shade = BLUE;
			} else if (!core){
				color = (int)(Math.abs(t0)*7) % 3 == 1 ? LILAC : BLUE;
				shade = color == LILAC ? VIOLET : DEEP;
			}
			float spread = (float)Math.tan(half*ray);
			PointF p = at(from, angle, x0, x0*spread + ray*3);
			PointF q = at(from, angle, x1, x1*spread + ray*3);
			line(p, q, core && s[3] > 14 ? 2 : 1, color);
			if (!core && s[3] > 12) line(p, PointF.inter(p, q, 0.5f), 1, shade);
		}

		//curved wave fronts, one every 3 frames
		for (int s = 0; s <= 13; s += 3){
			float x = (k - s)*19 + 8;
			if (k < s || x > reach(0) + 6) continue;
			float r = x*slope + 5;
			PointF last = null;
			for (int i = -8; i <= 8; i++){
				float f = i/8f;
				float along = x - f*f*(6 + x*0.09f);
				//broken towards the edges
				if (Math.abs(f) > 0.86f || (Math.abs(f) > 0.3f && (i + s*3 + 16) % 5 == 0)
						|| along > reach((float)Math.atan(f*r/along)/half)){
					last = null;
					continue;
				}
				PointF next = at(from, angle, along, f*r);
				if (last != null){
					line(last, next, 1, WHITE);
					PointF back = at(new PointF(0, 0), angle, -1, 0);
					line(new PointF(last.x + back.x, last.y + back.y), new PointF(next.x + back.x, next.y + back.y), 1, ICE);
					if (Math.abs(f) < 0.5f){
						line(new PointF(last.x + 2*back.x, last.y + 2*back.y), new PointF(next.x + 2*back.x, next.y + 2*back.y), 1, BLUE);
					}
				}
				last = next;
			}
		}

		//thin curls peeling off both edges
		for (float[] c : curls){
			float x = (k - c[0])*c[2];
			if (k < c[0] || x < 14 || x > reach(c[1]) - 10) continue;
			float y = x*(float)Math.tan(half*c[1]), r = c[3];
			int g = c[1] > 0 ? 1 : -1;
			PointF last = null;
			for (int j = 0; j <= 12; j++){
				float u = j/12f;
				PointF next;
				if (u < 0.5f){
					next = at(from, angle, x - 26 + u*52, y - g*(1 - u*2)*7);
				} else {
					float a = (u - 0.5f)*2*4.4f;
					float q = r*(1 - (u - 0.5f)*1.1f);
					next = at(from, angle, x + (float)Math.sin(a)*q, y + g*(q - (float)Math.cos(a)*q));
				}
				if (last != null) line(last, next, 1, r > 6.4f ? ICE : BLUE);
				last = next;
			}
		}

		for (float[] s : snow){
			if (s[0] > k) continue;
			float x = (k - s[0])*s[2];
			if (x > reach(s[1])) continue;
			PointF p = at(from, angle, x, x*(float)Math.tan(half*s[1]*1.05f) + (float)Math.sin(x*0.12f + s[0])*2);
			block(Math.round(p.x), Math.round(p.y), s[3] + 1, s[3], s[3] == 1 ? SNOW : WHITE);
		}
	}

	private void dot( PointF p, float r, int color ){
		for (int y = -(int)r; y <= r; y++){
			int w = (int)Math.sqrt(r*r - y*y);
			block( Math.round(p.x) - w, Math.round(p.y) + y, 2*w + 1, 1, color );
		}
	}
}
