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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ferryman;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.RelicShard;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//a bridge over a chasm, a gate at the far end and a ferryman who wants gold to open it
public class FerrymanLevel extends HiddenLevel {

	{
		color1 = 0x4a4a6a;
		color2 = 0x7a7aa0;
	}

	//# wall, ~ chasm, = bridge, c the gate, F the ferryman, h the potion, < in, > out
	public static final String[] MAP = {
		"#########",
		"#   >   #",
		"#   h   #",
		"####c####",
		"#~~~=~~~#",
		"#~~~=~~~#",
		"#~~~=~~~#",
		"#~~~=~~~#",
		"#~~~=~~~#",
		"#~~~=~~~#",
		"#~~~=~~~#",
		"#~~~=~~~#",
		"#  F    #",
		"#       #",
		"#       #",
		"#   <   #",
		"#########"
	};

	public static final int W = 9;
	public static final int GATE = 3*W + 4;

	//true once the toll is paid and the gate is open
	public boolean paid = false;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_FERRYMAN;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HALLS;
	}

	@Override
	public boolean sheetHasFeatures() {
		return true;
	}

	public static char at( int cell ) {
		return MAP[cell / W].charAt(cell % W);
	}

	public static int toll( int depth ) {
		return 10 + 10*depth;
	}

	//1 to 5, one for each part of the dungeon
	public static int band( int depth ) {
		return Math.min( 5, (depth - 1) / 5 + 1 );
	}

	@Override
	protected boolean build() {

		setSize(W, MAP.length);

		int entrance = 0, exit = 0;
		for (int cell = 0; cell < length(); cell++) {
			switch (at(cell)) {
				case '#':
					map[cell] = Terrain.WALL;
					break;
				case '~':
					map[cell] = Terrain.CHASM;
					break;
				case '=':
					map[cell] = Terrain.EMPTY_SP;
					break;
				case 'c':
					map[cell] = Terrain.CRYSTAL_DOOR;
					break;
				case '<':
					entrance = cell;
					map[cell] = Terrain.EMPTY;
					break;
				case '>':
					exit = cell;
					map[cell] = Terrain.EMPTY;
					break;
				default:
					map[cell] = Terrain.EMPTY;
			}
		}

		addStairs( entrance, exit );

		return true;
	}

	@Override
	protected void createMobs() {
		for (int cell = 0; cell < length(); cell++) {
			if (at(cell) == 'F') {
				Ferryman ferryman = new Ferryman();
				ferryman.pos = cell;
				mobs.add(ferryman);
			}
		}
	}

	//what the toll buys besides a safe crossing
	@Override
	protected void createItems() {
		RelicShard shard = takeShard();
		for (int cell = 0; cell < length(); cell++) {
			if (at(cell) != 'h') continue;
			drop( new PotionOfHealing(), cell );
			if (shard != null) drop( shard, cell + 1 );
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.CHASM) visuals.add( new Fog( i ) );
		}
		return visuals;
	}

	//the gate can also be opened by a key, not just the toll
	public boolean isOpen() {
		return map[GATE] != Terrain.CRYSTAL_DOOR;
	}

	public void openGate() {
		paid = true;
		Level.set(GATE, Terrain.EMPTY);
		GameScene.updateMap(GATE);
		if (heroFOV[GATE]) CellEmitter.get(GATE).start(Speck.factory(Speck.DISCOVER), 0.025f, 20);
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		GLog.p( Messages.get(this, "gate_open") );
		Dungeon.observe();
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.CRYSTAL_DOOR) return Messages.get(this, "gate_name");
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.CRYSTAL_DOOR) return Messages.get(this, "gate_desc");
		return super.tileDesc(tile);
	}

	private static final String PAID	= "paid";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PAID, paid );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		paid = bundle.getBoolean( PAID );
	}

	//pale fog over the drop
	public static class Fog extends Emitter {

		private int pos;

		public Fog( int pos ) {
			super();

			this.pos = pos;
			PointF p = DungeonTilemap.tileToWorld( pos );
			pos(p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE);

			pour(Mist.FACTORY, 3f);
		}

		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	public static class Mist extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((Mist) emitter.recycle( Mist.class )).reset( x, y );
			}
		};

		public Mist() {
			super();
			color( 0xAAB6CC );
			lifespan = 4f;
		}

		public void reset( float x, float y ) {
			revive();
			this.x = x - 6;
			this.y = y;
			speed.set( Random.Float( 2, 4 ), 0 );
			scale.set( Random.IntRange( 8, 18 ), Random.IntRange( 1, 2 ) );
			left = lifespan;
			am = 0;
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = 0.4f * Math.min( p, 1 - p );
		}
	}
}
