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
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.LockRunes;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

//three of the four runes, each wanting its element. A seed that answers one of them lies nearby
public class ElementalLockRoom extends OrangeVaultRoom {

	@Override
	protected void paintPuzzle( Level level ) {
		ArrayList<Integer> runes = new ArrayList<>( Arrays.asList(
				LockRunes.EMBER, LockRunes.RIME, LockRunes.BLOOM, LockRunes.TIDE ) );
		Random.shuffle( runes );
		runes.remove( 0 );

		int u = Math.max( 2, depth() - 3 );
		int v = halfAcross() - 1;
		Point[] spots = { at( u, -v ), at( u, v ), at( u + 1, 0 ) };
		for (int i = 0; i < 3; i++){
			Painter.set( level, spots[i], Terrain.EMPTY_DECO ); //so a wand of regrowth works on it
			Blob.seed( level.pointToCell( spots[i] ), runes.get( i ), LockRunes.class, level );
			RoomDecor.add( level, level.pointToCell( spots[i] ), RoomDecor.RUNE + runes.get( i ) - 1 );
		}

		//the hint answers the first rune that has a seed for it, a plain seed always wakes the bloom rune
		Item hint = null;
		for (int r : runes){
			if (r == LockRunes.EMBER)      hint = new Firebloom.Seed();
			else if (r == LockRunes.RIME)  hint = new Icecap.Seed();
			else if (r == LockRunes.BLOOM) hint = Generator.randomUsingDefaults( Generator.Category.SEED );
			if (hint != null) break;
		}
		Point drop = at( depth() - 1, 0 );
		level.drop( hint, level.pointToCell( drop ) );

		if (runes.contains( LockRunes.TIDE )){
			level.drop( new PotionOfStormClouds().identify( false ), level.pointToCell( at( depth() - 1, 1 ) ) );
		}
	}
}
