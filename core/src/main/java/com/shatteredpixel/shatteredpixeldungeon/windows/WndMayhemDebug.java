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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Reflection;

//try things out from the shore. Debug builds only, and everything here asks again
public class WndMayhemDebug extends Window {

	private static final int ROW		= 14;

	//kept while the game is open
	private static int room = 1;
	private static final int[] ranks = new int[Augment.ALL.length];
	//its place among the events and then the puzzles plus one, 0 for none
	private static int event = 0;

	private final RenderedTextBlock[] rows = new RenderedTextBlock[4];
	private final RenderedTextBlock line;
	private float pos;
	//wider in landscape, five sets of augments in rows of five would be taller than the screen
	private final int width = PixelScene.landscape() ? 240 : 120;

	public static void addObols(){
		if (!DeviceCompat.isDebug()) return;
		Bank.load();
		Bank.obols += 100;
		Bank.save();
	}

	public static void setClassLevel( int level ){
		if (!DeviceCompat.isDebug()) return;
		Bank.load();
		Bank.classExp[HeroClass.WARRIOR.ordinal()] = Bank.expFor( Math.max( 1, Math.min( level, 30 ) ) );
		Bank.save();
	}

	public WndMayhemDebug(){
		super();

		//an upright phone has no height left for it
		if (PixelScene.landscape()){
			RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title" ), 9 );
			title.hardlight( TITLE_COLOR );
			title.setPos( (width - title.width())/2, 0 );
			PixelScene.align( title );
			add( title );
			pos = title.bottom() + 3;
		}

		row( 0, 0, "+100" );
		row( 1, -1, "-" );
		row( 2, -1, "-" );
		row( 3, -1, "-" );

		int across = width/24;
		//the ones without a set are their own group, under a line
		int alone = 0;
		while (((Augment) Reflection.newInstance( Augment.ALL[alone] )).set() != null) alone++;
		float below = pos + (alone + across - 1) / across * 18 + 3;
		ColorBlock divider = new ColorBlock( width, 1, 0xFF5A5D55 );
		divider.y = below - 2;
		add( divider );
		for (int i = 0; i < Augment.ALL.length; i++){
			final int index = i;
			final Augment augment = (Augment) Reflection.newInstance( Augment.ALL[i] );
			StyledButton button = new StyledButton( Chrome.Type.GREY_BUTTON_TR, "" ){
				@Override
				protected void onClick() {
					int owned = 0;
					for (int rank : ranks) if (rank > 0) owned++;
					//ten places, like in a run
					if (ranks[index] == 0 && owned >= 10) return;
					ranks[index] = (ranks[index] + 1) % (augment.most() + 1);
					show( this, index );
					line.text( augment.name() + " " + ranks[index] );
					center( line );
				}
			};
			button.icon( augment.image() );
			if (i < alone)  button.setRect( (i%across)*24, pos + (i/across)*18, 23, 17 );
			else            button.setRect( ((i-alone)%across)*24, below + ((i-alone)/across)*18, 23, 17 );
			add( button );
			show( button, i );
		}
		pos = below + (Augment.ALL.length - alone + across - 1) / across * 18 + 2;

		line = PixelScene.renderTextBlock( Messages.get( this, "note" ), 6 );
		line.setPos( 0, pos );
		center( line );
		add( line );
		pos += 9;

		RedButton start = new RedButton( Messages.get( this, "start" ) ){
			@Override
			protected void onClick() {
				WndMayhemDebug.this.hide();
				Class picked = event == 0 ? null : odd( event );
				if (!RoomRun.leaveDebug( room, ranks, picked ) && DeviceCompat.isDebug()){
					GameScene.show( new WndMessage( Messages.get( TitleScene.class, "alt_mode_full" ) ) );
				}
			}
		};
		start.setRect( 0, pos, width, 16 );
		add( start );

		refresh();
		resize( width, (int)start.bottom() );
	}

	//a number with a button or two on its right
	private void row( final int which, final int step, String label ){
		//two to a line in landscape, or the window is taller than the screen
		boolean half = width > 120;
		float left = half && which % 2 == 1 ? width/2 + 4 : 0;
		float right = half && which % 2 == 0 ? width/2 - 4 : width;

		rows[which] = PixelScene.renderTextBlock( 6 );
		rows[which].setPos( left, pos + 4 );
		add( rows[which] );

		RedButton first = new RedButton( label ){
			@Override
			protected void onClick() {
				change( which, step );
			}
		};
		add( first );
		first.setRect( right - 36, pos, step == 0 ? 36 : 17, ROW - 1 );

		if (step != 0){
			RedButton more = new RedButton( "+" ){
				@Override
				protected void onClick() {
					change( which, -step );
				}
			};
			add( more );
			more.setRect( right - 17, pos, 17, ROW - 1 );
		}
		if (!half || which % 2 == 1) pos += ROW;
	}

	private void change( int which, int step ){
		if (which == 0)         addObols();
		else if (which == 1)    setClassLevel( Bank.classLevel( HeroClass.WARRIOR ) + step );
		//stage 1 ends at goo
		else if (which == 2)    room = Math.max( 1, Math.min( room + step, 10 ) );
		else                    event = Math.max( 0, Math.min( event + step, RoomEvent.ALL.length + RoomPuzzle.ALL.length ) );
		refresh();
	}

	private void refresh(){
		Bank.load();
		rows[0].text( Messages.get( this, "obols", Bank.obols ) );
		rows[1].text( Messages.get( this, "level", Bank.classLevel( HeroClass.WARRIOR ) ) );
		rows[2].text( Messages.get( this, "room", room ) );
		rows[3].text( Messages.get( this, event > RoomEvent.ALL.length ? "puzzle" : "event",
				event == 0 ? Messages.get( this, "event_none" ) : RoomEvent.title( odd( event ) ) ) );
	}

	private static Class odd( int place ){
		return place <= RoomEvent.ALL.length ? RoomEvent.ALL[place-1] : RoomPuzzle.ALL[place-1 - RoomEvent.ALL.length];
	}

	private void show( StyledButton button, int index ){
		button.text( ranks[index] == 0 ? "" : Integer.toString( ranks[index] ) );
		button.icon().brightness( ranks[index] == 0 ? 0.3f : 1f );
		button.setRect( button.left(), button.top(), button.width(), button.height() );
	}

	private void center( RenderedTextBlock text ){
		text.setPos( (width - text.width())/2, text.top() );
		PixelScene.align( text );
	}
}
