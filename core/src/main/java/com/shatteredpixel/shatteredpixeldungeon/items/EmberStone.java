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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class EmberStone extends Item {

	private static final String AC_MELT = "MELT";

	{
		image = ItemSpriteSheet.EMBER_STONE;

		stackable = true;
		unique = true;

		defaultAction = AC_MELT;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		//no dropping or throwing it, so it can't be lost
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_MELT);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (action.equals(AC_MELT)){
			if (Dungeon.level instanceof FrozenLevel) GameScene.selectCell(melter);
			else                                      GLog.w(Messages.get(this, "no_ice"));
		}
	}

	public void open( Hero hero, int cell ){
		detach(hero.belongings.backpack);
		Catalog.countUse(getClass());
		Level.set(cell, Terrain.EMPTY);
		GameScene.updateMap(cell);
		((FrozenLevel) Dungeon.level).crack(cell);
		Dungeon.observe();
	}

	public void warm( Hero hero, int center ){
		FrozenLevel level = (FrozenLevel) Dungeon.level;
		detach(hero.belongings.backpack);
		Catalog.countUse(getClass());

		for (int ofs : PathFinder.NEIGHBOURS9){
			int cell = center + ofs;
			if (!level.insideMap(cell)) continue;
			level.heat(cell);
			if (level.map[cell] == Terrain.DOOR){
				level.destroy(cell);
				GameScene.updateMap(cell);
			}
		}

		Buff.detach(hero, Chill.class);
		Buff.detach(hero, Frost.class);
		level.crack(center);
		Dungeon.observe();
	}

	private void spendTurn( Hero hero, int cell ){
		hero.spend(Key.TIME_TO_UNLOCK);
		hero.busy();
		hero.sprite.operate(cell);
	}

	public void melt( Hero hero, int cell ){
		if (Dungeon.level.distance(hero.pos, cell) > 1){
			GLog.w(Messages.get(this, "too_far"));

		} else if (Dungeon.level.map[cell] == Terrain.LOCKED_DOOR){
			open(hero, cell);
			spendTurn(hero, cell);

		} else {
			//a sealed room on this floor would miss the stone, so ask first
			boolean sealed = false;
			for (int terr : Dungeon.level.map){
				if (terr == Terrain.LOCKED_DOOR) sealed = true;
			}

			if (!sealed){
				warm(hero, cell);
				spendTurn(hero, cell);
			} else {
				GameScene.show(new WndOptions(new ItemSprite(this),
						Messages.titleCase(name()),
						Messages.get(this, "warm_sealed"),
						Messages.get(this, "warm_yes"),
						Messages.get(this, "warm_no")){
					@Override
					protected void onSelect( int index ) {
						if (index == 0){
							warm(hero, cell);
							spendTurn(hero, cell);
						}
					}
				});
			}
		}
	}

	private final CellSelector.Listener melter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (cell != null) melt(curUser, cell);
		}

		@Override
		public String prompt() {
			return Messages.get(EmberStone.class, "prompt");
		}
	};

	@Override
	public boolean keptThroughLostInventory() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
