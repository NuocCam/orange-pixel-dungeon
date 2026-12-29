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
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

//the list behind the alternative mode button, one row for each mode
public class WndAltModes extends Window {

	private static final int WIDTH = 120;

	public WndAltModes() {
		super();

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width())/2f, 2 );
		PixelScene.align( title );
		add( title );

		float top = title.bottom() + 4;

		Bank.load();
		int room = 0;
		for (int best : Bank.bestRoom) room = Math.max( room, best );

		RedButton mayhem = new RedButton( Messages.get(this, "rooms") ){
			@Override
			protected void onClick() {
				//carry on the run there is
				int slot = -1;
				for (GamesInProgress.Info info : GamesInProgress.checkAll()){
					if (info.rooms) slot = info.slot;
				}
				if (slot == -1){
					showNotice();
					return;
				}

				GamesInProgress.curSlot = slot;
				Dungeon.hero = null;
				Dungeon.daily = Dungeon.dailyReplay = false;
				ActionIndicator.clearAction();
				InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
				ShatteredPixelDungeon.switchScene( InterlevelScene.class );
			}
		};
		float bottom = addMode( top, mayhem, mayhemIcon(),
				room == 0 ? Messages.get(this, "best_none") : Messages.get(this, "best_room", room) );

		int floor = SPDSettings.omenRoadBest();
		String record;
		if (floor == 0)         record = Messages.get(this, "best_none");
		else if (floor > 26)    record = Messages.get(this, "best_road_won");
		else                    record = Messages.get(this, "best", floor);

		RedButton omen = new RedButton( Messages.get(this, "omen_road") ){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront( new WndOptions( omenRoadIcon(),
						Messages.get(WndAltModes.class, "omen_road"),
						Messages.get(HeroSelectScene.class, "omen_road_desc"),
						Messages.get(WndAltModes.class, "choose_hero"),
						Messages.get(WndAltModes.class, "back") ){
					@Override
					protected void onSelect( int index ) {
						if (index != 0) return;

						int slot = GamesInProgress.firstEmpty();
						if (slot == -1){
							ShatteredPixelDungeon.scene().addToFront( new WndMessage( Messages.get(TitleScene.class, "alt_mode_full") ) );
							return;
						}
						GamesInProgress.selectedClass = null;
						GamesInProgress.curSlot = slot;
						GamesInProgress.selectedOmenRoad = true;
						ShatteredPixelDungeon.switchScene( HeroSelectScene.class );
					}
				} );
			}
		};
		bottom = addMode( bottom + 4, omen, omenRoadIcon(), record );

		resize( WIDTH, (int)bottom );
	}

	//a mode's button and its record line under it, returns where the line ends
	private float addMode( float top, RedButton btn, Image icon, String record ){
		btn.icon( icon );
		btn.setRect( 0, top, WIDTH, 18 );
		add( btn );

		RenderedTextBlock best = PixelScene.renderTextBlock( record, 6 );
		best.maxWidth( WIDTH );
		best.setPos( (WIDTH - best.width())/2f, btn.bottom() + 2 );
		PixelScene.align( best );
		add( best );

		return best.bottom();
	}

	//shown each time you set out for the shore from here, while the mode is a test
	private static void showNotice(){
		//the same face as on the about screen
		Image logo = new Image( Assets.Interfaces.ORANGE_AVATAR );
		logo.scale.set( 0.5f );
		ShatteredPixelDungeon.scene().addToFront( new WndOptions( logo,
				Messages.get(WndAltModes.class, "notice_title"),
				Messages.get(WndAltModes.class, "notice_body"),
				Messages.get(WndAltModes.class, "enter"),
				Messages.get(WndAltModes.class, "back") ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0) RoomRun.openShore();
			}
		} );
	}

	private static Image omenRoadIcon(){
		return Icons.get( Icons.STAIRS_BLOOD_MOON );
	}

	private static Image mayhemIcon(){
		Image icon = Icons.get( Icons.CHALLENGE_COLOR );
		icon.hardlight( 2f, 1.1f, 0.4f );
		return icon;
	}

}
