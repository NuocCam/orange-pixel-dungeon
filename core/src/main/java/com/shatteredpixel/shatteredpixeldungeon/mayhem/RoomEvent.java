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
package com.shatteredpixel.shatteredpixeldungeon.mayhem;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.EventLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.BoneDie;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.Funeral;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.LastGrave;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.Levers;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.Mirror;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.Prisoner;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.Scale;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.StuckCart;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.Vigil;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.WoundedGnoll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.io.IOException;
import java.util.ArrayList;

//what an event room is about. Its level hands the calls on to it
public abstract class RoomEvent implements Bundlable {

	//in the order of the design, the class is saved so new ones can go anywhere
	public static final Class[] ALL = {Funeral.class, Prisoner.class, Scale.class, BoneDie.class, StuckCart.class,
			Levers.class, WoundedGnoll.class, Mirror.class, Vigil.class, LastGrave.class};

	public EventLevel level;
	public boolean done;
	public int spot;

	public boolean fits(){
		return true;
	}

	//its own map. Digits are its things, the rest is read as in any room
	public abstract String[] map();

	public abstract void build( char c, int cell );

	//one of its things was tapped, on the render thread
	public abstract void use( int cell );

	//a choice of its windows, checked again so a second window gives nothing
	public abstract void choose( int option );

	public boolean can( int option ){
		return !done;
	}

	//once a map is read, before mobs and items
	public void paint(){
	}

	//cells where the level never puts anything or anyone
	public boolean offLimits( int cell ){
		return false;
	}

	//what a plain tile of its map is called and says, null for the usual
	public String tileName( int tile ){
		return null;
	}

	public String tileDesc( int tile ){
		return null;
	}

	public void turn(){
	}

	//the hero is now on this cell
	public void stepped( int cell ){
	}

	//a lamb of its pen was pushed
	public void pushed(){
	}

	//the doors stay shut, enemies or not
	public boolean busy(){
		return false;
	}

	public void won(){
	}

	protected Person person(){
		for (Mob m : level.mobs){
			if (m instanceof Person) return (Person) m;
		}
		return null;
	}

	public String name(){
		return title( getClass() );
	}

	public static String title( Class event ){
		return Messages.capitalize( Messages.get( event, "name", Dungeon.hero.heroClass.title() ) );
	}

	public String name( int cell ){
		return name();
	}

	public String desc( int cell ){
		return Messages.get( this, "ask" );
	}

	protected void say( String key ){
		GLog.i( Messages.get( this, key ) );
	}

	protected void ask( Image icon, String title, String text, final int first, String... options ){
		GameScene.show( new WndOptions( icon, Messages.titleCase( title ), text, options ){
			@Override
			protected void onSelect( int index ) {
				choose( first + index );
			}

			@Override
			protected boolean enabled( int index ) {
				return can( first + index );
			}
		} );
	}

	protected static Image icon( int frame ){
		int size = DungeonTilemap.SIZE;
		return new Image( Assets.Environment.MAYHEM_ROOMS, (frame % 16)*size, (frame / 16)*size, size, size );
	}

	//solid things are drawn on stone, this goes under the ones on a wooden floor
	protected void boards( int cell ){
		RoomDecor.Floor floor = new RoomDecor.Floor();
		floor.pos( cell, level );
		level.customTiles.add( floor );
	}

	protected void prop( int cell, int terrain, String texture, int frame ){
		level.map[cell] = terrain;
		Prop prop = new Prop();
		prop.art = texture;
		prop.frame = frame;
		prop.pos( cell, level );
		level.customTiles.add( prop );
	}

	//the thing on this cell, null if none or if it is gone
	public Prop at( int cell ){
		for (CustomTilemap t : level.customTiles){
			if (t instanceof Prop && t.tileX + t.tileY*level.width() == cell && ((Prop) t).frame != -1){
				return (Prop) t;
			}
		}
		return null;
	}

	protected static void obols( int amount ){
		RoomRun.purse += amount;
		GLog.p( Messages.get( RoomEvent.class, "obols", amount ) );
	}

	//its own generator for each roll of the room, so killing the game gives no other result.
	//Pop it after
	protected static void seeded( int roll ){
		Random.pushGenerator( RoomRun.id + 1000L*Dungeon.room + roll );
	}

	//on the floor next to a thing, on an empty spot if there is one
	protected void dropBy( Item item, int cell ){
		ArrayList<Integer> empty = new ArrayList<>(), any = new ArrayList<>();
		for (int step : PathFinder.NEIGHBOURS8){
			int next = cell + step;
			if (!level.passable[next]) continue;
			any.add( next );
			if (level.heaps.get( next ) == null) empty.add( next );
		}
		Heap heap = level.drop( item, Random.element( empty.isEmpty() ? any : empty ) );
		if (heap.sprite != null) heap.sprite.drop();
	}

	//at once, or killing the game would give the choice back
	protected static void save(){
		try {
			Dungeon.saveAll();
		} catch (IOException e){
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static final String DONE = "done";
	private static final String SPOT = "spot";

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( DONE, done );
		bundle.put( SPOT, spot );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		done = bundle.getBoolean( DONE );
		spot = bundle.getInt( SPOT );
	}

	//someone to talk to, who cant be hurt
	public abstract static class Person extends NPC {

		{
			properties.add( Property.IMMOVABLE );
		}

		@Override
		public boolean interact( Char c ) {
			sprite.turnTo( pos, c.pos );
			if (c != Dungeon.hero) return true;
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					((EventLevel) Dungeon.level).event.use( pos );
				}
			} );
			return true;
		}

		public void gone() {
			if (sprite != null) {
				sprite.emitter().burst( Speck.factory( Speck.WOOL ), 6 );
				sprite.killAndErase();
			}
			destroy();
		}

		@Override
		public int defenseSkill( Char enemy ) {
			return INFINITE_EVASION;
		}

		@Override
		public void damage( int dmg, Object src ) {
		}

		@Override
		public boolean add( Buff buff ) {
			return false;
		}

		@Override
		public boolean reset() {
			return true;
		}
	}

	public static class Prop extends CustomTilemap {

		public String art;
		//on its sheet, -1 once it is gone
		public int frame;

		@Override
		public Tilemap create() {
			texture = art;
			Tilemap v = super.create();
			v.map( new int[]{frame}, 1 );
			return v;
		}

		public void frame( int frame ){
			this.frame = frame;
			if (vis != null) vis.map( new int[]{frame}, 1 );
		}

		private RoomEvent event(){
			return ((EventLevel) Dungeon.level).event;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return event().name( this.tileX + this.tileY*Dungeon.level.width() );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return event().desc( this.tileX + this.tileY*Dungeon.level.width() );
		}

		private static final String ART		= "art";
		private static final String FRAME	= "frame";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( ART, art );
			bundle.put( FRAME, frame );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			art = bundle.getString( ART );
			frame = bundle.getInt( FRAME );
		}
	}
}
