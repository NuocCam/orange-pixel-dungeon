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
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//a cart with goods on it. Freeing its wheel takes a while and makes noise
public class StuckCart extends RoomEvent {

	public static final int TURNS = 15;

	private static final int FRAME = 48, FREED = 49;

	//wide, so there is room for them to arrive far from you
	private static final String[] MAP = {
			"###############",
			"###b#######b###",
			"#,,.........,,#",
			"#,...........,#",
			"#..~~.....~~..#",
			"#......1......#",
			"#..~~.....~~..#",
			"#.............#",
			"#,..s.....c..,#",
			"#,,....<....,,#",
			"###############"
	};

	public boolean started;
	//turns spent next to it
	public int work;

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			spot = cell;
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, FRAME );
		}
	}

	@Override
	public void use( int cell ) {
		if (done) {
			say( level.cleared ? "done" : "free" );
		} else if (!started) {
			ask( icon( FRAME ), name(), Messages.get( this, "ask" ), 0, Messages.get( this, "start" ) );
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
		level.shut();
		come( 1 );
		save();
	}

	@Override
	public boolean busy() {
		return started && !done;
	}

	@Override
	public void turn() {
		if (!busy() || !level.adjacent( Dungeon.hero.pos, spot )) return;
		work++;
		PointF over = DungeonTilemap.tileCenterToWorld( spot );
		FloatingText.show( over.x, over.y - DungeonTilemap.SIZE/2f, spot, work + "/" + TURNS, CharSprite.NEUTRAL );
		if (work == 5) come( 1 );
		if (work == 10) come( (Dungeon.room-1) % 10 + 1 >= 7 ? 2 : 1 );
		if (work == TURNS) {
			done = true;
			at( spot ).frame( FREED );
			say( "free" );
		}
	}

	private void come( int count ) {
		level.wave += count;
		level.arrive();
	}

	//free, and nobody left to stop you
	@Override
	public void won() {
		seeded( 1 );
		for (int i = 0; i < 2; i++) {
			//gold lying around would count as found
			Item item;
			do {
				item = Generator.random();
			} while (item instanceof Gold);
			if (item.isUpgradable() && item.level() > 1) item.level( 1 );
			dropBy( item, spot );
		}
		Random.popGenerator();
		obols( 4 );
	}

	private static final String STARTED	= "started";
	private static final String WORK	= "work";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STARTED, started );
		bundle.put( WORK, work );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
		work = bundle.getInt( WORK );
	}
}
