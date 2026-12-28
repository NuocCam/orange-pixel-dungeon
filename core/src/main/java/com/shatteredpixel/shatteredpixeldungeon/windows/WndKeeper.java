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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShoreLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//what a keeper on the shore says, and what Thomas, Sigrun, Archibald and Dagna sell
public class WndKeeper extends Window {

	private static final int WIDTH		= 122;
	private static final int WIDTH_L	= 200;
	private static final int BUTTON		= 34;

	//what is for sale, under the title and the obols
	private ScrollPane list;
	private final ArrayList<Buy> buttons = new ArrayList<>();

	public WndKeeper( ShoreKeeper keeper ) {
		super();

		//asked before greet, which remembers you
		boolean first = !keeper.met();
		String line = keeper.greet();
		if (first && keeper instanceof ShoreKeeper.Ferryman) {
			line += "\n\n" + Messages.get(this, "gift", ShoreKeeper.Ferryman.GIFT);
		}
		build(keeper, line, 0);
	}

	private WndKeeper( ShoreKeeper keeper, String line, float scroll ) {
		super();
		build(keeper, line, scroll);
	}

	private void build( ShoreKeeper keeper, String line, float scroll ) {
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH;

		IconTitle title = new IconTitle(keeper.sprite(), Messages.titleCase(keeper.name()));
		title.setRect(0, 0, width, 0);
		add(title);

		RenderedTextBlock text = PixelScene.renderTextBlock(line, 6);
		text.maxWidth(width);
		text.setPos(0, title.bottom() + 3);
		add(text);
		float pos = text.bottom();

		int racks = keeper instanceof ShoreKeeper.Thomas ? RoomRun.SET_NAMES.length
				: keeper instanceof ShoreKeeper.Sigrun ? ShoreKeeper.Sigrun.BOOKS.length
				: keeper instanceof ShoreKeeper.Archibald ? RoomRun.RELIC_NAMES.length
				: keeper instanceof ShoreKeeper.Dagna ? ShoreKeeper.Dagna.GOODS.length : 0;
		if (racks == 0) {
			resize(width, (int)Math.ceil(pos));
			return;
		}

		Bank.load();
		RenderedTextBlock obols = PixelScene.renderTextBlock(Messages.get(this, "obols", Bank.obols), 6);
		obols.hardlight(TITLE_COLOR);
		obols.setPos(0, pos + 4);
		add(obols);
		pos = (float)Math.ceil(obols.bottom() + 1);

		Component shelves = new Component();
		float tall = 0;
		//a little is left at the side for the scroll bar
		for (int i = 0; i < racks; i++) {
			tall = keeper instanceof ShoreKeeper.Dagna
					? good(shelves, keeper, line, i, tall + 4, width - 3)
					: rack(shelves, keeper, line, i, tall + 4, width - 3);
		}
		tall = (float)Math.ceil(tall);
		shelves.setSize(width, tall);

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		float most = (int)((Game.height - insets.top - insets.bottom) / camera.zoom - 20 - pos);
		float shown = Math.min(tall, most);

		//the pane takes every tap, so it has to find the button itself
		list = new ScrollPane(shelves) {
			@Override
			public void onClick( float x, float y ) {
				for (Buy buy : buttons) {
					if (buy.active && buy.inside(x, y)) {
						buy.click();
						return;
					}
				}
			}
		};
		add(list);

		resize(width, (int)(pos + shown));
		list.setRect(0, pos, width, shown);
		list.scrollTo(0, scroll);
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset(xOffset, yOffset);
		if (list != null) list.setRect(list.left(), list.top(), list.width(), list.height());
	}

	//one set of weapons, augments, artifacts or trinkets, with its price on the right
	private float rack( Component shelves, ShoreKeeper keeper, String line, int set, float top, int width ) {
		AugmentSet book = keeper instanceof ShoreKeeper.Sigrun ? ShoreKeeper.Sigrun.BOOKS[set] : null;
		boolean relics = keeper instanceof ShoreKeeper.Archibald;
		String key = book != null ? null : "set_" + (relics ? RoomRun.RELIC_NAMES : RoomRun.SET_NAMES)[set];

		String things = "";
		for (Class thing : book != null ? Augment.ALL : (relics ? RoomRun.RELIC_SETS : RoomRun.WEAPON_SETS)[set]) {
			if (book != null && ((Augment) Reflection.newInstance(thing)).set() != book) continue;
			if (!things.isEmpty()) things += ", ";
			things += Messages.get(thing, "name");
		}

		boolean owned = book == null ? Bank.owned.contains(key) : ShoreKeeper.Sigrun.owns(book);
		int price = book != null ? book.price : relics ? ShoreKeeper.Archibald.price() : ShoreKeeper.Thomas.price();
		Buy buy = new Buy(owned ? Messages.get(this, "owned") : Integer.toString(price)) {
			@Override
			protected void onClick() {
				boolean bought = book != null ? ShoreKeeper.Sigrun.buy(book)
						: relics ? ShoreKeeper.Archibald.buy(set) : ShoreKeeper.Thomas.buy(set);
				if (!bought) return;
				if (Dungeon.level instanceof ShoreLevel) ((ShoreLevel) Dungeon.level).showRacks();
				//they have something else to say once all is gone
				boolean soldOut = book != null ? ShoreKeeper.Sigrun.soldOut() : relics && ShoreKeeper.Archibald.soldOut();
				again(keeper, soldOut ? keeper.greet() : line);
			}
		};
		if (!owned) buy.icon(new Image(Assets.Interfaces.ICONS, 160, 88, 7, 7));
		buy.enable(!owned && Bank.obols >= price);
		return row(shelves, book == null ? Messages.get(this, key) : book.title(),
				book == null ? -1 : book.color, Messages.capitalize(things), buy, BUTTON, top, width);
	}

