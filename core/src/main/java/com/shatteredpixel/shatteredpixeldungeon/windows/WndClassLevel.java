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
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.ClassLevel;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.ShieldCharge;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;

//Kiana's window, over the whole screen. What your class level gives and where its ability points are
public class WndClassLevel extends Window {

	private static final int GOLD	= 0xFFFFC43C;
	private static final int DARK	= 0xFF34383A;
	private static final int EMPTY	= 0xFF1C1F21;
	private static final int FILLED	= 0xFF463210;

	//the step asked about as road*8 + step, and a hero which isnt there yet. Both live through a resize
	private static int asked, later;
	//when something was last bought or taken back
	private static float changed;

	private final Box[] heroes = new Box[HeroClass.values().length];
	private final Box[][] steps = new Box[2][5];
	private final IconButton close;
	private final StyledButton action;

	public WndClassLevel() {
		super( 0, 0, Chrome.get( Chrome.Type.BLANK ) );
		full = true;

		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_BLK );
		resize( (int)((Game.width - insets.left - insets.right) / camera.zoom),
				(int)((Game.height - insets.top - insets.bottom) / camera.zoom) );

		ColorBlock shade = new ColorBlock( PixelScene.uiCamera.width, PixelScene.uiCamera.height, 0xFF0E0F11 );
		shade.camera = PixelScene.uiCamera;
		add( shade );

		//portrait is one column, landscape puts the two roads side by side
		boolean wide = PixelScene.landscape();
		int across = Math.min( width, wide ? 240 : 135 );
		int left = (width - across) / 2;

		ColorBlock head = new ColorBlock( width, 20, 0xFF0A0A0A );
		add( head );
		for (HeroClass cls : HeroClass.values()){
			final int i = cls.ordinal();
			boolean warrior = cls == HeroClass.WARRIOR;
			heroes[i] = new Box( 18, 17, warrior ? GOLD : DARK, warrior ? FILLED : EMPTY ){
				@Override
				protected void onClick() {
					asked = 0;
					later = i;
					redraw();
				}
			};
			Image avatar = HeroSprite.avatar( cls, 1 );
			//the others come later
			if (!warrior) avatar.brightness( 0.25f );
			heroes[i].picture( avatar );
			add( heroes[i] );
			heroes[i].setRect( left + 2 + 19*i, 1, 18, 18 );
		}

		close = new IconButton( Icons.CLOSE.get() ){
			@Override
			protected void onClick() {
				close();
			}
		};
		add( close );
		close.setRect( left + across - 14, 3, 13, 13 );

		int level = Bank.classLevel( HeroClass.WARRIOR );
		int right = left + (wide ? 118 : across - 4);

		Image portrait = HeroSprite.avatar( HeroClass.WARRIOR, 1 );
		portrait.scale.set( 2 );
		portrait.x = left + 5;
		portrait.y = 22;
		add( portrait );

		text( Messages.titleCase( HeroClass.WARRIOR.title() ), 8, TITLE_COLOR, left + 34, 22, 0 );
		text( Messages.get( ClassLevel.class, "name" ) + " " + level, 6, 0xFFFFFF, left + 34, 33, 0 );
		int points = ClassLevel.left( HeroClass.WARRIOR );
		RenderedTextBlock free = text( points( points ), 6, 0x5ADC6E, 0, 33, 0 );
		free.setPos( right - free.width(), free.top() );
		PixelScene.align( free );

		float done = 1;
		String exp = Messages.get( this, "highest" );
		if (level < 30){
			int have = Bank.classExp[HeroClass.WARRIOR.ordinal()] - Bank.expFor( level );
			int need = Bank.expFor( level+1 ) - Bank.expFor( level );
			done = have / (float)need;
			exp = Messages.get( this, "exp", have, need );
		}
		block( left + 34, 41, right - left - 34, 4, DARK );
		block( left + 35, 42, (right - left - 36) * done, 2, 0xFFFF9933 );
		text( exp, 5, 0x969696, left + 34, 46, 0 );

		String[] stats = {"health", "armor", "melee"};
		float[] shares = {ClassLevel.health( level ), ClassLevel.armor( level ), ClassLevel.melee( level )};
		for (int i = 0; i < stats.length; i++){
			//beside the hero in landscape, under him in portrait
			int x = wide ? left + 126 + 38*i : left + 6 + 43*i;
			int y = wide ? 30 : 55;
			text( "+" + Messages.decimalFormat( "#.##", 100*shares[i] ) + "%", 6, 0xFFFFFF, x, y, 0 );
			text( Messages.get( this, stats[i] ), 5, 0x969696, x, y + 7, 0 );
		}

