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
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//what a run through rooms came to. The save is already gone
public class WndRunEnd extends Window {

	private static final int WIDTH		= 110;
	private static final int BTN_HEIGHT	= 18;
	private static final int GAP		= 4;

	//a turned phone brings the window back, and a death asks for it too
	private static WndRunEnd shown;

	public WndRunEnd() {
		super();

		if (shown != null) shown.hide();
		shown = this;

		IconTitle title = new IconTitle(HeroSprite.avatar(Dungeon.hero),
				Messages.get(this, RoomRun.won ? "won" : "lost"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		String body = Messages.get(this, "room", Dungeon.room);
		if (!RoomRun.won) {
			if (RoomRun.killer == null) {
				body += "\n" + Messages.get(this, "gave_up");
			} else {
				//said the same way as in the rankings
				Rankings.Record record = new Rankings.Record();
				record.cause = RoomRun.killer;
				body += "\n" + record.desc();
			}
		}
		body += "\n\n" + Messages.get(this, "obols", RoomRun.purse)
				+ "\n" + Messages.get(this, "elites", RoomRun.elites)
				+ "\n" + Messages.get(this, "bosses", RoomRun.bosses);

		RenderedTextBlock text = PixelScene.renderTextBlock(body, 6);
		text.maxWidth(WIDTH);
		text.setPos(0, title.bottom() + GAP);
		add(text);

		RedButton menu = new RedButton(Messages.get(WndGame.class, "menu")) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchScene(TitleScene.class);
			}
		};
		menu.setRect(0, text.bottom() + GAP, WIDTH, BTN_HEIGHT);
		add(menu);

		resize(WIDTH, (int)menu.bottom());
	}

	@Override
	public void destroy() {
		super.destroy();
		if (shown == this) shown = null;
	}

	//only the button closes it
	@Override
	public void onBackPressed() {
	}
}
