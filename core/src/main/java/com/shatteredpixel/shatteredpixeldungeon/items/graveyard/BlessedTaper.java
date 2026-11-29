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

package com.shatteredpixel.shatteredpixeldungeon.items.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class BlessedTaper extends Item {

	public static final String AC_LIGHT = "LIGHT";

	{
		image = ItemSpriteSheet.BLESSED_TAPER;

		stackable = true;

		defaultAction = AC_LIGHT;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_LIGHT );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_LIGHT )) {
			ArrayList<Integer> near = unlitBeside( hero );
			if (near.isEmpty()) {
				GLog.w( Messages.get(this, "none_near") );
			} else if (near.size() == 1) {
				use( hero, near.get(0) );
			} else {
				GameScene.selectCell( new CellSelector.Listener() {
					@Override
					public void onSelect( Integer cell ) {
						if (cell != null && unlitBeside(hero).contains(cell)) {
							use( hero, cell );
						}
					}

					@Override
					public String prompt() {
						return Messages.get(BlessedTaper.class, "prompt");
					}
				} );
			}
		}
	}

	private static ArrayList<Integer> unlitBeside( Hero hero ){
		ArrayList<Integer> result = new ArrayList<>();
		Candlelight candles = Dungeon.level.candles();
		if (candles != null) {
			//9, candles don't block so the hero can be on one
			for (int i : PathFinder.NEIGHBOURS9) {
				if (candles.has(hero.pos + i) && !candles.isLit(hero.pos + i)) {
					result.add(hero.pos + i);
				}
			}
		}
		return result;
	}

	private void use( Hero hero, int cell ){
		detach( hero.belongings.backpack );
		Catalog.countUse(getClass());
		Dungeon.level.candles().playerLights( hero, cell );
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
		return 10 * quantity;
	}
}
