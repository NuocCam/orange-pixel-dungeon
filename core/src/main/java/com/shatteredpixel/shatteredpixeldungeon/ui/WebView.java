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
package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Web;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.input.PointerEvent;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ScrollArea;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;

//the talent web itself, drawn in one mesh. It is dragged, pinched and tapped here
public class WebView extends Component {

	//from the middle to past the furthest keystone, in the units of web.json
	private static final float EDGE = 395;

	//the regions in their order, then the middle
	public static final int[] COLORS = {0xD75046, 0xE1AA46, 0x966ED7, 0x5FBE5F, 0x5096EB, 0xEBE196, 0xFF9933};

	private static final int GOLD = 0xFFC846, NEXT = 0xF0EBDC, ROAD = 0x7FE0FF, DARK = 0x14100E;

	//half the size of a talent, by its kind
	private static final float[] HALF = {15, 5.5f, 10, 21};

	//where you look. Zoom is kept in parts of the interface's own, 0 before the first look
	private static float lookX, lookY, lookZoom;
	private static HeroClass lookFor;

	//pictures of the big ones as in the mockup: a talent icon, or 1000 and a place on the large buffs
	private static final HashMap<String, Integer> PICTURES = new HashMap<>();
	static {
		String all = "iron_stomach 4 bulwark 3 unbroken 12 heavy_hand 1041 last_wall 9 juggernaut 1020 champions_oath 1057 "
				+ "quick_hands 1045 riposte 2 whirl 16 off_hand 14 clean_cut 1009 all_or_nothing 7 knife_dance 15 "
				+ "first_blood 1026 cutpurse 70 slip_away 1012 loaded_die 107 cold_trail 1015 nobody_there 87 ambusher 66 "
				+ "hunters_eye 40 long_shot 96 pack_bond 98 thornskin 100 second_arrow 102 beastkin 105 stray_magic 104 "
				+ "kindling 49 deep_well 35 overload 50 prism 43 backdraft 1002 open_vein 44 holy_fire 45 "
				+ "second_breath 36 blessed_hands 0 giants_blood 1021 vigil 1048 kinship 161 martyr 163 oathkeeper 165 "
				+ "kin_of_all 1032";
		String[] parts = all.split(" ");
		for (int i = 0; i < parts.length; i += 2) PICTURES.put(parts[i], Integer.parseInt(parts[i+1]));
	}

	//the talent drawn over a spot of the web, else the nearest within reach, -1 if there is none
	public static int nearest( float x, float y, float reach ){
		Web.load();
		int best = -1;
		boolean over = false;
		float least = reach*reach;
		for (int i = 0; i < Web.key.length; i++){
			float dx = Math.abs( Web.x[i] - x ), dy = Math.abs( Web.y[i] - y ), half = HALF[Web.kind[i]];
			float far = dx*dx + dy*dy;
			boolean on = Web.kind[i] == Web.KEYSTONE ? dx + dy <= half
					: Web.kind[i] == Web.NAMED ? Math.max( dx, dy ) <= half
					: far <= half*half;
			if (on && !over || on == over && far <= least){
				over = on;
				least = far;
				best = i;
			}
		}
		return best;
	}

	//points for a whole road
	public static int price( Collection<Integer> road ){
		int price = 0;
		for (int id : road) price += Web.kind[id];
		return price;
	}

	//every talent which has the word in its name or its text
	public static boolean[] matches( String word ){
		Web.load();
		boolean[] found = new boolean[Web.key.length];
		word = word.trim().toLowerCase(Locale.ENGLISH);
		if (word.isEmpty()) return found;
		for (int i = 0; i < found.length; i++){
			found[i] = (Web.name(i) + " " + Web.desc(i)).toLowerCase(Locale.ENGLISH).contains(word);
		}
		return found;
	}

	private final HeroClass cls;

	private Camera web, mini;
	//everything of the web, the little map's back and its frame
	private Shapes shapes, back, frame;
	private Mesh mesh, miniBack, miniMesh, miniFrame;
	private Touch touch;
	private PointerArea miniArea;
	private RenderedTextBlock[] regions;

	//zoom is screen pixels for one unit of the web
	private float winZoom, screenW, screenH, fit;
	private float miniX, miniY, miniSize;
	private int picked = -1;

	public WebView( HeroClass cls ){
		super();
		this.cls = cls;
		if (lookFor != cls){
			lookFor = cls;
			lookZoom = 0;
		}
	}

