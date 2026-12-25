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
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BigMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashSet;

public class RimeKnightSprite extends MobSprite {

	public static final int CHARGE = 1, SWEEP = 2, STAB = 3;

	//the drawings are 14 a second
	private static final float TICK = 0.07f;

	//side, down and up
	private final Animation[] shield = new Animation[3];
	private final Animation[] sweepReady = new Animation[3];
	private final Animation[] sweeping = new Animation[3];
	private final Animation[] chargeReady = new Animation[3];
	private final Animation[] charging = new Animation[3];
	private final Animation[] crash = new Animation[3];
	private Animation stabReady;
	private Animation stabbing;
	private Animation pull;

	private TextureFilm frames;
	//the windup to go to once the sword is back out
	private Animation next;
	//called once the blow has landed
	private Callback landing;
	private float landingIn;
	private boolean dazed;
	private float dazedFor;
	private float stopped = 0;

	private Image shadow;
	private Image armor;
	private Image ghost;
	private ColorBlock dot;
	private TextureFilm armorFrames;
	private int armorWas = -1;
	//counts up while the armor is growing on
	private float growing = 1;

	//where a charge set off from, and the way its going
	private float fromX, fromY;
	private int runX, runY;
	private float dustIn;
	private float windup;

	//counts up from the stab, -1 once the shaking is done
	private float stabbed = -1;
	private int stabShakes;
	private boolean spiked;

	//emitters follow him by this and not by his whole frame
	private final Visual body = new Visual( 0, 0, 48, 64 );

	public RimeKnightSprite() {
		super();

		texture( Assets.Sprites.RIME_KNIGHT );

		frames = new TextureFilm( texture, 138, 114 );
		//only his head until hes in the game, for the boss bar and journal
		frames.add( "head", 62, 18, 86, 42 );
		idle = new Animation( 1, true );
		idle.frames( frames, "head" );
		run = idle;
		//copies, or each loop of idle would count as him attacking or dying and fade him out
		attack = die = idle.clone();

		play( idle );
	}

	//frame and ticks
	private Animation anim( boolean looped, int shift, int... shown ){
		int length = 0;
		for (int i = 1; i < shown.length; i += 2) length += shown[i];
		Object[] list = new Object[length];
		int at = 0;
		for (int i = 0; i < shown.length; i += 2){
			for (int t = 0; t < shown[i+1]; t++) list[at++] = shown[i] + shift;
		}
		return new Animation( 14, looped ).frames( frames, list );
	}

	@Override
	public void link( Char ch ) {
		idle = anim( true, 0, 0,4, 1,4, 2,4, 3,4, 4,4, 5,4 );
		run = anim( true, 0, 6,2, 7,2, 8,2, 9,2, 10,2, 11,2, 12,2, 13,2 );
		die = anim( false, 0, 108,3, 109,3, 110,6, 111,4, 112,6, 113,2, 114,2, 115,2, 116,2, 117,2, 118,6 );
		for (int i = 0; i < 3; i++){
			shield[i] = anim( false, 3*i, 99,2, 100,3, 101,2 );
			sweepReady[i] = anim( false, 9*i, 24,2, 25,3, 26,1 );
			sweeping[i] = anim( false, 9*i, 27,1, 28,1, 29,1, 30,6, 31,3, 32,3 );
			chargeReady[i] = anim( false, 16*i, 51,3, 52,2, 53,4, 54,1 );
			charging[i] = anim( true, 16*i, 55,1, 56,1, 57,1, 58,1, 59,1, 60,1 );
			crash[i] = anim( false, 16*i, 61,4, 62,3, 63,2, 64,4, 65,6, 66,1 );
		}
		attack = shield[0];
		stabReady = anim( false, 0, 14,2, 15,2, 16,1 );
		stabbing = anim( false, 0, 17,1, 18,2, 19,14 );
		pull = anim( false, 0, 20,3, 21,3, 22,3, 23,3, 15,3 );
		play( idle );

		super.link( ch );

		//the boss bar does for him
		if (health != null){
			health.killAndErase();
			health = null;
		}
		//his frame is far bigger than he is, so he gets a shadow of his own
		renderShadow = false;

		if (shadow == null){
			if (!TextureCache.contains( "rime_shadow" )){
				SmartTexture tx = TextureCache.create( "rime_shadow", 48, 16 );
				tx.filter( Texture.NEAREST, Texture.NEAREST );
				for (int x = 0; x < 48; x++){
					for (int y = 0; y < 16; y++){
						float dx = (x - 23.5f)/24f, dy = (y - 7.5f)/8f;
						if (dx*dx + dy*dy <= 1) tx.bitmap.drawPixel( x, y, 0x0000005A );
					}
				}
			}
			shadow = new Image( TextureCache.get( "rime_shadow" ) );
			armor = new Image( Assets.Sprites.RIME_ARMOR );
			armorFrames = new TextureFilm( Assets.Sprites.RIME_ARMOR, 107, 94 );
			armor.visible = false;
			ghost = new Image( Assets.Sprites.RIME_KNIGHT );
			dot = new ColorBlock( 1, 1, 0xFFFFFFFF );
		}
		GameScene.effect( new OverWalls( this, 96 ) );
		GameScene.effect( new OverWalls( this, armor, 86 ) );

		RimeKnight knight = (RimeKnight) ch;
		armorWas = knight.armorLeft();
		if (knight.move() != 0){
			ready( knight.move(), knight.dir() );
		} else if (knight.dazed() > 0){
			dazed = true;
			play( crash[face(knight.dir())] );
		}
	}

