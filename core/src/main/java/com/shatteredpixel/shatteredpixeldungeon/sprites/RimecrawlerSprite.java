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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Rimecrawler;
import com.shatteredpixel.shatteredpixeldungeon.effects.RimeGust;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

public class RimecrawlerSprite extends MobSprite {

	private static final int BLOOD = 0xFF99DDFF;

	//how a part lies, side ones are drawn with its own sheet
	private static final int SIDE = 0, UPRIGHT = 1, DIAGONAL = 2;
	//what gets drawn, sorted by height
	private static final int HEAD = 0, BODY = 1, TAIL = 2, PLATE = 3;

	private Animation inhaling;
	private Animation blowing;
	private Animation roar;
	private Animation dive;
	private Animation hole;

	private Rimecrawler boss;
	private final Part body = new Part( 1 );
	private final Part tail = new Part( 2 );

	//shooting up out of the floor, then half out of it while the rest is under
	private final MovieClip burst = new MovieClip( Assets.Sprites.RIME_BURST );
	private final MovieClip neck = new MovieClip( Assets.Sprites.RIME_HALFOUT );
	private MovieClip.Animation shootUp;
	private MovieClip.Animation slam;
	private MovieClip.Animation peek;
	private boolean bursting = false;

	//which way the head looks, last step or whatever it bites or breathes at
	private int headX = 1, headY = 0;
	//how its drawn, which is turned part of the way back to its neck
	private int viewX = 1, viewY = 0;
	//where its neck ends from the middle of the 2x2, and how far the head is moved to meet the body
	private float neckX = 0, neckY = 0;
	private float shiftX = 0, shiftY = 0;
	//the body is in a sharp bend
	private boolean corner = false;

	//every view from above or on a diagonal is drawn with these, never linked to anything
	private final CharSprite turned = new CharSprite();
	private final Image rising = new Image( Assets.Sprites.RIME_HALFOUT_TURNS );
	private final TextureFilm turns = new TextureFilm( Assets.Sprites.RIME_TURNS, 44, 50 );
	private final TextureFilm halves = new TextureFilm( Assets.Sprites.RIME_HALFOUT_TURNS, 44, 84 );

	private final RimeGust gust = new RimeGust((float)Math.toRadians(25));
	//where the breath it has drawn is aimed
	private int aim = -1;

	//all of it has gone under, this sprite only finishes the dive
	private boolean leaving = false;

	public RimecrawlerSprite() {
		super();

		texture( Assets.Sprites.RIME_HEAD );

		TextureFilm frames = new TextureFilm( texture, 44, 40 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 1, 2, 3 );

		run = new Animation( 8, true );
		run.frames( frames, 4, 5, 6, 7 );

		attack = new Animation( 12, false );
		attack.frames( frames, 8, 9, 10 );

		inhaling = new Animation( 1, true );
		inhaling.frames( frames, 11 );

		blowing = new Animation( 12, true );
		blowing.frames( frames, 12, 13 );

		roar = new Animation( 6, false );
		roar.frames( frames, 11, 12, 13, 14, 14 );

		dive = new Animation( 8, false );
		dive.frames( frames, 15, 16, 17 );

		hole = new Animation( 1, true );
		hole.frames( frames, 18 );

		die = new Animation( 8, false );
		die.frames( frames, 22, 23, 24, 25, 26 );

		TextureFilm big = new TextureFilm( burst.texture, 88, 68 );
		shootUp = new MovieClip.Animation( 10, false ).frames( big, 2, 3, 4, 5, 6 );
		burst.play( shootUp );
		burst.listener = new MovieClip.Listener() {
			@Override
			public void onComplete( MovieClip.Animation anim ) {
				bursting = false;
				neck.play( slam, true );
			}
		};

		TextureFilm half = new TextureFilm( neck.texture, 108, 68 );
		slam = new MovieClip.Animation( 10, false ).frames( half, 0, 1, 2 );
		peek = new MovieClip.Animation( 4, true ).frames( half, 3, 4, 5, 6 );
		neck.play( peek );
		neck.listener = new MovieClip.Listener() {
			@Override
			public void onComplete( MovieClip.Animation anim ) {
				if (anim == slam) neck.play( peek );
			}
		};

		shadowWidth = 0.9f;

		//taller than the side sheets, its shadow stays where theirs is but narrower, these are thin
		turned.texture( Assets.Sprites.RIME_TURNS );
		turned.shadowWidth = 0.6f;
		turned.shadowHeight = 0.2f;
		turned.shadowOffset = -5.75f;

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (!(ch instanceof Rimecrawler)) return;
		boss = (Rimecrawler) ch;

		if (boss.diving()){
			place( boss.hole() );
			play( hole );
		}
		headX = flipHorizontal ? -1 : 1;
		headY = 0;
		if (boss.behind() != -1 && boss.behind() != ch.pos) turnTo( boss.behind(), ch.pos );
		follow( true );
		turnParts();
		if (boss.drawing() != -1) inhale( boss.drawing() );
	}

