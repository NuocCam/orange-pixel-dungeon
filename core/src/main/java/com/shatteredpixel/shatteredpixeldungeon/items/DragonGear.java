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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//what the dragon wears, one piece at a time. each one has a price
public abstract class DragonGear extends Item {

	public static final int BULWARK = 0, COLLAR = 1, HEARTSTONE = 2;

	{
		unique = true;
	}

	public int kind;

	//the colour of the scale it was made from, only for looks
	public int colour = BabyDragon.FIRE;

	public static DragonGear of( int kind ) {
		return of( kind, BabyDragon.FIRE );
	}

	public static DragonGear of( int kind, int colour ) {
		DragonGear piece;
		if (kind == BULWARK)    piece = new Bulwark();
		else if (kind == COLLAR) piece = new Collar();
		else                    piece = new Heartstone();
		piece.colour = colour;
		return piece;
	}

	//how hard the dragon bites while wearing it
	public static float dealt( int kind ) {
		if (kind == BULWARK) return 0.75f;
		if (kind == COLLAR)  return 0.65f;
		return 1f;
	}

	//and how hard it breathes, the collar leaves that alone
	public static float breathDealt( int kind ) {
		if (kind == COLLAR) return 1f;
		return dealt( kind );
	}

	@Override
	public int image() {
		return ItemSpriteSheet.dragonGear( image, colour );
	}

