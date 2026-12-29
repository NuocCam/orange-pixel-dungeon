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
import com.shatteredpixel.shatteredpixeldungeon.items.DragonEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.HalfAnkh;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.MercContract;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SoulJar;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShoreLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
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
	private static final int BOX		= 20;

	//what is for sale, under the header
	private ScrollPane list;
	//prices and slots
	private final ArrayList<Tap> taps = new ArrayList<>();
	//if something here can be switched off
	private boolean switches;
	private final float opened = Game.timeTotal;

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

		//your obols, on the title's line
		Bank.load();
		RenderedTextBlock obols = PixelScene.renderTextBlock(Integer.toString(Bank.obols), 9);
		obols.hardlight(TITLE_COLOR);
		obols.setPos(width - obols.width(), title.top() + (title.height() - obols.height())/2);
		PixelScene.align(obols);
		add(obols);
		Image coin = coin();
		coin.x = obols.left() - coin.width() - 2;
		coin.y = title.top() + (title.height() - coin.height())/2;
		PixelScene.align(coin);
		add(coin);
		title.setRect(0, 0, coin.x - 2, 0);

		Component shelves = new Component();
		float tall = 0;
		//a little is left at the side for the scroll bar
		for (int i = 0; i < racks; i++) {
			float top = i == 0 ? 0 : (float)Math.ceil(tall) + 3;
			tall = keeper instanceof ShoreKeeper.Dagna
					? good(shelves, keeper, line, i, top, width - 3)
					: rack(shelves, keeper, line, i, top, width - 3);
		}
		if (keeper instanceof ShoreKeeper.Sigrun) tall = pages(shelves, keeper, line, tall, width - 3);
		//one more, or the tails of the last letters get cut
		tall = (float)Math.ceil(tall) + 1;
		shelves.setSize(width, tall);

		//after the shelves, which say if there is anything to switch
		String words = Messages.get(this, keeper instanceof ShoreKeeper.Sigrun ? "hint_augments" : "hint");
		if (switches) words += " " + Messages.get(this, "hint_switch");
		RenderedTextBlock hint = PixelScene.renderTextBlock(words, 5);
		hint.maxWidth(width);
		hint.hardlight(0x999999);
		hint.setPos(0, pos + 3);
		add(hint);
		pos = (float)Math.ceil(hint.bottom() + 3);

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		float most = (int)((Game.height - insets.top - insets.bottom) / camera.zoom - 20 - pos);
		float shown = Math.min(tall, most);

		//the pane takes every tap, so it has to find what was hit itself
		list = new ScrollPane(shelves) {
			@Override
			public void onClick( float x, float y ) {
				for (Tap tap : taps) {
					if (tap.tap(x, y)) return;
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

	//one set of weapons, augments, artifacts or trinkets: name and price over a slot for each thing
	private float rack( Component shelves, ShoreKeeper keeper, String line, int set, float top, int width ) {
		AugmentSet book = keeper instanceof ShoreKeeper.Sigrun ? ShoreKeeper.Sigrun.BOOKS[set] : null;
		boolean relics = keeper instanceof ShoreKeeper.Archibald;
		String key = book != null ? book.key() : "set_" + (relics ? RoomRun.RELIC_NAMES : RoomRun.SET_NAMES)[set];

		top = separator(shelves, top, width);
		RenderedTextBlock name = PixelScene.renderTextBlock(book == null ? Messages.get(this, key) : book.title(), 8);
		if (book != null) name.hardlight(book.color);
		name.maxWidth(width - BUTTON - 3);
		name.setPos(0, top + Math.max(0, (14 - name.height())/2));
		PixelScene.align(name);
		shelves.add(name);

		boolean owned = Bank.owned.contains(key);
		if (owned) {
			place(shelves, toggle(keeper, line, key), width - BUTTON, top, BUTTON);
		} else {
			int price = book != null ? book.price : relics ? ShoreKeeper.Archibald.price() : ShoreKeeper.Thomas.price();
			Buy buy = new Buy(Integer.toString(price)) {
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
			buy.price(price);
			place(shelves, buy, width - BUTTON, top, BUTTON);
		}

		float under = (float)Math.ceil(Math.max(name.bottom(), top + 14) + 2);
		float across = 0;
		for (Class thing : book != null ? Augment.ALL : (relics ? RoomRun.RELIC_SETS : RoomRun.WEAPON_SETS)[set]) {
			Object it = Reflection.newInstance(thing);
			if (book != null && ((Augment) it).set() != book) continue;
			Image picture = book != null ? ((Augment) it).image() : new ItemSprite((Item) it);
			if (owned && !Bank.on(key)) picture.alpha(0.3f);
			slot(shelves, thing, picture, across, under);
			across += BOX + 2;
		}
		float bottom = under + BOX;
		if (book == null) return bottom;

		//and what the book's steps give
		float pos = bottom + 3;
		for (int step = 2; step <= 4; step++) {
			WndAugmentPick.StepBox box = new WndAugmentPick.StepBox(step, book.color, true, false);
			box.setPos(0, pos);
			shelves.add(box);
			RenderedTextBlock desc = PixelScene.renderTextBlock(book.desc(step), 6);
			desc.maxWidth(width - 12);
			desc.hardlight(0xBBBBBB);
			desc.setPos(12, pos + 1);
			PixelScene.align(desc);
			shelves.add(desc);
			pos = Math.max(box.bottom(), desc.bottom()) + 3;
		}
		return pos - 3;
	}

	//sigrun's loose pages under her books, one augment each
	private float pages( Component shelves, ShoreKeeper keeper, String line, float tall, int width ) {
		float top = separator(shelves, (float)Math.ceil(tall) + 3, width);
		RenderedTextBlock none = PixelScene.renderTextBlock(Messages.get(AugmentSet.class, "none"), 8);
		//grey, like on the cards
		none.hardlight(0x9A9A9A);
		none.setPos(0, top);
		PixelScene.align(none);
		shelves.add(none);
		float bottom = none.bottom();

		for (int i = 0; i < ShoreKeeper.Sigrun.PAGES.length; i++) {
			final int page = i;
			Class what = ShoreKeeper.Sigrun.PAGES[i];
			String key = ShoreKeeper.Sigrun.key(what);
			Augment augment = (Augment) Reflection.newInstance(what);
			Image picture = augment.image();
			Buy buy;
			if (Bank.owned.contains(key)) {
				buy = toggle(keeper, line, key);
				if (!Bank.on(key)) picture.alpha(0.3f);
			} else {
				int price = ShoreKeeper.Sigrun.PAGE_PRICES[i];
				buy = new Buy(Integer.toString(price)) {
					@Override
					protected void onClick() {
						if (!ShoreKeeper.Sigrun.buyPage(page)) return;
						again(keeper, ShoreKeeper.Sigrun.soldOut() ? keeper.greet() : line);
					}
				};
				buy.price(price);
			}
			bottom = row(shelves, what, picture, augment.name(), Augment.TIER_COLORS[augment.tier()],
					augment.desc(1), buy, BUTTON, (float)Math.ceil(bottom) + 3, width);
		}
		return bottom;
	}

	//on or off, for what you bought. It mustnt look like a price
	private Buy toggle( final ShoreKeeper keeper, final String line, final String key ) {
		boolean on = Bank.on(key);
		Buy buy = new Buy(Messages.get(this, on ? "on" : "off")) {
			@Override
			protected void onClick() {
				//or a double tap on a price buys it and turns it off
				if (Game.timeTotal - opened < 0.3f) return;
				Bank.toggle(key);
				again(keeper, line);
			}
		};
		buy.icon(Icons.get(on ? Icons.CHECKED : Icons.UNCHECKED));
		switches = true;
		return buy;
	}

	//one of dagna's goods: a price, then take it or put it back
	private float good( Component shelves, ShoreKeeper keeper, String line, int good, float top, int width ) {
		String key = ShoreKeeper.Dagna.GOODS[good];
		boolean owned = ShoreKeeper.Dagna.owns(good);
		boolean worn = owned && ShoreKeeper.Dagna.worn(good);
		boolean trinket = key.equals("trinket");

		String about = Messages.get(this, "good_" + key + "_line");
		//what is shown in the slot, and what a tap on it opens
		Class item = null;
		int holder = 0;
		switch (key) {
			case "pouch":		holder = ItemSpriteSheet.GOLD;			break;
			case "ring":		holder = ItemSpriteSheet.RING_HOLDER;	break;
			case "trinket":
				holder = ItemSpriteSheet.TRINKET_HOLDER;
				if (worn && Bank.trinket != null) {
					item = Bank.trinket;
					about += "\n_" + Messages.titleCase(Messages.get(Bank.trinket, "name")) + "_";
				}
				break;
			case "jar":			item = SoulJar.class;		break;
			case "contract":	item = MercContract.class;	break;
			case "ankh":		item = HalfAnkh.class;		break;
			case "egg":			item = DragonEgg.class;		break;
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
		if (!owned) buy.price(ShoreKeeper.Dagna.PRICES[good]);
		//her words are longer than a price
		int button = BUTTON + 6;

		return row(shelves, item, item == null ? new ItemSprite(holder) : new ItemSprite((Item) Reflection.newInstance(item)),
				Messages.get(this, "good_" + key), 0xFFFFFF, about, buy, button, top, width);
	}

	//a slot, a name with its button at the right and a few grey words under them
	private float row( Component shelves, Class what, Image picture, String title, int color, String about,
			Buy buy, int button, float top, int width ) {
		top = separator(shelves, top, width);
		slot(shelves, what, picture, 0, top);

		RenderedTextBlock name = PixelScene.renderTextBlock(title, 8);
		name.hardlight(color);
		name.maxWidth(width - BOX - button - 6);
		name.setPos(BOX + 3, top + Math.max(0, (14 - name.height())/2));
		PixelScene.align(name);
		shelves.add(name);
		place(shelves, buy, width - button, top, button);

		RenderedTextBlock text = PixelScene.renderTextBlock(about, 6);
		text.maxWidth(width - BOX - 3);
		text.hardlight(0xBBBBBB);
		text.setPos(BOX + 3, Math.max(name.bottom() + 2, buy.bottom() + 1));
		PixelScene.align(text);
		shelves.add(text);

		return Math.max(top + BOX, text.bottom());
	}

	//a black line over a row, returns where the row starts
	private float separator( Component shelves, float top, int width ) {
		ColorBlock line = new ColorBlock(width, 1, 0xFF000000);
		line.y = top;
		shelves.add(line);
		return top + 4;
	}

	private void place( Component shelves, Buy buy, float x, float y, int width ) {
		buy.setRect(x, y, width, 14);
		PixelScene.align(buy);
		shelves.add(buy);
		taps.add(buy);
	}

	//like a slot in a bag. With an item or augment behind it, a tap says what it does
	private void slot( Component shelves, Class what, Image picture, float x, float y ) {
		Slot slot = new Slot(what, picture);
		slot.setRect(x, y, BOX, BOX);
		shelves.add(slot);
		if (what != null) taps.add(slot);
	}

	private static Image coin() {
		return new Image(Assets.Interfaces.ICONS, 160, 88, 7, 7);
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

	private interface Tap {
		//false when it wasnt hit
		boolean tap( float x, float y );
	}

	private static class Buy extends RedButton implements Tap {

		Buy( String label ) {
			super(label, 6);
		}

		//too dear turns it off, but the price has to stay easy to read
		void price( int price ) {
			icon(coin());
			if (Bank.obols >= price) return;
			enable(false);
			textColor(0xFF7766);
			text.alpha(1f);
			icon.alpha(1f);
		}

		@Override
		public boolean tap( float x, float y ) {
			if (!active || !inside(x, y)) return false;
			Sample.INSTANCE.play(Assets.Sounds.CLICK);
			onClick();
			return true;
		}
	}

	private static class Slot extends Component implements Tap {

		private final Class what;
		private final ColorBlock back;
		private final Image picture;

		Slot( Class what, Image picture ) {
			this.what = what;
			this.picture = picture;
			//darker than in a bag, so it looks like something to tap
			back = new ColorBlock(BOX, BOX, 0x50000000);
			add(back);
			add(picture);
		}

		@Override
		protected void layout() {
			back.x = x;
			back.y = y;
			picture.x = x + (width - picture.width())/2;
			picture.y = y + (height - picture.height())/2;
			PixelScene.align(picture);
		}

		@Override
		public boolean tap( float x, float y ) {
			if (!inside(x, y)) return false;
			Sample.INSTANCE.play(Assets.Sounds.CLICK);
			Object it = Reflection.newInstance(what);
			if (it instanceof Augment) {
				MayhemTab.about((Augment) it, "");
			} else {
				//identified without the hero, so nothing counts as found
				GameScene.show(new WndInfoItem(((Item) it).identify(false)));
			}
			return true;
		}
	}
}
