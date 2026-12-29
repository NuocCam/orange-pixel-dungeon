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
package com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.LockRunes;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.VaultGate;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ElementalLockRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class Runes extends RoomPuzzle {

	//turns a woken rune stays up. With more you could fetch the answers one by one
	private static final int AWAKE = 6;

	//how long each has been awake, by cell. Null in a room saved before they dozed off
	private int[] timers;

	@Override
	protected SpecialRoom room() {
		return new ElementalLockRoom();
	}

	//the vault only hints at one rune, here every rune has its answer outside and nothing else
	@Override
	protected void fill() {
		super.fill();
		ArrayList<Integer> hints = new ArrayList<>();
		for (Heap heap : level.heaps.valueList()){
			if (heap.type == Heap.Type.HEAP && offLimits( heap.pos )) hints.add( heap.pos );
		}
		for (int cell : hints) level.heaps.remove( cell );

		timers = new int[level.length()];
		LockRunes runes = (LockRunes) level.blobs.get( LockRunes.class );
		for (int cell = 0; cell < level.length(); cell++){
			if (runes.cur[cell] > 0) Blob.seed( cell, 1, Drowsy.class, level );
			switch (runes.cur[cell]){
				case LockRunes.EMBER:   level.addItemToSpawn( new Firebloom.Seed() ); break;
				//works at once, an icecap seed would have to be set off
				case LockRunes.RIME:    level.addItemToSpawn( new PotionOfFrost() ); break;
				case LockRunes.BLOOM:   level.addItemToSpawn( new Sungrass.Seed() ); break;
				case LockRunes.TIDE:    level.addItemToSpawn( new PotionOfStormClouds() ); break;
			}
		}
	}

	//only all awake at once open the gate, so each one dozes off again
	@Override
	public void turn() {
		super.turn();
		Blob gate = level.blobs.get( VaultGate.class );
		if (timers == null || gate == null || gate.volume <= 0) return;

		LockRunes runes = (LockRunes) level.blobs.get( LockRunes.class );
		for (int cell = 0; cell < level.length(); cell++){
			//ten more than its element while it is awake
			if (runes.cur[cell] <= 10){
				timers[cell] = 0;
			} else if (++timers[cell] >= AWAKE){
				doze( runes, cell );
			}
		}
	}

	//whatever would wake it again at once goes with it
	private void doze( LockRunes runes, int cell ){
		int element = runes.cur[cell] - 10;
		runes.cur[cell] = element;
		timers[cell] = 0;
		RoomDecor rune = RoomDecor.at( level, cell );
		if (rune != null) rune.set( RoomDecor.RUNE + element - 1 );

		if (element == LockRunes.TIDE || element == LockRunes.RIME){
			Blob cloud = level.blobs.get( element == LockRunes.TIDE ? StormCloud.class : Freezing.class );
			if (cloud != null) cloud.fullyClear();
		}
		for (int step : PathFinder.NEIGHBOURS9){
			int near = cell + step;
			if (element == LockRunes.BLOOM && level.plants.get( near ) != null) level.uproot( near );
			if (element == LockRunes.TIDE && level.map[near] == Terrain.WATER){
				Level.set( near, step == 0 ? Terrain.EMPTY_DECO : Terrain.EMPTY_SP );
				GameScene.updateMap( near );
			}
		}
	}

	private static final String TIMERS = "timers";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (timers != null) bundle.put( TIMERS, timers );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( TIMERS )) timers = bundle.getIntArray( TIMERS );
	}

	//on each rune, only to say that it won't last
	public static class Drowsy extends Blob {

		{
			alwaysVisible = true;
		}

		@Override
		protected void evolve() {
			for (int cell = 0; cell < cur.length; cell++){
				off[cell] = cur[cell];
				volume += off[cell];
			}
		}

		@Override
		public String tileDesc() {
			//once the gate is open they stay up
			Blob gate = Dungeon.level.blobs.get( VaultGate.class );
			return gate != null && gate.volume > 0 ? Messages.get( Runes.class, "drowsy" ) : null;
		}
	}
}
