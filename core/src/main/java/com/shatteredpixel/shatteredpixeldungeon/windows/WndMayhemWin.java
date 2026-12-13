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
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MayhemTracker;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;

//the last boss of mayhem descent is dead. Claiming the win ends the run, same as the amulet does
public class WndMayhemWin extends WndOptions {

	public WndMayhemWin() {
		super( icon(), Messages.get( WndMayhemWin.class, "title" ), Messages.get( WndMayhemWin.class, "body" ),
				Messages.get( WndMayhemWin.class, "claim" ) );
	}

	private static Image icon(){
		Image icon = Icons.get( Icons.CHALLENGE_COLOR );
		icon.hardlight( 2f, 1.1f, 0.4f );
		return icon;
	}

	private boolean claimed = false;

	@Override
	protected void onSelect( int index ) {
		//a dead hero can't claim anything, and a second tap must not submit twice
		if (claimed || !Dungeon.hero.isAlive()){
			hide();
			return;
		}
		claimed = true;
		MayhemTracker tracker = Dungeon.hero.buff( MayhemTracker.class );
		if (tracker != null) tracker.won = false;
		Dungeon.win( MayhemTracker.class );
		Dungeon.deleteGame( GamesInProgress.curSlot, true );
		Badges.saveGlobal();
		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_2, Assets.Music.THEME_1},
				new float[]{1, 1},
				false);
		Game.switchScene( RankingsScene.class );
	}

	@Override
	public void onBackPressed() {
		//not allowed to skip it
	}

}
