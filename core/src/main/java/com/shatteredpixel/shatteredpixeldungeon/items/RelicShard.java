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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Gloom;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.StoneAngel;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.TwinGravedigger;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.WaxEater;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.jungle.DireWolf;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.jungle.Gecko;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.GamblersAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RisingBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Tempest;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Venomtail;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class RelicShard extends Item {

	public static final int FORTUNE = 0, DAWN = 1, GALE = 2, VIPER = 3;
	public static final int TYPES = 4;

	public static final int HIDDEN = 0, RARE = 1, SHOP = 2, ALCHEMY = 3;

	public int type = FORTUNE;
	private boolean known = false;

	{
		image = ItemSpriteSheet.CLOUDED_SHARD;
		unique = true;
	}

	@Override
	public String name() {
		return known ? Messages.get(this, "name_" + type) : super.name();
	}

	@Override
	public String desc() {
		return known ? Messages.get(this, "desc_" + type) : super.desc();
	}

	@Override
	public boolean isIdentified() {
		return known;
	}

	@Override
	public Item identify( boolean byHero ) {
		reveal();
		if (byHero && Dungeon.hero != null && Dungeon.hero.isAlive()) {
			Class<? extends RelicShard> kind = of( type ).getClass();
			Catalog.setSeen( kind );
			Statistics.itemTypesDiscovered.add( kind );
			findTale( new String[]{ "fortune", "dawn", "gale", "viper" }[type] );
		}
		return super.identify( byHero );
	}

	private void reveal() {
		known = true;
		image = ItemSpriteSheet.RELIC_SHARD + type;
	}

	public static void findTale( String page ) {
		if (Document.RELIC_TALES.findPage( page )) {
			GameScene.flashForDocument( Document.RELIC_TALES, page );
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public int value() {
		return 100;
	}

	@Override
	public int energyVal() {
		return 10;
	}

	private static final String TYPE	= "type";
	private static final String KNOWN	= "known";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TYPE, type );
		bundle.put( KNOWN, known );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		type = bundle.getInt( TYPE );
		if (bundle.getBoolean( KNOWN )) reveal();
	}

	public static RelicShard random( int source ) {
		//own stream off the run seed, reloading changes nothing
		Random.pushGenerator( Dungeon.seed ^ (0x52454C0000000L + source) );
			int type = Random.Int( TYPES );
		Random.popGenerator();
		return of( type );
	}

	public static RelicShard of( int type ) {
		switch (type) {
			case FORTUNE:  return new Fortune();
			case DAWN:     return new Dawn();
			case GALE:     return new Gale();
			default:       return new Viper();
		}
	}

	public static boolean upgraded( int type, int count ) {
		float chance = 0.1f;
		if (count >= 3)      chance = 1f;
		else if (count == 2) chance = 0.5f;
		//same roll per run and type, swapping never rerolls
		Random.pushGenerator( Dungeon.seed ^ (0x52454C1000000L + type) );
			boolean result = Random.Float() < chance;
		Random.popGenerator();
		return result;
	}

	public static Item make( int type, int count ) {
		MeleeWeapon weapon;
		switch (type) {
			case FORTUNE:  weapon = new GamblersAxe(); break;
			case DAWN:     weapon = new RisingBlade(); break;
			case GALE:     weapon = new Tempest(); break;
			default:       weapon = new Venomtail();
		}
		if (upgraded( type, count )) weapon.level( 1 );
		return weapon.identify( false );
	}

	public static boolean isRare( Class<?> cls ) {
		return MobSpawner.RARE_ALTS.containsValue( cls )
				|| cls == Gecko.class || cls == DireWolf.class
				|| cls == TwinGravedigger.class || cls == WaxEater.class
				|| cls == Gloom.class || cls == StoneAngel.class;
	}

	public static void rareKill( Mob mob ) {
		if (!isRare( mob.getClass() ) || Dungeon.LimitedDrops.RELIC_RARE.dropped()) return;
		if (mob instanceof TwinGravedigger && ((TwinGravedigger) mob).lootChance() == 0) return;

		Random.pushGenerator( Dungeon.seed ^ (0x52454C3000000L + Dungeon.LimitedDrops.RELIC_RARE_KILLS.count++) );
			boolean drops = Random.Float() < 0.55f;
		Random.popGenerator();
		if (!drops) return;

		//only one rare a run has one
		Dungeon.LimitedDrops.RELIC_RARE.drop();
		Dungeon.level.drop( random( RARE ), mob.pos ).sprite.drop();
	}

	public static int shopDepth() {
		if (Dungeon.mayhem) return 6; //mayhem ends at the first shop
		//only one shop a run sells one
		Random.pushGenerator( Dungeon.seed ^ 0x52454C4000000L );
			int depth = 16;
			if (Random.Int( 2 ) == 0) depth = 11;
		Random.popGenerator();
		return depth;
	}

	public static class Reforge extends Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> ingredients ) {
			if (ingredients.size() != 3) return false;
			for (Item i : ingredients) {
				if (!(i instanceof RelicShard) || i.quantity() < 1) return false;
			}
			return true;
		}

		@Override
		public int cost( ArrayList<Item> ingredients ) {
			return 40;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			if (!testIngredients( ingredients )) return null;

			int[] count = new int[TYPES];
			for (Item i : ingredients) {
				count[((RelicShard) i).type]++;
				i.quantity( 0 );
			}

			//every shard is one lot, you dont get to choose
			Random.pushGenerator( Dungeon.seed ^ 0x52454C2000000L );
				int lot = Random.Int( 3 );
			Random.popGenerator();

			int type = 0;
			while (lot >= count[type]) lot -= count[type++];
			findTale( "smith" );
			return make( type, count[type] );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> ingredients ) {
			return new Unknown();
		}
	}

	public static class FromCatalyst extends Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> ingredients ) {
			if (ingredients.size() != 2 || Dungeon.LimitedDrops.RELIC_ALCHEMY.dropped()) return false;
			boolean catalyst = false, scroll = false;
			for (Item i : ingredients) {
				if (i.quantity() < 1) return false;
				if (i instanceof TrinketCatalyst) catalyst = !((TrinketCatalyst) i).hasRolledTrinkets();
				else if (i instanceof ScrollOfTransmutation) scroll = i.isIdentified();
			}
			return catalyst && scroll;
		}

		@Override
		public int cost( ArrayList<Item> ingredients ) {
			return 10;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			if (!testIngredients( ingredients )) return null;

			for (Item i : ingredients) {
				if (i instanceof TrinketCatalyst) Catalog.countUse( TrinketCatalyst.class );
				i.quantity( i.quantity() - 1 );
			}
			Dungeon.LimitedDrops.RELIC_ALCHEMY.drop();
			return random( ALCHEMY );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> ingredients ) {
			return new RelicShard();
		}
	}

	public static class Fortune extends RelicShard {
		{
			type = FORTUNE;
		}
	}

	public static class Dawn extends RelicShard {
		{
			type = DAWN;
		}
	}

	public static class Gale extends RelicShard {
		{
			type = GALE;
		}
	}

	public static class Viper extends RelicShard {
		{
			type = VIPER;
		}
	}

	public static class PlaceHolder extends RelicShard {

		@Override
		public boolean isSimilar( Item item ) {
			return item instanceof RelicShard;
		}
	}

	//pot output, isnt given away beforehand
	public static class Unknown extends Item {

		{
			image = ItemSpriteSheet.WEAPON_HOLDER;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}

		@Override
		public String info() {
			return "";
		}
	}
}
