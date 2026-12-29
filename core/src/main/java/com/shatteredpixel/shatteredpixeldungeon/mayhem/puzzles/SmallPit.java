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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.ProvingPitLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a little proving pit, no vault. The lever starts a wave, up to three, and you may stop after any
public class SmallPit extends RoomPuzzle {

	private static final int UP = 53, DOWN = 54;
	private static final int PULL = 0, LEAVE = 1;

	//1 a pedestal, 2 the lever, the prizes stand on boards
	private static final String[] MAP = {
			"###############",
			"##b#########b##",
			"###n.......n###",
			"##d.........,##",
			"#,.._______..d#",
			"#..._1_1_1_...#",
			"#..._______..,#",
			"#d...........,#",
			"#,..d.....d..,#",
			"##,....2....,##",
			"###,.......d###",
			"####n..<..n####",
			"###############"
	};

	//left to right, one for each wave
	public int[] pedestals = new int[3];
	private int built;
	public int lever;
	//waves started so far
	public int wave;

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1'){
			pedestals[built++] = cell;
			level.map[cell] = Terrain.PEDESTAL;
		} else if (c == '2'){
			lever = cell;
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, UP );
		}
	}

	//no vault to paint or to keep things out of
	@Override
	public void paint() {
	}

	@Override
	public boolean offLimits( int cell ) {
		return false;
	}

	//nothing to take or to be shut in by, the waves pay
	@Override
	public void turn() {
	}

	@Override
	public void use( int cell ) {
		if (done) say( "done_desc" );
		if (!can( PULL )) return;
		ask( icon( UP ), name(), Messages.get( this, "ask", wave+1, wave+2, Messages.get( this, "prize" + (wave+1) ) ),
				PULL, Messages.get( this, "pull" ), Messages.get( this, "leave" ) );
	}

	@Override
	public boolean can( int option ) {
		return option == LEAVE || level.cleared && wave < 3;
	}

	@Override
	public void choose( int option ) {
		if (option != PULL || !can( PULL )) return;
		wave++;
		at( lever ).frame( DOWN );
		Sample.INSTANCE.play( Assets.Sounds.ALERT );
		level.shut();

		ArrayList<Mob> foes = new ArrayList<>();
		while (foes.size() < wave+1) foes.add( foe() );
		//the last one is led by a champion, as an elite room is
		if (wave == 3){
			Mob leader = foes.get(0);
			for (int tries = 0; tries < 20 && !ProvingPitLevel.canLead( leader ); tries++) leader = foe();
			foes.set( 0, leader );
			ChampionEnemy.makeChampion( leader );
		}
		for (Mob mob : foes){
			if (!level.arrive( mob, 6 )) level.arrive( mob, 1 );
		}
		GLog.w( Messages.get( ProvingPitLevel.class, "wave_start", wave, 3, foes.size() ) );
		save();
	}

	private Mob foe(){
		Mob mob = level.pick( 1 ).get(0);
		for (int tries = 0; tries < 20 && !ProvingPitLevel.fair( mob ); tries++) mob = level.pick( 1 ).get(0);
		return mob;
	}

	@Override
	public void won() {
		seeded( 1 + wave );
		Heap heap = level.drop( ProvingPitLevel.reward( wave ), pedestals[wave-1] );
		Random.popGenerator();
		if (heap.sprite != null) heap.sprite.drop();
		obols( wave );
		if (wave < 3) at( lever ).frame( UP );
		else done = true;
	}

	@Override
	public String desc( int cell ) {
		return Messages.get( this, done ? "done_desc" : "lever_desc" );
	}

	private static final String PEDESTALS	= "pedestals";
	private static final String LEVER		= "lever";
	private static final String WAVE		= "wave";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PEDESTALS, pedestals );
		bundle.put( LEVER, lever );
		bundle.put( WAVE, wave );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		pedestals = bundle.getIntArray( PEDESTALS );
		lever = bundle.getInt( LEVER );
		wave = bundle.getInt( WAVE );
	}
}
