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
package com.shatteredpixel.shatteredpixeldungeon.mayhem.events;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

//an old scale which trades one thing, once
public class Scale extends RoomEvent {

	public static final int SELL = 0, BUY = 1, SWAP = 2;

	private static final int PRICE = 60;
	private static final int FRAME = 50;

	private static final String[] MAP = {
			"#############",
			"##b#######b##",
			"#cs.......sc#",
			"#o.._____..o#",
			"#..._____...#",
			"#...__1__...#",
			"#..._____...#",
			"#o.._____..o#",
			"#s.........s#",
			"#.....<.....#",
			"#############"
	};

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (c == '1') {
			spot = cell;
			boards( cell );
			prop( cell, Terrain.CUSTOM_DECO, Assets.Environment.MAYHEM_ROOMS, FRAME );
		}
	}

	@Override
	public void use( int cell ) {
		if (done) {
			say( "done" );
			return;
		}
		ask( icon( FRAME ), name(), Messages.get( this, "ask" ), SELL,
				Messages.get( this, "sell" ), Messages.get( this, "buy" ), Messages.get( this, "swap" ) );
	}

	//a quarter of your health
	private static int share() {
		return Math.round( Dungeon.hero.HT / 4f );
	}

	@Override
	public boolean can( int option ) {
		Hero hero = Dungeon.hero;
		if (done) return false;
		//never the last of it
		if (option == SELL) return hero.HP > share();
		if (option == BUY)  return Dungeon.gold >= PRICE && hero.HP < hero.HT;
		for (Item item : hero.belongings) {
			if (ScrollOfTransmutation.fits( item )) return true;
		}
		return false;
	}

	@Override
	public void choose( int option ) {
		if (!can( option )) return;
		if (option == SWAP) {
			GameScene.selectItem( selector );
			return;
		}
		Hero hero = Dungeon.hero;
		done = true;
		if (option == SELL) {
			hero.HP -= share();
			Dungeon.gold += PRICE;
			hero.sprite.showStatusWithIcon( CharSprite.NEGATIVE, Integer.toString( share() ), FloatingText.PHYS_DMG );
		} else {
			Dungeon.gold -= PRICE;
			int heal = Math.min( share(), hero.HT - hero.HP );
			hero.HP += heal;
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
		Sample.INSTANCE.play( Assets.Sounds.GOLD );
		save();
	}

	public void swap( Item item ) {
		if (done) return;
		Item result = ScrollOfTransmutation.changeItem( item );
		//the last trinket there is, say. The scale waits for something else
		if (result == null) {
			GLog.w( Messages.get( ScrollOfTransmutation.class, "nothing" ) );
			return;
		}
		done = true;
		ScrollOfTransmutation.apply( item, result );
		save();
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get( Scale.class, "pick" );
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return ScrollOfTransmutation.fits( item );
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null) swap( item );
		}
	};
}
