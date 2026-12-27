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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

//Goo in the water between four pillars. The door after him ends the run
public class GooRoomLevel extends RoomLevel {

	private static final String[] MAP = {
			"###############",
			"##b#########b##",
			"#.............#",
			"#..~~~~~~~~~..#",
			"#.~~#~~~~~#~~.#",
			"#.~~~~~~~~~~~.#",
			"#.~~~~~~~~~~~.#",
			"#.~~~~~~~~~~~.#",
			"#.~~#~~~~~#~~.#",
			"#..~~~~~~~~~..#",
			"#.............#",
			"#......<......#",
			"###############"
	};

	//his music only starts once
	private boolean started;

	@Override
	protected String[] layout() {
		return MAP;
	}

	@Override
	protected boolean build() {
		super.build();
		//the door after him leads nowhere, so it gets no sign
		customTiles.clear();
		return true;
	}

	@Override
	protected void createMobs() {
		Goo goo = new Goo();
		goo.pos = width()*6 + width()/2;
		mobs.add(goo);
	}

	@Override
	protected ArrayList<Item> loot() {
		ArrayList<Item> loot = RoomRun.finds();
		loot.add(new ScrollOfUpgrade());
		return loot;
	}

	@Override
	public void playLevelMusic() {
		if (cleared)        super.playLevelMusic();
		else if (started)   Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true);
		else                Music.INSTANCE.end();
	}

	//no super here, a level which never locks keeps the room when an ankh brings you back
	@Override
	public void seal() {
		if (started) return;
		started = true;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true);
			}
		});
	}

	@Override
	public void unseal() {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.REGULAR_EXIT || !cleared) return false;
		RoomRun.end(true, null);
		return false;
	}

	private static final String STARTED = "started";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STARTED, started );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
	}
}
