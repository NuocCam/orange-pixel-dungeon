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
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;

//Kiana's window, over the whole screen. What your class level gives and where its ability points are
public class WndClassLevel extends Window {

	private static final int GOLD	= 0xFFFFC43C;
	private static final int DARK	= 0xFF34383A;
	private static final int EMPTY	= 0xFF1C1F21;
	private static final int FILLED	= 0xFF463210;
	//shield charge and broken seal, each with a darker one for what isnt bought
	private static final int[] ROAD		= {0xFF5A8FC8, 0xFFC8483C};
	private static final int[] FAINT	= {0xFF2B445E, 0xFF5C2620};
	private static final int PANEL		= 0xFF181A1D;

	//the step asked about as road*8 + step, and a hero which isnt there yet. Both live through a resize
	private static int asked, later;
	//when something was last bought or taken back
	private static float changed;

	private final Box[] heroes = new Box[HeroClass.values().length];
	private final Box[][] steps = new Box[2][5];
	private final IconButton close;
	private final StyledButton action;
	private final RenderedTextBlock said;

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
		close.setRect( left + across - 15, 2, 14, 14 );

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
		//portrait is short, so the numbers sit closer there
		int bar = wide ? 41 : 38;
		block( left + 34, bar, right - left - 34, 4, DARK );
		block( left + 35, bar+1, (right - left - 36) * done, 2, 0xFFFF9933 );
		RenderedTextBlock expText = text( exp, 5, 0xC0C0C0, left + 34, 46, 0 );
		if (!wide){
			expText.setPos( right - expText.width(), 23 );
			PixelScene.align( expText );
		}

		String[] stats = {"health", "armor", "melee"};
		float[] shares = {ClassLevel.health( level ), ClassLevel.armor( level ), ClassLevel.melee( level )};
		for (int i = 0; i < stats.length; i++){
			//beside the hero in landscape, under the bar in portrait
			int x = wide ? left + 126 + 38*i : left + 34 + 34*i;
			int y = wide ? 30 : 43;
			text( "+" + Messages.decimalFormat( "#.##", 100*shares[i] ) + "%", 6, 0xFFFFFF, x, y, 0 );
			text( Messages.get( this, stats[i] ), 5, 0xC0C0C0, x, y + 7, 0 );
		}

		int picks = ClassLevel.picks( HeroClass.WARRIOR );
		int top = wide ? 54 : 56;
		//taller screens get taller cells
		int grow = Math.max( 0, Math.min( 4, (height - (wide ? 160 : 225)) / 8 ) );
		int cell = 14 + grow;
		int tall = 65 + 2*grow;
		int panel = wide ? (across - 5) / 2 : across - 4;
		int show = asked;
		for (int road = ClassLevel.CHARGE; road <= ClassLevel.SEAL; road++){
			int x = left + 2 + (wide ? road*(panel + 1) : 0);
			int y = top + (wide ? 0 : road*(tall + 1));

			block( x, y, panel, tall, FAINT[road] );
			block( x + 1, y + 1, panel - 2, tall - 2, PANEL );
			block( x + 1, y + 1, panel - 2, 10, ROAD[road] );

			text( ClassLevel.name( road ), 8, 0xFFFFFF, x + 4, y + 1.5f, 0 );
			RenderedTextBlock kind = text( Messages.get( this, road == ClassLevel.CHARGE ? "once_room" : "start_item" ),
					6, 0xFFFFFF, 0, y + 3, 0 );
			kind.setPos( x + panel - 4 - kind.width(), kind.top() );
			PixelScene.align( kind );

			Image icon = road == ClassLevel.CHARGE ? new BuffIcon( BuffIndicator.ARMOR, true ) : new ItemSprite( ItemSpriteSheet.SEAL );
			icon.x = x + 3 + (16 - icon.width())/2;
			icon.y = y + 11 + (16 - icon.height())/2;
			PixelScene.align( icon );
			add( icon );
			int rank = ClassLevel.rank( picks, road );
			String desc = road == ClassLevel.CHARGE ? Messages.get( this, "charge", ShieldCharge.range( picks ) )
					: rank == 0 ? Messages.get( this, "seal" ) : Messages.get( this, "seal_more", rank );
			text( desc, 6, 0xFFFFFF, x + 21, y + 12.5f, panel - 24 );

			//three ranks in a row, then one of two
			int ranks = y + 28;
			int fork = ranks + cell + 8;
			boolean chosen = ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 );
			int three = (panel - 6 - 2*4) / 3;
			int two = (panel - 6 - 3) / 2;
			for (int step = 2; step <= 3; step++){
				block( x + 3 + (step-1)*(three + 4) - 4, ranks + cell/2 - 1, 4, 2, rank >= step ? ROAD[road] : FAINT[road] );
			}
			RenderedTextBlock one = text( Messages.get( this, "choose" ), 6, 0xD0D0D0, 0, ranks + cell + 1, 0 );
			one.setPos( x + (panel - one.width())/2, one.top() );
			PixelScene.align( one );
			block( x + 3, one.top() + one.height()/2, one.left() - x - 6, 1, FAINT[road] );
			block( one.right() + 3, one.top() + one.height()/2, x + panel - 6 - one.right(), 1, FAINT[road] );