	@Override
	protected void createChildren() {
		atlas();
		shapes = new Shapes( 3000 );
		back = new Shapes( 1 );
		frame = new Shapes( 8 );

		web = new Camera( 0, 0, 1, 1, 1 );
		mini = new Camera( 0, 0, 1, 1, 1 );
		Camera.add( web );
		Camera.add( mini );

		touch = new Touch();
		add( touch );

		mesh = new Mesh( shapes, web );
		add( mesh );

		regions = new RenderedTextBlock[6];
		for (int i = 0; i < regions.length; i++){
			regions[i] = PixelScene.renderTextBlock( 6 );
			regions[i].hardlight( COLORS[i] );
			add( regions[i] );
		}

		miniBack = new Mesh( back, mini );
		add( miniBack );
		miniMesh = new Mesh( shapes, mini );
		add( miniMesh );
		miniFrame = new Mesh( frame, mini );
		add( miniFrame );

		miniArea = new PointerArea( 0, 0, 0, 0 ){
			@Override
			protected void onPointerDown( PointerEvent event ) {
				onDrag( event );
			}

			@Override
			protected void onDrag( PointerEvent event ) {
				PointF at = mini.screenToCamera( (int)event.current.x, (int)event.current.y );
				lookX = at.x;
				lookY = at.y;
				look();
			}
		};
		add( miniArea );
	}

	@Override
	protected void layout() {
		for (int i = 0; i < regions.length; i++) regions[i].text( Messages.get( Web.class, "region_" + i ) );

		winZoom = camera().zoom;
		Point at = camera().cameraToScreen( x, y );
		screenW = (int)(width * winZoom);
		screenH = (int)(height * winZoom);
		web.x = at.x;
		web.y = at.y;
		web.zoom = 1;
		web.resize( (int)screenW, (int)screenH );
		fit = Math.min( screenW, screenH ) / (2*EDGE);

		touch.x = x;
		touch.y = y;
		touch.width = width;
		touch.height = height;

		miniSize = PixelScene.landscape() ? 40 : 36;

		if (lookZoom == 0){
			//close up, with the hero's start in the lower half. A whole number keeps the icons sharp
			int start = Web.start( cls );
			lookX = Web.x[start] * 1.6f;
			lookY = Web.y[start] * 1.6f;
			lookZoom = Math.max( fit, Math.max( 1, Math.round( 0.75f*winZoom ) ) ) / winZoom;
		}
		look();
	}

	//moves the cameras to where you look, never off the web
	private void look(){
		float zoom = GameMath.gate( fit, lookZoom*winZoom, Math.max( 1.5f*winZoom, 2*fit ) );
		lookZoom = zoom / winZoom;
		float halfW = screenW / zoom / 2, halfH = screenH / zoom / 2;
		lookX = halfW >= EDGE ? 0 : GameMath.gate( halfW - EDGE, lookX, EDGE - halfW );
		lookY = halfH >= EDGE ? 0 : GameMath.gate( halfH - EDGE, lookY, EDGE - halfH );

		web.zoom( zoom );
		//on whole pixels, or lines and dots shimmer
		web.scroll.set( Math.round( (lookX - halfW)*zoom ) / zoom, Math.round( (lookY - halfH)*zoom ) / zoom );
		web.update();

		//names of the regions, out past their last talents
		for (int i = 0; i < regions.length; i++){
			double angle = Math.toRadians( -104 + 60*i );
			float sx = toScreenX( 405*(float)Math.cos( angle ) ), sy = toScreenY( 405*(float)Math.sin( angle ) );
			//one just past an edge is pushed back in, the whole web has some there
			regions[i].visible = sx >= x && sx <= right() && sy >= y - 8 && sy <= bottom() + 8;
			regions[i].setPos( GameMath.gate( x + 1, sx - regions[i].width()/2, right() - regions[i].width() - 1 ),
					GameMath.gate( y + 1, sy - regions[i].height()/2, bottom() - regions[i].height() - 1 ) );
			PixelScene.align( regions[i] );
		}

		//not while you see all of it, or over the picked talent
		boolean map = zoom > fit*1.15f && (picked == -1 || !covers( picked, miniX, miniY, miniSize, miniSize ));
		miniBack.visible = miniMesh.visible = miniFrame.visible = miniArea.active = map;
		if (!map) return;

		//a white box for what you see, in the units of the web
		float line = winZoom / mini.zoom;
		float l = Math.max( -EDGE, lookX - halfW ), r = Math.min( EDGE, lookX + halfW );
		float t = Math.max( -EDGE, lookY - halfH ), b = Math.min( EDGE, lookY + halfH );
		frame.count = 0;
		frame.box( -EDGE, -EDGE, EDGE, EDGE, line, solid( 0x5A5E60 ) );
		frame.box( l, t, r, b, line, solid( 0xD0D0D0 ) );
		frame.dirty = true;
	}

