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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import java.util.ArrayList;

public class AdultDragonSprite extends MobSprite {

	private TextureFilm frames;
	private boolean aloft = false;

	//the zap animation is it rearing back, this is it breathing out
	private Animation spew;
	private int breathCell;

	//the sheet is picked once it knows which dragon it is
	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof BabyDragon) paint( ((BabyDragon) ch).kind );
	}

	//windows and the journal make a sprite without linking it, so the dragon calls this too
	public void paint( int kind ) {
		if (kind == BabyDragon.FIRE) return;
		texture( BabyDragon.sheet( kind, true ) );
		play( curAnim, true );
	}

	public AdultDragonSprite() {
		super();

		texture( Assets.Sprites.ADULT_DRAGON );

		//16 frames a row, the second row (16-27) is it flying
		frames = new TextureFilm( texture, 36, 28 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = new Animation( 8, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 12, false );
		attack.frames( frames, 6, 7, 8, 9 );

		zap = new Animation( 10, false );
		zap.frames( frames, 10, 10, 11 );

		spew = new Animation( 8, false );
		spew.frames( frames, 12, 12, 12, 12, 0 );

		die = new Animation( 8, false );
		die.frames( frames, 13, 14, 15 );

		//32 to 37 are the shadow it comes out of: spreading, then its eyes opening
		for (int i = 0; i < 6; i++) {
			frames.add( 32 + i, 36*i, 56, 36*(i+1), 68 );
		}

		play( idle );
	}

	//rising out of a pool of shadow, or sinking back into it
	private static final float RITE = 1.4f;
	private float rite = -1; //seconds into it, -1 when its not happening
	private boolean sinking;
	private Image pool;
	private PointF stand;
	private Emitter wisps;
	private Emitter embers;

	public void riseUp() {
		startRite( false );
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
	}

	//the sprite stays to finish this and then removes itself, the dragon can be gone already
	public void sinkAway() {
		startRite( true );
		hideEmo();
		if (health != null) health.killAndErase();
		Sample.INSTANCE.play( Assets.Sounds.GHOST );
	}

	private void startRite( boolean down ) {
		sinking = down;
		rite = 0;
		stand = point();
		pool = new Image( texture );
		pool.frame( frames.get( 32 ) );
		pool.x = stand.x;
		//the floor is where its feet are, the pool lies around them
		pool.y = stand.y + 28 - 9;

		wisps = GameScene.emitter();
		wisps.pos( stand.x + 4, stand.y + 20, 28, 8 );
		wisps.pour( ShadowParticle.UP, 0.03f );
		embers = GameScene.emitter();
		embers.pos( stand.x + 6, stand.y + 18, 24, 8 );
		embers.pour( FlameParticle.FACTORY, 0.15f );
	}

	private void endRite() {
		rite = -1;
		wisps.on = false;
		embers.on = false;
		pool = null;
		if (sinking) {
			killAndErase();
		} else {
			paused = false;
			alpha( 1 );
			point( worldToCamera( ch.pos ) );
			play( curAnim, true );
		}
	}

	//sinking is just rising played backwards
	private void showRite() {
		float t = sinking ? RITE - rite : rite;

		int poolFrame;
		if (t < 0.3f)       poolFrame = (int)(t / 0.3f * 4);
		else if (t < 0.45f) poolFrame = 4; //eyes cracking open
		else if (t < 0.7f)  poolFrame = 5;
		else if (t < 1.2f)  poolFrame = 3;
		else                poolFrame = Math.max( 0, 3 - (int)((t - 1.2f) / 0.2f * 4) );
		pool.frame( frames.get( 32 + poolFrame ) );

		//the top of the dragon comes up first
		int rows = (int) GameMath.gate( 0, Math.round( (t - 0.7f) / 0.5f * 28 ), 28 );
		paused = true;
		if (rows == 0) {
			alpha( 0 );
		} else {
			alpha( 1 );
			RectF part = new RectF( (RectF) frames.get( aloft ? 16 : 0 ) );
			part.bottom = part.top + rows / (float) texture.height;
			frame( part );
			y = stand.y + 28 - rows;
		}
	}

	@Override
	public void draw() {
		//drawn here so its always right under the dragon
		if (pool != null) {
			pool.camera = camera();
			pool.draw();
		}
		super.draw();
	}

	private float stopped = 0;

	//it fills the tile its on, the one to the right and the two above those
	@Override
	public PointF worldToCamera( int cell ) {
		int size = DungeonTilemap.SIZE;
		return new PointF(
				PixelScene.align( Camera.main, (cell % Dungeon.level.width() + 1) * size - width() * 0.5f ),
				PixelScene.align( Camera.main, (cell / Dungeon.level.width() + 1) * size - height() - size * perspectiveRaise ) );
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
		//the whistle and levitation both just set flying, so watch for that
		if (ch != null && ch.isAlive() && ch.flying != aloft) {
			aloft = ch.flying;
			if (aloft) {
				idle.delay = 1/9f;
				idle.frames( frames, 16, 17, 18, 19, 20, 21 );
				run.delay = 1/12f;
				run.frames( frames, 16, 17, 18, 19, 20, 21 );
				attack.frames( frames, 22, 23, 24, 16 );
				zap.frames( frames, 25, 25, 26 );
				spew.frames( frames, 27, 27, 27, 27, 16 );
			} else {
				idle.delay = 1/2f;
				idle.frames( frames, 0, 0, 0, 1 );
				run.delay = 1/8f;
				run.frames( frames, 2, 3, 4, 5 );
				attack.frames( frames, 6, 7, 8, 9 );
				zap.frames( frames, 10, 10, 11 );
				spew.frames( frames, 12, 12, 12, 12, 0 );
			}
			play( curAnim, true );
		}

		if (rite >= 0) {
			//if it gets to doing something first, skip to the end
			if (!sinking && (isMoving || curAnim != idle)) {
				endRite();
			} else {
				rite += Game.elapsed;
				if (rite >= RITE) endRite();
				else              showRite();
			}
		}
	}

	@Override
	public void zap( int cell ) {

		//the flames wait until its head is down, see onComplete
		breathCell = cell;
		super.zap( cell );
	}

	//it gathers dark sparks for a turn before a plasma bolt
	public void whine() {
		if (parent == null) return;
		emitter().start( ShadowParticle.UP, 0.05f, 16 );
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
	}

	private void breatheOut() {

		final AdultDragon dragon = (AdultDragon) ch;
		ConeAOE cone = dragon.flames( breathCell );

		//out in front of its open mouth, whichever way its facing. a bit higher in the air.
		//the snout ends at 35 and flames scatter 5 px, so starting at 41 keeps them off its face
		PointF mouth = new PointF( flipHorizontal ? x + width() - 41 : x + 41,
				y + (aloft ? 11.5f : 13) );

		int kind = dragon.kind;
		if (kind == BabyDragon.SHADOW) {
			//one charged bolt, then the dark bursts over the 3x3 it was aimed at
			final int landed = breathCell;
			((MagicMissile) parent.recycle( MagicMissile.class )).reset( MagicMissile.SHADOW,
					new PointF( mouth ), DungeonTilemap.raisedTileCenterToWorld( landed ), new Callback() {
						@Override
						public void call() {
							for (int ofs : PathFinder.NEIGHBOURS9) {
								if (!Dungeon.level.solid[landed + ofs]) {
									CellEmitter.get( landed + ofs ).burst( ShadowParticle.UP, 6 );
								}
							}
							PixelScene.shake( 2, 0.3f );
							dragon.onZapComplete();
						}
					} );
			Sample.INSTANCE.play( Assets.Sounds.ZAP );
			return;
		}
		if (!dragon.friendIn( cone )) {
			Char main = Actor.findChar( breathCell );
			if (kind == BabyDragon.STORM && main != null && main.sprite != null) {
				//one bolt to what it's fighting, and on from there to the nearest two
				ArrayList<Lightning.Arc> arcs = new ArrayList<>();
				arcs.add( new Lightning.Arc( new PointF( mouth ), main.sprite.center() ) );
				for (Char other : dragon.arcs( main )) {
					arcs.add( new Lightning.Arc( main.sprite.center(), other.sprite.center() ) );
				}
				parent.addToFront( new Lightning( arcs, new Callback() {
					@Override
					public void call() {
						dragon.onZapComplete();
					}
				} ) );
			} else {
				//the same flames as a wand of fireblast, or its frost
				int type = MagicMissile.FIRE_CONE;
				if (kind == BabyDragon.FROST) type = MagicMissile.FROST_CONE;
				if (kind == BabyDragon.STORM) type = MagicMissile.SPARK_CONE;
				Ballistica longest = null;
				for (Ballistica ray : cone.outerRays) {
					if (longest == null || ray.dist > longest.dist) {
						longest = ray;
					}
					((MagicMissile) parent.recycle( MagicMissile.class )).reset( type,
							new PointF( mouth ), DungeonTilemap.raisedTileCenterToWorld(ray.path.get(ray.dist)), null );
				}
				((MagicMissile) parent.recycle( MagicMissile.class )).reset( type,
						new PointF( mouth ), DungeonTilemap.raisedTileCenterToWorld(longest.path.get(longest.dist/2)),
						new Callback() {
							@Override
							public void call() {
								dragon.onZapComplete();
							}
						} );
			}

		} else {
			final int landed = dragon.fireballLands( breathCell );
			PointF end = DungeonTilemap.raisedTileCenterToWorld(landed);
			if (kind == BabyDragon.FIRE) {
				MissileSprite fireball = (MissileSprite) parent.recycle( MissileSprite.class );
				//its placed by its middle, half a fireball out from there clears the mouth
				PointF start = new PointF( mouth.x + (flipHorizontal ? -1 : 1), mouth.y );
				fireball.reset( start, end, new Item() {
					{
						image = ItemSpriteSheet.DRAGON_FIREBALL;
					}
				}, new Callback() {
					@Override
					public void call() {
						for (int ofs : PathFinder.NEIGHBOURS9) {
							if (!Dungeon.level.solid[landed + ofs]) {
								CellEmitter.get( landed + ofs ).burst( FlameParticle.FACTORY, 4 );
							}
						}
						dragon.onZapComplete();
					}
				} );
				//flies straight like a spirit arrow, no tumbling
				fireball.angularSpeed = 0;
			} else {
				//a ball of frost or a bolt of lightning, bursting where it lands
				final boolean frost = kind == BabyDragon.FROST;
				Callback burst = new Callback() {
					@Override
					public void call() {
						for (int ofs : PathFinder.NEIGHBOURS9) {
							if (!Dungeon.level.solid[landed + ofs]) {
								if (frost) CellEmitter.get( landed + ofs ).burst( SnowParticle.FACTORY, 4 );
								else       CellEmitter.get( landed + ofs ).burst( SparkParticle.FACTORY, 4 );
							}
						}
						dragon.onZapComplete();
					}
				};
				if (frost) {
					((MagicMissile) parent.recycle( MagicMissile.class )).reset( MagicMissile.FROST,
							new PointF( mouth ), end, burst );
				} else {
					parent.addToFront( new Lightning( new PointF( mouth ), landed, burst ) );
				}
			}
		}

		Sample.INSTANCE.play( Assets.Sounds.ZAP );
		if (kind == BabyDragon.FIRE) Sample.INSTANCE.play( Assets.Sounds.BURNING );
		if (kind == BabyDragon.STORM) Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) {
			play( spew );
			breatheOut();
		} else if (anim == spew) {
			idle();
		}
		super.onComplete( anim );
	}
}
