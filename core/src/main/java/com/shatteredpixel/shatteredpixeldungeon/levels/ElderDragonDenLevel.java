/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ElderShadowDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonScale;
import com.shatteredpixel.shatteredpixeldungeon.items.FlashPowder;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ShinyBauble;
import com.shatteredpixel.shatteredpixeldungeon.items.WindFeather;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DartLineTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FallingStoneTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlamethrowerTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

//a long hall to the right with a shadow dragon's egg at the end. Something wakes once you cross the line
public class ElderDragonDenLevel extends HiddenLevel {

	//the hall is 9 tiles tall between the walls, the elder dragon's head fills all of it
	private static final String[] MAP = {
		"################################################################",
		"#         t   d  F       d     F    d  s  F  d       F         #",
		"#         t   d    s     d                   d    s      E     #",
		"#         t              d  s       d  s                       #",
		"#         t   d    s                d        d    s            #",
		"#<        t  bd    gw    d ps     w d  s    gd b    p         >#",
		"#         t   d    s    bd                   d    s            #",
		"#         t              d  s       d  s                       #",
		"#         t   d    s                d b      d    s            #",
		"#         t   d       F  d       F  d  s     d  F              #",
		"################################################################"
	};

	//the column of the line you cross to wake it
	public static final int TRIGGER = 10;

	private boolean chasing = false;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	public static char at( int cell ) {
		return MAP[cell / 64].charAt(cell % 64);
	}

	@Override
	protected boolean build() {

		setSize(64, MAP.length);

		int entrance = 0, exit = 0;
		for (int cell = 0; cell < length(); cell++) {
			switch (at(cell)) {
				case '#':
					map[cell] = Terrain.WALL;
					break;
				case 't':
					map[cell] = Terrain.EMBERS;
					break;
				case 'E':
					map[cell] = Terrain.PEDESTAL;
					break;
				case 'F':
					map[cell] = Terrain.TRAP;
					setTrap( new FlamethrowerTrap().phase( cell % 64 * 7 / 5 % 4 ), cell ).reveal();
					break;
				case 'd':
					map[cell] = Terrain.TRAP;
					setTrap( new DartLineTrap(), cell ).reveal();
					break;
				case 's':
					map[cell] = Terrain.TRAP;
					setTrap( new FallingStoneTrap(), cell ).reveal();
					break;
				case '<':
					entrance = cell;
					map[cell] = Terrain.EMPTY;
					break;
				case '>':
					exit = cell;
					map[cell] = Terrain.EMPTY;
					break;
				default:
					map[cell] = Terrain.EMPTY;
			}
		}

		addStairs( entrance, exit );
		return true;
	}

	@Override
	protected void createItems() {
		for (int cell = 0; cell < length(); cell++) {
			switch (at(cell)) {
				case 'E':
					DragonEgg egg = new DragonEgg();
					egg.kind = BabyDragon.SHADOW;
					drop( egg, cell );
					break;
				case 'b':
					drop( new ShinyBauble(), cell );
					break;
				case 'p':
					drop( new FlashPowder(), cell );
					break;
				case 'w':
					drop( new WindFeather(), cell );
					break;
				case 'g':
					drop( new DragonScale(), cell );
					break;
			}
		}
	}

	private Actor hazards;

	//the jets and stones count turns, so they need something to tick them
	@Override
	public Actor addRespawner() {
		if (hazards == null) {
			hazards = new Actor() {
				@Override
				protected boolean act() {
					for (Trap trap : traps.valueList()) {
						if (trap instanceof FlamethrowerTrap) ((FlamethrowerTrap) trap).tick();
						if (trap instanceof FallingStoneTrap) ((FallingStoneTrap) trap).tick();
					}
					spend( TICK );
					return true;
				}
			};
		}
		Actor.add( hazards );
		return hazards;
	}

	//none of these are for taking out of here
	@Override
	protected void onLeave() {
		Hero hero = Dungeon.hero;
		boolean any = false;
		for (Class<? extends Item> type : new Class[]{ShinyBauble.class, FlashPowder.class, WindFeather.class, DragonScale.class}) {
			for (Item item : hero.belongings.getAllItems( type )) {
				item.detachAll( hero.belongings.backpack );
				any = true;
			}
		}
		if (any) GLog.n( Messages.get( this, "dust" ) );
		for (DragonEgg egg : hero.belongings.getAllItems( DragonEgg.class )) {
			if (egg.kind == BabyDragon.SHADOW) Badges.validateNightEgg();
		}
	}

	public boolean chasing() {
		return chasing;
	}

	public void trigger() {
		if (chasing) return;
		chasing = true;
		GLog.n( Messages.get(this, "awake") );

		ElderShadowDragon dragon = new ElderShadowDragon();
		mobs.add( dragon );
		dragon.start( TRIGGER - ElderShadowDragon.START_BEHIND );
		GameScene.add( dragon );
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch instanceof Hero && ch.pos % 64 >= TRIGGER) trigger();
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.EMBERS:
				return Messages.get(this, "line_name");
			case Terrain.PEDESTAL:
				return Messages.get(this, "pedestal_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMBERS:
				return Messages.get(this, "line_desc");
			case Terrain.PEDESTAL:
				return Messages.get(this, "pedestal_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	private static final String CHASING = "chasing";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CHASING, chasing );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		chasing = bundle.getBoolean( CHASING );
	}

}