		int picks = ClassLevel.picks( HeroClass.WARRIOR );
		int foot = wide ? 30 : 42;
		int top = wide ? 54 : 70;
		int tall = wide ? Math.min( 76, height - top - foot - 4 ) : Math.min( 70, (height - top - foot - 4) / 2 );
		int panel = wide ? (across - 5) / 2 : across - 4;
		int show = asked;
		for (int road = ClassLevel.CHARGE; road <= ClassLevel.SEAL; road++){
			int x = left + 2 + (wide ? road*(panel + 1) : 0);
			int y = top + (wide ? 0 : road*(tall + 1));

			NinePatch bg = Chrome.get( Chrome.Type.WINDOW );
			bg.x = x;
			bg.y = y;
			bg.size( panel, tall );
			add( bg );

			Box icon = new Box( 18, 18, GOLD, EMPTY );
			icon.picture( road == ClassLevel.CHARGE ? new BuffIcon( BuffIndicator.ARMOR, true ) : new ItemSprite( ItemSpriteSheet.SEAL ) );
			add( icon );
			icon.setRect( x + 5, y + 5, 18, 18 );

			text( ClassLevel.name( road ), 7, TITLE_COLOR, x + 26, y + 5, 0 );
			RenderedTextBlock kind = text( Messages.get( this, road == ClassLevel.CHARGE ? "once_room" : "start_item" ),
					5, 0x969696, 0, y + 6, 0 );
			kind.setPos( x + panel - 6 - kind.width(), kind.top() );
			PixelScene.align( kind );
			int rank = ClassLevel.rank( picks, road );
			String desc = road == ClassLevel.CHARGE ? Messages.get( this, "charge", ShieldCharge.range( picks ) )
					: rank == 0 ? Messages.get( this, "seal" ) : Messages.get( this, "seal_more", rank );
			text( desc, 5, 0xE1E1E1, x + 26, y + 14, panel - 32 );

			//three ranks in a row, then one of two
			int fork = y + tall - 27;
			boolean chosen = ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 );
			for (int step = 1; step <= 3; step++){
				if (step > 1) block( x + 2 + 15*(step-1), fork + 10, 5, 1, rank >= step ? GOLD : DARK );
			}
			block( x + 47, fork + 10, 4, 1, chosen ? GOLD : DARK );
			block( x + 51, fork + 5, 1, 13, DARK );
			block( x + 51, fork + 5, 3, 1, DARK );
			block( x + 51, fork + 17, 3, 1, DARK );
			for (int step = 1; step <= 5; step++){
				final int which = road*8 + step;
				boolean has = ClassLevel.has( picks, road, step );
				int rim = has ? GOLD : ClassLevel.canBuy( HeroClass.WARRIOR, road, step ) && step <= 3 ? 0xFFD7D7CD : DARK;
				Box box = new Box( step <= 3 ? 11 : panel - 60, step <= 3 ? 11 : 10, rim, has ? FILLED : EMPTY ){
					@Override
					protected void onClick() {
						asked = which;
						later = 0;
						redraw();
					}
				};
				box.label( step <= 3 ? Integer.toString( step ) : ClassLevel.name( road, step ), has ? 0xFFFFFF : 0x969696 );
				add( box );
				//the squares can be tapped a bit around
				if (step <= 3)  box.setRect( x + 4 + 15*(step-1), fork, 15, 22 );
				else            box.setRect( x + 54, fork + 12*(step-4), panel - 60, 10 );
				steps[road][step-1] = box;

				//nothing asked yet, so the next one is offered, one you can pay for first
				int next = rank < 3 ? rank + 1 : chosen ? 0 : 4;
				if (asked == 0 && step == next && (show == 0
						|| (ClassLevel.canBuy( HeroClass.WARRIOR, road, step ) && !ClassLevel.canBuy( HeroClass.WARRIOR, show/8, show%8 )))){
					show = which;
				}
			}
		}
		//a white edge on the one the button is about
		if (show != 0 && later == 0) steps[show/8][(show%8)-1].mark();

		final int road = show/8, step = show%8;
		String line;
		boolean can = false;
		if (later != 0){
			line = Messages.get( this, "later", Messages.titleCase( HeroClass.values()[later].title() ) );
		} else if (show == 0){
			line = Messages.get( this, "all" );
		} else {
			line = ClassLevel.name( road, step ) + ": " + ClassLevel.desc( road, step ) + "\n";
			can = true;
			if (ClassLevel.has( picks, road, step )){
				boolean more = step < 3 ? ClassLevel.has( picks, road, step+1 )
						: step == 3 && (ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 ));
				line += Messages.get( this, more ? "back_more" : "back" );
			} else if (ClassLevel.canBuy( HeroClass.WARRIOR, road, step )){
				boolean swap = step > 3 && (ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 ));
				line += swap ? Messages.get( this, "swap" ) : Messages.get( this, "buy", points( ClassLevel.cost( step ) ) );
			} else {
				can = false;
				int before = Math.min( step - 1, 3 );
				if (before > 0 && !ClassLevel.has( picks, road, before )){
					line += Messages.get( this, "need_rank", before );
				} else {
					line += Messages.get( this, "poor", points( ClassLevel.cost( step ) ) );
				}
			}
		}

		action = new StyledButton( can ? Chrome.Type.RED_BUTTON : Chrome.Type.GREY_BUTTON_TR, line, 6 ){
			{
				text.align( RenderedTextBlock.CENTER_ALIGN );
			}
			@Override
			protected void layout() {
				super.layout();
				//the lines are centered in the width it wraps at
				text.setPos( x + (width - text.width())/2, text.top() );
				PixelScene.align( text );
			}
			@Override
			protected void onClick() {
				//the next offer sits where this one was, a double tap would undo or buy twice
				if (Game.timeTotal - changed < 0.4f) return;
				if (ClassLevel.has( ClassLevel.picks( HeroClass.WARRIOR ), road, step )){
					ClassLevel.takeBack( HeroClass.WARRIOR, road, step );
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
				} else {
					ClassLevel.buy( HeroClass.WARRIOR, road, step );
					Sample.INSTANCE.play( Assets.Sounds.MASTERY );
				}
				changed = Game.timeTotal;
				asked = 0;
				redraw();
			}
		};
		action.multiline = true;
		action.active = can;
		add( action );
		action.setRect( left + 2, top + (wide ? tall : 2*tall + 1) + 2, across - 4, foot );
	}

	private String points( int count ){
		return count == 1 ? Messages.get( this, "point" ) : Messages.get( this, "points", count );
	}

	private RenderedTextBlock text( String line, int size, int color, float x, float y, int across ){
		RenderedTextBlock text = PixelScene.renderTextBlock( line, size );
		if (across > 0) text.maxWidth( across );
		text.hardlight( color );
		text.setPos( x, y );
		PixelScene.align( text );
		add( text );
		return text;
	}

	private void block( float x, float y, float across, float tall, int color ){
		ColorBlock block = new ColorBlock( across, tall, color );
		block.x = x;
		block.y = y;
		add( block );
	}

	private void redraw(){
		//drawn again from the bank after every tap
		hide();
		GameScene.show( new WndClassLevel() );
	}

	private void close(){
		asked = later = 0;
		hide();
	}

	@Override
	public void onBackPressed() {
		close();
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		//it covers the whole screen
	}

	//a framed square or bar, its frame may be smaller than what you can tap
	private static class Box extends Button {

		private final float across, tall;
		private final ColorBlock edge, rim, fill;
		private Image picture;
		private RenderedTextBlock label;

		private Box( float across, float tall, int rimColor, int fillColor ){
			super();
			this.across = across;
			this.tall = tall;

			edge = new ColorBlock( 1, 1, 0xFFFFFFFF );
			edge.visible = false;
			add( edge );
			rim = new ColorBlock( 1, 1, rimColor );
			add( rim );
			fill = new ColorBlock( 1, 1, fillColor );
			add( fill );
		}

		private void picture( Image image ){
			picture = image;
			add( picture );
		}

		private void label( String text, int color ){
			label = PixelScene.renderTextBlock( text, 6 );
			label.hardlight( color );
			add( label );
		}

		private void mark(){
			edge.visible = true;
		}

		@Override
		protected void layout() {
			super.layout();

			float left = x + (width - across)/2;
			float top = y + (height - tall)/2;
			edge.x = left - 1;
			edge.y = top - 1;
			edge.size( across + 2, tall + 2 );
			rim.x = left;
			rim.y = top;
			rim.size( across, tall );
			fill.x = left + 1;
			fill.y = top + 1;
			fill.size( across - 2, tall - 2 );

			if (picture != null){
				picture.x = left + (across - picture.width())/2;
				picture.y = top + (tall - picture.height())/2;
				PixelScene.align( picture );
			}
			if (label != null){
				label.setPos( left + (across - label.width())/2, top + (tall - label.height())/2 );
				PixelScene.align( label );
			}
		}
	}
}
