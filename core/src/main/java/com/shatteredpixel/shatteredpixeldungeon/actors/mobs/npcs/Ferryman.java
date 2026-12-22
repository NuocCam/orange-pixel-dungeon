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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.FerrymanLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.regions.FrozenRegion;
import com.shatteredpixel.shatteredpixeldungeon.levels.regions.GraveyardRegion;
import com.shatteredpixel.shatteredpixeldungeon.levels.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FerrymanSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

//waits at the foot of the bridge, the gate only opens for gold
public class Ferryman extends NPC {

	{
		spriteClass = FerrymanSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	//false and a message when the hero is short, nothing happens then
	public boolean pay() {
		FerrymanLevel level = (FerrymanLevel) Dungeon.level;
		if (level.isOpen()) {
			GLog.i( Messages.get(this, "paid_already") );
			return false;
		}
		int toll = FerrymanLevel.toll(Dungeon.depth);
		if (Dungeon.gold < toll) {
			GLog.w( Messages.get(this, "no_gold") );
			return false;
		}
		Dungeon.gold -= toll;
		Item.updateQuickslot();
		level.openGate();
		return true;
	}

	public String lore() {
		int band = FerrymanLevel.band(Dungeon.depth);
		//a graveyard run has no prison on floors 6 to 10
		if (band == 2 && Region.secondOfRun() instanceof GraveyardRegion) return Messages.get(this, "lore_2_graveyard");
		if (band == 3 && Region.thirdOfRun() instanceof FrozenRegion) return Messages.get(this, "lore_3_frozen");
		return Messages.get(this, "lore_" + band);
	}

	//no option to pay once the gate is open
	public String[] options() {
		int toll = FerrymanLevel.toll(Dungeon.depth);
		if (((FerrymanLevel) Dungeon.level).isOpen()) {
			return new String[]{ Messages.get(this, "jump"), Messages.get(this, "listen") };
		}
		return new String[]{ Messages.get(this, Dungeon.gold >= toll ? "pay" : "pay_short", toll),
				Messages.get(this, "jump"), Messages.get(this, "listen") };
	}

	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, Dungeon.hero.pos );

		if (c != Dungeon.hero) {
			return true;
		}

		//a gate opened some other way, a key say, owes him nothing
		final boolean open = ((FerrymanLevel) Dungeon.level).isOpen();
		final String intro = open ? Messages.get(this, "intro_open")
				: Messages.get(this, "intro", FerrymanLevel.toll(Dungeon.depth));
		final String[] options = options();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()), intro, options) {
					@Override
					protected void onSelect( int index ) {
						//with the gate already open there is no option to pay
						if (!open) index--;
						if (index == -1) {
							pay();
						} else if (index == 0) {
							GLog.i( Messages.get(Ferryman.this, "jump_hint") );
						} else if (index == 1) {
							GameScene.show(new WndQuest(Ferryman.this, lore()));
						}
					}
				});
			}
		});

		return true;
	}

}
