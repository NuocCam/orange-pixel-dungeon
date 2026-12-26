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

package com.shatteredpixel.shatteredpixeldungeon.levels.features;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

//the pictures of orange's puzzle rooms, only looks
public class RoomDecor extends CustomTilemap {

	//first spot of each on the sheet, which is 16 cells wide
	public static final int GATE = 0, PLATE = 4, PLATE_DOWN = 5, BELLOWS = 6, CRATE = 9, SACKS = 10, CANDLES = 11,
			RUNE = 16, RUNE_LIT = 20, CRACK = 24, RUBBLE = 26, FROST = 28,
			BLOOD_CIRCLE = 32, SHADOW_CIRCLE = 35, RUG = 38;

	{
		texture = Assets.Environment.ORANGE_ROOMS;
	}

	public int cell;

	//counts up while the gate sinks, -1 otherwise
	private float sinking = -1;

	//for loading
	public RoomDecor(){}

	public static RoomDecor add( Level level, int pos, int cell ){
		if (cell == BELLOWS || cell == CRATE || cell == SACKS){
			Floor floor = new Floor();
			floor.pos( pos, level );
			level.customTiles.add( floor );
		}

		RoomDecor decor = new RoomDecor();
		decor.cell = cell;
		decor.pos( pos, level );
		level.customTiles.add( decor );
		return decor;
	}

	//the circles and the rug are 3x3, centred on pos
	public static void addBig( Level level, int pos, int cell ){
		RoomDecor decor = add( level, pos - 1 - level.width(), cell );
		decor.tileW = decor.tileH = 3;
	}

	//the one tile picture here, or null
	public static RoomDecor at( Level level, int pos ){
		for (CustomTilemap t : level.customTiles){
			if (t instanceof RoomDecor && t.tileW == 1
					&& t.tileX == pos % level.width() && t.tileY == pos / level.width()){
				return (RoomDecor) t;
			}
		}
		return null;
	}

	//floors saved before these pictures have none
	public static boolean has( Level level, int from, int to ){
		for (CustomTilemap t : level.customTiles){
			if (t instanceof RoomDecor && ((RoomDecor) t).cell >= from && ((RoomDecor) t).cell <= to){
				return true;
			}
		}
		return false;
	}

	//picks tiles without touching the level's random numbers
	public static int hash( int x, int y ){
		int h = x*374761393 + y*668265263;
		h = (h ^ (h >>> 13)) * 1274126177;
		return (h ^ (h >>> 16)) >>> 1;
	}

	public void set( int cell ){
		this.cell = cell;
	}

	public void open(){
		cell = GATE+3;
		sinking = 0;
	}

	@Override
	public Tilemap create() {
		if (vis != null && vis.alive) vis.killAndErase();
		//a new scene doesnt replay the gate
		sinking = -1;
		vis = new Tilemap( texture, new TextureFilm( texture, SIZE, SIZE ) ){

			private int shown = cell;
			private float time = 0;

			@Override
			public synchronized void updateMapCell( int pos ) {
				//nothing on the level changes these
			}

			@Override
			public void update() {
				super.update();
				time += Game.elapsed;

				int frame = cell;
				if (cell == BELLOWS){
					int[] pump = {0, 0, 1, 2, 2, 1};
					frame = BELLOWS + pump[(int)(time*6) % pump.length];
				} else if (cell == CANDLES){
					//each starts somewhere else, so they dont flicker together
					frame = CANDLES + ((int)(time*6) + tileX + tileY) % 3;
				} else if (sinking >= 0){
					sinking += Game.elapsed;
					frame = GATE + Math.min( 3, (int)(sinking*10) );
					if (frame == GATE+3) sinking = -1;
				}

				if (frame != shown){
					shown = frame;
					data = mapSimpleImage( frame % 16, frame / 16, 256 );
					updateMap();
				}
			}
		};
		vis.x = tileX*SIZE;
		vis.y = tileY*SIZE;
		vis.map( mapSimpleImage( cell % 16, cell / 16, 256 ), tileW );
		return vis;
	}

	@Override
	public boolean allowWater( int tileX, int tileY ) {
		//it never stops water
		return true;
	}

	@Override
	public Image image( int tileX, int tileY ) {
		//marks on the floor and the sunk gate leave the floor to be tapped
		if (cell >= CRACK || cell == GATE+3) return null;
		return super.image( tileX, tileY );
	}

	private String key(){
		if (cell < PLATE)    return "gate";
		if (cell < BELLOWS)  return "plate";
		if (cell < CRATE)    return "bellows";
		if (cell == CRATE)   return "crate";
		if (cell == SACKS)   return "sacks";
		if (cell < RUNE)     return "candles";
		if (cell < CRACK)    return new String[]{"rune_ember", "rune_rime", "rune_bloom", "rune_tide"}[(cell - RUNE) % 4];
		return null;
	}

	@Override
	public String name( int tileX, int tileY ) {
		return key() == null ? null : Messages.get(RoomDecor.class, key());
	}

	@Override
	public String desc( int tileX, int tileY ) {
		if (cell >= BELLOWS && cell < RUNE) return Messages.get(RoomDecor.class, key() + "_desc");
		//empty, so the window only shows what the blob says
		return key() == null ? null : "";
	}

	private static final String CELL = "cell";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CELL, cell );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//vesk's candles from old saves have no cell
		if (bundle.contains( CELL )) cell = bundle.getInt( CELL );
	}

	//solid decor is drawn on the plain floor, this puts the special one back under it
	public static class Floor extends CustomTilemap {

		@Override
		public Tilemap create() {
			texture = Dungeon.level.tilesTex();
			Tilemap v = super.create();
			v.map( new int[]{ DungeonTileSheet.FLOOR_SP }, 1 );
			return v;
		}

		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}
	}
}
