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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

//the obols in your purse, and how many more rooms you can walk into before you starve
public class RoomPane extends Component {

	public static final int WIDTH = 28;

	private Image obol;
	private Image food;
	private BitmapText purse;
	private BitmapText rooms;

	private int lastPurse = -1;
	private int lastRooms = -1;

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
	}

	@Override
	protected void layout() {
		width = WIDTH;
		height = 16;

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
	}

	@Override
	public void update() {
		super.update();

		int fed = RoomTracker.fedRooms( Dungeon.hero );
		if (RoomRun.purse == lastPurse && fed == lastRooms) return;
		lastPurse = RoomRun.purse;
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
}
