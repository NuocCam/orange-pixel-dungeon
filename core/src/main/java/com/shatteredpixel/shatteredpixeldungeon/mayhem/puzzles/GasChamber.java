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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//five valves in a row, each flips its own grille and the ones beside it. All five shut and the
//gas stops
public class GasChamber extends RoomPuzzle {

	private static final int UP = 53, DOWN = 54;
	private static final int ALL_SHUT = 31;
	//lets you breathe it for about 4 turns if you stay
	private static final int PUFF = 25;

	public int[] valves = new int[0];
	//the grilles which are shut, a bit each. A grille is right of its valve
	public int shut;

	@Override
	protected int high() {
		return 8;
	}

	//two rows of floor more, for the valves and for stepping back from them
	@Override
	public String[] map() {
		String[] map = super.map(), longer = new String[map.length+2];
		System.arraycopy( map, 0, longer, 0, map.length-2 );
		longer[map.length-2] = longer[map.length-1] = "#.............#";
		System.arraycopy( map, map.length-2, longer, map.length, 2 );
		return longer;
	}

	@Override
	protected SpecialRoom room() {
		return new ToxicGasRoom();
	}

	@Override
	protected void fill() {
		super.fill();
		//the valves are the answer here, and one chest less with gold makes way for another prize
		level.findPrizeItem( PotionOfPurity.class );
		for (Heap heap : level.heaps.valueList()){
			if (heap.type == Heap.Type.CHEST && heap.peek() instanceof Gold){
				level.heaps.remove( heap.pos );
				break;
			}
		}

		//a potion or a scroll in a chest against the far wall
		ArrayList<Integer> cells = new ArrayList<>();
		for (int row = top+1; cells.isEmpty(); row++){
			for (int x = left+1; x < right; x++){
				int cell = x + row*level.width();
				if (level.map[cell] == Terrain.EMPTY && level.heaps.get( cell ) == null) cells.add( cell );
			}
		}
		Item prize;
		do {
			prize = Generator.randomUsingDefaults( Random.Int( 2 ) == 0
					? Generator.Category.POTION : Generator.Category.SCROLL );
		} while (prize instanceof PotionOfStrength || prize instanceof ScrollOfUpgrade);
		level.drop( prize, Random.element( cells ) ).type = Heap.Type.CHEST;

		//some shut to begin with, three pulls or more away from all of them
		do {
			shut = ALL_SHUT;
			for (int i = 0; i < 5; i++){
				if (Random.Int( 2 ) == 0) shut ^= turns( i );
			}
		} while (Integer.bitCount( answer( shut ) ) < 3);

		valves = new int[5];
		for (int i = 0; i < valves.length; i++){
			valves[i] = 3 + 2*i + (bottom+2)*level.width();
			prop( valves[i], Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, UP );
			Grille grille = new Grille();
			grille.active = (shut & 1<<i) == 0;
			level.setTrap( grille.reveal(), valves[i]+1 );
			level.map[valves[i]+1] = Terrain.INACTIVE_TRAP;
		}
	}

	//the grilles a valve flips, its own and its neighbours'
	public static int turns( int valve ){
		return (7 << valve >> 1) & ALL_SHUT;
	}

	//the valves to pull to shut them all from here, as few as can be. -1 if it can't be done
	public static int answer( int shut ){
		int best = -1;
		for (int pulls = 0; pulls < 32; pulls++){
			int after = shut;
			for (int i = 0; i < 5; i++){
				if ((pulls & 1<<i) != 0) after ^= turns( i );
			}
			if (after == ALL_SHUT && (best == -1 || Integer.bitCount( pulls ) < Integer.bitCount( best ))){
				best = pulls;
			}
		}
		return best;
	}

	//the air in the vault is thicker than elsewhere, from floor 3 on it takes one more a turn
	@Override
	public void turn() {
		super.turn();
		//after a load the vents can feed it before it knows it reaches a grille, a puff
		//would then hang there
		Blob gas = level.blobs.get( ToxicGas.class );
		if (gas != null && gas.volume > 0) gas.setupArea();
		Hero hero = Dungeon.hero;
		if (Dungeon.depth % 5 >= 3 && offLimits( hero.pos ) && Blob.volumeAt( hero.pos, ToxicGas.class ) > 0
				&& !hero.isImmune( ToxicGas.class )){
			hero.damage( 1, gas );
		}
	}

	@Override
	public void use( int cell ) {
		for (int i = 0; i < valves.length; i++){
			if (valves[i] != cell) continue;
			if (shut == ALL_SHUT) say( "stuck" );
			else pull( i );
		}
	}

	//it takes no turn, so there is always time to step back from the puff
	private void pull( int valve ){
		shut ^= turns( valve );
		Prop lever = at( valves[valve] );
		lever.frame( lever.frame == UP ? DOWN : UP );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		for (int i = 0; i < valves.length; i++){
			Trap grille = level.traps.get( valves[i]+1 );
			//a storm cloud's water washed it away, its picture comes back
			if (grille == null) grille = level.setTrap( new Grille().reveal(), valves[i]+1 );
			grille.active = (shut & 1<<i) == 0;
			GameScene.updateMap( grille.pos );
			if (grille.active && shut != ALL_SHUT) GameScene.add( Blob.seed( grille.pos, PUFF, ToxicGas.class ) );
		}
		if (shut == ALL_SHUT) stop();
		say( shut == ALL_SHUT ? "shut" : "puff" );
	}

	//the vents shut for good and what is in the air is gone in a few turns
	private void stop(){
		Blob vents = level.blobs.get( ToxicGasRoom.ToxicGasSeed.class );
		if (vents != null) vents.fullyClear();
		//or they would still say they spew
		for (Trap trap : level.traps.valueList()){
			if (trap instanceof ToxicGasRoom.ToxicVent){
				Grille grille = new Grille();
				grille.active = false;
				level.setTrap( grille.reveal(), trap.pos );
			}
		}
		Blob gas = level.blobs.get( ToxicGas.class );
		if (gas == null || gas.volume == 0) return;
		for (int cell = 0; cell < level.length(); cell++){
			if (gas.cur[cell] > 3){
				gas.clear( cell );
				gas.seed( level, cell, 3 );
			}
		}
	}

	@Override
	public String name( int cell ) {
		return Messages.titleCase( Messages.get( this, "valve_name" ) );
	}

	@Override
	public String desc( int cell ) {
		return Messages.get( this, "valve_desc" );
	}

	private static final String VALVES	= "valves";
	private static final String SHUT	= "shut";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( VALVES, valves );
		bundle.put( SHUT, shut );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//a room saved before it had valves
		if (bundle.contains( VALVES )){
			valves = bundle.getIntArray( VALVES );
			shut = bundle.getInt( SHUT );
		}
	}

	//green lets gas out, black is shut. Only a picture, there is nothing to set off
	public static class Grille extends Trap {

		{
			color = GREEN;
			shape = GRILL;

			canBeHidden = false;
			canBeSearched = false;
		}

		@Override
		public void activate() {
		}

		@Override
		public String desc() {
			return Messages.get( this, active ? "open" : "closed" );
		}
	}
}