	//centred over the 2x2, with its feet on the 37th row
	@Override
	public PointF worldToCamera( int cell ) {
		int size = DungeonTilemap.SIZE;
		return new PointF(
				PixelScene.align( Camera.main, (cell % Dungeon.level.width() + 1) * size - 22 ),
				PixelScene.align( Camera.main, (cell / Dungeon.level.width() + 1) * size - 37 - size * perspectiveRaise ) );
	}

	private static int column( int cell ){
		return cell % Dungeon.level.width();
	}

	private static int row( int cell ){
		return cell / Dungeon.level.width();
	}

	private static void face( MovieClip clip, boolean left ){
		if (clip.flipHorizontal != left){
			clip.flipHorizontal = left;
			clip.frame( clip.frame() );
		}
	}

	//diagonal if neither way is twice the other
	private static int lie( int x, int y ){
		int ax = Math.abs(x), ay = Math.abs(y);
		if (ax > 0 && ay > 0 && Math.max(ax, ay) < 2*Math.min(ax, ay)) return DIAGONAL;
		return ay > ax ? UPRIGHT : SIDE;
	}

	//whether plates are needed between two parts, offset being how far apart they are
	private static boolean bent( int px, int py, int nx, int ny, int ox, int oy ){
		int lie = lie(px, py);
		if (ox == 0 && oy == 0) return false;
		return lie != lie(nx, ny) || lie != lie(ox, oy) || (lie != DIAGONAL && ox != 0 && oy != 0);
	}

	//the number of the frame a clip is showing
	private static int index( Image clip, int w, int h ){
		RectF f = clip.frame();
		return Math.round(f.top*clip.texture.height/h) * (clip.texture.width/w)
				+ Math.round(f.left*clip.texture.width/w);
	}

	@Override
	public void turnTo( int from, int to ) {
		super.turnTo( from, to );
		if (from != to){
			headX = column(to) - column(from);
			headY = row(to) - row(from);
		}
	}

	//at something, seen from the middle of the 2x2 rather than its anchor
	private void lookAt( int cell ){
		headX = 2*(column(cell) - column(ch.pos)) - 1;
		headY = 2*(row(cell) - row(ch.pos)) + 1;
		face( this, headX < 0 );
	}