	//where the little map is, in the window
	public void minimap( float left, float top ){
		miniX = left;
		miniY = top;
		miniArea.x = left;
		miniArea.y = top;
		miniArea.width = miniArea.height = miniSize;

		Point at = camera().cameraToScreen( left, top );
		mini.x = at.x;
		mini.y = at.y;
		mini.zoom = 1;
		mini.resize( (int)(miniSize*winZoom), (int)(miniSize*winZoom) );
		mini.zoom( miniSize*winZoom / (2*EDGE) );
		mini.scroll.set( -EDGE, -EDGE );
		mini.update();

		back.count = 0;
		back.rect( 0, 0, EDGE, solid( brown( 0.35f ) ) );
		back.dirty = true;
		look();
	}

	public float minimapSize(){
		return miniSize;
	}

	private float toScreenX( float wx ){
		return x + (wx - web.scroll.x) * web.zoom / winZoom;
	}

	private float toScreenY( float wy ){
		return y + (wy - web.scroll.y) * web.zoom / winZoom;
	}

	//where a talent is in the window, and how far it reaches from there
	public float screenX( int id ){
		return toScreenX( Web.x[id] );
	}

	public float screenY( int id ){
		return toScreenY( Web.y[id] );
	}

	public float screenHalf( int id ){
		return (HALF[Web.kind[id]] + 3) * web.zoom / winZoom;
	}

	//whether that box of the window is over any of the talent
	public boolean covers( int id, float left, float top, float width, float height ){
		float sx = screenX( id ), sy = screenY( id ), half = screenHalf( id );
		return sx + half > left && sx - half < left + width && sy + half > top && sy - half < top + height;
	}

	//the whole web at once
	public void fit(){
		lookZoom = fit / winZoom;
		lookX = lookY = 0;
		look();
	}

	//by interface pixels
	public void pan( float dx, float dy ){
		lookX += dx * winZoom / web.zoom;
		lookY += dy * winZoom / web.zoom;
		look();
	}

	//around a spot of the screen, which stays where it is
	public void zoom( float factor, float screenX, float screenY ){
		PointF held = web.screenToCamera( (int)screenX, (int)screenY );
		float was = web.zoom;
		lookZoom *= factor;
		look();
		lookX = held.x + (lookX - held.x) * was / web.zoom;
		lookY = held.y + (lookY - held.y) * was / web.zoom;
		look();
	}

	public void zoom( float factor ){
		zoom( factor, web.x + screenW/2, web.y + screenH/2 );
	}

	//-1 for a tap on nothing
	protected void onTap( int id ){
	}

