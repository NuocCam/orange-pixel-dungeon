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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Mercenary;
import com.shatteredpixel.shatteredpixeldungeon.items.MercContract;
import com.shatteredpixel.shatteredpixeldungeon.levels.EventLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MercenarySprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//a man in chains. Half of them lie, and what you see of him says which
public class Prisoner extends RoomEvent {

	public static final int FREE = 0, SEARCH = 1, LEAVE = 2;
	//this room, and the three he promised
	public static final int TERM = 4;

	private static final String[] MAP = {
			"#############",
			"##b#######b##",
			"#,..#...#..,#",
			"#...#.1.#...#",
			"#.d.#___#.d.#",
			"#...........#",
			"#..#.....#..#",
			"#...........#",
			"#,c.......s,#",
			"#.....<.....#",
			"#############"
	};

	public boolean honest;
	//which of the three he tells
	public int story;

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			spot = cell;
			level.map[cell] = Terrain.EMPTY_SP;
			seeded( 1 );
			honest = Random.Int( 2 ) == 0;
			story = 1 + Random.Int( 3 );
			Random.popGenerator();
			Mob man = new Man();
			man.pos = cell;
			level.mobs.add( man );
		}
	}

	//what gives him away
	public String seen() {
		return Messages.get( this, (honest ? "honest_" : "liar_") + story );
	}

	@Override
	public void use( int cell ) {
		if (done) {
			say( "done" );
			return;
		}
		ask( person().sprite(), name(), Messages.get( this, "story_" + story ) + "\n\n" + seen(), FREE,
				Messages.get( this, "free" ), Messages.get( this, "search" ), Messages.get( this, "leave" ) );
	}

	@Override
	public void choose( int option ) {
		if (!can( option ) || option == LEAVE) return;
		done = true;
		if (option == FREE) {
			free();
		} else if (honest) {
			say( "wronged" );
		} else {
			obols( 5 );
			say( "caught" );
		}
		save();
	}

	private void free() {
		if (!honest) {
			//not worth it with less than 10 on you
			int taken = Dungeon.gold < 10 ? 0 : Math.round( Dungeon.gold * 0.3f );
			Dungeon.gold -= taken;
			if (taken > 0) GLog.w( Messages.get( this, "stolen", taken ) );
			else           say( "nothing" );
			person().gone();
		} else if (MercContract.hired() != null) {
			say( "freed_has_one" );
			person().gone();
			obols( 4 );
		} else {
			person().gone();
			Mercenary merc = new Mercenary();
			merc.setLevel( Dungeon.depth );
			merc.term = TERM;
			merc.pos = spot;
			GameScene.add( merc );
			level.occupyCell( merc );
			say( "freed" );
		}
	}

	private static final String HONEST	= "honest";
	private static final String STORY	= "story";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HONEST, honest );
		bundle.put( STORY, story );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		honest = bundle.getBoolean( HONEST );
		story = bundle.getInt( STORY );
	}

	//the same look for both kinds
	public static class Man extends Person {

		{
			spriteClass = MercenarySprite.class;
		}

		@Override
		public String name() {
			return Messages.get( Prisoner.class, "name" );
		}

		@Override
		public String description() {
			return ((Prisoner) ((EventLevel) Dungeon.level).event).seen();
		}

		@Override
		public CharSprite sprite() {
			CharSprite s = super.sprite();
			//chained, as a captive looks
			s.tint( 0.45f, 0.5f, 0.6f, 0.45f );
			return s;
		}
	}
}
