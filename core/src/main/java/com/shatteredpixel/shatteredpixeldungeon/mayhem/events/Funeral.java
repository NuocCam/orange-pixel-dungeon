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
package com.shatteredpixel.shatteredpixeldungeon.mayhem.events;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WraithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//an open grave nobody came to. Pay your respects, or rob it and meet its owner
public class Funeral extends RoomEvent {

	public static final int PAY = 0, ROB = 1;

	private static final String[] MAP = {
			"#############",
			"##b#######b##",
			"#,,.......,,#",
			"#,..n...n..,#",
			"#....___....#",
			"#...._1_....#",
			"#....___....#",
			"#,..n...n..,#",
			"#,,.......,,#",
			"#.....<.....#",
			"#############"
	};

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			spot = cell;
			RoomDecor.addBig( level, cell, RoomDecor.RUG );
			prop( cell, Terrain.CUSTOM_DECO, Assets.Sprites.ITEMS, ItemSpriteSheet.TOMB );
		}
	}

	@Override
	public void use( int cell ) {
		if (done) {
			say( "done" );
			return;
		}
		ask( new ItemSprite( ItemSpriteSheet.TOMB ), name(), Messages.get( this, "ask" ), PAY,
				Messages.get( this, "pay" ), Messages.get( this, "rob" ) );
	}

	@Override
	public void choose( int option ) {
		if (!can( option )) return;
		done = true;
		if (option == PAY) pay();
		else               rob();
		save();
	}

	private void pay() {
		int heal = Math.min( Math.round( Dungeon.hero.HT * 0.2f ), Dungeon.hero.HT - Dungeon.hero.HP );
		if (heal > 0) {
			Dungeon.hero.HP += heal;
			Dungeon.hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
		obols( 2 );
	}

	private void rob() {
		seeded( 1 );
		Item loot = Generator.randomUsingDefaults( Random.Int( 2 ) == 0 ? Generator.Category.RING : Generator.Category.WAND );
		loot.level( 0 );
		loot.cursed = Random.Int( 3 ) == 0;
		dropBy( loot, spot );

		Mob owner = new Owner();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int step : PathFinder.NEIGHBOURS8) {
			if (level.passable[spot + step] && Actor.findChar( spot + step ) == null) cells.add( spot + step );
		}
		owner.pos = cells.isEmpty() ? level.randomRespawnCell( owner ) : Random.element( cells );
		owner.state = owner.HUNTING;
		DimensionalSundial.applyToNewMob( owner );
		GameScene.add( owner );
		level.occupyCell( owner );
		Random.popGenerator();

		GLog.w( Messages.get( this, "robbed" ) );
		level.shut();
	}

	//looks like a wraith, but can be worn down like anyone
	public static class Owner extends Mob {

		{
			spriteClass = WraithSprite.class;

			HP = HT = 8 + 3*Dungeon.depth;
			defenseSkill = 4 + Dungeon.depth;
			//worth what a gnoll is
			EXP = 2;
			maxLvl = 8;

			properties.add( Property.UNDEAD );
			properties.add( Property.INORGANIC );
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 1, 3 + Dungeon.depth );
		}

		@Override
		public int attackSkill( Char target ) {
			return 10 + Dungeon.depth;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange( 0, 2 );
		}
	}
}