	//the middle of the frame is the middle of his 2x2, its lower edge is 96px down
	@Override
	public PointF worldToCamera( int cell ) {
		int size = DungeonTilemap.SIZE;
		return new PointF(
				PixelScene.align( Camera.main, (cell % Dungeon.level.width() + 1) * size - 69 ),
				PixelScene.align( Camera.main, (cell / Dungeon.level.width() + 1) * size - 96 ) );
	}

	//turns that way, and says which drawings go with it
	private int face( int dir ){
		flipHorizontal = dir == -1;
		if (dir == 1 || dir == -1) return 0;
		return dir > 0 ? 1 : 2;
	}

	@Override
	public void move( int from, int to ) {
		super.move( from, to );
		motion.interval = 0.25f;
	}

	@Override
	public synchronized void attack( int cell, Callback callback ) {
		int w = Dungeon.level.width();
		//doubled, from the middle of the 2x2
		int x = 2*(cell % w - ch.pos % w) - 1;
		int y = 2*(cell / w - ch.pos / w) + 1;
		int way;
		if (Math.abs(x) >= Math.abs(y)) way = face( x > 0 ? 1 : -1 );
		else                            way = face( y > 0 ? w : -w );
		attack = shield[way];
		animCallback = callback;
		play( attack );
	}

	//windup, held
	public void ready( int move, int dir ) {
		int way = face( dir );
		Animation held;
		if (move == CHARGE)     held = chargeReady[way];
		else if (move == SWEEP) held = sweepReady[way];
		else                    held = stabReady;

		windup = 0;
		if (curAnim == stabbing || curAnim == pull) next = held;
		else                                        play( held );
	}