	//rebuilds the mesh. The road is what picking an unowned talent would buy, found is null without a search
	public void show( int picked, ArrayList<Integer> road, boolean[] found ){
		this.picked = picked;
		HashSet<Integer> owned = Web.owned( cls );
		int start = Web.start( cls );
		int[] spent = new int[COLORS.length];
		for (int id : owned) spent[Web.region[id]] += Web.kind[id];

		//one step from what is owned
		boolean[] next = new boolean[Web.key.length];
		for (int i = 0; i < Web.links.length; i++){
			int a = Web.links[i], b = Web.links[i^1];
			if ((owned.contains(b) || b == start) && !owned.contains(a) && Web.kind[a] != Web.START
					&& Web.opens[a] == 0 && !Web.asleep(a) && spent[Web.region[a]] + Web.kind[a] <= Web.LIMIT){
				next[a] = true;
			}
		}

		shapes.count = 0;
		//a soft tint for each region, and a dark middle
		for (int i = 0; i < 6; i++){
			int tint = shade( COLORS[i], 0.08f ) + brown( 0.42f );
			for (int step = 0; step < 10; step++){
				double a = Math.toRadians( -150 + 60*i + 6*step ), b = Math.toRadians( -150 + 60*i + 6*(step+1) );
				float ax = 420*(float)Math.cos(a), ay = 420*(float)Math.sin(a);
				float bx = 420*(float)Math.cos(b), by = 420*(float)Math.sin(b);
				shapes.quad( 0, 0, ax, ay, bx, by, bx, by, solid( tint ) );
			}
		}
		for (int step = 0; step < 24; step++){
			double a = Math.toRadians( 15*step ), b = Math.toRadians( 15*(step+1) );
			float bx = 44*(float)Math.cos(b), by = 44*(float)Math.sin(b);
			shapes.quad( 0, 0, 44*(float)Math.cos(a), 44*(float)Math.sin(a), bx, by, bx, by, solid( brown( 0.3f ) ) );
		}

		//lines, the ones which matter on top
		int from = -1;
		ArrayList<Integer> way = new ArrayList<>(road);
		if (!way.isEmpty()){
			for (int i = 0; i < Web.links.length; i++){
				if (Web.links[i] == way.get(0) && (owned.contains(Web.links[i^1]) || Web.links[i^1] == start)){
					from = Web.links[i^1];
				}
			}
			way.add( 0, from );
		}
		for (int i = 0; i < Web.links.length; i += 2){
			int a = Web.links[i], b = Web.links[i+1];
			boolean hasA = owned.contains(a) || a == start, hasB = owned.contains(b) || b == start;
			shapes.line( Web.x[a], Web.y[a], Web.x[b], Web.y[b], 4, solid( DARK ) );
			if (hasA && hasB) continue;
			shapes.line( Web.x[a], Web.y[a], Web.x[b], Web.y[b], 2, solid( brown( hasA || hasB ? 2.2f : 1.15f ) ) );
		}
		for (int i = 1; i < way.size(); i++){
			int a = way.get(i-1), b = way.get(i);
			shapes.line( Web.x[a], Web.y[a], Web.x[b], Web.y[b], 2, solid( ROAD ) );
		}
		for (int i = 0; i < Web.links.length; i += 2){
			int a = Web.links[i], b = Web.links[i+1];
			if ((owned.contains(a) || a == start) && (owned.contains(b) || b == start)){
				shapes.line( Web.x[a], Web.y[a], Web.x[b], Web.y[b], 2, solid( GOLD ) );
			}
		}

		for (int i = 0; i < Web.key.length; i++){
			int kind = Web.kind[i];
			float wx = Web.x[i], wy = Web.y[i], half = HALF[kind];
			int color = COLORS[Web.region[i]];
			boolean has = owned.contains(i) || i == start;
			boolean onRoad = way.contains(i);
			//opens with a Tide, or sleeps
			boolean later = kind != Web.START && (Web.opens[i] > 0 || Web.asleep(i));
			boolean hit = found != null && found[i];
			boolean lit = found != null ? hit : has || next[i] || onRoad;

			int shape = kind == Web.NAMED ? SQUARE : kind == Web.KEYSTONE ? DIAMOND : DISC;
			//a ring around the picked one, a glow around what the search found
			if (i == picked || hit){
				shapes.rect( wx, wy, half + 3, uv( shape, half + 3, i == picked ? 0xFFFFFF : ROAD ) );
			}
			shapes.rect( wx, wy, half + 1, uv( shape, half + 1, DARK ) );

			int rim = has ? GOLD
					: onRoad ? ROAD
					: next[i] ? NEXT
					: kind == Web.SMALL ? brown( later ? 0.8f : 1.3f )
					: kind == Web.START ? shade( color, 0.6f )
					: shade( color, later ? 0.4f : 0.7f );
			if (found != null && !hit) rim = shade( rim, 0.55f );

			if (kind == Web.SMALL){
				float light = found != null ? (hit ? 1 : 0.3f)
						: has ? 1 : next[i] || onRoad ? 0.75f : later ? 0.3f : 0.5f;
				shapes.rect( wx, wy, half, uv( DISC, half, rim ) );
				shapes.rect( wx, wy, half - 1, uv( GEM, half - 1, shade( color, light ) ) );
			} else if (kind == Web.START){
				shapes.rect( wx, wy, half, uv( DISC, half, rim ) );
				shapes.rect( wx, wy, half - 2, uv( DISC, half - 2, DARK ) );
				RectF face = avatar( HeroClass.valueOf( Web.key[i].toUpperCase(Locale.ENGLISH) ), i == start );
				shapes.quad( wx-6, wy-7.5f, wx+6, wy-7.5f, wx+6, wy+7.5f, wx-6, wy+7.5f, face );
			} else {
				if (kind == Web.KEYSTONE){
					shapes.rect( wx, wy, half, uv( DIAMOND, half, rim ) );
					shapes.rect( wx, wy, half - 2, uv( DIAMOND, half - 2, brown( 0.6f ) ) );
				}
				shapes.rect( wx, wy, 8, icon( Web.key[i], lit ) );
				//the same frame as a talent button
				if (kind == Web.NAMED) shapes.rect( wx, wy, half, button( rim ) );
			}
		}
		shapes.dirty = true;
	}

