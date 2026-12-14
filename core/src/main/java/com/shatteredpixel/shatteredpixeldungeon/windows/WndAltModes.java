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

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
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

		RedButton mayhem = new RedButton( Messages.get(this, "mayhem") ){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront( new WndOptions( mayhemIcon(),
						Messages.get(WndAltModes.class, "mayhem"),
						Messages.get(HeroSelectScene.class, "mayhem_desc"),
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
						GamesInProgress.selectedMayhem = true;
						ShatteredPixelDungeon.switchScene( HeroSelectScene.class );
					}
				} );
			}
		};
		mayhem.icon( mayhemIcon() );
		mayhem.setRect( 0, title.bottom() + 4, WIDTH, 18 );
		add( mayhem );

		int floor = SPDSettings.mayhemBest();
		String record;
		if (floor == 0)         record = Messages.get(this, "best_none");
		else if (floor > 10)    record = Messages.get(this, "best_won", SPDSettings.mayhemBestTurns());
		else                    record = Messages.get(this, "best", floor);

		RenderedTextBlock best = PixelScene.renderTextBlock( record, 6 );
		best.maxWidth( WIDTH );
		best.setPos( (WIDTH - best.width())/2f, mayhem.bottom() + 2 );
		PixelScene.align( best );
		add( best );

		RedButton soon = new RedButton( Messages.get(TitleScene.class, "alt_mode_soon"), 6 );
		soon.enable( false );
		soon.setRect( 0, best.bottom() + 4, WIDTH, 18 );
		add( soon );

		resize( WIDTH, (int)soon.bottom() );
	}

	private static Image mayhemIcon(){
		Image icon = Icons.get( Icons.CHALLENGE_COLOR );
		icon.hardlight( 2f, 1.1f, 0.4f );
		return icon;
	}

}
