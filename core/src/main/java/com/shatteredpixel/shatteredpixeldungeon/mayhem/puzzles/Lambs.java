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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.VaultGate;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.StrayLamb;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.WoolgateLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.OrangeVaultRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//one pen of woolgate. A lamb on every plate opens the gate to a chest, the bell starts it over
public class Lambs extends RoomPuzzle {

	private static final int BELL = 56;

	//which of woolgate's pens, b or c from room 7, and which of its layouts
	public int pen, layout;
	public int bell;

	private static int penHere(){
		return (Dungeon.room-1) % 10 + 1 >= 7 ? 2 : 1;
	}

	//its rows, a wall under them, the gate's wall, the chest's and the far one
	@Override
	protected int high() {
		return WoolgateLevel.PENS[penHere()][0].length + 4;
	}

	//where woolgate has the gate in this row of its walls
	private int gap( int row, char gate ){
		return left + WoolgateLevel.FRAME[row].indexOf( gate );
	}

	//what the layout has here, 0 outside the pen
	public char tile( int cell ){
		String[] rows = WoolgateLevel.PENS[pen][layout];
		int x = cell % level.width() - left, y = cell / level.width() - top - 3;
		return x < 0 || x >= 9 || y < 0 || y >= rows.length ? 0 : rows[y].charAt( x );
	}

	@Override
	protected void fill() {
		pen = penHere();
		layout = Random.Int( WoolgateLevel.PENS[pen].length );

		int w = level.width();
		for (int y = top; y <= bottom; y++){
			for (int x = left; x <= right; x++){
				int cell = x + y*w;
				char c = tile( cell );
				if (c == 0 || c == '#'){
					level.map[cell] = Terrain.WALL;
					continue;
				}
				level.map[cell] = Terrain.EMPTY;
				if (c == '.'){
					RoomDecor.add( level, cell, RoomDecor.PLATE );
				} else if (c == '$'){
					StrayLamb lamb = new StrayLamb();
					lamb.pos = lamb.home = cell;
					lamb.pen = pen;
					level.mobs.add( lamb );
				} else if (c == 'o'){
					bell = cell;
					prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, BELL );
				}
			}
		}
		//open below, where woolgate has the way in
		door = gap( WoolgateLevel.BOTTOMS[pen]+1, (char)('a' + pen-1) ) + bottom*w;

		//the golden gate above, a lamb can't be pushed onto either floor past the pen
		int gate = gap( WoolgateLevel.TOPS[pen]-1, (char)('a' + pen) ) + (top+2)*w;
		level.map[gate] = level.map[gate - w] = Terrain.EMPTY_SP;
		level.drop( OrangeVaultRoom.prize(), gate - w ).type = Heap.Type.CHEST;
		Blob.seed( gate, 1, VaultGate.class, level );
		RoomDecor.add( level, gate, RoomDecor.GATE );
	}

	@Override
	public void pushed() {
		boolean covered = true;
		for (int cell = 0; cell < level.length(); cell++){
			if (tile( cell ) != '.') continue;
			boolean lamb = Actor.findChar( cell ) instanceof StrayLamb;
			RoomDecor.at( level, cell ).set( lamb ? RoomDecor.PLATE_DOWN : RoomDecor.PLATE );
			covered &= lamb;
		}
		VaultGate gate = (VaultGate) level.blobs.get( VaultGate.class );
		if (covered && gate != null && gate.volume > 0){
			VaultGate.open( level );
			GLog.p( Messages.get( WoolgateLevel.class, "gate_open" ) );
		}
	}

	@Override
	public void turn() {
		super.turn();
		if (lost()) home();
		//one can be knocked on or off a plate without a push
		pushed();
	}

	//a lamb is out of its pen, or the bell is out of reach and no lamb can be pushed
	private boolean lost(){
		boolean away = false;
		for (Mob m : level.mobs){
			if (!(m instanceof StrayLamb)) continue;
			if (tile( m.pos ) == 0) return true;
			away |= m.pos != ((StrayLamb) m).home;
		}
		if (!away) return false;

		boolean[] open = new boolean[level.length()];
		for (int i = 0; i < open.length; i++){
			open[i] = level.passable[i] || level.avoid[i] || level.map[i] == Terrain.DOOR;
		}
		for (Mob m : level.mobs){
			if (m instanceof StrayLamb) open[m.pos] = false;
		}
		PathFinder.buildDistanceMap( Dungeon.hero.pos, open );
		for (int step : PathFinder.NEIGHBOURS8){
			if (PathFinder.distance[bell + step] != Integer.MAX_VALUE) return false;
		}
		for (Mob m : level.mobs){
			if (!(m instanceof StrayLamb)) continue;
			for (int step : PathFinder.NEIGHBOURS4){
				int to = m.pos + step;
				if (PathFinder.distance[m.pos - step] != Integer.MAX_VALUE && Actor.findChar( to ) == null
						&& level.passable[to] && level.map[to] == Terrain.EMPTY) return false;
			}
		}
		return true;
	}

	private void home(){
		//he may be standing where one of them belongs
		for (Mob m : level.mobs){
			if (m instanceof StrayLamb && ((StrayLamb) m).home == Dungeon.hero.pos){
				Dungeon.hero.pos = door;
				Dungeon.hero.sprite.place( door );
				Dungeon.observe();
			}
		}
		if (WoolgateLevel.home( level, pen )){
			Sample.INSTANCE.play( Assets.Sounds.ALERT );
			GLog.i( Messages.get( WoolgateLevel.class, "bell_rung" ) );
			pushed();
		}
	}

	@Override
	protected void release() {
		home();
		//still shut in, so he is behind the gate
		if (stuck()) super.release();
	}

	@Override
	public void use( int cell ) {
		if (cell != bell) return;
		WoolgateLevel.ring( level, pen, Dungeon.hero, cell );
		pushed();
	}

	@Override
	public String name( int cell ) {
		return Messages.titleCase( Messages.get( this, "bell_name" ) );
	}

	@Override
	public String desc( int cell ) {
		return Messages.get( this, "bell_desc" );
	}

	private static final String PEN		= "pen";
	private static final String LAYOUT	= "layout";
	private static final String BELL_AT	= "bell";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PEN, pen );
		bundle.put( LAYOUT, layout );
		bundle.put( BELL_AT, bell );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		pen = bundle.getInt( PEN );
		layout = bundle.getInt( LAYOUT );
		bell = bundle.getInt( BELL_AT );
	}
}
