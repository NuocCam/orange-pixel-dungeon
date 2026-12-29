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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Arrays;

//a chest, three levers which each say something, and a wall which says how much of it is true
public class Levers extends RoomEvent {

	private static final int LEVER = 53, PULLED = 54, PLAQUE = 55;

	private static final String[] MAP = {
			"###############",
			"##b###4#####b##",
			"#.............#",
			"#...2..2..2...#",
			"#...1..1..1...#",
			"#.............#",
			"#.....___.....#",
			"#....._3_.....#",
			"#.....___.....#",
			"#,.....<.....,#",
			"###############"
	};

	public int[] levers = new int[3];
	private int[] signs = new int[3];
	private int filled, hung;
	private int wall;

	//what each plaque claims: twice the lever it names, one more if it says not that one
	public int[] plaques;
	//only one plaque is true, or only one is false
	public boolean oneTrue;
	//the lever which opens it, and the one you pulled
	public int right, pulled = -1;

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (plaques == null) roll();
		if (c == '1') {
			levers[filled++] = cell;
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, LEVER );
		} else if (c == '2') {
			signs[hung++] = cell;
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, PLAQUE );
		} else if (c == '3') {
			spot = cell;
			prop( cell, Terrain.PEDESTAL, Assets.Sprites.ITEMS, ItemSpriteSheet.LOCKED_CHEST );
		} else if (c == '4') {
			wall = cell;
			prop( cell, Terrain.WALL, Assets.Environment.MAYHEM_ROOMS, PLAQUE );
		}
	}

	//random plaques until exactly one lever fits what the wall says
	private void roll() {
		seeded( 1 );
		oneTrue = Random.Int( 2 ) == 0;
		int fits;
		do {
			plaques = new int[]{Random.Int( 6 ), Random.Int( 6 ), Random.Int( 6 )};
			fits = 0;
			if (plaques[0] != plaques[1] && plaques[0] != plaques[2] && plaques[1] != plaques[2]) {
				for (int lever = 0; lever < 3; lever++) {
					if (fits( plaques, oneTrue, lever )) {
						right = lever;
						fits++;
					}
				}
			}
		} while (fits != 1);
		Random.popGenerator();
	}

	//if the wall holds when this is the lever
	public static boolean fits( int[] plaques, boolean oneTrue, int lever ) {
		int tell = 0;
		for (int plaque : plaques) {
			if ((plaque/2 == lever) == (plaque % 2 == 0)) tell++;
		}
		return tell == (oneTrue ? 1 : 2);
	}

	private String side( int lever ) {
		return Messages.get( this, "side_" + lever );
	}

	public String plaque( int lever ) {
		int named = plaques[lever]/2;
		boolean not = plaques[lever] % 2 == 1;
		if (named == lever) return Messages.get( this, not ? "not_this" : "this" );
		return Messages.get( this, not ? "not_other" : "other", side( named ) );
	}

	private String rule() {
		return Messages.get( this, oneTrue ? "one_true" : "one_lie" );
	}

	private String all() {
		String text = "";
		for (int i = 0; i < 3; i++) text += "_" + Messages.capitalize( side( i ) ) + ":_ " + plaque( i ) + "\n";
		return text + "\n" + rule();
	}

	//which of the three this cell is in, -1 if none
	private static int place( int[] cells, int cell ) {
		for (int i = 0; i < cells.length; i++) {
			if (cells[i] == cell) return i;
		}
		return -1;
	}

	@Override
	public String name( int cell ) {
		if (cell == spot) return Messages.titleCase( Messages.get( this, "chest" ) );
		return place( levers, cell ) != -1 ? name() : Messages.titleCase( Messages.get( this, "plaque" ) );
	}

	@Override
	public String desc( int cell ) {
		int lever = Math.max( place( levers, cell ), place( signs, cell ) );
		if (lever != -1)  return plaque( lever );
		return cell == wall ? rule() : all();
	}

	@Override
	public void use( int cell ) {
		if (done) {
			say( pulled == right ? "done_right" : "done_wrong" );
			return;
		}
		int lever = place( levers, cell );
		if (lever != -1) {
			ask( icon( LEVER ), name(), all(), 10*lever, Messages.get( this, "pull" ), Messages.get( this, "leave" ) );
		} else {
			ask( cell == spot ? new ItemSprite( ItemSpriteSheet.LOCKED_CHEST ) : icon( PLAQUE ),
					name( cell ), all(), 0 );
		}
	}

	//ten times the lever for pulling it, one more for leaving it alone
	@Override
	public void choose( int option ) {
		if (done || option % 10 != 0) return;
		done = true;
		pulled = option/10;
		at( levers[pulled] ).frame( PULLED );

		if (pulled == right) {
			at( spot ).frame( -1 );
			Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
			say( "opens" );
			seeded( 2 );
			dropBy( prize( Generator.Category.POTION ), spot );
			dropBy( prize( Generator.Category.SCROLL ), spot );
			Random.popGenerator();
			obols( 4 );
		} else {
			GLog.w( Messages.get( this, "stays" ) );
			level.shut();
			level.wave = 2;
			seeded( 2 );
			level.arrive();
			Random.popGenerator();
		}
		save();
	}

	private static Item prize( Generator.Category category ) {
		Item item;
		do {
			item = Generator.randomUsingDefaults( category );
		} while (item instanceof PotionOfStrength || item instanceof ScrollOfUpgrade);
		return item;
	}

	private static final String LEVERS		= "levers";
	private static final String SIGNS		= "signs";
	private static final String WALL		= "wall";
	private static final String PLAQUES		= "plaques";
	private static final String ONE_TRUE	= "one_true";
	private static final String RIGHT		= "right";
	private static final String PULL		= "pulled";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVERS, levers );
		bundle.put( SIGNS, signs );
		bundle.put( WALL, wall );
		bundle.put( PLAQUES, plaques );
		bundle.put( ONE_TRUE, oneTrue );
		bundle.put( RIGHT, right );
		bundle.put( PULL, pulled );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		levers = bundle.getIntArray( LEVERS );
		signs = bundle.getIntArray( SIGNS );
		wall = bundle.getInt( WALL );
		plaques = bundle.getIntArray( PLAQUES );
		oneTrue = bundle.getBoolean( ONE_TRUE );
		right = bundle.getInt( RIGHT );
		pulled = bundle.getInt( PULL );
	}
}
