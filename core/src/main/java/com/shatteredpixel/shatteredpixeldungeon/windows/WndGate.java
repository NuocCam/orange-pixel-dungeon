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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.ClassLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.utils.Reflection;

//the way into a new run, it says what is waiting
public class WndGate extends Window {

	private static final int WIDTH		= 120;
	private static final int BTN_HEIGHT	= 18;
	private static final int GAP		= 4;

	private float pos;
	//shortsword, hand axe or spear, only with veteran's blade
	private StyledButton[] blades;
	private RenderedTextBlock blade;

	public WndGate() {
		super();

		int omen = RoomRun.gateOmen();

		IconTitle title = new IconTitle(HeroSprite.avatar(Dungeon.hero), Messages.get(this, "title"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		pos = title.bottom() + GAP;

		text(Messages.get(this, "hero", Messages.titleCase(Dungeon.hero.heroClass.title())), false);
		pos += GAP;
		text(Messages.get(this, "omen", Messages.get(this, "omen_" + omen)), true);
		text(Messages.get(this, "omen_" + omen + "_desc"), false);
		pos += GAP;
		text(Messages.get(this, "known", Messages.get(PotionOfStrength.class, "name"),
				Messages.get(ScrollOfIdentify.class, "name"), Messages.get(ScrollOfUpgrade.class, "name")), false);

		if (Dungeon.hero.heroClass == HeroClass.WARRIOR
				&& ClassLevel.bought(HeroClass.WARRIOR, ClassLevel.SEAL, ClassLevel.VETERANS_BLADE)) {
			pos += GAP;
			blades = new StyledButton[ClassLevel.BLADES.length];
			float across = (WIDTH - 2*(blades.length-1)) / (float)blades.length;
			for (int i = 0; i < blades.length; i++) {
				final int choice = i;
				blades[i] = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "") {
					@Override
					protected void onClick() {
						Bank.blade = choice;
						Bank.save();
						pick();
					}
				};
				Item item = (Item) Reflection.newInstance(ClassLevel.BLADES[i]);
				blades[i].icon(new ItemSprite(item));
				blades[i].setRect(i * (across + 2), pos, across, 20);
				add(blades[i]);
			}
			blade = PixelScene.renderTextBlock(6);
			blade.hardlight(TITLE_COLOR);
			blade.setPos(0, pos + 22);
			add(blade);
			pick();
			pos = blade.bottom() + 1;
		}

		RedButton begin = new RedButton(Messages.get(this, "begin")) {
			@Override
			protected void onClick() {
				WndGate.this.hide();
				if (!RoomRun.leaveShore(omen)) {
					GameScene.show(new WndMessage(Messages.get(TitleScene.class, "alt_mode_full")));
				}
			}
		};
		begin.setRect(0, pos + GAP, WIDTH, BTN_HEIGHT);
		add(begin);

		resize(WIDTH, (int)begin.bottom());
	}

	//lights the one you kept and names it
	private void pick() {
		for (int i = 0; i < blades.length; i++) {
			blades[i].icon().brightness(i == Bank.blade ? 1f : 0.4f);
		}
		blade.text(Messages.get(this, "blade", Messages.titleCase(Messages.get(ClassLevel.BLADES[Bank.blade], "name"))));
		blade.setPos((WIDTH - blade.width()) / 2, blade.top());
		PixelScene.align(blade);
	}

	private void text( String line, boolean lit ) {
		RenderedTextBlock text = PixelScene.renderTextBlock(line, 6);
		text.maxWidth(WIDTH);
		if (lit) text.hardlight(TITLE_COLOR);
		text.setPos(0, pos);
		add(text);
		pos = text.bottom() + 1;
	}
}
