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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Collector;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlackMarketDealerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

//sells four things nobody has looked at closely, at half a shop's price. The fourth sale
// is noticed, and the collector comes for a cut
public class BlackMarketDealer extends NPC {

	public static final int STOCK = 4;

	{
		spriteClass = BlackMarketDealerSprite.class;
		properties.add( Property.IMMOVABLE );
	}

	private Item[] stock = new Item[STOCK];
	private int sold = 0;
	private int spent = 0;
	private boolean doorsSold = false;

	public void stock(){
		Generator.Category[] cats = { Generator.Category.WEAPON, Generator.Category.ARMOR,
				Generator.Category.RING, Generator.Category.WAND, Generator.Category.ARTIFACT };
		for (int i = 0; i < STOCK; i++){
			//from the defaults, so the floors after this keep their own loot
			stock[i] = Generator.randomUsingDefaults( Random.oneOf( cats ) );
		}
	}

	public static int price( Item item ){
		return Math.max( 10, Shopkeeper.sellPrice( item ) / 2 );
	}

	public static int doorsPrice(){
		return 50 + 10*Dungeon.depth;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, Dungeon.hero.pos );
		if (c != Dungeon.hero) return true;

		final ArrayList<String> options = new ArrayList<>();
		final ArrayList<Integer> slots = new ArrayList<>();
		for (int i = 0; i < STOCK; i++){
			if (stock[i] == null) continue;
			options.add( Messages.get( this, "buy", Messages.titleCase( stock[i].title() ), price( stock[i] ) ) );
			slots.add( i );
		}
		final boolean doors = !doorsSold;
		if (doors) options.add( Messages.get( this, "doors", doorsPrice() ) );
		options.add( Messages.get( this, "leave" ) );

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
						Messages.get( BlackMarketDealer.class, "intro" ),
						options.toArray( new String[0] ) ){
					@Override
					protected boolean enabled( int index ) {
						if (index < slots.size()) return Dungeon.gold >= price( stock[slots.get( index )] );
						if (doors && index == slots.size()) return Dungeon.gold >= doorsPrice();
						return true;
					}

					@Override
					protected void onSelect( int index ) {
						if (index < slots.size())               buy( slots.get( index ) );
						else if (doors && index == slots.size()) sellDoors();
					}
				} );
			}
		} );
		return true;
	}

	private void buy( int slot ){
		Item item = stock[slot];
		int price = price( item );
		Dungeon.gold -= price;
		spent += price;
		sold++;
		stock[slot] = null;
		if (!item.collect( Dungeon.hero.belongings.backpack )){
			Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
		}
		Sample.INSTANCE.play( Assets.Sounds.GOLD );
		GLog.i( Messages.get( this, "sold", item.title() ) );

		if (sold >= STOCK){
			sendCollector();
		}
	}

	//word gets around. The collector turns up at the far end of the floor and comes for its cut
	private void sendCollector(){
		Level level = Dungeon.level;
		int best = -1;
		for (int tries = 0; tries < 100; tries++){
			int cell = level.randomRespawnCell( null );
			if (cell != -1 && Actor.findChar( cell ) == null
					&& (best == -1 || level.distance( cell, pos ) > level.distance( best, pos ))){
				best = cell;
			}
		}
		if (best != -1){
			Collector collector = new Collector();
			collector.setCut( spent / 4 );
			collector.pos = best;
			collector.state = collector.HUNTING;
			GameScene.add( collector );
			collector.beckon( Dungeon.hero.pos );
		}
		GLog.n( Messages.get( this, "collector" ) );
		//his job here is done
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	private void sellDoors(){
		Dungeon.gold -= doorsPrice();
		Item.updateQuickslot();
		doorsSold = true;
		Level level = Dungeon.level;
		for (int i = 0; i < level.length(); i++){
			if (level.map[i] == Terrain.SECRET_DOOR){
				level.discover( i );
				level.mapped[i] = true;
				if (level.heroFOV[i]) GameScene.discoverTile( i, Terrain.SECRET_DOOR );
			}
		}
		GameScene.updateFog();
		GameScene.updateMap();
		Sample.INSTANCE.play( Assets.Sounds.SECRET );
		GLog.p( Messages.get( this, "doors_marked" ) );
	}

	private static final String STOCK_ITEMS = "stock";
	private static final String SOLD = "sold";
	private static final String SPENT = "spent";
	private static final String DOORS = "doors_sold";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		ArrayList<Item> kept = new ArrayList<>();
		boolean[] filled = new boolean[STOCK];
		for (int i = 0; i < STOCK; i++){
			filled[i] = stock[i] != null;
			if (stock[i] != null) kept.add( stock[i] );
		}
		bundle.put( STOCK_ITEMS, kept );
		bundle.put( STOCK_ITEMS + "_filled", filled );
		bundle.put( SOLD, sold );
		bundle.put( SPENT, spent );
		bundle.put( DOORS, doorsSold );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ArrayList<Item> kept = new ArrayList<>();
		for (Object o : bundle.getCollection( STOCK_ITEMS )) kept.add( (Item) o );
		boolean[] filled = bundle.getBooleanArray( STOCK_ITEMS + "_filled" );
		int k = 0;
		for (int i = 0; i < STOCK; i++){
			stock[i] = filled[i] && k < kept.size() ? kept.get( k++ ) : null;
		}
		sold = bundle.getInt( SOLD );
		spent = bundle.getInt( SPENT );
		doorsSold = bundle.getBoolean( DOORS );
	}
}
