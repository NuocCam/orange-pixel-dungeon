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
package com.shatteredpixel.shatteredpixeldungeon.mayhem.events;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//five candles in a ring. Keep three of them burning until the bell
public class Vigil extends RoomEvent {

	//a candle goes out every 4th turn and smokes 2 turns before. A walker who only tends them wins 4 in 5
	public static final int TURNS = 30, EVERY = 4, WARN = 2, KEPT = 3;

	private static final int OUT = 52;

	private static final String[] MAP = {
			"###############",
			"###b#######b###",
			"#,,.........,,#",
			"#,.....1.....,#",
			"#.............#",
			"#.............#",
			"#.1....2....1.#",
			"#.............#",
			"#.............#",
			"#.............#",
			"#,.1.......1.,#",
			"#,,....<....,,#",
			"###############"
	};

	public int[] candles = new int[5];
	public boolean[] lit = {true, true, true, true, true};
	public boolean started;
	public int turns;
	//the next one to go out, and the one you lit last, -1 for none
	public int smoking = -1, last = -1;

	//only while it is built
	private int placed;

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			candles[placed++] = spot = cell;
			//two pictures on each, one of them hidden
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.ORANGE_ROOMS, RoomDecor.CANDLES );
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, -1 );
		} else if (c == '2') {
			level.map[cell] = Terrain.EMPTY;
			RoomDecor.addBig( level, cell, RoomDecor.SHADOW_CIRCLE );
		}
	}

	@Override
	public void use( int cell ) {
		if (done) {
			say( "done" );
		} else if (!started) {
			ask( icon( OUT ), name(), Messages.get( this, "ask" ), 0, Messages.get( this, "start" ) );
		}
	}

	@Override
	public boolean can( int option ) {
		return !started;
	}

	@Override
	public void choose( int option ) {
		if (!can( option )) return;
		started = true;
		save();
	}

	private void light( int i, boolean on ) {
		lit[i] = on;
		for (CustomTilemap t : level.customTiles) {
			if (t instanceof Prop && t.tileX + t.tileY*level.width() == candles[i]) {
				Prop prop = (Prop) t;
				boolean flame = prop.art.equals( Assets.Environment.ORANGE_ROOMS );
				prop.frame( flame != on ? -1 : flame ? RoomDecor.CANDLES : OUT );
			}
		}
	}

	@Override
	public void turn() {
		if (!started || done) return;
		turns++;
		if (turns % EVERY == 0 && smoking != -1) {
			light( smoking, false );
			smoking = -1;
		}
		if ((turns + WARN) % EVERY == 0 && turns + WARN <= TURNS) {
			seeded( turns );
			do {
				smoking = Random.Int( candles.length );
			} while (!lit[smoking] || smoking == last);
			Random.popGenerator();
		}

		int burning = 0;
		for (int i = 0; i < candles.length; i++) {
			if (!lit[i] && level.adjacent( Dungeon.hero.pos, candles[i] )) {
				light( i, true );
				last = i;
				Sample.INSTANCE.play( Assets.Sounds.BURNING, 0.5f );
			}
			if (lit[i]) burning++;
		}

		if (burning < KEPT) {
			for (int i = 0; i < candles.length; i++) light( i, false );
			end( "lost" );
		} else if (turns == TURNS) {
			end( "won" );
			Sample.INSTANCE.play( Assets.Sounds.EVOKE );
			Heap heap = level.drop( new StoneOfEnchantment(), Dungeon.hero.pos );
			if (heap.sprite != null) heap.sprite.drop();
			obols( 3 );
		} else if ((TURNS - turns) % 5 == 0) {
			Dungeon.hero.sprite.showStatus( CharSprite.NEUTRAL, Integer.toString( TURNS - turns ) );
		}
		if (done) save();
	}

	private void end( String key ) {
		done = true;
		smoking = -1;
		Dungeon.hero.interrupt();
		say( key );
	}

	//one for each candle, only the smoking one puffs
	public void addSmoke( Group visuals ) {
		for (final int cell : candles) {
			Emitter smoke = new Emitter() {
				@Override
				public void update() {
					if (visible = smoking != -1 && candles[smoking] == cell) super.update();
				}
			};
			PointF at = DungeonTilemap.tileCenterToWorld( cell );
			smoke.pos( at.x, at.y - 4 );
			smoke.pour( SmokeParticle.FACTORY, 0.2f );
			visuals.add( smoke );
		}
	}

	private static final String CANDLES	= "candles";
	private static final String LIT		= "lit";
	private static final String STARTED	= "started";
	private static final String TURN	= "turns";
	private static final String SMOKING	= "smoking";
	private static final String LAST	= "last";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CANDLES, candles );
		bundle.put( LIT, lit );
		bundle.put( STARTED, started );
		bundle.put( TURN, turns );
		bundle.put( SMOKING, smoking );
		bundle.put( LAST, last );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		candles = bundle.getIntArray( CANDLES );
		lit = bundle.getBooleanArray( LIT );
		started = bundle.getBoolean( STARTED );
		turns = bundle.getInt( TURN );
		smoking = bundle.getInt( SMOKING );
		last = bundle.getInt( LAST );
	}
}