	//which way each part lies, from where they all are and never from the moving pictures
	private void turnParts(){
		int h = boss.segment(0), b = boss.segment(1), t = boss.segment(2);
		//diving, the hole is what's ahead
		if (h == -1 && boss.diving()) h = boss.hole();

		//head from body, then body from tail
		int x1 = 0, y1 = 0, x2 = 0, y2 = 0;
		if (h != -1 && b != -1){
			x1 = column(h) - column(b);
			y1 = row(h) - row(b);
		}
		if (b != -1 && t != -1){
			x2 = column(b) - column(t);
			y2 = row(b) - row(t);
		}

		if (b != -1) body.turn( x1 + x2, y1 + y2 );
		if (t != -1 && b != -1) tail.turn( x2, y2 );
		else if (t != -1 && h != -1) tail.turn( column(h) - column(t), row(h) - row(t) );

		corner = (x1 != 0 || y1 != 0) && (x2 != 0 || y2 != 0) && x1*x2 + y1*y2 <= 0;

		neckX = neckY = shiftX = shiftY = 0;
		viewX = headX;
		viewY = lie(headX, headY) == DIAGONAL ? 0 : headY;
		if (x1 != 0 || y1 != 0){
			double neck = Math.atan2(y1, x1);
			double off = Math.atan2(headY, headX) - neck;
			if (off > Math.PI) off -= 2*Math.PI;
			else if (off < -Math.PI) off += 2*Math.PI;
			//only an eighth past its neck, or it folds over its own body. a breath has to come out
			// the right way though
			double turn = Math.max(-Math.PI/4, Math.min(Math.PI/4, off*0.45));
			if (curAnim == inhaling || curAnim == blowing) turn = off - turn;
			viewX = (int)Math.round(Math.cos(neck + turn)*1.2);
			viewY = (int)Math.round(Math.sin(neck + turn)*1.2);

			if (viewY == 0)      { neckX = -14*viewX; neckY = -1; }
			else if (viewX == 0) { neckX = 0;         neckY = viewY > 0 ? -11 : 8; }
			else if (viewY > 0)  { neckX = -10*viewX; neckY = -9; }
			else                 { neckX = -8*viewX;  neckY = 8; }
			PointF shift = new PointF().polar( (float)(neck + Math.PI), PointF.distance(new PointF(), new PointF(neckX, neckY)) );
			shift.offset( -neckX, -neckY );
			if (shift.length() > 7) shift.scale( 7/shift.length() );
			shiftX = shift.x;
			shiftY = shift.y;
		}
		body.joined = corner || bent( body.fx, body.fy, viewX, viewY, x1, y1 );
		body.rises = y1 < 0;
		tail.joined = corner || bent( tail.fx, tail.fy, body.fx, body.fy, x2, y2 );
		tail.rises = y2 < 0;
	}

	//*** hooks for the boss's moves ***

	public void dive() {
		bursting = false;
		if (curAnim != hole && curAnim != dive) play( dive );
	}

	//all of it has gone under. the boss lets go of this sprite, which finishes on its own
	public void burrowed() {
		leaving = true;
		hideEmo();
		if (health != null) health.killAndErase();
		body.sink( boss.hole() );
		tail.sink( boss.hole() );
	}

	public void emerge() {
		bursting = true;
		burst.play( shootUp, true );
	}

	@Override
	public synchronized void attack( int cell, Callback callback ) {
		super.attack( cell, callback );
		if (boss != null) lookAt( cell );
	}

	public void inhale( int cell ) {
		aim = cell;
		lookAt( cell );
		play( inhaling );
		gust.drawn = 0;
	}

	//the cells the breath reaches
	public void gust( ArrayList<Integer> cells ) {
		lookAt( aim );
		play( blowing );
		gust.blow( mouth(), aim, cells, MobPart.square(ch.pos) );
	}

	public void roar() {
		play( roar );
	}

	//between the jaws, wherever the head is turned
	private PointF mouth(){
		float x = this.x + shiftX, y = this.y + shiftY;
		int lie = lie(viewX, viewY);
		if (lie == UPRIGHT){
			return new PointF( x + 22, y + (viewY > 0 ? 37 : 4) );
		} else if (lie == DIAGONAL){
			return new PointF( x + (viewX < 0 ? 10 : 34), y + (viewY > 0 ? 32 : 22) );
		}
		return new PointF( x + (viewX < 0 ? 6 : 38), y + 26 );
	}

	//*** drawing ***

	private void follow( boolean snap ){
		if (leaving || boss == null || curAnim == die) return;
		body.follow( snap );
		tail.follow( snap );
		turnParts();
	}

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

		if (boss == null) return;

		if (!leaving) {
			//any part of it in sight shows all of it, the fog covers the rest. and the breath
			//is finished even when it throws the hero out of sight
			visible = boss.inSight( Dungeon.level.heroFOV ) || gust.blowing();
			follow( false );
		} else if (curAnim == hole && body.cell == -1 && tail.cell == -1 && parent != null && !faded) {
			faded = true;
			parent.add( new AlphaTweener( this, 0, 1f ) {
				@Override
				protected void onComplete() {
					RimecrawlerSprite.this.killAndErase();
					killAndErase();
				}
			} );
		}

		//paralysis can make it lose its breath
		if (curAnim == inhaling && boss.drawing() == -1) idle();
		gust.drawing = !leaving && boss.drawing() != -1;
		if (gust.drawing) gust.aimFrom( mouth(), aim );
		gust.update();
		if (curAnim == blowing && !gust.blowing()) idle();