	//hit when the blade lands
	public void sweep( int dir, Callback hit ) {
		int way = face( dir );
		play( sweeping[way], true );
		landing = hit;
		landingIn = 2*TICK;

		int w = Dungeon.level.width();
		int x = ch.pos % w * DungeonTilemap.SIZE;
		int y = ch.pos / w * DungeonTilemap.SIZE;
		//the 2x4 it hits, the left one is the right one mirrored
		if (dir == 1)       { x += 32; y -= 32; }
		else if (dir == -1) { x -= 64; y -= 32; }
		else if (dir > 0)   { x -= 16; y += 16; }
		else                { x -= 16; y -= 48; }

		TextureFilm film = new TextureFilm( Assets.Sprites.RIME_SLASH, 64, 64 );
		RectF[] swing = new RectF[6];
		for (int i = 0; i < 6; i++) swing[i] = film.get( 6*way + i );
		Flick slash = new Flick( Assets.Sprites.RIME_SLASH, 6*TICK, 0, dir == -1, swing );
		slash.x = x;
		slash.y = y;
		GameScene.effect( slash );
		PixelScene.shake( 3, 0.25f );
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH, 1f, 0.7f );
	}

	//hit once the third ring is up
	public void stab( int[] cells, Callback hit ) {
		next = null;
		play( stabbing, true );
		landing = hit;
		landingIn = cells.length == 0 ? TICK : 9*TICK;
		stabbed = 0;
		stabShakes = 0;
		spiked = cells.length > 0;

		int w = Dungeon.level.width();
		int left = ch.pos % w;
		int bottom = ch.pos / w;
		for (int cell : cells){
			int x = cell % w;
			int y = cell / w;
			//how far out from him, one tile first, then two, then three
			int ring = Math.max( Math.max(left - x, x - left - 1), Math.max(bottom - 1 - y, y - bottom) );
			Spike spike = new Spike( x, y, ring );
			if (y > bottom) GameScene.effect( spike );
			else            GameScene.floorEffect( spike );
		}
	}

	//the ice closes round whoever it caught
	public void encase( Char caught ) {
		if (caught.sprite != null && caught.sprite.visible) GameScene.effect( new Shell( caught ) );
	}

	//stands there for a moment
	public void hold( Callback done ) {
		landing = done;
		landingIn = 8*TICK;
	}

	//from and to are anchors, done on contact
	public void charge( int from, final int to, final int dir, final boolean daze, final Callback done ) {
		final int way = face( dir );
		play( charging[way] );
		fromX = x;
		fromY = y;
		runX = way == 0 ? dir : 0;
		runY = way == 0 ? 0 : (dir > 0 ? 1 : -1);
		final PointF end = worldToCamera( to );
		//240px a second
		parent.add( new PosTweener( this, end, Dungeon.level.distance( from, to ) * DungeonTilemap.SIZE / 240f ){
			@Override
			protected void onComplete() {
				dazed = daze;
				dazedFor = 0;
				play( crash[way] );
				GameScene.sortMobSprites();

				//the middle of him and the bottom of his tiles
				float cx = end.x + 69;
				float by = end.y + 96;
				done.call();

				//where the floor breaks
				float gx = cx + (runX != 0 ? 24*runX : (runY > 0 ? 1 : 0));
				float gy = by + (runX != 0 ? -4 : (runY > 0 ? 14 : -32));
				GameScene.floorEffect( new Heave( gx, gy, dir == -1 ) );

				TextureFilm film = new TextureFilm( Assets.Sprites.RIME_CRASH, 224, 160 );
				RectF[] flying = new RectF[14];
				for (int i = 0; i < 14; i++) flying[i] = film.get( (runX != 0 ? 0 : 14) + i );
				Flick top = new Flick( Assets.Sprites.RIME_CRASH, 14*TICK, 0, dir == -1, flying );
				top.x = gx - 112;
				top.y = gy - 96;
				GameScene.effect( top );

				PixelScene.shake( 6, 0.8f );
				Sample.INSTANCE.play( Assets.Sounds.ROCKS );
				if (SPDSettings.vibration()) Game.vibrate( 200 );
			}
		} );
	}

	//the daze is over
	public void recover() {
		dazed = false;
		idle();
	}

	@Override
	public PointF emoPoint() {
		return new PointF( x + 84, y + 18 );
	}

	@Override
	public Emitter emitter() {
		Emitter emitter = GameScene.emitter();
		if (emitter != null) emitter.pos( body );
		return emitter;
	}

	@Override
	public void update() {
		super.update();
		if (landing != null && (landingIn -= Game.elapsed) <= 0){
			Callback hit = landing;
			landing = null;
			hit.call();
		}
		//walking loops until told otherwise, so settle once its stopped getting anywhere
		if (curAnim == run && !isMoving) {
			stopped += Game.elapsed;
			if (stopped > 0.2f) idle();
		} else {
			stopped = 0;
		}

		if (ch == null) return;

		body.x = x + 45;
		body.y = y + 26;
		dazedFor += Game.elapsed;
		growing += Game.elapsed;

		int left = ((RimeKnight) ch).armorLeft();
		if (left >= 0 && armorWas < 0) {
			growing = 0;
		} else if (visible && armorWas >= 0 && (left < 0 || left > armorWas)){
			Shard.burst( x + 69, y + 50, Shard.ICE, left < 0 ? 24 : 14 );
		}
		armorWas = left;

		if (curAnim == die) return;

		//hes tall, so he fades while the hero or some item is behind him
		int w = Dungeon.level.width();
		int col = Math.round( (x + 69)/DungeonTilemap.SIZE ) - 1;
		int top = Math.round( (y + 96)/DungeonTilemap.SIZE ) - 2;
		boolean hiding = false;
		for (int row = Math.max(0, top - 3); row < top; row++){
			for (int cell = col + row*w; cell <= col + 1 + row*w; cell++){
				hiding |= cell == Dungeon.hero.pos || Dungeon.level.heaps.get( cell ) != null;
			}
		}
		alpha( GameMath.gate( am - 3*Game.elapsed, hiding ? 0.5f : 1f, am + 3*Game.elapsed ) );

		//dust off his heels
		boolean rushing = curAnim == charging[0] || curAnim == charging[1] || curAnim == charging[2];
		boolean braced = curAnim == chargeReady[0] || curAnim == chargeReady[1] || curAnim == chargeReady[2];
		windup += Game.elapsed;
		if (visible && (rushing || (braced && windup > 0.5f)) && (dustIn -= Game.elapsed) <= 0){
			dustIn = rushing ? TICK : 3*TICK;
			int back = flipHorizontal ? -1 : 1;
			if (curAnim == charging[1] || curAnim == chargeReady[1]) back = 0;
			if (curAnim == charging[2] || curAnim == chargeReady[2]) back = 0;
			Emitter dust = GameScene.emitter();
			if (dust != null){
				dust.pos( x + 69 - 20*back - 10, y + 88, 20, 6 );
				dust.burst( Dust.FACTORY, rushing ? 6 : 3 );
			}
		}

		if (stabbed >= 0){
			stabbed += Game.elapsed;
			if (stabShakes == 0 && stabbed >= TICK){
				//the point goes in
				float px = x + 69 + (flipHorizontal ? -9 : 9);
				float py = y + 95;
				Flick crack = new Flick( Assets.Sprites.RIME_CRACK, 1.5f, 1.5f, false );
				crack.x = px - 24;
				crack.y = py - 16;
				GameScene.floorEffect( crack );
				Shard.burst( px, py - 3, Shard.ICE, 16 );
				PixelScene.shake( 5, 0.25f );
				Sample.INSTANCE.play( Assets.Sounds.SHATTER, 0.8f, 0.8f );
				stabShakes = 1;
			} else if (stabShakes > 0 && stabbed >= (1 + 4*stabShakes)*TICK){
				//and one for each ring after
				if (spiked) PixelScene.shake( 2, 0.15f );
				if (++stabShakes > 2) stabbed = -1;
			}
		}
	}

	@Override
	public void draw() {
		if (ch == null){
			super.draw();
			return;
		}

		//whole pixels, and a judder as he hits
		float oldX = x, oldY = y;
		boolean crashed = curAnim == crash[0] || curAnim == crash[1] || curAnim == crash[2];
		x = Math.round( x );
		y = Math.round( y );
		if (crashed && curFrame > 0 && curFrame < 4) x += curFrame == 2 ? -1 : 1;

		shadow.camera = camera();
		shadow.x = x + 45;
		shadow.y = y + 81;
		shadow.am = am;
		shadow.draw();

		//3 of him trailing behind, fading
		if (curAnim == charging[0] || curAnim == charging[1] || curAnim == charging[2]){
			float gone = Math.abs( x - fromX ) + Math.abs( y - fromY );
			for (int i = 3; i > 0; i--){
				float behind = Math.min( gone, 12*i );
				ghost.camera = camera();
				ghost.flipHorizontal = flipHorizontal;
				ghost.frame( frame() );
				ghost.color( 0x2F80D2 );
				ghost.am = (i == 1 ? 0.5f : i == 2 ? 0.3f : 0.18f) * am;
				ghost.x = x - runX*behind;
				ghost.y = y - runY*behind;
				ghost.draw();
			}
		}

		super.draw();

		//108 drawings of the ice whole, then cracked, then nearly gone, in the same order as his own
		armor.visible = armorWas >= 0 && curAnim != die;
		if (armor.visible){
			int shown = growing < 2*TICK ? 2 : growing < 4*TICK ? Math.max( 1, armorWas ) : armorWas;
			int drawing = Math.round( frame().left*texture.width/138 ) + 11*Math.round( frame().top*texture.height/114 );
			armor.camera = camera();
			armor.flipHorizontal = flipHorizontal;
			armor.frame( armorFrames.get( 108*shown + drawing ) );
			copyColor( armor, this );
			//the ice is 8px in and 10px down from the corner of his frame
			armor.x = x + (flipHorizontal ? 23 : 8);
			armor.y = y + 10;
			armor.draw();
		}

		dot.camera = camera();
		if (curAnim == charging[0] || curAnim == charging[1] || curAnim == charging[2]){
			//air split by the shield
			java.util.Random r = new java.util.Random( (int)(x + y) );
			float cx = x + 69, by = y + 96;
			for (int i = 0; i < 7; i++){
				float s = 2*r.nextFloat() - 1;
				float length = 10 + 16*r.nextFloat();
				dot.color( i % 2 == 0 ? 0xFFFFFF : 0xC4F2FF );
				dot.am = am;
				if (runX != 0){
					dot.size( length, 1 );
					dot.x = cx + runX*(30 - 16*Math.abs(s)) - (runX > 0 ? length : 0);
					dot.y = Math.round( by - 32 + 30*s );
				} else {
					dot.size( 1, length );
					dot.x = Math.round( cx + 30*s );
					dot.y = by - 30 + runY*(26 - 14*Math.abs(s)) - (runY > 0 ? length : 0);
				}
				dot.draw();
			}
		}

		//seeing stars
		if (dazed && crashed && dazedFor > 0.6f){
			int way = ((RimeKnight) ch).dir();
			float cx = x + 69 - (Math.abs(way) == 1 ? 10*way : 0);
			for (int i = 0; i < 3; i++){
				double a = (int)(dazedFor/(2*TICK))*0.8 + i*2.1;
				float sx = Math.round( cx + Math.cos(a)*14 );
				float sy = Math.round( y + 32 + Math.sin(a)*4 );
				dot.color( 0xFFEC78 );
				dot.am = am;
				dot.size( 2, 2 );
				dot.x = sx;
				dot.y = sy;
				dot.draw();
				dot.color( 0xFFFAC8 );
				dot.am = am;
				dot.size( 1, 1 );
				dot.y = sy - 1;
				dot.draw();
			}
		}

		x = oldX;
		y = oldY;
	}

	private static void copyColor( Visual to, Visual from ){
		to.rm = from.rm; to.gm = from.gm; to.bm = from.bm; to.am = from.am;
		to.ra = from.ra; to.ga = from.ga; to.ba = from.ba; to.aa = from.aa;
	}

	@Override
	public void destroy() {
		super.destroy();
		if (shadow != null){
			shadow.destroy();
			armor.destroy();
			ghost.destroy();
			dot.destroy();
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == stabbing){
			play( pull );
		} else if (anim == pull){
			play( next != null ? next : idle );
			next = null;
		} else if (anim == sweeping[0] || anim == sweeping[1] || anim == sweeping[2]){
			idle();
		} else if (!dazed && (anim == crash[0] || anim == crash[1] || anim == crash[2])){
			idle();
		}
		//he bursts into ice and nothing is left
		if (anim == die){
			if (visible){
				Splash.at( center(), 0xFF99DDFF, 30 );
				Splash.at( center(), 0xFFF1FEFF, 20 );
				for (int i = 0; i < 4; i++){
					Shard.burst( x + 57 + Random.Int(24), y + 45 + 12*i, Shard.ICE, 18 );
				}
				PixelScene.shake( 4, 0.3f );
				Sample.INSTANCE.play( Assets.Sounds.SHATTER );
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

	//an effect which plays through its frames, holds, fades and goes
	public static class Flick extends Image {

		private final RectF[] shown;
		private final float length;
		private final float fade;
		private float time = 0;

		public Flick( Object tx, float length, float fade, boolean flip, RectF... shown ){
			super( tx );
			this.length = length;
			this.fade = fade;
			this.shown = shown;
			flipHorizontal = flip;
			if (shown.length > 0) frame( shown[0] );
			else                  frame( frame() );
		}

		//one row of a sheet, 14 a second, with x and y of its frames put on the middle of a cell
		public Flick( Object tx, int w, int h, int row, int frames, float fade, int cell, int x, int y ){
			this( tx, w, h, row, 0, frames, fade, cell, x, y );
		}

		public Flick( Object tx, int w, int h, int row, int first, int frames, float fade, int cell, int x, int y ){
			super( tx );
			length = frames*TICK;
			this.fade = fade;
			TextureFilm film = new TextureFilm( tx, w, h );
			shown = new RectF[frames];
			for (int i = 0; i < frames; i++) shown[i] = film.get( row*(texture.width/w) + first + i );
			frame( shown[0] );
			this.x = (cell % Dungeon.level.width())*DungeonTilemap.SIZE + 8 - x;
			this.y = (cell / Dungeon.level.width())*DungeonTilemap.SIZE + 8 - y;
		}

		//a boss changing phase
		public static void roar( final int cell ){
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					GameScene.floorEffect( new Flick( Assets.Effects.DARK_WAVE, 224, 224, 0, 10, 0, cell, 112, 112 ) );
					PixelScene.shake( 3, 0.5f );
				}
			} );
		}

		//over the head of someone. 0 is rage, 1 is fear, 2 is a broken mind
		public static void mind( Mob mob, final int row ){
			//once for big things, and not for a mantis nobody has seen
			if (mob instanceof MobPart || mob.hidden() || mob.sprite == null || !mob.sprite.visible) return;
			final int cell = mob.pos;
			final float middle = mob.sprite.x + mob.sprite.width()/2;
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					Flick sign = new Flick( Assets.Effects.MIND, 48, 64, row, 10, 0, cell, 24, 44 );
					sign.x = middle - 24;
					GameScene.effect( sign );
				}
			} );
		}

		//0 is corrupted, 1 is stones gathering, 2 is ghostly blades, 3 is leaves
		public static void mark( int cell, int row ){
			show( Assets.Effects.MARKS, 64, 80, row, 0, 11, cell, 32, 58, 0 );
		}

		//0 is smoke, 1 and 2 a death mark and its end, 3 is shadow, 4 is splinters, 5 and 6 a stone shell and its end, 7 is wind
		public static void trick( Char ch, int row ){
			over( ch, Assets.Effects.TRICKS, 64, 80, row, 11, 58 );
		}

		//0 is healing, 1 strength, 2 experience, 3 haste, 4 an upgrade, 5 broken chains, 6 a lullaby, 7 every color
		public static void boon( Char ch, int row ){
			over( ch, Assets.Effects.BOONS, 48, 64, row, 10, 46 );
		}

		private static void over( Char ch, Object tx, int w, int h, int row, int frames, int y ){
			ch = MobPart.body( ch );
			//not for a dragon in its whistle, or a mantis nobody has seen
			if (ch.sprite == null || (ch instanceof Mob && ch.isAlive() && ((Mob) ch).hidden())) return;
			//the big ones stand on two tiles, so half a tile over
			show( tx, w, h, row, 0, frames, ch.pos, ch instanceof BigMob || ch instanceof AdultDragon ? w/2 - 8 : w/2, y, 0 );
		}

		//can be used by actors, does nothing out of sight
		public static void show( final Object tx, final int w, final int h, final int row, final int first, final int frames, final int cell, final int x, final int y, final float delay ){
			if (!Dungeon.level.heroFOV[cell]) return;
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					GameScene.effect( new Flick( tx, w, h, row, first, frames, 0, cell, x, y ).after( delay ) );
				}
			} );
		}

		//the same for the big rings on the floor
		public static void wave( final Object tx, final int row, final int first, final int cell, final int color ){
			if (!Dungeon.level.heroFOV[cell]) return;
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					Flick wave = new Flick( tx, 224, 224, row, first, 10 - first, 0, cell, 112, 112 );
					wave.hardlight( color );
					GameScene.floorEffect( wave );
				}
			} );
		}

		public Flick after( float delay ){
			time = -delay;
			visible = false;
			return this;
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			if (time < 0) return;
			visible = true;
			if (shown.length > 0){
				frame( shown[Math.min( shown.length - 1, (int)(time/length*shown.length) )] );
			}
			if (time > length + fade){
				killAndErase();
				destroy();
			} else if (time > length && fade > 0){
				alpha( 1 - (time - length)/fade );
			}
		}
	}

	//the floor lifts as the shock rolls out through it, and the cracks stay a while
	public static class Heave extends Group {

		private final float gx, gy;
		private final ArrayList<Image> floor = new ArrayList<>();
		private final ArrayList<Integer> cells = new ArrayList<>();
		private final ArrayList<Image> slabs = new ArrayList<>();
		private float time = 0;

		public Heave( float gx, float gy, boolean flip ){
			this( gx, gy, 96, null );

			TextureFilm film = new TextureFilm( Assets.Sprites.RIME_QUAKE, 224, 160 );
			RectF[] rolling = new RectF[14];
			for (int i = 0; i < 14; i++) rolling[i] = film.get( i );
			Flick quake = new Flick( Assets.Sprites.RIME_QUAKE, 14*TICK, 3f, flip, rolling );
			quake.x = gx - 112;
			quake.y = gy - 96;
			add( quake );
		}

		public static void land( int cell ){
			if (!Dungeon.level.water[cell] && !Dungeon.level.pit[cell]) {
				GameScene.floorEffect( new Flick( Assets.Effects.CRATER, 96, 64, 0, 1, 3f, cell, 48, 32 ) );
			}
			GameScene.floorEffect( new Heave( (cell % Dungeon.level.width())*16 + 8, (cell / Dungeon.level.width())*16 + 8, 64, null ) );
			GameScene.effect( new Flick( Assets.Effects.LANDING, 112, 112, 0, 10, 0, cell, 56, 68 ) );
		}

		//if its only some cells then slabs of the floor break out of them too
		public Heave( float gx, float gy, float reach, HashSet<Integer> only ){
			super();
			this.gx = gx;
			this.gy = gy;

			int w = Dungeon.level.width();
			for (int cell = 0; cell < Dungeon.level.length(); cell++){
				float dx = (cell % w)*16 + 8 - gx;
				float dy = (cell / w)*16 + 8 - gy;
				if (only == null ? Math.hypot( dx, dy*1.5f ) > reach : !only.contains( cell )) continue;
				if (Dungeon.level.solid[cell] || Dungeon.level.water[cell] || Dungeon.level.pit[cell]
						|| Dungeon.level.plants.get( cell ) != null || Dungeon.level.traps.get( cell ) != null
						|| (Dungeon.level instanceof FrozenLevel && ((FrozenLevel) Dungeon.level).ice().at( cell ))
						//wires and pylons are drawn on top of the floor there
						|| (Dungeon.level instanceof CavesBossLevel && (Dungeon.level.map[cell] == Terrain.INACTIVE_TRAP || Dungeon.level.map[cell] == Terrain.EMPTY_SP))) continue;
				Image tile = DungeonTerrainTilemap.tile( cell, Dungeon.level.map[cell] );
				tile.x = (cell % w)*16;
				tile.y = (cell / w)*16;
				tile.visible = false;
				add( tile );
				floor.add( tile );
				cells.add( cell );
			}

			if (only == null) return;
			for (int cell : cells){
				Image slab = new Image( Assets.Effects.RUBBLE );
				int shape = ((cell % w)*5 + (cell / w)*3 + (cell % w)*(cell / w)) % 8;
				slab.frame( 16*(shape % 4), 0, 16, 20 );
				slab.flipHorizontal = shape >= 4;
				slab.x = (cell % w)*16 + shape % 5 - 2;
				slab.visible = false;
				add( slab );
				slabs.add( slab );
			}
		}

		@Override
		public synchronized void update() {
			super.update();
			time += Game.elapsed;
			float k = time/TICK;
			int w = Dungeon.level.width();
			//about 270px a second
			float reached = 19*k;
			for (int i = 0; i < floor.size(); i++){
				int cell = cells.get( i );
				float r = (float)Math.hypot( (cell % w)*16 + 8 - gx, ((cell / w)*16 + 8 - gy)*1.5f );
				float d = (r - reached)/13;
				int lift = Math.round( (float)Math.exp( -d*d ) * Math.max( 0, 5.5f - 0.45f*k ) );
				Image tile = floor.get( i );
				tile.visible = lift > 0 && Dungeon.level.heroFOV[cell];
				tile.y = (cell / w)*16 - lift;
				tile.brightness( r > reached ? 1.25f : 0.8f );

				if (slabs.isEmpty()) continue;
				//ticks since the shock got here, it shoots up and sinks back
				float t = (reached - r)/19;
				float out = t < 2 ? t/2 : t < 6 ? 1 : 1 - (t - 6)/4;
				int high = Math.round( 20*out );
				Image slab = slabs.get( i );
				slab.visible = high > 0 && Dungeon.level.heroFOV[cell];
				if (!slab.visible) continue;
				RectF full = slab.frame();
				full.bottom = high/20f;
				slab.frame( full );
				slab.y = (cell / w)*16 + 13 - high;
			}
			if (time > 14*TICK + 3){
				killAndErase();
				destroy();
			}
		}
	}

	//one of the small crystals the stab brings up
	public static class Spike extends Image {

		//top and bottom of each of the 4 drawings
		private static final int[][] SPAN = { {8, 36}, {12, 35}, {11, 36}, {16, 35} };
		private static final float[] SINK = { 0.88f, 0.7f, 0.48f, 0.24f };

		private final int col, row, shape, sinks;
		private float time;
		private boolean up = false;

		public Spike( int col, int row, int ring ){
			super( Assets.Sprites.RIME_SPIKES );
			this.col = col;
			this.row = row;
			shape = (col*5 + row*3 + col*row) % 8;
			flipHorizontal = shape >= 4;
			time = -(1 + 4*(ring - 1))*TICK;
			//they all go down together, with the sword
			sinks = 17 - 4*(ring - 1);
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			if ((time += Game.elapsed) < 0) return;

			if (!up){
				up = true;
				visible = Dungeon.level.heroFOV[col + row*Dungeon.level.width()];
				if (visible){
					Emitter dust = GameScene.emitter();
					if (dust != null){
						dust.pos( col*16 + 2, row*16 + 11, 12, 3 );
						dust.burst( Dust.FACTORY, 2 );
					}
					Shard.burst( col*16 + 8, row*16 + 6, Shard.ICE, 2 );
				}
			}

			int tick = (int)(time/TICK);
			float out = tick == 0 ? 0.6f : tick == 1 ? 1.1f : 1f;
			int shake = 0;
			if (tick >= sinks){
				int step = (tick - sinks)/3;
				if (step >= SINK.length){
					killAndErase();
					return;
				}
				out = SINK[step];
				shake = tick % 2 == 0 ? 1 : -1;
			}

			int top = SPAN[shape % 4][0];
			int high = SPAN[shape % 4][1] - top;
			//slides up out of the floor, the ground hides the rest
			int under = out > 1 ? -2 : Math.round( high*(1 - out) );
			frame( (shape % 4)*32, top, 32, high - Math.max( under, 0 ) );
			x = col*16 - 8 + shake;
			y = row*16 + 13 - 31 + top + under;
		}
	}

	//crystals over someone who's frozen, they break as it lets go
	public static class Shell extends Image {

		private final Char caught;

		public Shell( Char caught ){
			super( Assets.Sprites.RIME_SPIKES );
			this.caught = caught;
			frame( 64, 11, 32, 25 );
			alpha( 0.6f );
			update();
		}

		@Override
		public void update() {
			super.update();
			CharSprite inside = caught.sprite;
			x = inside.x + inside.width()/2f - 16;
			y = inside.y + inside.height() - 22;
			visible = inside.visible;
			if (caught.buff( Frost.class ) == null || !caught.isAlive()){
				if (visible) Shard.burst( x + 16, y + 14, Shard.ICE, 14 );
				killAndErase();
			}
		}
	}

	//draws the parts of a tall sprite again over the walls which are behind it
	public static class OverWalls extends Image {

		private final CharSprite under;
		//him, or something he wears
		private final Image drawn;
		//from the top of its frame down to the bottom of its tiles
		private final int foot;

		public OverWalls( CharSprite under, int foot ){
			this( under, under, foot );
		}

		public OverWalls( CharSprite under, Image drawn, int foot ){
			super( drawn.texture );
			this.under = under;
			this.drawn = drawn;
			this.foot = foot;
		}

		@Override
		public void update() {
			super.update();
			if (!under.alive || under.parent == null) killAndErase();
		}

		@Override
		public boolean isVisible() {
			return under.isVisible() && drawn.visible;
		}

		@Override
		public void draw() {
			//he comes out from under the arch
			if (under.ch instanceof RimeKnight && ((RimeKnight) under.ch).entering) return;

			float ux = Math.round( drawn.x ), uy = Math.round( drawn.y );
			RectF full = drawn.frame();
			int w = Dungeon.level.width();
			//the row its standing on
			int standing = Math.round( (uy + foot)/16 ) - 1;

			int gate = -1;
			if (Dungeon.level instanceof FrozenBossLevel) gate = ((FrozenBossLevel) Dungeon.level).gateway();

			camera = under.camera();
			flipHorizontal = drawn.flipHorizontal;
			copyColor( this, drawn );
			for (int ty = Math.max( 0, (int)(uy/16) ); ty < standing && ty*16 < uy + drawn.height; ty++){
				for (int tx = Math.max( 0, (int)(ux/16) ); tx < w && tx*16 < ux + drawn.width; tx++){
					int cell = tx + ty*w;
					boolean behind = cell + w < Dungeon.level.length()
							&& DungeonTileSheet.wallStitcheable( Dungeon.level.map[cell + w] );
					//the gate is 5x5 round its 3 tiles
					if (gate != -1 && standing > gate/w && ty <= gate/w){
						behind |= tx >= gate % w - 1 && tx <= gate % w + 3;
					}
					if (!behind) continue;

					float left = Math.max( ux, tx*16 ) - ux;
					float right = Math.min( ux + drawn.width, tx*16 + 16 ) - ux;
					float top = Math.max( uy, ty*16 ) - uy;
					float bottom = Math.min( uy + drawn.height, ty*16 + 16 ) - uy;
					float from = flipHorizontal ? drawn.width - right : left;
					frame( new RectF(
							full.left + from/texture.width,
							full.top + top/texture.height,
							full.left + (from + right - left)/texture.width,
							full.top + bottom/texture.height ) );
					x = ux + left;
					y = uy + top;
					super.draw();
				}
			}
		}
	}

	//snow dust kicked off the floor
	public static class Dust extends PixelParticle.Shrinking {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((Dust) emitter.recycle( Dust.class )).reset( x, y );
			}
		};

		public void reset( float x, float y ){
			reset( x, y, Random.element( new Integer[]{ 0x86A2BC, 0xB0C8D9, 0xDBE8F0 } ), Random.Float( 3, 5 ), 0.5f );
			am = 1;
			speed.set( Random.Float( -45, 45 ), Random.Float( -22, -4 ) );
			acc.set( -speed.x*1.5f, 20 );
		}
	}

	//bits of ice thrown up and falling back
	public static class Shard extends PixelParticle {

		public static final int[] ICE = { 0xC4F2FF, 0xFFFFFF, 0x4FA9EC };
		public static final int[] VIOLET = { 0x9576DC, 0xBFA6F2, 0x98CDE1, 0x6D4DB8 };

		public static void burst( float x, float y, final int[] colors, int n ){
			Emitter emitter = GameScene.emitter();
			if (emitter == null) return;
			emitter.pos( x - 2, y - 2, 4, 4 );
			emitter.burst( new Emitter.Factory() {
				@Override
				public void emit( Emitter emitter, int index, float x, float y ) {
					Shard s = (Shard) emitter.recycle( Shard.class );
					s.reset( x, y, colors[index % colors.length], Random.Float( 1, 3 ), Random.Float( 0.35f, 0.7f ) );
					s.am = 1;
					s.speed.set( Random.Float( -70, 70 ), Random.Float( -110, 10 ) );
					s.acc.set( 0, 260 );
				}
			}, n );
		}
	}
}