	//what is drawn on a talent, for its card
	public Image picture( int id ){
		Image image = new Image( atlas() );
		if (Web.kind[id] == Web.SMALL){
			image.frame( uv( GEM, 5, COLORS[Web.region[id]] ) );
		} else if (Web.kind[id] == Web.START){
			image.frame( avatar( HeroClass.valueOf( Web.key[id].toUpperCase(Locale.ENGLISH) ), true ) );
		} else {
			image.frame( icon( Web.key[id], true ) );
		}
		//all of them fit a square of 16, a small one is just a dot in it
		image.scale.set( (Web.kind[id] == Web.SMALL ? 10f : 16f) / Math.max( image.width, image.height ) );
		return image;
	}

	@Override
	public void destroy() {
		super.destroy();
		Camera.remove( web );
		Camera.remove( mini );
		shapes.delete();
		back.delete();
		frame.delete();
	}

	private class Touch extends ScrollArea {

		//the second finger of a pinch
		private PointerEvent other;
		private boolean moved;
		private float lastX, lastY, span, zoomThen;

		private Touch(){
			super( 0, 0, 0, 0 );
		}

		@Override
		protected void onScroll( ScrollEvent event ) {
			//a window on top has the wheel
			if (covered()) return;
			WebView.this.zoom( (float)Math.pow( 1.15, -event.amount ), event.pos.x, event.pos.y );
		}

		@Override
		protected void onPointerDown( PointerEvent event ) {
			if (event == curEvent){
				moved = false;
				other = null;
			} else if (other == null){
				other = event;
				moved = true;
				span = Math.max( 1, PointF.distance( curEvent.current, other.current ) );
				zoomThen = lookZoom;
				lastX = (curEvent.current.x + other.current.x) / 2;
				lastY = (curEvent.current.y + other.current.y) / 2;
			}
		}

		@Override
		protected void onDrag( PointerEvent event ) {
			float toX = event.current.x, toY = event.current.y;
			if (other != null){
				toX = (toX + other.current.x) / 2;
				toY = (toY + other.current.y) / 2;
				WebView.this.zoom( zoomThen * PointF.distance( event.current, other.current ) / span / lookZoom,
						toX, toY );
			} else if (!moved){
				if (PointF.distance( event.current, event.start ) <= winZoom*5) return;
				moved = true;
				lastX = event.start.x;
				lastY = event.start.y;
			}
			lookX += (lastX - toX) / web.zoom;
			lookY += (lastY - toY) / web.zoom;
			lastX = toX;
			lastY = toY;
			look();
		}

		@Override
		protected void onPointerUp( PointerEvent event ) {
			if (other != null && (event == other || event == curEvent)){
				//the finger which stays drags on, and is never a tap
				if (event == curEvent) curEvent = other;
				other = null;
				lastX = curEvent.current.x;
				lastY = curEvent.current.y;
			}
		}

		@Override
		protected void onClick( PointerEvent event ) {
			if (moved) return;
			PointF at = web.screenToCamera( (int)event.current.x, (int)event.current.y );
			//9 units, but never less than a finger needs when the whole web is in view
			onTap( nearest( at.x, at.y, Math.max( 9, 6*winZoom/web.zoom ) ) );
		}
	}

	//true while another window lies over the web
	protected boolean covered(){
		return false;
	}

	// *** the picture of everything: shapes and icons painted as they are first needed ***

	private static final String ATLAS = "mayhem_web";
	private static final int DISC = 0, SQUARE = 1, DIAMOND = 2, GEM = 3;
	//cells of 48, 21 in a row
	private static final int CELL = 48, SIZE = 1024;
	private static final HashMap<Long, RectF> cells = new HashMap<>();
	//painted since it was last sent to the graphics card
	private static boolean stale;

