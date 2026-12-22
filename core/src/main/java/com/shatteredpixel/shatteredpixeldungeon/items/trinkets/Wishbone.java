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

package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a floor you reach for the first time sometimes has a gift waiting by the stairs, and something awake that wants it back
public class Wishbone extends Trinket {

	{
		image = ItemSpriteSheet.WISHBONE;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 8(8) -> 10(18) -> 12(30)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", Math.round(100*wishChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", Math.round(100*wishChance(0)));
		}
	}

	public static float wishChance(){
		return wishChance(trinketLevel(Wishbone.class));
	}

	public static float wishChance( int level ){
		if (level == -1) return 0f;
		return 0.35f + 0.1f*level; //65% at +3
	}

	//called while a regular floor is made, on its own generator so the rest of the floor stays the same
	public static void grant( Level level ){
		float chance = wishChance();
		if (chance <= 0) return;

		Random.pushGenerator( Dungeon.seedCurDepth() + 0x57495348L );
		try {
			if (Random.Float() >= chance) return;

			PathFinder.buildDistanceMap( level.entrance(), level.passable );
			int itemCell = cellAt( level, 2, 4 );
			int mobCell = cellAt( level, 4, 7 );
			if (itemCell == -1 || mobCell == -1 || itemCell == mobCell) return;

			Generator.Category cat = Random.oneOf( Generator.Category.POTION, Generator.Category.SCROLL,
					Generator.Category.STONE, Generator.Category.WAND, Generator.Category.RING,
					Generator.Category.WEAPON, Generator.Category.ARMOR );
			Item gift = blessed( Generator.randomUsingDefaults( cat ) );
			level.drop( gift, itemCell );
			//so a hollow floor doesnt take it back
			level.addItemToSpawn( gift );
			level.wished = true;

			Mob guard = level.createMob();
			if (guard != null){
				guard.pos = mobCell;
				guard.state = guard.WANDERING;
				level.mobs.add( guard );
			}
		} finally {
			Random.popGenerator();
		}
	}

	//a wish is never a bad one: gear comes clean and a little stronger, consumables come in pairs
	private static Item blessed( Item gift ){
		if (gift.isUpgradable()){
			if (gift instanceof Weapon && ((Weapon) gift).hasCurseEnchant()){
				((Weapon) gift).enchant( null );
			} else if (gift instanceof Armor && ((Armor) gift).hasCurseGlyph()){
				((Armor) gift).inscribe( null );
			}
			gift.cursed = false;
			while (gift.level() < 1){
				gift.upgrade();
			}
			gift.cursedKnown = true;
		} else if (gift.stackable){
			gift.quantity( gift.quantity()+1 );
		}
		return gift;
	}

	//a free tile within the given walking distance of the stairs
	private static int cellAt( Level level, int min, int max ){
		ArrayList<Integer> options = new ArrayList<>();
		for (int i = 0; i < level.length(); i++){
			int d = PathFinder.distance[i];
			//nothing waits in a doorway or on the stairs
			int t = level.map[i];
			if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.SECRET_DOOR
					|| t == Terrain.ENTRANCE || t == Terrain.EXIT) continue;
			if (d >= min && d <= max && level.passable[i] && !level.solid[i] && !level.avoid[i]
					&& level.heaps.get( i ) == null && level.traps.get( i ) == null
					&& level.findMob( i ) == null && i != level.exit()){
				options.add( i );
			}
		}
		return options.isEmpty() ? -1 : Random.element( options );
	}

}
