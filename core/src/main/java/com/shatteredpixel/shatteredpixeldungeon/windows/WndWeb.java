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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShoreKeeper;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Web;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.WebView;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashSet;

//Ivar's talent web, over the whole screen
public class WndWeb extends Window {

	//the open card and the search, both live through a resize
	private static int picked = -1;
	private static String word = "";

	//the edge of the frame around the web
	private static final int SIDE = 5;

	private final HeroClass cls;
	private final WebView view;

	private final RenderedTextBlock points, obols;
	private final Image coin;
	private final StyledButton buyPoint;
	private final StyledButton fit, search, totals;
	private StyledButton chip;
	private Card card;
	private Window popup;
	//when something was last bought or taken back
	private float changed;
	private float pointBought;

	//where the card is: at the bottom or the right, else at the top or the left
	private boolean far = true;
	private final float headHeight;

	private int heldX, heldY;

	public WndWeb() {
		super( 0, 0, Chrome.get( Chrome.Type.BLANK ) );
		full = true;

		cls = Dungeon.hero.heroClass;

		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_BLK );
		resize( (int)((Game.width - insets.left - insets.right) / camera.zoom),
				(int)((Game.height - insets.top - insets.bottom) / camera.zoom) );

		ColorBlock shade = new ColorBlock( PixelScene.uiCamera.width, PixelScene.uiCamera.height, 0xFF000000 );
		shade.camera = PixelScene.uiCamera;
		add( shade );

		boolean wide = PixelScene.landscape();
		headHeight = wide ? 21 : 36;

		//the frame of any other window, as big as the screen
		NinePatch frame = Chrome.get( Chrome.Type.WINDOW );
		frame.size( width, height );
		add( frame );

		view = new WebView( cls ){
			@Override
			protected void onTap( int id ) {
				pick( id );
			}

			@Override
			protected boolean covered() {
				return popup != null && popup.parent != null;
			}
		};
		add( view );
		view.setRect( SIDE, headHeight, width - 2*SIDE, height - headHeight - SIDE );

		//Ivar himself, a tap on him closes it again
		IconButton ivar = new IconButton( new ShoreKeeper.IvarSprite() ){
			@Override
			protected void onClick() {
				WndWeb.this.hide();
			}
		};
		add( ivar );
		ivar.setRect( SIDE, 4, 17, 15 );

		RenderedTextBlock name = PixelScene.renderTextBlock( Messages.titleCase( cls.title() ), wide ? 7 : 9 );
		name.hardlight( TITLE_COLOR );
		name.setPos( ivar.right() + 1, 4 + (15 - name.height()) / 2 );
		PixelScene.align( name );
		add( name );

		IconButton close = new IconButton( Icons.CLOSE.get() ){
			@Override
			protected void onClick() {
				WndWeb.this.hide();
			}
		};
		add( close );
		close.setRect( width - SIDE - 14, 5, 13, 13 );

		points = PixelScene.renderTextBlock( 6 );
		add( points );
		coin = new Image( Assets.Interfaces.ICONS, 160, 88, 7, 7 );
		add( coin );
		obols = PixelScene.renderTextBlock( 6 );
		obols.hardlight( TITLE_COLOR );
		add( obols );

		buyPoint = new StyledButton( Chrome.Type.GREY_BUTTON_TR, "", 6 ){
			@Override
			protected void onClick() {
				//obols dont come back, so a double tap buys only one
				if (Game.timeTotal - pointBought < 0.4f || !Web.buyPoint()) return;
				pointBought = Game.timeTotal;
				Sample.INSTANCE.play( Assets.Sounds.GOLD );
				refresh();
			}
		};
		buyPoint.icon( new Image( Assets.Interfaces.ICONS, 160, 88, 7, 7 ) );
		add( buyPoint );

		fit = tool( Icons.TARGET.get(), new Runnable() {
			@Override
			public void run() {
				view.fit();
			}
		} );
		search = tool( Icons.MAGNIFY.get(), new Runnable() {
			@Override
			public void run() {
				search();
			}
		} );
		totals = tool( Icons.STATS.get(), new Runnable() {
			@Override
			public void run() {
				GameScene.show( popup = new Totals( cls ){
					@Override
					protected void onTakeBack() {
						refresh();
					}
				} );
			}
		} );