			for (int step = 1; step <= 5; step++){
				final int which = road*8 + step;
				boolean has = ClassLevel.has( picks, road, step );
				boolean can = ClassLevel.canBuy( HeroClass.WARRIOR, road, step );
				boolean open = step <= 3 ? step == rank + 1 : rank == 3;
				float size = step <= 3 ? three : two;
				//filled is owned, green can be bought now, pale needs points, a lock needs a rank first
				int rim = has ? ROAD[road] : can ? 0xFF5ADC6E : open ? 0xFF8C9088 : 0xFF2C3033;
				Box box = new Box( size, cell, rim, has ? ROAD[road] : open ? 0xFF25292C : 0xFF101113 ){
					@Override
					protected void onClick() {
						asked = which;
						later = 0;
						redraw();
					}
				};
				box.label( step <= 3 ? Messages.get( this, "short_" + road + "_" + step ) : ClassLevel.name( road, step ),
						has || can ? 0xFFFFFF : open ? 0xD0D0D0 : 0x707070 );
				if (has)        box.tick();
				else if (!open) box.lock();
				add( box );
				if (step <= 3)  box.setRect( x + 3 + (step-1)*(three + 4), ranks, three, cell );
				else            box.setRect( x + 3 + (step-4)*(two + 3), fork, two, cell );
				steps[road][step-1] = box;

				//nothing asked yet, so the next one is offered, one you can pay for first
				int next = rank < 3 ? rank + 1 : chosen ? 0 : 4;
				if (asked == 0 && step == next && (show == 0
						|| (can && !ClassLevel.canBuy( HeroClass.WARRIOR, show/8, show%8 )))){
					show = which;
				}
			}
		}
		//a white edge on the one the button is about
		if (show != 0 && later == 0) steps[show/8][(show%8)-1].mark();

		final int road = show/8, step = show%8;
		boolean about = later == 0 && show != 0;
		String label = "", missing = null;
		if (about){
			if (ClassLevel.has( picks, road, step )){
				boolean more = step < 3 ? ClassLevel.has( picks, road, step+1 )
						: step == 3 && (ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 ));
				label = Messages.get( this, more ? "back_more" : "back" );
			} else if (ClassLevel.canBuy( HeroClass.WARRIOR, road, step )){
				boolean swap = step > 3 && (ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 ));
				label = swap ? Messages.get( this, "swap" ) : Messages.get( this, "buy", points( ClassLevel.cost( step ) ) );
			} else {
				int before = Math.min( step - 1, 3 );
				missing = before > 0 && !ClassLevel.has( picks, road, before )
						? Messages.get( this, "need_rank", before )
						: Messages.get( this, "poor", points( ClassLevel.cost( step ) ) );
			}
		}

		//what the step asked about does, and the one button
		int low = top + (wide ? tall : 2*tall + 1) + 1;
		ColorBlock frame = block( left + 2, low, across - 4, 1, about ? ROAD[road] : DARK );
		ColorBlock back = block( left + 3, low + 1, across - 6, 1, PANEL );

		float taken = 0;
		if (about){
			RenderedTextBlock name = text( ClassLevel.name( road, step ), 8, ROAD[road] & 0xFFFFFF, left + 6, low + 4, 0 );
			taken = name.width();
		}
		said = text( about ? ClassLevel.desc( road, step )
					: later != 0 ? Messages.get( this, "later", Messages.titleCase( HeroClass.values()[later].title() ) )
					: Messages.get( this, "all" ),
				6, 0xFFFFFF, left + 6, low + (about ? 16.5f : 4), across - 12 );
		if (missing != null){
			RenderedTextBlock need = text( missing, 6, 0xFFB454, 0, low + 5, (int)(across - taken - 16) );
			need.setPos( left + across - 6 - need.width(), need.top() );
			PixelScene.align( need );
		}
		float end = said.bottom() + 2;
		frame.size( across - 4, end - low );
		back.size( across - 6, end - low - 2 );

		action = new StyledButton( Chrome.Type.RED_BUTTON, label, 6 ){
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
		action.visible = action.active = !label.isEmpty();
		add( action );
		float button = Math.min( 90, across - taken - 16 );
		action.setRect( left + across - 4 - button, low + 1, button, 15 );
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

	private ColorBlock block( float x, float y, float across, float tall, int color ){
		ColorBlock block = new ColorBlock( across, tall, color );
		block.x = x;
		block.y = y;
		add( block );
		return block;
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

	//a framed square or bar, its frame may be smaller than what you can tap. A tick or a lock goes before its label
	private static class Box extends Button {

		private final float across, tall;
		private final ColorBlock edge, rim, fill;
		private Image picture, lock;
		private ColorBlock[] tick;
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

		private void tick(){
			tick = new ColorBlock[5];
			for (int i = 0; i < tick.length; i++){
				tick[i] = new ColorBlock( 1, 2, 0xFFFFFFFF );
				add( tick[i] );
			}
		}

		private void lock(){
			lock = new BuffIcon( BuffIndicator.LOCKED_FLOOR, false );
			lock.brightness( 0.6f );
			add( lock );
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
				float sign = tick != null ? 5 : lock != null ? lock.width() : 0;
				float from = left + (across - label.width() - (sign > 0 ? sign + 1 : 0))/2;
				if (tick != null){
					//down two, then up to the right
					for (int i = 0; i < tick.length; i++){
						tick[i].x = from + i;
						tick[i].y = top + tall/2 - 2 + (i < 2 ? i : 2 - i);
						PixelScene.align( tick[i] );
					}
				}
				if (lock != null){
					lock.x = from;
					lock.y = top + (tall - lock.height())/2;
					PixelScene.align( lock );
				}
				label.setPos( from + (sign > 0 ? sign + 1 : 0), top + (tall - label.height())/2 );
				PixelScene.align( label );
			}
		}
	}
}
