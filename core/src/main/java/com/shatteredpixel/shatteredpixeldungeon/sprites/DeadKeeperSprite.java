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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.DeadKeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.BArray;
import com.watabou.utils.PointF;

public class DeadKeeperSprite extends GuardSprite {

	//the frame of the death animation where the bones burst apart
	private static final int BURST_FRAME = 2;
	private boolean burst;

	public DeadKeeperSprite() {
		super();
		texture( Assets.Sprites.DEAD_KEEPER );

		TextureFilm frames = new TextureFilm( texture, 12, 16 );

		//a longer thrust than the guard's, so the pike reads at full length
		attack = new Animation( 12, false );
		attack.frames( frames, 8, 9, 10, 11 );

		//staggers, sinks to its knees, then bursts apart
		die = new Animation( 8, false );
		die.frames( frames, 12, 13, 14, 15, 16, 17 );

		play( idle, true );
	}

	@Override
	public void update() {
		super.update();
		if (curAnim == die && !burst && curFrame >= BURST_FRAME){
			burst = true;
			if (visible) emitter().burst( Speck.factory( Speck.BONE ), 6 );
		}
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof DeadKeeper){
			Halo glow = new Halo( 14, 0xFFB02E, 0.3f );
			Lantern lantern = new Lantern( (DeadKeeper) ch, this, glow );
			glow.visible = lantern.visible = false;
			GameScene.effect( glow );
			GameScene.effect( lantern );
			GameScene.floorEffect( lantern.range );
		}
	}

	//drawn apart, the hero often sees only one of the two
	private static class Lantern extends MovieClip {

		private final DeadKeeper keeper;
		private final CharSprite owner;
		private final Halo glow;
		private PointF at;
		private float bob;
		//shaded floor showing everything it can see
		private final Group range = new Group();
		private final ColorBlock[] tiles;
		private boolean[] seen;

		private Lantern( DeadKeeper keeper, CharSprite owner, Halo glow ){
			super( Assets.Sprites.SCOUT_LANTERN );
			this.keeper = keeper;
			this.owner = owner;
			this.glow = glow;

			int side = 2*DeadKeeper.LANTERN_RADIUS + 1;
			tiles = new ColorBlock[side*side];
			for (int i = 0; i < tiles.length; i++){
				tiles[i] = new ColorBlock( DungeonTilemap.SIZE, DungeonTilemap.SIZE, 0x40FFB02E );
				tiles[i].visible = false;
				range.add( tiles[i] );
			}

			//crystal wisp frames, only the first row is drawn
			TextureFilm frames = new TextureFilm( texture, 12, 14 );
			Animation fly = new Animation( 6, true );
			fly.frames( frames, 0, 0, 0, 1 );
			play( fly );
		}

		@Override
		public void update() {
			super.update();

			if (!keeper.isAlive() || keeper.sprite != owner || owner.parent == null){
				glow.killAndErase();
				range.killAndErase();
				killAndErase();
				return;
			}

			int cell = keeper.lanternCell();
			glow.visible = visible = cell != -1 && Dungeon.level.heroFOV[cell];

			if (seen == null || seen.length != Dungeon.level.length()){
				seen = new boolean[Dungeon.level.length()];
			}
			BArray.setFalse( seen );
			keeper.shine( seen );
			int w = Dungeon.level.width();
			int side = 2*DeadKeeper.LANTERN_RADIUS + 1;
			for (int i = 0; i < tiles.length; i++){
				int col = cell%w + i%side - DeadKeeper.LANTERN_RADIUS;
				int row = cell/w + i/side - DeadKeeper.LANTERN_RADIUS;
				int tile = col + row*w;
				//part of it can show even with the lantern itself out of sight
				tiles[i].visible = cell != -1 && col >= 0 && col < w && row >= 0
						&& tile < seen.length && seen[tile]
						&& Dungeon.level.heroFOV[tile] && !Dungeon.level.solid[tile];
				tiles[i].x = col*DungeonTilemap.SIZE;
				tiles[i].y = row*DungeonTilemap.SIZE;
			}
			if (cell == -1) return;

			PointF to = DungeonTilemap.raisedTileCenterToWorld( cell );
			if (at == null || !visible){
				at = to;
			} else {
				float step = Math.min( 1, Game.elapsed*8 );
				at.x += (to.x - at.x)*step;
				at.y += (to.y - at.y)*step;
			}
			bob += Game.elapsed*4;

			x = at.x - width()/2f;
			y = at.y - height()/2f + (float)Math.sin(bob);
			glow.point( at.x, at.y );
		}
	}
}
