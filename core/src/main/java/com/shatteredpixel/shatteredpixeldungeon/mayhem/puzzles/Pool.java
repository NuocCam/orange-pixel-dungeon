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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PoolRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//two pools joined by a gap with a chest in one. The fish follow you and swim faster than you
//walk, so only bait draws them off long enough to shut them out
public class Pool extends RoomPuzzle {

	private static final int UP = 53, DOWN = 54;

	//-1 in a room saved with its potion
	public int lever = -1, gap = -1;
	public boolean shut;

	//four rows of water and two of floor, so the back one is out of their reach
	@Override
	protected int high() {
		return 8;
	}

	@Override
	protected void fill() {
		int w = level.width(), middle = (left+right)/2;
		shell();
		for (int x = left+1; x < right; x++){
			for (int y = top+1; y < bottom-2; y++){
				level.map[x + y*w] = x == middle ? Terrain.WALL : Terrain.WATER;
			}
			level.map[x + (bottom-2)*w] = level.map[x + (bottom-1)*w] = Terrain.EMPTY_SP;
		}
		door = middle + bottom*w;

		//the gap at the far end, so fish eating near you arent in the way of the grate
		gap = middle + (top+1)*w;
		Gate gate = new Gate();
		gate.art = Assets.Environment.ORANGE_ROOMS;
		gate.frame = RoomDecor.GATE+3;
		gate.pos( gap, level );
		level.customTiles.add( gate );
		level.map[gap] = Terrain.WATER;

		int side = Random.Int( 2 ) == 0 ? left+1 : right-1;
		int chest = side + (top+1)*w;
		level.map[chest] = Terrain.PEDESTAL;
		level.drop( PoolRoom.prize( level ), chest ).type = Heap.Type.CHEST;

		lever = side + (bottom-1)*w;
		prop( lever, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, UP );

		lend( new MysteryMeat(), middle-1 + (bottom-1)*w );
		lend( new MysteryMeat(), middle+1 + (bottom-1)*w );

		for (int i = 0; i < 3; i++){
			HungryPiranha fish = new HungryPiranha();
			do {
				fish.pos = left+1 + Random.Int( right-left-1 ) + (top+1 + Random.Int( 3 ))*w;
			} while (level.map[fish.pos] != Terrain.WATER || level.findMob( fish.pos ) != null);
			level.mobs.add( fish );
		}
	}

	//only the lever is used, the grate is swum and walked past
	@Override
	public Prop at( int cell ) {
		return cell == lever ? super.at( cell ) : null;
	}

	@Override
	public void use( int cell ) {
		if (cell != lever) return;
		if (!shut && Actor.findChar( gap ) != null){
			say( "blocked" );
			return;
		}
		shut = !shut;
		Level.set( gap, shut ? Terrain.CUSTOM_DECO : Terrain.WATER );
		GameScene.updateMap( gap );
		super.at( gap ).frame( shut ? RoomDecor.GATE : RoomDecor.GATE+3 );
		super.at( lever ).frame( shut ? DOWN : UP );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		Dungeon.observe();
		say( shut ? "shut" : "opened" );
	}

	private String key( int cell ){
		return cell == lever ? "lever" : "grate";
	}

	@Override
	public String name( int cell ) {
		//a room saved with its potion has neither
		return Messages.titleCase( Messages.get( this, key( cell ) + "_name" ) );
	}

	@Override
	public String desc( int cell ) {
		return Messages.get( this, key( cell ) + "_desc" );
	}

	private static final String LEVER	= "lever";
	private static final String GAP		= "gap";
	private static final String SHUT	= "shut";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVER, lever );
		bundle.put( GAP, gap );
		bundle.put( SHUT, shut );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( LEVER )){
			lever = bundle.getInt( LEVER );
			gap = bundle.getInt( GAP );
			shut = bundle.getBoolean( SHUT );
		}
	}

	//the grate in the gap, water goes through it
	public static class Gate extends Prop {
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return true;
		}
	}

	//goes for meat in its water before it goes for you, and follows you along the edge
	public static class HungryPiranha extends Piranha {

		{
			//no meat of their own to add to the bait
			lootChance = 0;
			fihBladeChance = 0;

			WANDERING = HUNTING = new Circling();
			state = HUNTING;
		}

		//turns it has been at the meat
		private int bites;

		//three of them in a small pool, one bite of a full grown one would do too much
		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 1, Math.min( 3, Dungeon.depth ) );
		}

		private class Circling implements AiState {
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				PathFinder.buildDistanceMap( pos, BArray.and( Dungeon.level.water, Dungeon.level.passable, null ) );
				int[] swim = PathFinder.distance.clone();

				//the nearest meat it can swim to
				Heap bait = null;
				for (Heap heap : Dungeon.level.heaps.valueList()){
					if (!Dungeon.level.water[heap.pos] || swim[heap.pos] == Integer.MAX_VALUE || meat( heap ) == null) continue;
					if (bait == null || swim[heap.pos] < swim[bait.pos]) bait = heap;
				}

				if (bait != null && Dungeon.level.distance( pos, bait.pos ) <= 1){
					//five turns and its gone, they eat together
					if (++bites >= 5){
						bites = 0;
						Item meat = meat( bait );
						if (meat.quantity() > 1) meat.quantity( meat.quantity()-1 );
						else                     bait.remove( meat );
					}
					spend( TICK );
					return true;
				}

				int to = bait != null ? bait.pos : -1;
				if (bait == null){
					bites = 0;
					if (enemyInFOV && enemy != null && canAttack( enemy )){
						enemySeen = true;
						target = enemy.pos;
						return doAttack( enemy );
					}
					if (Dungeon.hero.invisible <= 0) to = Dungeon.hero.pos;
				}
				if (to == -1){
					spend( TICK );
					return true;
				}

				//as near as the water goes, to a cell no other fish holds
				int best = pos;
				for (int cell = 0; cell < swim.length; cell++){
					if (swim[cell] == Integer.MAX_VALUE || cell != pos && Actor.findChar( cell ) != null) continue;
					int far = Dungeon.level.distance( cell, to ), least = Dungeon.level.distance( best, to );
					if (far < least || far == least && swim[cell] < swim[best]) best = cell;
				}
				target = best;
				int old = pos;
				if (best != pos && getCloser( best )){
					spend( 1/speed() );
					return moveSprite( old, pos );
				}
				spend( TICK );
				return true;
			}
		}

		private static Item meat( Heap heap ){
			for (Item item : heap.items){
				if (item instanceof MysteryMeat) return item;
			}
			return null;
		}

		private static final String BITES = "bites";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( BITES, bites );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			bites = bundle.getInt( BITES );
		}
	}
}