		body.update();
		tail.update();
		burst.update();
		neck.update();
	}

	private float stopped = 0;
	private boolean faded = false;

	//drawn with the same tint and fade as the head
	private void show( Image clip ){
		clip.camera = camera();
		clip.rm = rm; clip.gm = gm; clip.bm = bm; clip.am = am;
		clip.ra = ra; clip.ga = ga; clip.ba = ba; clip.aa = aa;
		clip.draw();
	}

	//the big frames sit with their ground line 4 pixels above the feet
	private void showBig( MovieClip clip, PointF at, int middle ){
		clip.x = PixelScene.align( Camera.main, at.x + 22 - middle );
		clip.y = PixelScene.align( Camera.main, at.y - 25 );
		show( clip );
	}

	//a frame of rime_turns, its left top corner 25 above the middle of the 2x2, 4 above the side sheets
	private void showTurned( int frame, float x, float y, boolean left, boolean shadow ){
		turned.flipHorizontal = left;
		turned.frame( turns.get( frame ) );
		turned.x = PixelScene.align( Camera.main, x );
		turned.y = PixelScene.align( Camera.main, y - 4 );
		turned.renderShadow = shadow;
		show( turned );
	}

	//half out, going up or down
	private void showRising( int frame, float x, float y ){
		rising.frame( halves.get( frame ) );
		rising.x = PixelScene.align( Camera.main, x );
		rising.y = PixelScene.align( Camera.main, y - 21 );
		show( rising );
	}

	private void showPart( Part part ){
		//a body coming out with the tail still under, or waiting its turn to go down after the head
		boolean coming = part.k == 1 && !leaving && !boss.diving() && boss.segment(2) == -1;
		boolean going = false;
		if (part.k == 1 && boss.diving() && !part.sinking && curAnim == hole){
			int dx = column(boss.hole()) - column(part.cell);
			int dy = row(boss.hole()) - row(part.cell);
			//any other way it keeps its usual frame, the head's hole is the only one
			going = dx != 0 && dy == 0 && lie(part.fx, part.fy) == SIDE;
		}

		//the hole is behind it when coming out, ahead of it when going in
		int x = part.fx, y = part.fy;
		if (going){
			x = column(part.cell) - column(boss.hole());
			y = row(part.cell) - row(boss.hole());
		}

		if (coming || going){
			if (lie(x, y) == UPRIGHT){
				//its frames 7 to 10 are 4 to 7 here
				showRising( (y < 0 ? 8 : 0) + index(part.neck, 108, 68) - 3, part.x, part.y );
			} else {
				face( part.neck, x < 0 );
				showBig( part.neck, part.point(), x < 0 ? 42 : 66 );
			}
		} else if (lie(part.fx, part.fy) == SIDE){
			face( part, part.fx < 0 );
			show( part );
		} else {
			int first = part.k == 1 ? 60 : 75;
			if (lie(part.fx, part.fy) == DIAGONAL) first += 30;
			if (part.fy < 0) first += 75;
			showTurned( first + index(part, 44, 40), part.x, part.y, part.fx < 0, true );
		}
	}

	private void showHead( boolean down ){
		if (!down && bursting) {
			face( burst, flipHorizontal );
			PointF at = point();
			at.x += flipHorizontal ? 10 : -10;
			showBig( burst, at, 44 );
		} else if (!down && !boss.diving() && boss.segment(1) == -1) {
			//no frames of its own for these while half out, so it lunges or rears
			PointF at = point();
			if (curAnim == roar) at.y -= 3;
			if (lie(headX, headY) == UPRIGHT){
				if (curAnim == attack) at.y += headY < 0 ? -4 : 4;
				int frame = index(neck, 108, 68);
				showRising( (headY < 0 ? 8 : 0) + (frame < 3 ? frame : frame - 3), at.x, at.y );
			} else {
				face( neck, flipHorizontal );
				if (curAnim == attack) at.x += flipHorizontal ? -4 : 4;
				showBig( neck, at, flipHorizontal ? 42 : 66 );
			}
		} else if (lie(viewX, viewY) != SIDE) {
			int first = viewY < 0 ? 30 : 0;
			if (lie(viewX, viewY) == DIAGONAL) first += 210;
			showTurned( first + index(this, 44, 40), x, y, viewX < 0, true );
		} else {
			face( this, viewX < 0 );
			super.draw();
		}
	}

	//a plate or two between a part and the one ahead of it, as {height, PLATE, x, y, frame}
	private void joint( ArrayList<float[]> pieces, Part part, float x, float y ){
		if (!part.joined || part.cell == -1 || part.sinking) return;
		//they break up along with the part
		int frame = (part.rises ? 195 : 120) + (part.dying() ? index(part, 44, 40) : 0);
		//side on its long enough to only need the one
		boolean level = lie(part.fx, part.fy) == SIDE && Math.abs(y - part.y) < 12;
		for (float t = level ? 0.7f : 0.36f; t < 1; t += 0.28f){
			float px = part.x + (x - part.x)*t;
			float py = part.y + (y - part.y)*t;
			pieces.add( new float[]{ py + 20.5f, PLATE, px, py, frame } );
		}
	}

	//the next part to go waits short of the hole, plates fill in with the last one already going under.
	// side on the parts are long enough to reach
	private void reachHole( ArrayList<float[]> pieces ){
		Part next = boss.segment(1) != -1 ? body : tail;
		if (next.cell == -1 || next.sinking || body.sinking) return;
		int dx = column(boss.hole()) - column(next.cell);
		int dy = row(boss.hole()) - row(next.cell);
		if ((dx == 0 && dy == 0) || (dy == 0 && lie(next.fx, next.fy) == SIDE)) return;

		PointF end = worldToCamera(boss.hole());
		int frame = dy < 0 ? 195 : 120;
		for (float t = 0.4f; t < 0.9f; t += 0.3f){
			float py = next.y + (end.y - next.y)*t;
			pieces.add( new float[]{ py + 20.5f, PLATE, next.x + (end.x - next.x)*t, py, frame } );
		}
		pieces.add( new float[]{ end.y + 20.5f, PLATE, end.x, end.y, frame + (dy > 0 ? 6 : 7) } );
	}

	@Override
	public void draw() {
		if (boss == null) {
			super.draw();
			return;
		}

		//lowest on the screen goes on top. the head is over everything, only the one
		// facing up goes under. everything goes down into the head's hole, so that's under it all
		boolean down = curAnim == dive || curAnim == hole;
		ArrayList<float[]> pieces = new ArrayList<>();
		if (tail.cell != -1) pieces.add( new float[]{ tail.y + 21, TAIL } );
		if (body.cell != -1){
			if (corner && !body.sinking){
				pieces.add( new float[]{ body.y + 20.8f, PLATE, body.x, body.y,
						(body.fy < 0 ? 195 : 120) + index(body, 44, 40) } );
			} else {
				pieces.add( new float[]{ body.y + 21, BODY } );
			}
		}
		float head = lie(viewX, viewY) != UPRIGHT ? Float.MAX_VALUE : y + 21 + (viewY < 0 ? -2 : 2);
		pieces.add( new float[]{ down ? -Float.MAX_VALUE : head, HEAD } );
		if (body.cell != -1 && !body.sinking) joint( pieces, tail, body.x, body.y );
		if (!down && !bursting){
			float nx = x + shiftX + neckX, ny = y + shiftY + neckY;
			joint( pieces, body, nx, ny );
			//seen from the side its neck is a flat cut, so the last plate goes round that
			if (viewY == 0 && body.joined && body.cell != -1){
				pieces.add( new float[]{ Float.MAX_VALUE, PLATE, nx, ny, (body.rises ? 195 : 120) + (curAnim == die ? index(body, 44, 40) : 0) } );
			}
		}
		if (curAnim == hole && boss.diving()) reachHole( pieces );

		Collections.sort( pieces, new Comparator<float[]>() {
			@Override
			public int compare( float[] a, float[] b ) {
				return Float.compare( a[0], b[0] );
			}
		} );
		for (float[] piece : pieces){
			switch ((int) piece[1]){
				case HEAD:
					if (!down){ x += shiftX; y += shiftY; }
					showHead( down );
					if (!down){ x -= shiftX; y -= shiftY; }
					break;
				case BODY:  showPart( body );                                   break;
				case TAIL:  showPart( tail );                                   break;
				default:    showTurned( (int) piece[4], piece[2], piece[3], false, false );
			}
		}

		gust.camera = camera();
		gust.draw();
	}

	@Override
	public void die() {
		bursting = false;
		super.die();
		body.die();
		tail.die();
	}

	@Override
	public void destroy() {
		super.destroy();
		body.destroy();
		tail.destroy();
		body.neck.destroy();
		turned.destroy();
		rising.destroy();
		burst.destroy();
		neck.destroy();
		gust.destroy();
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == dive) play( hole );
		else if (anim == roar) idle();
		super.onComplete( anim );
	}

	@Override
	public int blood() {
		return BLOOD;
	}

	private class Part extends CharSprite {

		//1 body, 2 tail
		private final int k;
		//where it is or is heading, -1 when not shown
		private int cell = -1;
		private boolean sinking = false;

		private PointF from, to;
		private float moved = 1;
		private float time = 0.1f;
		private float still = 0;

		//which way it lies, and whether plates join it to the part ahead
		private int fx = 1, fy = 0;
		private boolean joined = false;
		private boolean rises = false;

		private final Animation under;
		private final Animation out;

		private final MovieClip neck = new MovieClip( Assets.Sprites.RIME_HALFOUT );

		private Part( int k ){
			super();
			this.k = k;

			texture( k == 1 ? Assets.Sprites.RIME_BODY : Assets.Sprites.RIME_TAIL );
			TextureFilm frames = new TextureFilm( texture, 44, 40 );

			idle = new Animation( 3, true );
			idle.frames( frames, 0, 1 );

			run = new Animation( 8, true );
			run.frames( frames, 2, 3, 4, 5 );

			under = new Animation( 8, false );
			under.frames( frames, 6, 7, 8 );

			out = new Animation( 8, false );
			out.frames( frames, 9, 10 );

			die = new Animation( 8, false );
			die.frames( frames, 11, 12, 13, 14 );

			TextureFilm half = new TextureFilm( neck.texture, 108, 68 );
			neck.play( new MovieClip.Animation( 4, true ).frames( half, 7, 8, 9, 10 ) );

			renderShadow = true;
			shadowWidth = 0.9f;
			play( idle );
		}

		//left as it was if there's nothing to go by
		private void turn( int x, int y ){
			if (x != 0 || y != 0){
				fx = x;
				fy = y;
			}
		}

		private boolean dying(){
			return curAnim == die;
		}

		private void follow( boolean snap ){
			int now = boss.segment(k);
			if (now == -1){
				if (cell != -1 && !sinking){
					if (boss.diving()) sink( boss.hole() );
					else               cell = -1;
				}
				return;
			}
			if (cell == now && !sinking) return;

			if (cell == -1 || snap){
				cell = now;
				point( RimecrawlerSprite.this.worldToCamera(now) );
				moved = 1;
				play( k == 2 && !snap ? out : idle, true );
			} else {
				go( now );
				play( run );
			}
			sinking = false;
		}

		private void go( int next ){
			from = point();
			to = RimecrawlerSprite.this.worldToCamera(next);
			time = 0.1f * Math.max(1, Dungeon.level.distance(cell, next));
			moved = 0;
			cell = next;
		}

		//up to the hole, and down it
		private void sink( int hole ){
			if (cell == -1 || sinking) return;
			sinking = true;
			if (cell != hole){
				go( hole );
				play( run );
			} else {
				play( under );
			}
		}

		@Override
		public void update() {
			super.update();
			neck.update();
			if (moved < 1){
				moved = Math.min( 1, moved + Game.elapsed/time );
				point( PointF.inter( from, to, moved ) );
				still = 0;
				if (moved == 1 && sinking) play( under );
			} else if (curAnim == run && !sinking){
				still += Game.elapsed;
				if (still > 0.2f) idle();
			}
		}

		@Override
		public void onComplete( Animation anim ) {
			if (anim == under){
				cell = -1;
				sinking = false;
			} else if (anim == out){
				idle();
			}
		}

		@Override
		public int blood() {
			return BLOOD;
		}
	}

	public static class Floor extends Group {

		//all read off the tunnel, so it is still there after a load
		private final Rimecrawler.Tunnel tunnel;

		private final HashMap<Rimecrawler.Patch, ArrayList<Spike>> patches = new HashMap<>();

		private final MovieClip[] quake = new MovieClip[4];
		private final MovieClip crack = new MovieClip( Assets.Sprites.RIME_BURST );
		private final MovieClip.Animation cracking;
		private int cracked = -1;

		public Floor( Rimecrawler.Tunnel tunnel ){
			this.tunnel = tunnel;

			TextureFilm big = new TextureFilm( crack.texture, 88, 68 );
			cracking = new MovieClip.Animation( 10, false ).frames( big, 0, 0, 0, 0, 1 );
			crack.visible = false;
			add( crack );

			for (int i = 0; i < 4; i++){
				quake[i] = new MovieClip( Assets.Sprites.RIME_QUAKE );
				TextureFilm frames = new TextureFilm( quake[i].texture, 16, 16 );
				quake[i].play( new MovieClip.Animation( 12, true ).frames( frames, i, (i+1)%4, (i+2)%4, (i+3)%4 ) );
				quake[i].visible = false;
				add( quake[i] );
			}
		}

		@Override
		public void update() {
			boolean gone = Dungeon.level.blobs.get(Rimecrawler.Tunnel.class) != tunnel;

			ArrayList<Rimecrawler.Patch> now = new ArrayList<>();
			if (!gone){
				for (Rimecrawler.Patch patch : tunnel.patches.toArray(new Rimecrawler.Patch[0])){
					now.add(patch);
					if (!patches.containsKey(patch)) patches.put( patch, spikes(patch) );
				}
			}
			for (Rimecrawler.Patch patch : patches.keySet().toArray(new Rimecrawler.Patch[0])){
				if (now.contains(patch)) continue;
				for (Spike spike : patches.remove(patch)){
					spike.sink();
				}
			}

			int shook = gone || tunnel.boss == null ? -1 : tunnel.shook;
			for (int i = 0; i < 4; i++){
				quake[i].visible = false;
				if (shook == -1) continue;
				int cell = MobPart.square(shook)[i];
				if (Dungeon.level.solid[cell]) continue;
				quake[i].visible = true;
				quake[i].point( DungeonTilemap.tileToWorld(cell) );
			}

			int emerge = gone ? -1 : tunnel.emerge;
			crack.visible = emerge != -1;
			if (emerge != -1 && emerge != cracked){
				//lined up with where the head will burst out
				int size = DungeonTilemap.SIZE;
				crack.x = (emerge % Dungeon.level.width() + 1) * size - 44;
				crack.y = (emerge / Dungeon.level.width() + 1) * size - 68;
				crack.play( cracking, true );
			}
			cracked = emerge;

			super.update();

			//only the quake and the crack are left
			if (gone && countLiving() <= 5){
				killAndErase();
			}
		}

		//a tile at a time, so there are none on pillars
		private ArrayList<Spike> spikes( Rimecrawler.Patch patch ){
			ArrayList<Spike> found = new ArrayList<>();
			for (int dy = 0; dy < 2; dy++){
				for (int dx = 0; dx < 2; dx++){
					int cell = patch.pos + dx - (1-dy)*Dungeon.level.width();
					if (!patch.covers(cell)) continue;
					Spike spike = new Spike( patch.left >= 4 );
					spike.x = (cell % Dungeon.level.width()) * DungeonTilemap.SIZE;
					spike.y = (cell / Dungeon.level.width()) * DungeonTilemap.SIZE - 4;
					add( spike );
					found.add( spike );
				}
			}
			return found;
		}
	}

	private static class Spike extends MovieClip {

		private final Animation stand;
		private final Animation down;
		//once sinking, how long it has left
		private float sinking = -1;

		private Spike( boolean fresh ){
			super( Assets.Sprites.RIME_SPIKES );

			TextureFilm frames = new TextureFilm( texture, 16, 20 );
			//a violet glint now and then
			stand = new Animation( 4, true ).frames( frames, 2, 2, 2, 2, 2, 2, 2, 3 );
			Animation up = new Animation( 10, false ).frames( frames, 0, 1, 2 );
			down = new Animation( 1, false ).frames( frames, 4 );

			play( fresh ? up : stand );
			listener = new Listener() {
				@Override
				public void onComplete( Animation anim ) {
					if (anim != stand && anim != down) play( stand );
				}
			};
		}

		private void sink(){
			sinking = 0.3f;
			play( down );
		}

		@Override
		public void update() {
			super.update();
			if (sinking >= 0 && (sinking -= Game.elapsed) < 0){
				killAndErase();
				destroy();
			}
		}
	}

}
