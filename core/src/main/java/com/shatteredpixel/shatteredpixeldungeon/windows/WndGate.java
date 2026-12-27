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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//the way into a new run, it says what is waiting
public class WndGate extends Window {

	private static final int WIDTH		= 120;
	private static final int BTN_HEIGHT	= 18;
	private static final int GAP		= 4;

	private float pos;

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

	private void text( String line, boolean lit ) {
		RenderedTextBlock text = PixelScene.renderTextBlock(line, 6);
		text.maxWidth(WIDTH);
		if (lit) text.hardlight(TITLE_COLOR);
		text.setPos(0, pos);
		add(text);
		pos = text.bottom() + 1;
	}
}