		refresh();
		if (picked != -1) uncover();
	}

	private StyledButton tool( Image icon, Runnable what ){
		StyledButton button = new StyledButton( Chrome.Type.GREY_BUTTON_TR, "" ){
			@Override
			protected void onClick() {
				what.run();
			}
		};
		icon.scale.set( Math.min( 1, 12f / icon.width ) );
		button.icon( icon );
		add( button );
		return button;
	}

	private void search(){
		GameScene.show( popup = new WndTextInput( Messages.get( this, "search" ), Messages.get( this, "search_body" ),
				word, 20, false, Messages.get( this, "search_find" ), Messages.get( this, "search_clear" ) ){
			@Override
			public void onSelect( boolean positive, String text ) {
				find( positive ? text : "" );
			}
		} );
	}

	//lights up every talent with the word, seen best with all of it on screen
	public void find( String text ){
		word = text.trim();
		picked = -1;
		refresh();
		if (!word.isEmpty()) view.fit();
	}

	//why a talent can't be bought or taken back, null if it can
	public static String why( HeroClass cls, int id ){
		if (Web.kind[id] == Web.START) return null;
		if (Web.asleep( id )) return Messages.get( Web.class, "asleep" );
		if (Web.opens[id] > 0) return Messages.get( WndWeb.class, "tide", Web.opens[id] );
		if (Web.owned( cls ).contains( id )){
			return Web.canRefund( cls, id ) ? null : Messages.get( WndWeb.class, "hung" );
		}

		//no road at all means its own region is full, or one on the way there
		ArrayList<Integer> road = Web.path( cls, id );
		int[] spent = new int[7];
		for (int i = 0; i < spent.length; i++) spent[i] = Web.spent( cls, i );
		int[] after = spent.clone();
		if (road.isEmpty()) after[Web.region[id]] += Web.kind[id];
		for (int step : road) after[Web.region[step]] += Web.kind[step];
		for (int i = 0; i < after.length; i++){
			if (after[i] > Web.LIMIT){
				return Messages.get( WndWeb.class, "full", Messages.get( Web.class, "region_" + i ), spent[i], Web.LIMIT );
			}
		}
		if (road.isEmpty()) return Messages.get( WndWeb.class, "blocked" );

		int left = Web.left( cls );
		return WebView.price( road ) > left ? Messages.get( WndWeb.class, "no_points", left ) : null;
	}

	//opens the card of a talent, -1 to close it
	public void pick( int id ){
		picked = id;
		if (id != -1){
			//on the side the talent isn't
			far = PixelScene.landscape() ? view.screenX( id ) <= width/2f
					: view.screenY( id ) <= headHeight + (height - headHeight)/2;
		}
		refresh();
		if (id != -1) uncover();
	}

	//moves the web out from under the card, if the talent is there
	private void uncover(){
		if (!hidden( card )) return;
		float half = view.screenHalf( picked );
		if (PixelScene.landscape()){
			view.pan( far ? view.screenX( picked ) + half - card.left() + 2 : view.screenX( picked ) - half - card.right() - 2, 0 );
		} else {
			view.pan( 0, far ? view.screenY( picked ) + half - card.top() + 2 : view.screenY( picked ) - half - card.bottom() - 2 );
		}
	}

	private boolean hidden( Component over ){
		return view.covers( picked, over.left(), over.top(), over.width(), over.height() );
	}

	//everything which changes with a tap
	private void refresh(){
		HashSet<Integer> owned = Web.owned( cls );
		ArrayList<Integer> road = picked == -1 || owned.contains( picked ) ? new ArrayList<Integer>() : Web.path( cls, picked );
		boolean[] found = word.isEmpty() ? null : WebView.matches( word );

		boolean wide = PixelScene.landscape();
		points.text( Messages.get( this, "points", Web.left( cls ) ) );
		obols.text( Integer.toString( Bank.obols ) );
		int price = Web.price();
		buyPoint.visible = buyPoint.active = price > 0;
		buyPoint.text( Messages.get( this, "buy_point", price ) );
		buyPoint.enable( price > 0 && Bank.obols >= price );

		float row = wide ? 12 : 27;
		float across = Math.max( 46, buyPoint.reqWidth() + 6 );
		buyPoint.setRect( width - SIDE - across - (wide ? 17 : 1), row - 7, across, 14 );
		float left = wide ? buyPoint.left() - 4 - obols.width() - 9 - points.width() - 8 : SIDE + 2;
		points.setPos( left, row - points.height()/2 );
		PixelScene.align( points );
		coin.x = wide ? points.right() + 8 : buyPoint.left() - 4 - obols.width() - 9;
		coin.y = row - 3.5f;
		PixelScene.align( coin );
		obols.setPos( coin.x + 9, row - obols.height()/2 );
		PixelScene.align( obols );

		view.show( picked, road, found );

		if (chip != null){
			chip.destroy();
			remove( chip );
			chip = null;
		}
		if (found != null){
			int count = 0;
			for (boolean b : found) if (b) count++;
			chip = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( this, "found", word, count ), 6 ){
				@Override
				protected void onClick() {
					find( "" );
				}
			};
			chip.icon( Icons.CLOSE.get() );
			chip.icon().scale.set( 7f / 11 );
			add( chip );
		}

		if (card != null){
			card.destroy();
			remove( card );
			card = null;
		}
		if (picked != -1){
			card = new Card( picked, road );
			add( card );
		}
		place();
	}

	//the card where it belongs, and the tools and the little map out of its way
	private void place(){
		boolean wide = PixelScene.landscape();
		if (card != null){
			float across = wide ? 104 : Math.min( 150, width - 2*SIDE - 2 );
			card.setRect( 0, 0, across, 0 );
			float left = wide ? (far ? width - SIDE - across - 1 : SIDE + 1) : (width - across) / 2;
			float top = wide || far ? height - SIDE - card.height() - 1 : headHeight + 2;
			card.setRect( (int)left, (int)top, across, card.height() );
		}

		//in portrait the tools keep away from the card, in landscape they sit over it
		boolean low = card != null && !wide && !far;
		boolean rightSide = card != null && wide && far;

		float at = rightSide ? width - SIDE - 3*19 : SIDE + 1;
		float top = low ? height - SIDE - 19 : headHeight + 2;
		for (StyledButton button : new StyledButton[]{fit, search, totals}){
			button.setRect( at, top, 18, 18 );
			at += 19;
		}
		if (chip != null){
			float across = chip.reqWidth() + 8;
			//with no card it sits at the bottom, clear of the region names
			chip.setRect( rightSide ? width - SIDE - across - 1 : SIDE + 1,
					card == null ? height - SIDE - 16 : low ? top - 17 : top + 20, across, 15 );
		}

		float map = view.minimapSize();
		view.minimap( rightSide ? SIDE + 1 : width - SIDE - map - 1, low ? height - SIDE - map - 1 : headHeight + 2 );
	}

	@Override
	public void update() {
		super.update();

		float moveX = heldX, moveY = heldY;
		PointF stick = ControllerHandler.leftStickPosition;
		if (Math.abs( stick.x ) > 0.2f) moveX = stick.x;
		if (Math.abs( stick.y ) > 0.2f) moveY = stick.y;
		if (popup != null && popup.parent != null) moveX = moveY = heldX = heldY = 0;
		if (moveX != 0 || moveY != 0){
			view.pan( moveX * 150 * Game.elapsed, moveY * 150 * Game.elapsed );
		}

		//dragged under the card, so it goes to the other side if that one is clear
		if (card != null && hidden( card )){
			far = !far;
			place();
			if (hidden( card )){
				far = !far;
				place();
			}
		}
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
		GameAction action = KeyBindings.getActionForKey( event );
		int x = action == SPDAction.W || action == SPDAction.NW || action == SPDAction.SW ? -1
				: action == SPDAction.E || action == SPDAction.NE || action == SPDAction.SE ? 1 : 0;
		int y = action == SPDAction.N || action == SPDAction.NW || action == SPDAction.NE ? -1
				: action == SPDAction.S || action == SPDAction.SW || action == SPDAction.SE ? 1 : 0;
		if (x != 0) heldX = event.pressed ? x : 0;
		if (y != 0) heldY = event.pressed ? y : 0;
		if (!event.pressed){
			if (action == SPDAction.ZOOM_IN)  view.zoom( 1.25f );
			if (action == SPDAction.ZOOM_OUT) view.zoom( 0.8f );
		}
		return super.onSignal( event );
	}

	@Override
	public void onBackPressed() {
		//the card first
		if (picked != -1) pick( -1 );
		else hide();
	}

	@Override
	public void hide() {
		picked = -1;
		word = "";
		super.hide();
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		//it covers the whole screen
	}

	//one talent: what it does, what it costs and why it can't be had
	private class Card extends Component {

		private static final int PAD = 5;

		private final NinePatch bg;
		private final PointerArea catcher;
		private final Image picture;
		private final RenderedTextBlock name, kind, desc;
		private RenderedTextBlock road, why;
		private StyledButton button;

		private Card( int id, ArrayList<Integer> way ){
			super();

			bg = Chrome.get( Chrome.Type.WINDOW );
			add( bg );
			//a tap on the card isnt a tap on the web under it
			catcher = new PointerArea( 0, 0, 0, 0 );
			add( catcher );

			picture = view.picture( id );
			add( picture );

			boolean start = Web.kind[id] == Web.START;
			boolean owned = Web.owned( cls ).contains( id ) || id == Web.start( cls );
			String region = Messages.get( Web.class, "region_" + Web.region[id] );

			name = PixelScene.renderTextBlock( Web.name( id ), 7 );
			name.hardlight( TITLE_COLOR );
			add( name );
			kind = PixelScene.renderTextBlock( start ? Messages.get( WndWeb.class, "start" )
					: Messages.get( WndWeb.class, "kind_" + Web.kind[id], region ), 5 );
			kind.hardlight( 0x999999 );
			add( kind );
			desc = PixelScene.renderTextBlock( start && id != Web.start( cls )
					? Messages.get( WndWeb.class, "start_other", Messages.get( HeroClass.class, Web.key[id] ) )
					: Web.desc( id ), 6 );
			add( desc );

			String line = "";
			if (!owned && way.size() > 1) line = Messages.get( WndWeb.class, "road", way.size(), WebView.price( way ) );
			if (Web.stat[id].equals( "ally" )){
				line += (line.isEmpty() ? "" : "\n") + Messages.get( Web.class, "needs_ally" );
			}
			if (!line.isEmpty()){
				road = PixelScene.renderTextBlock( line, 6 );
				road.hardlight( 0x7FE0FF );
				add( road );
			}

			String no = why( cls, id );
			if (no != null){
				why = PixelScene.renderTextBlock( no, 6 );
				why.hardlight( 0xFF7766 );
				add( why );
			}

			//closed ones have no button, the line above says why
			if (start || Web.asleep( id ) || Web.opens[id] > 0) return;
			String label = owned ? Messages.get( WndWeb.class, "refund" )
					: way.size() > 1 ? Messages.get( WndWeb.class, "buy_road", WebView.price( way ) )
					: Messages.get( WndWeb.class, "buy" );
			button = new RedButton( label, 7 ){
				@Override
				protected void onClick() {
					//the new button is where the last one was, a double tap would undo it
					if (Game.timeTotal - changed < 0.4f) return;
					if (owned ? !Web.refund( cls, id ) : !Web.buy( cls, id )) return;
					changed = Game.timeTotal;
					Sample.INSTANCE.play( owned ? Assets.Sounds.CLICK : Assets.Sounds.MASTERY );
					refresh();
				}
			};
			button.enable( no == null );
			add( button );
		}

		@Override
		protected void layout() {
			bg.x = catcher.x = x;
			bg.y = catcher.y = y;

			float inner = width - 2*PAD;
			picture.x = x + PAD + (16 - picture.width()) / 2;
			picture.y = y + PAD + (16 - picture.height()) / 2;
			PixelScene.align( picture );

			name.maxWidth( (int)inner - 19 );
			name.setPos( x + PAD + 19, y + PAD );
			PixelScene.align( name );
			kind.maxWidth( (int)inner - 19 );
			kind.setPos( name.left(), name.bottom() + 2 );
			PixelScene.align( kind );

			float at = Math.max( kind.bottom(), y + PAD + 16 ) + 3;
			for (RenderedTextBlock text : new RenderedTextBlock[]{desc, road, why}){
				if (text == null) continue;
				text.maxWidth( (int)inner );
				text.setPos( x + PAD, at );
				PixelScene.align( text );
				at = text.bottom() + 3;
			}
			if (button != null){
				button.setRect( x + PAD, at, inner, 16 );
				at = button.bottom() + 3;
			}

			height = at - y + PAD - 3;
			bg.size( width, height );
			catcher.width = width;
			catcher.height = height;
		}
	}

	//what all the owned talents add up to, and how far each may go
	private static class Totals extends Window {

		private static final String[] STATS = {"health", "armor", "melee", "ranged", "wand", "element", "surprise",
				"speed", "accuracy", "evasion", "gold", "charge", "healing", "ally"};
		private static final String[] LIMITS = {"health", "armor", "damage", "damage", "damage", "damage", "damage",
				"speed", "none", "none", "none", "none", "healing", "none"};

		private Totals( HeroClass cls ){
			super();

			boolean wide = PixelScene.landscape();
			int width = wide ? 224 : 122;
			int column = wide ? 112 : 122;

			RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( WndWeb.class, "totals" ), 9 );
			title.hardlight( TITLE_COLOR );
			title.setPos( (width - title.width()) / 2, 0 );
			PixelScene.align( title );
			add( title );
			float top = title.bottom() + 3;

			RenderedTextBlock limit = line( Messages.get( WndWeb.class, "regions", Web.LIMIT ), 0, top, 0x999999 );
			top = limit.bottom() + 2;
			int across = wide ? 6 : 3;
			for (int i = 0; i < 6; i++){
				line( Messages.get( Web.class, "region_" + i ) + " " + Web.spent( cls, i ),
						(i % across) * width / across, top + (i / across) * 8, WebView.COLORS[i] );
			}
			top += 8*(6 / across) + 4;

			int rows = wide ? (STATS.length + 1) / 2 : STATS.length;
			for (int i = 0; i < STATS.length; i++){
				float left = (i / rows) * column;
				float y = top + (i % rows) * 8;
				float sum = Web.sum( cls, STATS[i] );
				line( Messages.get( Web.class, STATS[i] + ".name" ), left, y, sum > 0 ? 0xFFFFFF : 0x777777 );
				String value = "+" + Messages.decimalFormat( "#.##", sum ) + (STATS[i].equals( "health" ) ? "" : "%");
				RenderedTextBlock number = line( value, left, y, sum > 0 ? 0x66DD77 : 0x777777 );
				number.setPos( left + 66 - number.width(), y );
				PixelScene.align( number );
				RenderedTextBlock most = PixelScene.renderTextBlock( Messages.get( WndWeb.class, "limit_" + LIMITS[i] ), 5 );
				most.hardlight( 0x999999 );
				most.setPos( left + 69, y + 1 );
				PixelScene.align( most );
				add( most );
			}
			top += rows * 8 + 3;

			RenderedTextBlock note = PixelScene.renderTextBlock( Messages.get( WndWeb.class, "limit_note" ), 5 );
			note.maxWidth( width );
			note.hardlight( 0x999999 );
			note.setPos( 0, top );
			add( note );

			RedButton all = new RedButton( Messages.get( WndWeb.class, "refund_all" ), 7 ){
				@Override
				protected void onClick() {
					Web.refundAll( cls );
					Totals.this.hide();
					onTakeBack();
				}
			};
			all.enable( Web.spent( cls ) > 0 );
			all.setRect( 0, note.bottom() + 3, width, 16 );
			add( all );

			resize( width, (int)Math.ceil( all.bottom() ) );
		}

		private RenderedTextBlock line( String text, float x, float y, int color ){
			RenderedTextBlock block = PixelScene.renderTextBlock( text, 6 );
			block.hardlight( color );
			block.setPos( x, y );
			PixelScene.align( block );
			add( block );
			return block;
		}

		protected void onTakeBack(){
		}
	}
}