	private static SmartTexture atlas(){
		if (!TextureCache.contains( ATLAS )){
			cells.clear();
			SmartTexture tx = TextureCache.create( ATLAS, SIZE, SIZE );
			tx.filter( Texture.NEAREST, Texture.NEAREST );
			tx.bitmap.setBlending( Pixmap.Blending.None );
		}
		return TextureCache.get( ATLAS );
	}

	private static int shade( int color, float by ){
		return (Math.min( 255, (int)(((color >> 16) & 0xFF) * by) ) << 16)
				| (Math.min( 255, (int)(((color >> 8) & 0xFF) * by) ) << 8)
				| Math.min( 255, (int)((color & 0xFF) * by) );
	}

	//the color inside the game's windows, which is grey in the old style
	private static int brown( float by ){
		return shade( TextureCache.get( Assets.Interfaces.chrome() ).bitmap.getPixel( 10, 10 ) >>> 8, by );
	}

	//one point in the middle of a square, for lines and blocks
	private static RectF solid( int color ){
		RectF square = uv( SQUARE, 4, color );
		float u = (square.left + square.right)/2, v = (square.top + square.bottom)/2;
		return new RectF( u, v, u, v );
	}

	//hard pixels, one for each unit of the web
	private static RectF uv( int shape, float half, int color ){
		SmartTexture tx = atlas();
		int size = (int)(2*half);
		long key = ((long)(shape*100 + size) << 32) | color;
		RectF uv = cells.get( key );
		if (uv != null) return uv;

		int left = cells.size() % 21 * CELL, top = cells.size() / 21 * CELL;
		for (int y = 0; y < size; y++){
			for (int x = 0; x < size; x++){
				float dx = Math.abs( x + 0.5f - half ), dy = Math.abs( y + 0.5f - half );
				boolean inside;
				if (shape == DIAMOND)      inside = dx + dy <= half;
				else if (shape == SQUARE)  inside = dx + dy < size - 1;
				else                       inside = dx*dx + dy*dy <= half*half;
				int pixel = color;
				if (shape == GEM){
					//light from the top left
					if (x + y < size*0.6f)       pixel = shade( color, 1.35f );
					else if (x + y > size*1.25f) pixel = shade( color, 0.7f );
				}
				tx.bitmap.drawPixel( left + x, top + y, inside ? (pixel << 8) | 0xFF : 0 );
			}
		}
		return keep( key, tx, left, top, size, size );
	}

	//the frame of a talent button in another color
	private static RectF button( int color ){
		SmartTexture tx = atlas();
		long key = ((SPDSettings.orangeInterface() ? 5L : 6L) << 48) | color;
		RectF uv = cells.get( key );
		if (uv != null) return uv;

		int left = cells.size() % 21 * CELL, top = cells.size() / 21 * CELL;
		Pixmap source = TextureCache.get( Assets.Interfaces.talentButton() ).bitmap;
		for (int y = 0; y < 20; y++){
			for (int x = 0; x < 20; x++){
				int pixel = source.getPixel( x, y );
				int most = Math.max( pixel >>> 24, Math.max( (pixel >>> 16) & 0xFF, (pixel >>> 8) & 0xFF ) );
				tx.bitmap.drawPixel( left + x, top + y, (shade( color, most/200f ) << 8) | (pixel & 0xFF) );
			}
		}
		return keep( key, tx, left, top, 20, 20 );
	}

	private static RectF keep( long key, SmartTexture tx, int left, int top, int w, int h ){
		stale = true;
		RectF uv = tx.uvRectBySize( left, top, w, h );
		cells.put( key, uv );
		return uv;
	}

	//cuts a piece of a game picture into the atlas, greyed when it isn't lit
	private static RectF cut( long key, String sheet, int fromX, int fromY, int w, int h, boolean lit ){
		SmartTexture tx = atlas();
		RectF uv = cells.get( key );
		if (uv != null) return uv;

		int left = cells.size() % 21 * CELL, top = cells.size() / 21 * CELL;
		//kept by the cache, reading the png again for each icon is slow
		Pixmap source = TextureCache.get( sheet ).bitmap;
		for (int y = 0; y < h; y++){
			for (int x = 0; x < w; x++){
				int pixel = source.getPixel( fromX + x, fromY + y );
				if (!lit){
					int r = pixel >>> 24, g = (pixel >>> 16) & 0xFF, b = (pixel >>> 8) & 0xFF;
					int grey = (int)((0.3f*r + 0.6f*g + 0.1f*b) * 0.4f) + 14;
					pixel = (((grey + r/8) << 24) | ((grey + g/8) << 16) | ((grey + b/8) << 8)) | (pixel & 0xFF);
				}
				tx.bitmap.drawPixel( left + x, top + y, pixel );
			}
		}
		return keep( key, tx, left, top, w, h );
	}

