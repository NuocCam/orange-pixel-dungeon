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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.StrayLamb;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.GamblersAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RisingBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Tempest;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Venomtail;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class WoolgateLevel extends HiddenLevel {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	//# wall, . plate, $ lamb, o bell, r the relics, a b c the gates of each pen, < in, > out
	//bottom up the pens are a, b and c. A gate opens when every plate in its pen has a lamb on it
	public static final String[] MAP = {
		"#########",
		"#   >   #",
		"#       #",
		"#   r   #",
		"####c####",
		"# .  .  #",
		"#  $$   #",
		"# #  #  #",
		"#  $    #",
		"#   .  o#",
		"#####b###",
		"#  .   ##",
		"# $$   ##",
		"#    . ##",
		"#     o##",
		"#####a###",
		"##.    ##",
		"##  $  ##",
		"##  <  ##",
		"##    o##",
		"#########"
	};

	//first and last row of the pens a, b and c
	public static final int[] TOPS = {16, 11, 5};
	public static final int[] BOTTOMS = {19, 14, 9};

	//relics on offer behind the last gate, two of these
	public static final int RELICS = 4;

	//1 once its gate is open
	public boolean[] open = new boolean[3];
	public int[] offer = new int[2];
	public boolean taken = false;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_WOOLGATE;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	public static char at( int cell ) {
		return MAP[cell / 9].charAt(cell % 9);
	}

	//0 to 2, or -1 outside the pens
	public static int penOf( int cell ) {
		int y = cell / 9;
		for (int pen = 0; pen < 3; pen++) {
			if (y >= TOPS[pen] && y <= BOTTOMS[pen]) return pen;
		}
		return -1;
	}

	@Override
	protected boolean build() {

		setSize(9, MAP.length);

		int entrance = 0, exit = 0;
		for (int cell = 0; cell < length(); cell++) {
			switch (at(cell)) {
				case '#':
					map[cell] = Terrain.WALL;
					break;
				case '.': case 'r':
					map[cell] = Terrain.PEDESTAL;
					break;
				case 'o':
					map[cell] = Terrain.EMPTY_WELL;
					break;
				case 'a': case 'b': case 'c':
					map[cell] = Terrain.CRYSTAL_DOOR;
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

		//two different ones
		offer[0] = Random.Int(RELICS);
		offer[1] = (offer[0] + 1 + Random.Int(RELICS - 1)) % RELICS;

		return true;
	}

	@Override
	protected void createItems() {
	}

	@Override
	protected void createMobs() {
		for (int cell = 0; cell < length(); cell++) {
			if (at(cell) == '$') {
				StrayLamb lamb = new StrayLamb();
				lamb.pos = lamb.home = cell;
				lamb.pen = penOf(cell);
				mobs.add(lamb);
			}
		}
	}

	public static Item relic( int which ) {
		Item item;
		switch (which) {
			case 0:  item = new GamblersAxe(); break;
			case 1:  item = new Venomtail(); break;
			case 2:  item = new Tempest(); break;
			default: item = new RisingBlade();
		}
		return item.identify(false);
	}

	//after every push. opens the gate of any pen that has all its plates covered
	public void check() {
		for (int pen = 0; pen < 3; pen++) {
			if (open[pen]) continue;
			boolean covered = true;
			for (int cell = TOPS[pen]*9; cell < (BOTTOMS[pen]+1)*9; cell++) {
				if (at(cell) == '.' && !(Actor.findChar(cell) instanceof StrayLamb)) covered = false;
			}
			if (!covered) continue;

			open[pen] = true;
			for (int cell = 0; cell < length(); cell++) {
				if (at(cell) == "abc".charAt(pen)) {
					Level.set(cell, Terrain.EMPTY);
					GameScene.updateMap(cell);
					if (heroFOV[cell]) CellEmitter.get(cell).start(Speck.factory(Speck.DISCOVER), 0.025f, 20);
				}
			}
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			GLog.p( Messages.get(this, "gate_open") );
			Dungeon.observe();
		}
	}

	@Override
	public boolean canUseSpot( Hero hero, int cell ) {
		if (at(cell) == 'o') return !open[penOf(cell)];
		return at(cell) == 'r' && !taken;
	}

	@Override
	public void useSpot( Hero hero, int cell ) {
		if (at(cell) == 'r') {
			//only asking for now
			hero.curAction = null;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndOptions(
							new ItemSprite(relic(offer[0])),
							Messages.titleCase(Messages.get(WoolgateLevel.this, "relic_title")),
							Messages.get(WoolgateLevel.this, "relic_ask",
									relic(offer[0]).name(), relic(offer[0]).desc(), relic(offer[1]).name(), relic(offer[1]).desc()),
							Messages.get(WoolgateLevel.this, "relic_take", relic(offer[0]).name()),
							Messages.get(WoolgateLevel.this, "relic_take", relic(offer[1]).name()),
							Messages.get(WoolgateLevel.this, "relic_leave")) {
						@Override
						protected void onSelect( int index ) {
							if (index < 2) takeRelic(hero, offer[index]);
						}
					});
				}
			});
			return;
		}

		//the bell puts the lambs of its pen back where they started, if nothing stands there
		int pen = penOf(cell);
		for (Mob mob : mobs) {
			if (mob instanceof StrayLamb && ((StrayLamb) mob).pen == pen) {
				Char other = Actor.findChar(((StrayLamb) mob).home);
				if (other != null && !(other instanceof StrayLamb)) {
					GLog.w( Messages.get(this, "bell_blocked") );
					return;
				}
			}
		}
		for (Mob mob : mobs) {
			if (mob instanceof StrayLamb && ((StrayLamb) mob).pen == pen) {
				mob.pos = ((StrayLamb) mob).home;
				mob.sprite.place(mob.pos);
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.ALERT);
		GLog.i( Messages.get(this, "bell_rung") );
		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(cell);
	}

	public void takeRelic( Hero hero, int which ) {
		if (taken) return;
		Item item = relic(which);
		if (!item.collect()) {
			//no room, so it waits at your feet
			drop(item, hero.pos);
		}
		taken = true;
		GLog.p( Messages.get(this, "relic_taken", item.name()) );
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		hero.spendAndNext(1f);
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(this, "gate_name");
			case Terrain.EMPTY_WELL:
				return Messages.get(this, "bell_name");
			case Terrain.PEDESTAL:
				return Messages.get(this, "plate_name");
		}
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(this, "gate_desc");
			case Terrain.EMPTY_WELL:
				return Messages.get(this, "bell_desc");
			case Terrain.PEDESTAL:
				return Messages.get(this, "plate_desc");
		}
		return super.tileDesc(tile);
	}

	private static final String OPEN	= "open";
	private static final String OFFER	= "offer";
	private static final String TAKEN	= "taken";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( OPEN, open );
		bundle.put( OFFER, offer );
		bundle.put( TAKEN, taken );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		open = bundle.getBooleanArray( OPEN );
		offer = bundle.getIntArray( OFFER );
		taken = bundle.getBoolean( TAKEN );
	}
}