	//one of dagna's goods: a price, then take it or put it back
	private float good( Component shelves, ShoreKeeper keeper, String line, int good, float top, int width ) {
		String key = ShoreKeeper.Dagna.GOODS[good];
		boolean owned = ShoreKeeper.Dagna.owns(good);
		boolean worn = owned && ShoreKeeper.Dagna.worn(good);
		boolean trinket = key.equals("trinket");

		String about = Messages.get(this, "good_" + key + "_line");
		if (trinket && worn && Bank.trinket != null) {
			about += "\n_" + Messages.titleCase(Messages.get(Bank.trinket, "name")) + "_";
		}

		String label = !owned ? Integer.toString(ShoreKeeper.Dagna.PRICES[good])
				: Messages.get(this, worn ? "taken" : "take");
		Buy buy = new Buy(label) {
			@Override
			protected void onClick() {
				if (!owned) {
					if (!ShoreKeeper.Dagna.buy(good)) return;
				} else if (worn) {
					ShoreKeeper.Dagna.wear("");
				} else if (!trinket) {
					ShoreKeeper.Dagna.wear(key);
				}
				WndKeeper fresh = again(keeper, line);
				//over the new window, which it opens again once you chose
				if (trinket && !worn) GameScene.show(fresh.new WndPick(keeper, line));
			}
		};
		if (!owned) buy.icon(new Image(Assets.Interfaces.ICONS, 160, 88, 7, 7));
		buy.enable(owned || Bank.obols >= ShoreKeeper.Dagna.PRICES[good]);
		//her words are longer than a price
		return row(shelves, Messages.get(this, "good_" + key), -1, about, buy, BUTTON + 6, top, width);
	}

	//a name over a few small words, with the button on the right
	private float row( Component shelves, String title, int color, String about, Buy buy, int button, float top, int width ) {
		RenderedTextBlock name = PixelScene.renderTextBlock(title, 7);
		if (color != -1) name.hardlight(color);
		name.maxWidth(width - button - 3);
		name.setPos(0, top);
		shelves.add(name);

		RenderedTextBlock text = PixelScene.renderTextBlock(about, 5);
		text.maxWidth(width - button - 3);
		text.hardlight(0xAAAAAA);
		text.setPos(0, name.bottom() + 2);
		shelves.add(text);

		float bottom = text.bottom();
		buy.setRect(width - button, top + (bottom - top - 14)/2, button, 14);
		PixelScene.align(buy);
		shelves.add(buy);
		buttons.add(buy);

		//the button can be taller than a short row, and the pane would cut it
		return Math.max(bottom, buy.bottom());
	}

	//the same window, scrolled where it was
	private WndKeeper again( ShoreKeeper keeper, String line ) {
		float scroll = list.content().camera.scroll.y;
		hide();
		WndKeeper fresh = new WndKeeper(keeper, line, scroll);
		GameScene.show(fresh);
		return fresh;
	}

	//the trinkets you own at archibald's, tap one for what it does and take it from there
	public class WndPick extends Window {

		private static final int COLUMNS	= 4;
		private static final int SLOT		= 26;

		private final ShoreKeeper keeper;
		private final String line;

		WndPick( ShoreKeeper keeper, String line ) {
			this.keeper = keeper;
			this.line = line;
			IconTitle title = new IconTitle(keeper.sprite(), Messages.get(WndKeeper.class, "pick"));
			title.setRect(0, 0, WIDTH, 0);
			add(title);

			ArrayList<Class> trinkets = ShoreKeeper.Dagna.trinkets();
			float left = (WIDTH - COLUMNS*SLOT)/2f;
			float bottom = title.bottom();
			for (int i = 0; i < trinkets.size(); i++) {
				ItemButton slot = new ItemButton() {
					@Override
					protected void onClick() {
						GameScene.show(new WndTake(item()));
					}
				};
				slot.item((Item) Reflection.newInstance(trinkets.get(i)));
				slot.setRect(left + (i % COLUMNS)*SLOT, title.bottom() + 4 + (i / COLUMNS)*SLOT, SLOT-2, SLOT-2);
				add(slot);
				bottom = slot.bottom();
			}

			resize(WIDTH, (int)Math.ceil(bottom));
		}

		private class WndTake extends WndInfoItem {

			WndTake( Item item ) {
				super(item);
				RedButton take = new RedButton(Messages.get(WndKeeper.class, "take")) {
					@Override
					protected void onClick() {
						ShoreKeeper.Dagna.wearTrinket(item.getClass());
						WndTake.this.hide();
						WndPick.this.hide();
						//so the row names it
						again(keeper, line);
					}
				};
				take.setRect(0, height + 2, width, 16);
				add(take);
				resize(width, (int)take.bottom());
			}
		}
	}

	private static class Buy extends RedButton {

		Buy( String label ) {
			super(label, 6);
		}

		void click() {
			Sample.INSTANCE.play(Assets.Sounds.CLICK);
			onClick();
		}
	}
}