	private static RectF icon( String name, boolean lit ){
		int icon = PICTURES.containsKey( name ) ? PICTURES.get( name ) : 0;
		long key = (3L << 48) | (icon*2 + (lit ? 1 : 0));
		if (icon >= 1000){
			return cut( key, Assets.Interfaces.BUFFS_LARGE, (icon-1000)%16*16, (icon-1000)/16*16, 16, 16, lit );
		}
		return cut( key, Assets.Interfaces.TALENT_ICONS, icon%32*16, icon/32*16, 16, 16, lit );
	}

	//the face of the hero, as on the save list in light armor
	private static RectF avatar( HeroClass cls, boolean lit ){
		return cut( (4L << 48) | (cls.ordinal()*2 + (lit ? 1 : 0)), cls.spritesheet(), 0, 15, 12, 15, lit );
	}

	// *** quads of one texture, drawn in one go ***

	private static class Shapes {

		private final FloatBuffer quads;
		private final float[] v = new float[16];
		private Vertexbuffer buffer;
		private int count;
		private boolean dirty;

		private Shapes( int most ){
			quads = Quad.createSet( most );
		}

		private void quad( float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4, RectF uv ){
			v[0] = x1; v[1] = y1; v[2] = uv.left;  v[3] = uv.top;
			v[4] = x2; v[5] = y2; v[6] = uv.right; v[7] = uv.top;
			v[8] = x3; v[9] = y3; v[10] = uv.right; v[11] = uv.bottom;
			v[12] = x4; v[13] = y4; v[14] = uv.left; v[15] = uv.bottom;
			((Buffer)quads).limit( quads.capacity() );
			((Buffer)quads).position( count*16 );
			quads.put( v );
			count++;
		}

		private void rect( float x, float y, float half, RectF uv ){
			quad( x-half, y-half, x+half, y-half, x+half, y+half, x-half, y+half, uv );
		}

		private void line( float x1, float y1, float x2, float y2, float thick, RectF uv ){
			float length = (float)Math.hypot( x2-x1, y2-y1 );
			float ox = (y1-y2) / length * thick/2, oy = (x2-x1) / length * thick/2;
			quad( x1+ox, y1+oy, x2+ox, y2+oy, x2-ox, y2-oy, x1-ox, y1-oy, uv );
		}

		//the four edges of a box, inside it
		private void box( float l, float t, float r, float b, float thick, RectF uv ){
			quad( l, t, r, t, r, t+thick, l, t+thick, uv );
			quad( l, b-thick, r, b-thick, r, b, l, b, uv );
			quad( l, t, l+thick, t, l+thick, b, l, b, uv );
			quad( r-thick, t, r, t, r, b, r-thick, b, uv );
		}

		private void delete(){
			if (buffer != null) buffer.delete();
		}
	}

	private static class Mesh extends Visual {

		private final Shapes shapes;

		private Mesh( Shapes shapes, Camera camera ){
			super( 0, 0, 0, 0 );
			this.shapes = shapes;
			this.camera = camera;
		}

		//it has no box of its own to be off screen with, the camera clips it
		@Override
		public boolean isVisible() {
			return visible;
		}

		@Override
		public void draw() {
			super.draw();
			if (shapes.count == 0) return;
			if (shapes.dirty){
				((Buffer)shapes.quads).position( 0 );
				((Buffer)shapes.quads).limit( shapes.count*16 );
				if (shapes.buffer == null) shapes.buffer = new Vertexbuffer( shapes.quads );
				else                       shapes.buffer.updateVertices( shapes.quads );
				shapes.buffer.updateGLData();
				shapes.dirty = false;
			}

			NoosaScript script = NoosaScript.get();
			SmartTexture tx = atlas();
			if (stale){
				tx.bitmap( tx.bitmap );
				stale = false;
			}
			tx.bind();
			script.camera( camera() );
			script.uModel.valueM4( matrix );
			script.lighting( rm, gm, bm, am, ra, ga, ba, aa );
			script.drawQuadSet( shapes.buffer, shapes.count, 0 );
		}
	}
}
