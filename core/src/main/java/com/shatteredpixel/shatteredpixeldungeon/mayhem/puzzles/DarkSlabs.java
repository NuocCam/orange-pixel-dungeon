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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.OrangeVaultRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

//one way over a floor of slabs. While you stand on the plate a light runs along it, a few slabs
//at a time. A wrong slab breaks and shoots, and is safe from then on
public class DarkSlabs extends RoomPuzzle {

	private static final int SLAB = 57, SHOWN = 58, BROKEN = 59, EYE = 60;

	public int plate;
	//the slabs which hold, from the front row to the back
	public int[] way;
	//turns since you stepped on the plate, round and round
	private int light;

	//two rows in front, the wall would hide half of a plate right behind it
	@Override
	protected int high() {
		return 10;
	}

	@Override
	protected void fill() {
		int w = level.width();
		shell();
		for (int y = top+2; y <= bottom-3; y++){
			for (int x = left+1; x < right; x++){
				prop( x + y*w, Terrain.EMPTY_SP, Assets.Environment.MAYHEM_ROOMS, SLAB );
			}
		}
		plate = (Random.Int(2) == 0 ? left+2 : right-2) + (bottom-2)*w;
		prop( plate, Terrain.EMPTY, Assets.Environment.MAYHEM_ROOMS, EYE );
		door = (left+right)/2 + bottom*w;
		level.drop( OrangeVaultRoom.prize(), (left+right)/2 + (top+1)*w ).type = Heap.Type.CHEST;

		ArrayList<Point> walk = walk();
		way = new int[walk.size()];
		for (int i = 0; i < way.length; i++){
			way[i] = left+1 + walk.get(i).x + (bottom-3 - walk.get(i).y)*w;
		}
	}

	//9 to 13 slabs over 7 by 5, up or sideways. None touches an earlier one, bar the two before it
	//(a turn can't help that), so there is no shorter way across
	private static ArrayList<Point> walk(){
		while (true){
			int length = Random.IntRange( 9, 13 );
			ArrayList<Point> way = new ArrayList<>();
			way.add( new Point( Random.Int(7), 0 ) );
			while (way.size() < length){
				Point last = way.get( way.size()-1 );
				Point[] steps = { new Point( last.x, last.y+1 ), new Point( last.x-1, last.y ), new Point( last.x+1, last.y ) };
				ArrayList<Point> fit = new ArrayList<>();
				for (Point p : steps){
					boolean ok = p.x >= 0 && p.x < 7 && p.y < 5 && !way.contains( p );
					for (int i = 0; i < way.size()-2; i++){
						ok &= Math.abs( way.get(i).x - p.x ) > 1 || Math.abs( way.get(i).y - p.y ) > 1;
					}
					if (ok) fit.add( p );
				}
				if (fit.isEmpty()) break;
				way.add( Random.element( fit ) );
			}
			if (way.size() == length && way.get( length-1 ).y == 4) return way;
		}
	}

	//its slabs and plate are walked on, never used
	@Override
	public Prop at( int cell ) {
		return null;
	}

	@Override
	public void stepped( int cell ) {
		//it starts from the front each time you step on
		if (cell == plate) light = -1;
		show( cell == plate );

		Hero hero = Dungeon.hero;
		Prop slab = super.at( cell );
		if (slab == null || slab.frame != SLAB || hero.flying) return;
		for (int held : way){
			if (held == cell) return;
		}
		slab.frame( BROKEN );

		Sample.INSTANCE.play( Assets.Sounds.TRAP );
		if (hero.sprite != null && hero.sprite.parent != null){
			((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class ))
					.reset( left + cell/level.width()*level.width(), hero.sprite, new Dart(), null );
		}
		//armor is no help against it
		hero.damage( Random.NormalIntRange( 2, 4 + Dungeon.depth ), new SlabDart() );
		if (!hero.isAlive()){
			Dungeon.fail( SlabDart.class );
			GLog.n( Messages.get( SlabDart.class, "ondeath" ) );
		}
	}

	//a turn further on
	@Override
	public void turn() {
		super.turn();
		if (Dungeon.hero.pos == plate){
			//the turn you step on leaves it at the front
			light = (light+1) % way.length;
			show( true );
		}
	}

	//three slabs of it, one on each turn. Then two turns of nothing before it starts over
	private void show( boolean on ){
		int from = Math.max( 0, light );
		for (int i = 0; i < way.length; i++){
			Prop slab = super.at( way[i] );
			boolean lit = on && from <= way.length-3 && i >= from && i < from+3;
			slab.frame( lit ? SHOWN : SLAB );
			//seen even on a lightless road
			if (lit) level.visited[way[i]] = true;
		}
	}

	private String key( int cell ){
		int frame = super.at( cell ).frame;
		return frame == EYE ? "plate" : frame == BROKEN ? "broken" : "slab";
	}

	@Override
	public String name( int cell ) {
		return Messages.titleCase( Messages.get( this, key( cell ) + "_name" ) );
	}

	@Override
	public String desc( int cell ) {
		return Messages.get( this, key( cell ) + "_desc" );
	}

	private static final String PLATE	= "plate";
	private static final String WAY		= "way";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PLATE, plate );
		bundle.put( WAY, way );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		plate = bundle.getInt( PLATE );
		way = bundle.getIntArray( WAY );
	}

	//only there to take the blame
	public static class SlabDart {}
}
