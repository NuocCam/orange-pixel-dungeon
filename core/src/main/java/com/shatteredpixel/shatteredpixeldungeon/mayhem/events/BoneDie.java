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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShoreKeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//dagna behind her table, one game of the bone die
public class BoneDie extends RoomEvent {

	//the first two are the places of the stakes
	public static final int AGAIN = 2, TAKE = 3;
	public static final int[] STAKES = {20, 50};
	//good throws until she pays out herself, with this many obols on top
	public static final int MOST = 4, BONUS = 4;

	private static final int FRAME = 51;

	private static final String[] MAP = {
			"#############",
			"##b##BBB##b##",
			"#oo.......oo#",
			"#o..._2_...o#",
			"#...__1__...#",
			"#..._____...#",
			"#.n.......n.#",
			"#,.........,#",
			"#,.........,#",
			"#o....<....o#",
			"#############"
	};

	//on the table, nothing while no game runs
	public int pot;
	//good throws so far, and what the last one showed
	public int wins, die;

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			spot = cell;
			boards( cell );
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, FRAME );
		} else if (c == '2') {
			level.map[cell] = Terrain.EMPTY_SP;
			Mob dagna = new Dagna();
			dagna.pos = cell;
			level.mobs.add( dagna );
		}
	}

	@Override
	public void use( int cell ) {
		if (done) {
			line( "done" );
		} else if (pot > 0) {
			table();
		} else if (Dungeon.gold < STAKES[0]) {
			line( "no_gold" );
		} else {
			ask( person().sprite(), name(), Messages.get( this, "ask" ), 0,
					Messages.get( this, "stake", STAKES[0] ), Messages.get( this, "stake", STAKES[1] ) );
		}
	}

	private void table() {
		ask( person().sprite(), name(), Messages.get( this, "good", die, pot ), AGAIN,
				Messages.get( this, "again" ), Messages.get( this, "stop" ) );
	}

	private void line( String key, Object... args ) {
		GameScene.show( new WndQuest( person(), Messages.get( this, key, args ) ) );
	}

	@Override
	public boolean can( int option ) {
		if (done) return false;
		if (option < AGAIN) return pot == 0 && Dungeon.gold >= STAKES[option];
		return pot > 0;
	}

	@Override
	public void choose( int option ) {
		if (!can( option )) return;
		if (option == TAKE) {
			take();
			save();
			return;
		}
		if (option < AGAIN) {
			Dungeon.gold -= STAKES[option];
			pot = STAKES[option];
		}
		roll();
	}

	private void take() {
		Dungeon.gold += pot;
		pot = 0;
		done = true;
		Sample.INSTANCE.play( Assets.Sounds.GOLD );
	}

	private void roll() {
		seeded( wins + 1 );
		die = Random.IntRange( 1, 6 );
		Random.popGenerator();

		PointF over = DungeonTilemap.tileCenterToWorld( spot );
		FloatingText.show( over.x, over.y - DungeonTilemap.SIZE/2f, spot, Integer.toString( die ),
				die >= 3 ? CharSprite.POSITIVE : CharSprite.NEGATIVE );

		if (die < 3) {
			pot = 0;
			done = true;
		} else {
			pot += pot/2;
			wins++;
			if (wins == MOST) {
				take();
				obols( BONUS );
			}
		}
		save();

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				if (!done)              table();
				else if (die < 3)       line( "bad", die );
				else                    line( "four" );
			}
		} );
	}

	private static final String POT		= "pot";
	private static final String WINS	= "wins";
	private static final String DIE		= "die";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( POT, pot );
		bundle.put( WINS, wins );
		bundle.put( DIE, die );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		pot = bundle.getInt( POT );
		wins = bundle.getInt( WINS );
		die = bundle.getInt( DIE );
	}

	public static class Dagna extends Person {

		{
			spriteClass = ShoreKeeper.DagnaSprite.class;
		}

		@Override
		public String name() {
			return Messages.get( ShoreKeeper.Dagna.class, "name" );
		}

		@Override
		public String description() {
			return Messages.get( ShoreKeeper.Dagna.class, "desc" );
		}
	}
}
