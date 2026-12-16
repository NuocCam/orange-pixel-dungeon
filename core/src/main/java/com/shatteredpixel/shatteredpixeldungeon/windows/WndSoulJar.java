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

import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SoulJar;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

public class WndSoulJar extends Window {

	private static final int WIDTH = 132;
	private static final int ROW = 20;

	public WndSoulJar( final SoulJar jar ) {
		super();

		IconTitle title = new IconTitle( new ItemSprite( ItemSpriteSheet.ARTIFACT_SOUL_JAR ),
				Messages.get(this, "title", jar.visiblyUpgraded(), jar.chargeNow()) );
		title.setRect( 0, 0, WIDTH, 0 );
		add( title );
		float y = title.bottom() + 3;

		for (int i = 0; i < 5; i++) {
			if (i >= jar.souls.size()) {
				String text = "---";
				if (i >= jar.capacity()) text = Messages.get(this, "locked");
				RenderedTextBlock empty = PixelScene.renderTextBlock( text, 7 );
				empty.hardlight( 0x888888 );
				empty.setPos( 20, y + (ROW - empty.height())/2 );
				add( empty );
				y += ROW;
				continue;
			}

			final SoulJar.Soul soul = jar.souls.get( i );
			final Mob body = soul.body();

			CheckBox tick = new CheckBox( "" ) {
				@Override
				protected void onClick() {
					super.onClick();
					soul.call = checked();
					//redrawn, so the total follows
					WndSoulJar.this.hide();
					GameScene.show( new WndSoulJar( jar ) );
				}
			};
			tick.checked( soul.call );
			tick.setRect( 0, y + 2, 16, 16 );
			add( tick );

			Image face = body.sprite();
			face.scale.set( Math.min( 1f, 16f / Math.max( face.width, face.height ) ) );
			face.x = 18 + (16 - face.width())/2f;
			face.y = y + 2 + (16 - face.height())/2f;
			add( face );

			//a few rolls are enough to show roughly how hard it hits
			int low = Integer.MAX_VALUE, high = 0;
			//opening a window shouldnt change what the run rolls next
			Random.pushGenerator( 0L );
			for (int r = 0; r < 200; r++) {
				int hit = body.damageRoll();
				low = Math.min( low, hit );
				high = Math.max( high, hit );
			}
			Random.popGenerator();
			RenderedTextBlock info = PixelScene.renderTextBlock(
					Messages.titleCase( body.name() ) + "\n" + Messages.get(this, "stats", body.HT, low, high, jar.cost( soul )), 6 );
			info.maxWidth( 78 );
			if (soul.champion >= 0) info.hardlight( TITLE_COLOR );
			info.setPos( 37, y + (ROW - info.height())/2 );
			add( info );

			Button look = new Button() {
				@Override
				protected void onClick() {
					GameScene.show( new WndInfoMob( body ) );
				}
			};
			look.setRect( 17, y, 98, ROW );
			add( look );

			IconButton remove = new IconButton( Icons.get( Icons.CLOSE ) ) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront( new WndOptions(
							Messages.titleCase( body.name() ),
							Messages.get(WndSoulJar.class, "remove_ask"),
							Messages.get(WndSoulJar.class, "remove"),
							Messages.get(WndSoulJar.class, "keep") ) {
						@Override
						protected void onSelect( int index ) {
							if (index == 0) {
								jar.souls.remove( soul );
								WndSoulJar.this.hide();
								GameScene.show( new WndSoulJar( jar ) );
							}
						}
					} );
				}
			};
			remove.setRect( WIDTH - 16, y + 2, 16, 16 );
			add( remove );

			y += ROW;
		}

		y += 3;
		int total = jar.callCost();
		if (total > 100) {
			RenderedTextBlock warn = PixelScene.renderTextBlock( Messages.get(this, "over", total), 6 );
			warn.maxWidth( WIDTH );
			warn.hardlight( 0xFF5555 );
			warn.setPos( 0, y );
			add( warn );
			y = warn.bottom() + 3;
		}

		int picked = 0;
		for (SoulJar.Soul soul : jar.souls) {
			if (soul.call) picked++;
		}
		RedButton call = new RedButton( Messages.get(this, "call", picked, total) ) {
			@Override
			protected void onClick() {
				WndSoulJar.this.hide();
				jar.call( Dungeon.hero );
			}
		};
		call.enable( jar.isEquipped( Dungeon.hero ) && !jar.cursed && total > 0 && total <= 100 && total <= jar.chargeNow() );
		call.setRect( 0, y, WIDTH, 18 );
		add( call );

		resize( WIDTH, (int) call.bottom() );
	}
}