	@Override
	public String name() {
		if (colour == BabyDragon.FIRE) return super.name();
		return Messages.get(this, "name_" + colour);
	}

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get(DragonGear.class, "colour");
	}

	private static final String COLOUR = "colour";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COLOUR, colour );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//older ones are fire
		if (bundle.contains( COLOUR )) colour = bundle.getInt( COLOUR );
	}

	//the three recipes, the piece comes out in the colour of the scale
	public static abstract class GearRecipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		private static int colourOf( ArrayList<Item> ingredients ) {
			if (ingredients != null) {
				for (Item i : ingredients) {
					if (i instanceof DragonScale) return ((DragonScale) i).colour;
				}
			}
			return BabyDragon.FIRE;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			int colour = colourOf( ingredients );
			Item made = super.brew( ingredients );
			if (made instanceof DragonGear) ((DragonGear) made).colour = colour;
			return made;
		}

		@Override
		public Item sampleOutput( ArrayList<Item> ingredients ) {
			Item made = super.sampleOutput( ingredients );
			if (made instanceof DragonGear) ((DragonGear) made).colour = colourOf( ingredients );
			return made;
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 0;
	}

	@Override
	public boolean keptThroughLostInventory() {
		return true;
	}

	//the dragon touching you takes a quarter of what an enemy hits you for
	public static int guard( Hero hero, int dmg, Object src ) {
		if (dmg <= 0 || Dungeon.level == null || !(src instanceof Char)
				|| ((Char) src).alignment != Char.Alignment.ENEMY || hero.isInvulnerable( src.getClass() )) {
			return dmg;
		}
		for (Mob mob : Dungeon.level.mobs) {
			if (!(mob instanceof BabyDragon)) continue;
			BabyDragon dragon = (BabyDragon) mob;
			if (!dragon.isAlive() || dragon.alignment != Char.Alignment.ALLY) continue;

			//rally roar, a hit that leaves you under 30% sends the ones close by running
			if (dragon.rank( BabyDragon.RALLY_ROAR ) > 0 && dragon.buff( AdultDragon.RallyCooldown.class ) == null
					&& hero.HP - Math.max( 0, dmg - hero.shielding() ) < hero.HT * 0.3f) {
				boolean scared = false;
				for (Mob other : Dungeon.level.mobs) {
					if (other.alignment == Char.Alignment.ENEMY && Dungeon.level.distance( other.pos, hero.pos ) <= 3) {
						Buff.affect( other, Terror.class, 2f * dragon.rank( BabyDragon.RALLY_ROAR ) ).object = hero.id();
						scared = true;
					}
				}
				//not used up if nobody was close enough to hear it
				if (scared) {
					Buff.affect( dragon, AdultDragon.RallyCooldown.class, 150f );
					GLog.p( Messages.get(DragonGear.class, "roar") );
				}
			}

			if (!touches( dragon, hero )) continue;
			//a warden beside you takes a tenth off
			if (dragon.subclass == BabyDragon.WARDEN) {
				dmg -= dmg / 10 + (Random.Int( 10 ) < dmg % 10 ? 1 : 0);
			}
			if (dragon.gear != BULWARK || dragon.HP * 3 <= dragon.HT) continue;
			//a quarter of what gets past your shield, and a small remainder is a chance
			int open = Math.max( 0, dmg - hero.shielding() );
			int share = open / 4 + (Random.Int( 4 ) < open % 4 ? 1 : 0);
			//it never dies from this
			share = Math.min( share, dragon.HP - 1 );
			if (share <= 0) return dmg;
			dragon.damage( share, src );
			return dmg - share;
		}
		return dmg;
	}

	//any of its tiles next to the hero
	private static boolean touches( BabyDragon dragon, Hero hero ) {
		if (dragon instanceof AdultDragon) {
			for (int tile : ((AdultDragon) dragon).tiles( dragon.pos )) {
				if (Dungeon.level.adjacent( tile, hero.pos )) return true;
			}
			return false;
		}
		return Dungeon.level.adjacent( dragon.pos, hero.pos );
	}

	//what the dragon's bite does to the one it bit. the damage itself is left alone
	public static int proc( BabyDragon dragon, Char enemy, int dmg ) {
		if (dragon.gear == COLLAR) {
			if (!Char.hasProp( enemy, Char.Property.BOSS ) && !Char.hasProp( enemy, Char.Property.MINIBOSS )) {
				Buff.prolong( enemy, Vulnerable.class, 3f );
			}
		} else if (dragon.gear == HEARTSTONE && Random.Int( 3 ) == 0) {
			if (dragon.kind == BabyDragon.FROST) {
				Buff.prolong( enemy, Chill.class, 3f );
			} else if (dragon.kind == BabyDragon.STORM) {
				arc( enemy, Math.round( dmg * 2 / 3f ) );
			} else if (dragon.kind == BabyDragon.SHADOW) {
				if (!Char.hasProp( enemy, Char.Property.BOSS )) Buff.prolong( enemy, Blindness.class, 2f );
			} else {
				Buff.affect( enemy, Burning.class ).reignite( enemy );
			}
		}
		return dmg;
	}

	//jumps from the bitten one to one enemy next to it
	public static void arc( Char from, int dmg ) {
		for (Char ch : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (ch != from && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()
					&& Dungeon.level.adjacent( from.pos, ch.pos )) {
				if (dmg > 0) ch.damage( dmg, new Shocking() );
				break;
			}
		}
	}

	public static class Bulwark extends DragonGear {

		{
			image = ItemSpriteSheet.DRAGON_BULWARK;
			kind = BULWARK;
		}

		public static class Recipe extends GearRecipe {

			{
				inputs = new Class[]{ DragonScale.class, Earthroot.Seed.class };
				inQuantity = new int[]{ 1, 1 };

				cost = 8;

				output = Bulwark.class;
				outQuantity = 1;
			}

		}
	}

	public static class Collar extends DragonGear {

		{
			image = ItemSpriteSheet.DRAGON_COLLAR;
			kind = COLLAR;
		}

		public static class Recipe extends GearRecipe {

			{
				inputs = new Class[]{ DragonScale.class, Blindweed.Seed.class };
				inQuantity = new int[]{ 1, 1 };

				cost = 8;

				output = Collar.class;
				outQuantity = 1;
			}

		}
	}

	public static class Heartstone extends DragonGear {

		{
			image = ItemSpriteSheet.DRAGON_HEARTSTONE;
			kind = HEARTSTONE;
		}

		public static class Recipe extends GearRecipe {

			{
				inputs = new Class[]{ DragonScale.class, Firebloom.Seed.class };
				inQuantity = new int[]{ 1, 1 };

				cost = 8;

				output = Heartstone.class;
				outQuantity = 1;
			}

		}
	}

}
