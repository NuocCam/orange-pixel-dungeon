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
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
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

	private float pos;

	public WndRunEnd() {
		super();

		if (shown != null) shown.hide();
		shown = this;
		//you get to see how you went down first
		delay = 1;

		IconTitle title = new IconTitle(HeroSprite.avatar(Dungeon.hero),
				Messages.get(this, RoomRun.won ? "won" : "lost"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		String body = Messages.get(this, "room", Dungeon.room);
		if (RoomRun.won) {
			body += "\n" + Messages.get(this, "more_later");
		} else {
			if (RoomRun.killer == null) {
				body += "\n" + Messages.get(this, "gave_up");
			} else {
				//said the same way as in the rankings
				Rankings.Record record = new Rankings.Record();
				record.cause = RoomRun.killer;
				body += "\n" + record.desc();
			}
		}
		RenderedTextBlock text = PixelScene.renderTextBlock(body, 6);
		text.maxWidth(WIDTH);
		text.setPos(0, title.bottom() + GAP);
		add(text);
		pos = text.bottom() + GAP;

		Bank.Run run = RoomRun.result;
		if (run.room < 2) {
			RenderedTextBlock none = PixelScene.renderTextBlock(Messages.get(this, "too_short"), 6);
			none.maxWidth(WIDTH);
			none.setPos(0, pos);
			add(none);
			pos = none.bottom();
		} else {
			row("rooms", "+" + run.rooms, false);
			row("purse", "+" + run.purse, false);
			row("gold", "+" + run.fromGold, false);
			row("total", "+" + run.total, true);
			pos += GAP;
			row("exp", "+" + run.exp, false);
			boolean up = run.level > run.levelBefore;
			row("level", up ? run.levelBefore + " > " + run.level : "" + run.level, up);
			//every third level gives one
			int points = run.level/3 - run.levelBefore/3;
			if (points > 0) row("point", "+" + points, true);
		}

		RedButton shore = new RedButton(Messages.get(this, "shore")) {
			@Override
			protected void onClick() {
				if (WndRunEnd.this.waiting()) return;
				RoomRun.openShore();
			}
		};
		shore.setRect(0, pos + GAP, WIDTH, BTN_HEIGHT);
		add(shore);

		resize(WIDTH, (int)shore.bottom());
	}

	//a label on the left and its number on the right
	private void row( String key, String value, boolean lit ){
		RenderedTextBlock label = PixelScene.renderTextBlock(Messages.get(this, key), 6);
		label.setPos(0, pos);
		add(label);

		RenderedTextBlock number = PixelScene.renderTextBlock(value, 6);
		if (lit) number.hardlight(TITLE_COLOR);
		number.setPos(WIDTH - number.width(), pos);
		PixelScene.align(number);
		add(number);

		pos = label.bottom() + 2;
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
