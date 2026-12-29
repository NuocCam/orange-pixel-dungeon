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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;

//a hurt gnoll. Feed it or rob it, it turns up again in your next battle
public class WoundedGnoll extends RoomEvent {

	public static final int FEED = 0, ROB = 1;
	//what RoomRun.gnoll remembers
	public static final int FED = 1, ROBBED = 2;
	public static final int GOLD = 40;

	private static final String[] MAP = {
			"#############",
			"##b#######b##",
			"#\"\".......\"\"#",
			"#\".,.....,.\"#",
			"#...........#",
			"#...,.1.,...#",
			"#..o.....s..#",
			"#...........#",
			"#\".......,,\"#",
			"#\"\"...<...\"\"#",
			"#############"
	};

	@Override
	public boolean fits() {
		int room = (Dungeon.room-1) % 10 + 1;
		//late enough, or there is no battle left to come back in
		return room >= 3 && room <= 7;
	}

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			spot = cell;
			level.map[cell] = Terrain.EMPTY;
			Mob gnoll = new Hurt();
			gnoll.pos = cell;
			level.mobs.add( gnoll );
		}
	}

	@Override
	public void use( int cell ) {
		//gone once you chose
		if (done) return;
		ask( person().sprite(), name(), Messages.get( this, "ask" ), FEED,
				Messages.get( this, "feed" ), Messages.get( this, "rob" ) );
	}

	@Override
	public boolean can( int option ) {
		return !done && (option != FEED || food() != null);
	}

	//the cheapest thing you could eat
	public Item food() {
		Item best = null;
		for (Item item : Dungeon.hero.belongings) {
			if (item instanceof Food && (best == null
					|| item.value() / item.quantity() < best.value() / best.quantity())) {
				best = item;
			}
		}
		return best;
	}

	@Override
	public void choose( int option ) {
		if (!can( option )) return;
		done = true;
		if (option == FEED) {
			food().detach( Dungeon.hero.belongings.backpack );
			RoomRun.gnoll = FED;
			say( "fed" );
		} else {
			Dungeon.gold += GOLD;
			Sample.INSTANCE.play( Assets.Sounds.GOLD );
			RoomRun.gnoll = ROBBED;
			say( "robbed" );
		}
		person().gone();
		save();
	}

	public static class Hurt extends Person {

		{
			spriteClass = HurtSprite.class;
		}

		@Override
		public String name() {
			return Messages.get( WoundedGnoll.class, "name" );
		}

		@Override
		public String description() {
			return Messages.get( WoundedGnoll.class, "ask" );
		}
	}

	//slumped over, not yet dead
	public static class HurtSprite extends GnollSprite {

		public HurtSprite() {
			super();
			idle = new Animation( 1, true );
			idle.frames( new TextureFilm( texture, 12, 15 ), 9 );
			play( idle );
		}
	}
}
