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
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

//five slots like the bag's, the one you tap is shown underneath
public class WndSoulJar extends Window {

	private static final int WIDTH = 132;
	private static final int SLOT = 24;
	private static final int GAP = 3;

	private static final int BG_EMPTY  = 0x9953564D;
	private static final int BG_SOUL   = 0x9991938C;
	private static final int BG_LOCKED = 0x99262626;

	//the jar level each slot opens at
	private static final int[] OPENS_AT = { 0, 3, 5, 8, 10 };

	private static int selected = 0;

	private final SoulJar jar;

	public WndSoulJar( final SoulJar jar ) {
		super();
		this.jar = jar;
		if (selected >= Math.max( 1, jar.souls.size() )) selected = 0;

		IconTitle title = new IconTitle( new ItemSprite( ItemSpriteSheet.ARTIFACT_SOUL_JAR ),
				Messages.get(this, "title", jar.visiblyUpgraded(), jar.chargeNow()) );
		title.setRect( 0, 0, WIDTH, 0 );
		add( title );
		float y = title.bottom() + 4;

		for (int i = 0; i < 5; i++) {
			addSlot( i, i * (SLOT + GAP), y );
		}
		y += SLOT + 4;

		y = details( y );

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

	private void addSlot( final int i, float x, float y ) {
		boolean locked = i >= jar.capacity();
		boolean filled = i < jar.souls.size();

		int color = locked ? BG_LOCKED : filled ? BG_SOUL : BG_EMPTY;
		//the title colour changes with the interface style
		if (filled && i == selected) color = 0xCC000000 | (TITLE_COLOR & 0xFFFFFF);
		ColorBlock bg = new ColorBlock( SLOT, SLOT, color );
		bg.x = x;
		bg.y = y;
		add( bg );

		if (filled) {
			SoulJar.Soul soul = jar.souls.get( i );
			Image face = soul.body().sprite();
			face.scale.set( Math.min( 1f, (SLOT - 4f) / Math.max( face.width, face.height ) ) );
			face.x = x + (SLOT - face.width()) / 2f;
			face.y = y + (SLOT - face.height()) / 2f;
			//ones left behind next time are shown faded
			if (!soul.call) face.alpha( 0.4f );
			PixelScene.align( face );
			add( face );
		} else if (locked) {
			RenderedTextBlock need = PixelScene.renderTextBlock( "+" + OPENS_AT[i], 6 );
			need.hardlight( 0x888888 );
			need.setPos( x + (SLOT - need.width()) / 2f, y + (SLOT - need.height()) / 2f );
			PixelScene.align( need );
			add( need );
		}

		if (!filled) return;
		Button pick = new Button() {
			@Override
			protected void onClick() {
				selected = i;
				reopen();
			}
		};
		pick.setRect( x, y, SLOT, SLOT );
		add( pick );
	}

	//the tapped soul's numbers, whether it comes along, and letting it go
	private float details( float y ) {
		if (jar.souls.isEmpty()) {
			RenderedTextBlock empty = PixelScene.renderTextBlock( Messages.get(this, "empty"), 6 );
			empty.maxWidth( WIDTH );
			empty.hardlight( 0xAAAAAA );
			empty.setPos( 0, y );
			add( empty );
			return empty.bottom() + 4;
		}

		final SoulJar.Soul soul = jar.souls.get( selected );
		final Mob body = soul.body();

		//a few rolls are enough to show roughly how hard it hits, without moving the run's rolls
		int low = Integer.MAX_VALUE, high = 0;
		Random.pushGenerator( 0L );
		for (int r = 0; r < 200; r++) {
			int hit = body.damageRoll();
			low = Math.min( low, hit );
			high = Math.max( high, hit );
		}
		Random.popGenerator();

		RenderedTextBlock name = PixelScene.renderTextBlock( Messages.titleCase( body.name() ), 8 );
		name.hardlight( soul.champion >= 0 ? 0xFF8800 : TITLE_COLOR );
		name.setPos( 0, y );
		add( name );

		Button look = new Button() {
			@Override
			protected void onClick() {
				GameScene.show( new WndInfoMob( body ) );
			}
		};
		look.setRect( 0, y, WIDTH, name.height() );
		add( look );

		RenderedTextBlock stats = PixelScene.renderTextBlock(
				Messages.get(this, "stats", body.HT, low, high, jar.cost( soul )), 6 );
		stats.maxWidth( WIDTH );
		stats.setPos( 0, name.bottom() + 2 );
		add( stats );
		y = stats.bottom() + 4;

		float half = (WIDTH - 2) / 2f;
		CheckBox tick = new CheckBox( Messages.get(this, "bring") ) {
			@Override
			protected void onClick() {
				super.onClick();
				soul.call = checked();
				reopen();
			}
		};
		tick.checked( soul.call );
		tick.setRect( 0, y, half, 18 );
		add( tick );

		RedButton remove = new RedButton( Messages.get(this, "remove"), 7 ) {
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
							selected = 0;
							reopen();
						}
					}
				} );
			}
		};
		remove.setRect( half + 2, y, half, 18 );
		add( remove );

		return y + 18 + 4;
	}

	//redrawn, so the slots and the total follow
	private void reopen() {
		hide();
		GameScene.show( new WndSoulJar( jar ) );
	}
}
