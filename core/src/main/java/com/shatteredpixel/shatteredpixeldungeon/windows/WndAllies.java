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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonCorpse;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonPart;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

//every ally on the floor, for when the bar runs out of room
public class WndAllies extends Window {

	private static final int WIDTH      = 120;
	private static final int ROW        = 18;
	private static final int MAX_HEIGHT = 140;

	public WndAllies() {
		super();

		ArrayList<Mob> allies = allies();

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title", allies.size() ), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2f, 2 );
		PixelScene.align( title );
		add( title );

		ScrollingListPane list = new ScrollingListPane();
		add( list );
		for (Mob ally : allies) {
			list.addItem( new AllyRow( ally ) );
		}

		float top = title.bottom() + 3;
		float listHeight = Math.min( allies.size() * ROW, MAX_HEIGHT - top );
		resize( WIDTH, (int)(top + listHeight) );
		list.setRect( 0, top, WIDTH, listHeight );
	}

	public static ArrayList<Mob> allies() {
		ArrayList<Mob> found = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob.alignment != Char.Alignment.ALLY || mob instanceof DragonPart
					|| mob instanceof DragonCorpse || mob instanceof DragonCorpse.Part) {
				continue;
			}
			found.add( mob );
		}
		//same order as the bar, oldest first
		Collections.sort( found, new Comparator<Mob>() {
			@Override
			public int compare( Mob a, Mob b ) {
				return a.id() - b.id();
			}
		} );
		return found;
	}

	//same as the bar: a grown dragon is too big, so just its head
	private static Image face( Mob ally ) {
		if (ally instanceof AdultDragon) {
			AdultDragon dragon = (AdultDragon) ally;
			return new Image( BabyDragon.sheetFor( dragon.kind, dragon.subclass ), 19, 0, 15, 16 );
		}
		return ally.sprite();
	}

	private class AllyRow extends ScrollingListPane.ListItem {

		private final Mob ally;
		private ColorBlock empty;
		private ColorBlock health;
		private BitmapText hp;

		AllyRow( Mob ally ) {
			super( face( ally ), null, Messages.titleCase( ally.name() ) );
			this.ally = ally;
			icon.scale.set( Math.min( 1f, 16f / Math.max( icon.width, icon.height ) ) );

			hp = new BitmapText( ally.HP + "/" + ally.HT, PixelScene.pixelFont );
			hp.hardlight( 0xCCCCCC );
			hp.measure();
			add( hp );

			empty = new ColorBlock( 1, 1, 0xFF4A1414 );
			add( empty );
			health = new ColorBlock( 1, 1, 0xFFCC2222 );
			add( health );
		}

		@Override
		protected void layout() {
			super.layout();
			if (hp == null) return;
			hp.x = x + width - hp.width() - 4;
			hp.y = y + 3;
			PixelScene.align( hp );
			//the name sits a little high to leave room for its health
			label.maxWidth( (int)(hp.x - x - 17 - 2) );
			label.setPos( x + 17, y + 2 );
			PixelScene.align( label );
			float w = width - 17 - 4;
			empty.x = health.x = x + 17;
			empty.y = health.y = y + height - 5;
			empty.size( w, 2 );
			health.size( w * Math.max( 0, ally.HP ) / (float)Math.max( 1, ally.HT ), 2 );
		}

		@Override
		public boolean onClick( float x, float y ) {
			if (!inside( x, y )) return false;
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
			WndAllies.this.hide();
			if (!Dungeon.level.mobs.contains( ally ) || !Actor.chars().contains( ally )) return true;
			if (ally.sprite != null) Camera.main.panTo( ally.sprite.center(), 5f );
			if (ally instanceof BabyDragon && Dungeon.hero.belongings.getItem( DragonWhistle.class ) != null) {
				GameScene.show( new WndDragon( (BabyDragon) ally, WndDragon.INFO ) );
			} else {
				GameScene.show( new WndInfoMob( ally ) );
			}
			return true;
		}
	}
}
