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
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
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
import com.watabou.utils.DeviceCompat;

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

		int floor = SPDSettings.mayhemBest();
		String record;
		if (floor == 0)         record = Messages.get(this, "best_none");
		else if (floor > 10)    record = Messages.get(this, "best_won", SPDSettings.mayhemBestTurns());
		else                    record = Messages.get(this, "best", floor);

		float top = title.bottom() + 4;

		//still being built, so debug builds only
		if (DeviceCompat.isDebug()) {
			RedButton rooms = new RedButton( Messages.get(this, "rooms") ){
				@Override
				protected void onClick() {
					int slot = GamesInProgress.firstEmpty();
					InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
					//carry on the run there is
					for (GamesInProgress.Info info : GamesInProgress.checkAll()){
						if (info.rooms) {
							slot = info.slot;
							InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
						}
					}
					if (slot == -1){
						ShatteredPixelDungeon.scene().addToFront( new WndMessage( Messages.get(TitleScene.class, "alt_mode_full") ) );
						return;
					}

					GamesInProgress.curSlot = slot;
					//rooms have no guidebook, so the tutorial would never give the toolbar back
					SPDSettings.intro( false );
					Dungeon.hero = null;
					Dungeon.daily = Dungeon.dailyReplay = false;
					ActionIndicator.clearAction();
					if (InterlevelScene.mode == InterlevelScene.Mode.DESCEND) {
						GamesInProgress.selectedClass = HeroClass.WARRIOR;
						GamesInProgress.selectedRooms = true;
						Dungeon.initSeed();
					}
					ShatteredPixelDungeon.switchScene( InterlevelScene.class );
				}
			};
			rooms.icon( Icons.get( Icons.ENTER ) );
			rooms.setRect( 0, top, WIDTH, 18 );
			add( rooms );
			top = rooms.bottom() + 4;
		}

		float bottom = addMode( top, Messages.get(this, "mayhem"), mayhemIcon(),
				Messages.get(HeroSelectScene.class, "mayhem_desc"), record, true );

		floor = SPDSettings.omenRoadBest();
		if (floor == 0)         record = Messages.get(this, "best_none");
		else if (floor > 26)    record = Messages.get(this, "best_road_won");
		else                    record = Messages.get(this, "best", floor);

		bottom = addMode( bottom + 4, Messages.get(this, "omen_road"), omenRoadIcon(),
				Messages.get(HeroSelectScene.class, "omen_road_desc"), record, false );

		resize( WIDTH, (int)bottom );
	}

	//a mode's button and its record line under it, returns where the line ends
	private float addMode( float top, String name, Image icon, String desc, String record, boolean mayhem ){
		RedButton btn = new RedButton( name ){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront( new WndOptions( mayhem ? mayhemIcon() : omenRoadIcon(),
						name, desc,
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
						GamesInProgress.selectedMayhem = mayhem;
						GamesInProgress.selectedOmenRoad = !mayhem;
						ShatteredPixelDungeon.switchScene( HeroSelectScene.class );
					}
				} );
			}
		};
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

	private static Image omenRoadIcon(){
		return Icons.get( Icons.STAIRS_BLOOD_MOON );
	}

	private static Image mayhemIcon(){
		Image icon = Icons.get( Icons.CHALLENGE_COLOR );
		icon.hardlight( 2f, 1.1f, 0.4f );
		return icon;
	}

}
