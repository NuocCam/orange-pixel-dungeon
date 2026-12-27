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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.RoomLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndAugmentPick;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

//the obols in your purse, how many more rooms you can walk into before you starve,
//and a button for augments you have yet to pick. On the shore its the obols in the bank
public class RoomPane extends Component {

	public static final int WIDTH = 28;

	private Image obol;
	private Image food;
	private BitmapText purse;
	private BitmapText rooms;

	private int lastPurse = -1;
	private int lastRooms = -1;

	private PickTag tag;

	@Override
	protected void createChildren() {
		obol = new Image( Assets.Interfaces.ICONS, 160, 88, 7, 7 );
		add( obol );

		food = new BuffIcon( BuffIndicator.HUNGER, false );
		add( food );

		purse = new BitmapText( PixelScene.pixelFont );
		add( purse );

		rooms = new BitmapText( PixelScene.pixelFont );
		add( rooms );

		tag = new PickTag();
		tag.visible = tag.active = false;
		add( tag );
	}

	@Override
	protected void layout() {
		width = WIDTH;
		height = tag.visible ? 35 : 16;

		obol.x = food.x = x + width - 7;
		obol.y = y;
		food.y = y + 9;

		//the numbers grow to the left, the icons stay put
		purse.x = obol.x - 2 - purse.width();
		purse.y = obol.y;
		PixelScene.align( purse );

		rooms.x = food.x - 2 - rooms.width();
		rooms.y = food.y;
		PixelScene.align( rooms );

		tag.setRect( x, y + 18, width, 17 );
	}

	@Override
	public void update() {
		super.update();

		RoomTracker tracker = Dungeon.hero.buff( RoomTracker.class );
		int picks = tracker != null && Dungeon.level instanceof RoomLevel && ((RoomLevel) Dungeon.level).cleared
				? tracker.pending : 0;
		if (picks != tag.picks){
			tag.picks( picks );
			layout();
		}

		//no rooms ahead to starve in on the shore
		boolean shore = Dungeon.room == 0;
		food.visible = rooms.visible = !shore;
		int obols = shore ? Bank.obols : RoomRun.purse;

		int fed = RoomTracker.fedRooms( Dungeon.hero );
		if (obols == lastPurse && fed == lastRooms) return;
		lastPurse = obols;
		lastRooms = fed;

		purse.text( Integer.toString( lastPurse ) );
		purse.measure();

		rooms.text( Integer.toString( fed ) );
		rooms.measure();
		//red when the next room starves you
		if (fed == 0)       rooms.hardlight( 0xFF4444 );
		else if (fed == 1)  rooms.hardlight( 0xFFAA33 );
		else                rooms.hardlight( 0xFFFFFF );

		layout();
	}

	private static class PickTag extends Button {

		private NinePatch bg;
		private Image icon;
		private BitmapText count;
		private int picks = 0;

		@Override
		protected void createChildren() {
			super.createChildren();

			bg = Chrome.get( Chrome.Type.TOAST );
			add( bg );

			icon = Icons.get( Icons.TALENT );
			add( icon );

			count = new BitmapText( PixelScene.pixelFont );
			add( count );
		}

		private void picks( int value ){
			picks = value;
			visible = active = value > 0;
			count.text( Integer.toString( value ) );
			count.measure();
		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;
			bg.size( width, height );

			icon.x = x + 2;
			icon.y = y + 2;
			PixelScene.align( icon );

			count.x = x + width - 3 - count.width();
			count.y = y + (height - count.baseLine()) / 2;
			PixelScene.align( count );
		}

		@Override
		public void update() {
			super.update();
			//blinks softly
			float light = 1.15f + 0.35f * (float)Math.sin( Game.timeTotal * 4 );
			icon.brightness( light );
			count.hardlight( light, light, 0.4f );
		}

		@Override
		protected void onClick() {
			if (GameScene.showingWindow()) return;
			Dungeon.hero.buff( RoomTracker.class ).hidden = false;
			GameScene.show( new WndAugmentPick() );
		}
	}
}
