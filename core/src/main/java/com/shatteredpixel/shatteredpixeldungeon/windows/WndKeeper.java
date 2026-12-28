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
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShoreKeeper;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShoreLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;

//what a keeper on the shore says, and what Thomas and Sigrun sell
public class WndKeeper extends Window {

	private static final int WIDTH		= 122;
	private static final int WIDTH_L	= 200;
	private static final int BUTTON		= 34;

	public WndKeeper( ShoreKeeper keeper ) {
		super();

		//asked before greet, which remembers you
		boolean first = !keeper.met();
		String line = keeper.greet();
		if (first && keeper instanceof ShoreKeeper.Ferryman) {
			line += "\n\n" + Messages.get(this, "gift", ShoreKeeper.Ferryman.GIFT);
		}
		//he has to say he has nothing yet, the first line doesnt
		if (first && keeper instanceof ShoreKeeper.Archibald) {
			line += " " + Messages.get(keeper, "later");
		}
		build(keeper, line);
	}

	private WndKeeper( ShoreKeeper keeper, String line ) {
		super();
		build(keeper, line);
	}

	private void build( ShoreKeeper keeper, String line ) {
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH;

		IconTitle title = new IconTitle(keeper.sprite(), Messages.titleCase(keeper.name()));
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock text = PixelScene.renderTextBlock(line, 6);
		text.maxWidth(width);
		text.setPos(0, title.bottom() + 3);
		add(text);
		float pos = text.bottom();

		boolean weapons = keeper instanceof ShoreKeeper.Thomas;
		if (weapons || keeper instanceof ShoreKeeper.Sigrun) {
			Bank.load();
			RenderedTextBlock obols = PixelScene.renderTextBlock(Messages.get(this, "obols", Bank.obols), 6);
			obols.hardlight(TITLE_COLOR);
			obols.setPos(0, pos + 4);
			add(obols);
			pos = obols.bottom() + 1;

			int racks = weapons ? RoomRun.SET_NAMES.length : ShoreKeeper.Sigrun.BOOKS.length;
			for (int i = 0; i < racks; i++) {
				pos = rack(keeper, line, i, pos + 4, width);
			}
		}

		resize(width, (int)Math.ceil(pos));
	}

	//one weapon or augment set, with its price on the right
	private float rack( ShoreKeeper keeper, String line, int set, float top, int width ) {
		AugmentSet book = keeper instanceof ShoreKeeper.Sigrun ? ShoreKeeper.Sigrun.BOOKS[set] : null;
		String things = "";
		for (Class thing : book == null ? RoomRun.WEAPON_SETS[set] : Augment.ALL) {
			if (book != null && ((Augment) Reflection.newInstance(thing)).set() != book) continue;
			if (!things.isEmpty()) things += ", ";
			things += Messages.get(thing, "name");
		}

		RenderedTextBlock name = PixelScene.renderTextBlock(
				book == null ? Messages.get(this, "set_" + RoomRun.SET_NAMES[set]) : book.title(), 7);
		if (book != null) name.hardlight(book.color);
		name.setPos(0, top);
		add(name);

		RenderedTextBlock list = PixelScene.renderTextBlock(Messages.capitalize(things), 5);
		list.maxWidth(width - BUTTON - 3);
		list.hardlight(0xAAAAAA);
		list.setPos(0, name.bottom() + 1);
		add(list);

		boolean owned = book == null ? Bank.owned.contains("set_" + RoomRun.SET_NAMES[set]) : ShoreKeeper.Sigrun.owns(book);
		int price = book == null ? ShoreKeeper.Thomas.price() : book.price;
		RedButton buy = new RedButton(owned ? Messages.get(this, "owned") : Integer.toString(price), 6) {
			@Override
			protected void onClick() {
				if (!(book == null ? ShoreKeeper.Thomas.buy(set) : ShoreKeeper.Sigrun.buy(book))) return;
				if (Dungeon.level instanceof ShoreLevel) ((ShoreLevel) Dungeon.level).showRacks();
				WndKeeper.this.hide();
				//she has something else to say once both are gone
				GameScene.show(new WndKeeper(keeper, book != null && ShoreKeeper.Sigrun.soldOut() ? keeper.greet() : line));
			}
		};
		if (!owned) buy.icon(new Image(Assets.Interfaces.ICONS, 160, 88, 7, 7));
		float bottom = list.bottom();
		buy.setRect(width - BUTTON, top + (bottom - top - 14)/2, BUTTON, 14);
		buy.enable(!owned && Bank.obols >= price);
		PixelScene.align(buy);
		add(buy);

		return bottom;
	}
}
