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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class WndAugmentPick extends Window {

	private static final int SPACE = 3;

	private final RoomTracker tracker;
	private int[] shown = new int[0];
	private final ArrayList<Card> cards = new ArrayList<>();

	private ScrollPane list;
	private Bar bar;

	//the icon of the taken card, on its way to your row, with whatever it brought along
	private final ArrayList<Image> flying = new ArrayList<>();
	private final ArrayList<Image> landing = new ArrayList<>();
	private PointF from;

	private float age = 0;
	private float flown = -1;

	public WndAugmentPick() {
		super( 0, 0, Chrome.get( Chrome.Type.BLANK ) );
		full = true;

		tracker = Buff.affect( Dungeon.hero, RoomTracker.class );
		//asking with nothing pending would roll the next offer too early
		if (tracker.pending > 0) shown = tracker.offer();

		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_BLK );
		resize( (int)((Game.width - insets.left - insets.right) / camera.zoom),
				(int)((Game.height - insets.top - insets.bottom) / camera.zoom) );

		ColorBlock shade = new ColorBlock( PixelScene.uiCamera.width, PixelScene.uiCamera.height, 0xFF0E0F12 );
		shade.camera = PixelScene.uiCamera;
		add( shade );

		//update() closes it
		if (shown.length == 0) return;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title", Dungeon.hero.lvl ), 9 );
		title.hardlight( TITLE_COLOR );
		add( title );
		RenderedTextBlock body = PixelScene.renderTextBlock(
				Messages.get( this, tracker.extraOffer() ? "extra" : "body" ), 6 );
		add( body );

		bar = new Bar();
		add( bar );
		bar.setRect( 0, 0, width, 0 );

		boolean wide = PixelScene.landscape();
		//a little is left at the side for the scroll bar
		int cardWidth = wide ? Math.min( 100, (width - 8 - SPACE*(shown.length-1)) / shown.length )
				: Math.min( 150, width - 8 );

		Component content = new Component();
		float header = title.height() + body.height() + 3;
		float most = height - header - bar.height() - 4;

		for (int i = 0; i < shown.length; i++){
			Card card = new Card( shown[i] );
			card.side = !wide;
			content.add( card );
			cards.add( card );
		}

		float tall = 0;
		if (wide){
			//icons go beside the names if the cards get too tall
			float upper = 0, lower = 0;
			for (int tries = 0; tries < 2; tries++){
				upper = lower = 0;
				for (Card card : cards){
					card.setRect( 0, 0, cardWidth, 0 );
					upper = Math.max( upper, card.upper );
					lower = Math.max( lower, card.lower );
				}
				if (upper + lower + 4 <= most) break;
				for (Card card : cards) card.side = true;
			}
			tall = upper + lower + 4;
			for (int i = 0; i < cards.size(); i++){
				//the sets line up across the cards
				cards.get( i ).least = lower;
				cards.get( i ).setRect( 2 + i*(cardWidth+SPACE), 2, cardWidth, upper + lower );
			}
		} else {
			for (Card card : cards){
				card.setRect( 2, tall + 2, cardWidth, 0 );
				tall = card.bottom() - 2 + SPACE;
			}
			tall += 4 - SPACE;
		}
		int across = wide ? cards.size()*(cardWidth+SPACE) - SPACE + 4 : cardWidth + 4;
		content.setSize( across, tall );

		//not worth a scroll bar for part of a pixel
		if (tall < most + 1) most = tall;
		float shownHeight = tall > most ? (int)most : tall;
		float top = Math.max( 1, (int)((height - header - shownHeight - bar.height() - 4) / 2) );
		title.setPos( (width - title.width()) / 2, top );
		PixelScene.align( title );
		body.setPos( (width - body.width()) / 2, title.bottom() + 1 );
		PixelScene.align( body );

		list = new ScrollPane( content ){
			@Override
			public void onClick( float x, float y ) {
				for (int i = 0; i < cards.size(); i++){
					if (cards.get( i ).inside( x, y )){
						take( i );
						return;
					}
				}
			}
		};
		add( list );
		int bars = tall > shownHeight ? 3 : 0;
		list.setRect( (width - across - bars) / 2, (int)(top + header), across + bars, shownHeight );

		bar.setPos( 0, list.bottom() + 2 );

		//they start face down
		for (Card card : cards) card.turn( 0 );
	}

	//after a won room, so the last enemy is seen to fall
	public WndAugmentPick( float wait ){
		this();
		delay = wait;
		age = -wait;
	}

	private boolean busy(){
		//not right away, it can open under a finger which was tapping the floor
		return age < 0.5f || flown >= 0;
	}

	private void take( int slot ){
		if (busy()) return;
		Card card = cards.get( slot );
		ArrayList<Class> had = new ArrayList<>();
		for (Owned icon : bar.owned) had.add( icon.augment.getClass() );
		if (!tracker.pick( shown, slot )) return;
		flown = 0;
		Sample.INSTANCE.play( Assets.Sounds.MASTERY );

		from = new PointF( list.left() + card.icon.x, list.top() + card.icon.y - list.content().camera.scroll.y );
		card.taken = true;

		//your row again, now with this one on it
		float top = bar.top();
		remove( bar );
		bar.destroy();
		bar = new Bar();
		add( bar );
		bar.setRect( 0, 0, width, 0 );
		//it grows down while there is room, then up over the cards
		bar.setPos( 0, Math.min( top, height - bar.height() ) );
		bar.back.visible = true;

		for (Owned icon : bar.owned){
			//the taken one, and anything new which came out of it
			if (icon.augment.getClass() != card.augment.getClass() && had.contains( icon.augment.getClass() )) continue;
			icon.image.visible = false;
			landing.add( icon.image );
			Image image = icon.augment.image();
			image.x = from.x;
			image.y = from.y;
			add( image );
			flying.add( image );
		}
	}

	@Override
	public void update() {
		super.update();

		if (shown.length == 0){
			hide();
			return;
		}

		age += Game.elapsed;
		if (flown < 0){
			for (int i = 0; i < cards.size(); i++) cards.get( i ).turn( (age - 0.1f*i) / 0.2f );
			return;
		}

		flown += Game.elapsed;
		float p = Math.min( 1, flown / 0.35f );
		//the taken one gets a white rim, the rest fade out
		for (Card card : cards){
			card.visible = card.face.visible = true;
			card.flash.alpha( 0 );
			card.halo.visible = false;
			card.glow.visible = card.taken;
			if (card.taken){
				card.glow.color( 0xFFFFFFFF );
				card.dim.alpha( p * 0.6f );
			} else {
				card.dim.alpha( Math.min( 0.92f, p * 2 ) );
			}
		}

		for (int i = 0; i < flying.size(); i++){
			Image image = flying.get( i ), place = landing.get( i );
			if (p < 1){
				//a small hop on the way
				float ease = p * (2 - p);
				image.x = PixelScene.align( from.x + (place.x - from.x) * ease );
				image.y = PixelScene.align( from.y + (place.y - from.y) * ease - (float)Math.sin( p*Math.PI ) * 10 );
			} else {
				image.visible = false;
				place.visible = true;
				place.brightness( 1 + Math.max( 0, 1.5f - (flown - 0.35f)*6 ) );
			}
		}

		if (flown > 0.7f){
			hide();
			if (tracker.pending > 0) GameScene.show( new WndAugmentPick() );
		}
	}

	@Override
	public void onBackPressed() {
		//a pick can be hidden, not closed
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		//it covers the whole screen
	}

	private static void popup( Image icon, String title, String text ){
		WndTitledMessage window = new WndTitledMessage( icon, title, text );
		//or it blends into the cards behind it
		ColorBlock shade = new ColorBlock( PixelScene.uiCamera.width, PixelScene.uiCamera.height, 0xAA000000 );
		shade.camera = PixelScene.uiCamera;
		window.addToBack( shade );
		ShatteredPixelDungeon.scene().addToFront( window );
	}

	private class Bar extends Component {

		private final ArrayList<Owned> owned = new ArrayList<>();
		private final ArrayList<Chip> chips = new ArrayList<>();
		private final StyledButton reroll;
		private final StyledButton away;
		//for when it grows over the cards
		private final ColorBlock back;

		private Bar(){
			back = new ColorBlock( 1, 1, 0xFF0E0F12 );
			back.visible = false;
			add( back );

			for (Augment augment : RoomTracker.augments( Dungeon.hero )){
				Owned icon = new Owned( augment );
				add( icon );
				owned.add( icon );
			}
			for (AugmentSet set : AugmentSet.values()){
				if (set.owned( Dungeon.hero ) > 0){
					Chip chip = new Chip( set );
					add( chip );
					chips.add( chip );
				}
			}

			reroll = new StyledButton( Chrome.Type.GREY_BUTTON_TR,
					Messages.get( WndAugmentPick.class, "reroll", tracker.rerolls ), 6 ){
				@Override
				protected void onClick() {
					if (busy() || tracker.rerolls <= 0) return;
					tracker.reroll();
					WndAugmentPick.this.hide();
					GameScene.show( new WndAugmentPick() );
				}
			};
			reroll.enable( tracker.rerolls > 0 );
			add( reroll );

			away = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( WndAugmentPick.class, "hide" ), 6 ){
				@Override
				protected void onClick() {
					if (busy()) return;
					tracker.hidden = true;
					WndAugmentPick.this.hide();
				}
			};
			add( away );
		}

		@Override
		protected void layout() {
			float at = y;
			//five sets dont fit on one line of a phone
			for (int from = 0; from < chips.size(); ){
				float across = chips.get( from ).width();
				int to = from + 1;
				while (to < chips.size() && across + 8 + chips.get( to ).width() <= width){
					across += 8 + chips.get( to++ ).width();
				}
				float left = x + (int)((width - across) / 2);
				for (; from < to; from++){
					chips.get( from ).setPos( left, at );
					left = chips.get( from ).right() + 8;
				}
				at += 10;
			}

			float first = reroll.reqWidth() + 6, second = Math.max( 20, away.reqWidth() + 6 );
			boolean wide = PixelScene.landscape();
			//ten in a row in landscape, two rows of five in portrait
			int row = wide ? 10 : 5;
			int rows = (owned.size() + row - 1) / row;
			float icons = owned.isEmpty() ? 0 : Math.min( row, owned.size() ) * 17 - 1;

			if (wide || owned.isEmpty()){
				float across = first + 2 + second + (owned.isEmpty() ? 0 : icons + 3);
				float left = x + (int)((width - across) / 2);
				float high = owned.isEmpty() ? 15 : 19;
				for (int i = 0; i < owned.size(); i++) owned.get( i ).setPos( left + i*17, at );
				if (!owned.isEmpty()) left += icons + 3;
				reroll.setRect( left, at + (int)((high - 15) / 2), first, 15 );
				away.setRect( reroll.right() + 2, reroll.top(), second, 15 );
				at += high;
			} else {
				float buttons = Math.max( first, second );
				float left = x + (int)((width - icons - 4 - buttons) / 2);
				float high = Math.max( 30, rows*20 - 1 );
				float top = at + (int)((high - rows*20 + 1) / 2);
				for (int i = 0; i < owned.size(); i++){
					owned.get( i ).setPos( left + (i%row)*17, top + (i/row)*20 );
				}
				top = at + (int)((high - 30) / 2);
				reroll.setRect( left + icons + 4, top, buttons, 14 );
				away.setRect( reroll.left(), reroll.bottom() + 2, buttons, 14 );
				at += high;
			}

			height = at - y;
			back.x = x;
			back.y = y - 1;
			back.size( width, height + 2 );
		}
	}

	private class Owned extends Button {

		private final Augment augment;
		private final Image image;
		private final ColorBlock[] marks;

		private Owned( Augment augment ){
			this.augment = augment;
			image = augment.image();
			add( image );
			marks = new ColorBlock[augment.most()];
			for (int i = 0; i < marks.length; i++){
				marks[i] = new ColorBlock( 4, 2, i < augment.rank ? 0xFFFF9933 : 0xFF3A3D40 );
				add( marks[i] );
			}
			setSize( 16, 19 );
		}

		@Override
		protected void layout() {
			super.layout();
			image.x = x;
			image.y = y;
			PixelScene.align( image );
			for (int i = 0; i < marks.length; i++){
				//centred under the icon, three fill it
				marks[i].x = image.x + 1 + i*5 + (3 - marks.length)*5/2;
				marks[i].y = image.y + 17;
			}
		}

		@Override
		protected void onClick() {
			if (busy()) return;
			String text = Messages.get( WndAugmentPick.class, "at_rank", augment.rank ) + "\n\n" + augment.desc( augment.rank );
			if (augment.costly()) text += "\n\n" + augment.cost( augment.rank );
			popup( augment.image(), augment.name(), text );
		}
	}

	private class Chip extends Button {

		private final AugmentSet set;
		private final RenderedTextBlock text;

		private Chip( AugmentSet set ){
			this.set = set;
			text = PixelScene.renderTextBlock( set.title() + " " + set.owned( Dungeon.hero ), 6 );
			text.hardlight( set.color );
			add( text );
			setSize( text.width(), 9 );
		}

		@Override
		protected void layout() {
			super.layout();
			text.setPos( x, y + 1 );
			PixelScene.align( text );
		}

		@Override
		protected void onClick() {
			if (busy()) return;
			String all = "";
			for (int step = 2; step <= 4; step++){
				String line = step + ": " + set.desc( step );
				if (set.has( Dungeon.hero, step )) line = "_" + line + "_";
				all += step == 2 ? line : "\n\n" + line;
			}
			Image icon = null;
			for (Augment augment : RoomTracker.augments( Dungeon.hero )){
				if (augment.set() == set) icon = augment.image();
			}
			popup( icon, set.title() + " " + set.owned( Dungeon.hero ), all );
		}
	}

	private static class Card extends Component {

		private final Augment augment;
		//the set step it would add, 0 for none
		private int step = 0;

		private final NinePatch bg;
		private final Frame edge;
		private final Frame glow;
		private final Frame halo;
		//everything on it, not there until it has flipped
		private final Group face = new Group();
		private final Image icon;
		//after is null and there are no boxes for one without a set
		private final RenderedTextBlock name, tier, badge, desc, set;
		private RenderedTextBlock after;
		private RenderedTextBlock cost;
		private final ColorBlock line, flash, dim;
		private final StepBox[] boxes;

		private boolean side;
		private boolean taken;
		//height of the part above the line and below it
		private float upper, lower, least;

		private Card( int index ){
			Hero hero = Dungeon.hero;
			Augment owned = (Augment) hero.buff( Augment.ALL[index] );
			augment = owned != null ? owned : (Augment) Reflection.newInstance( Augment.ALL[index] );
			int rank = owned != null ? owned.rank + 1 : 1;
			AugmentSet family = augment.set();
			int have = family == null ? 0 : family.owned( hero );
			if (owned == null && have >= 1 && have <= 3) step = have + 1;

			//pale, the orange style already has an orange edge on every card
			halo = new Frame( 0xFFFFF5B0 );
			add( halo );
			glow = new Frame( 0xFFFFF5B0 );
			add( glow );
			bg = Chrome.get( Chrome.Type.TOAST );
			add( bg );
			edge = new Frame( 0xFF000000 | Augment.TIER_COLORS[augment.tier()] );
			add( edge );
			add( face );

			icon = augment.image();
			face.add( icon );

			name = PixelScene.renderTextBlock( augment.name(), 7 );
			name.hardlight( Augment.TIER_COLORS[augment.tier()] );
			face.add( name );
			tier = PixelScene.renderTextBlock( Messages.get( Augment.class, "tier_" + augment.tier() ), 5 );
			tier.hardlight( Augment.TIER_COLORS[augment.tier()] );
			face.add( tier );
			badge = PixelScene.renderTextBlock( owned == null ? Messages.get( WndAugmentPick.class, "new" )
					: Messages.get( WndAugmentPick.class, "rank", owned.rank, rank ), 5 );
			badge.hardlight( 0x66DD77 );
			face.add( badge );

			desc = PixelScene.renderTextBlock( augment.desc( rank ), 6 );
			face.add( desc );
			if (augment.costly()){
				cost = PixelScene.renderTextBlock( augment.cost( rank ), 6 );
				cost.hardlight( 0xFF7766 );
				face.add( cost );
			}

			line = new ColorBlock( 1, 1, 0xFF5A5D55 );
			face.add( line );
			set = PixelScene.renderTextBlock(
					family == null ? Messages.get( AugmentSet.class, "none" ) : family.title(), 6 );
			set.hardlight( family == null ? 0x9A9A9A : family.color );
			face.add( set );
			boxes = new StepBox[family == null ? 0 : 3];
			for (int i = 0; i < boxes.length; i++){
				boxes[i] = new StepBox( i+2, family.color, have >= i+2, step == i+2 );
				face.add( boxes[i] );
			}
			if (family != null){
				after = PixelScene.renderTextBlock(
						step > 0 ? family.desc( step ) : Messages.get( WndAugmentPick.class, "owned", have ), 6 );
				after.hardlight( step > 0 ? 0xFFE0A0 : 0x999999 );
				face.add( after );
			}

			flash = new ColorBlock( 1, 1, 0xFFFFFFFF );
			flash.alpha( 0 );
			add( flash );
			dim = new ColorBlock( 1, 1, 0xFF0E0F12 );
			dim.alpha( 0 );
			add( dim );
		}

		private void turn( float p ){
			//0 is face down and still not there, 1 is turned over
			visible = p > 0;
			face.visible = p >= 1;

			float across = p >= 1 ? width : Math.max( 8, (int)(width * p) );
			bg.x = x + (int)((width - across) / 2);
			bg.size( across, height );
			edge.setRect( bg.x + 2, y + 2, across - 4, height - 4 );

			glow.visible = halo.visible = step > 0 && p >= 1;
			//a slow pulse, the inner line stays bright
			halo.alpha( 0.55f + 0.35f * (float)Math.sin( Game.timeTotal * 4 ) );

			flash.alpha( p < 1 ? 0 : Math.max( 0, 0.5f - (p - 1) * 0.6f ) );
		}

		@Override
		protected void layout() {
			int inner = (int)width - 8;
			int align = side ? RenderedTextBlock.LEFT_ALIGN : RenderedTextBlock.CENTER_ALIGN;
			name.maxWidth( side ? inner - 19 : inner );
			name.align( align );
			desc.maxWidth( inner );
			desc.align( align );
			if (cost != null){
				cost.maxWidth( inner );
				cost.align( align );
			}
			if (after != null){
				after.maxWidth( inner );
				after.align( align );
			}

			float at = y + 4;
			if (side){
				icon.x = x + 4;
				icon.y = at;
				name.setPos( x + 23, at );
				tier.setPos( x + 23, Math.max( name.bottom() + 2, at + 10 ) );
				badge.setPos( right() - 4 - badge.width(), tier.top() );
				at = Math.max( at + 16, tier.bottom() );
			} else {
				tier.setPos( x + 4, at );
				badge.setPos( right() - 4 - badge.width(), at );
				icon.x = x + (int)((width - 16) / 2);
				icon.y = tier.bottom() + 2;
				name.setPos( x + (width - name.width()) / 2, icon.y + 18 );
				at = name.bottom();
			}
			desc.setPos( side ? x + 4 : x + (width - desc.width()) / 2, at + 3 );
			at = desc.bottom();
			if (cost != null){
				cost.setPos( side ? x + 4 : x + (width - cost.width()) / 2, at + 2 );
				at = cost.bottom();
			}
			upper = at + 3 - y;

			//the boxes go under the set name when there isnt room beside it
			boolean beside = after != null && set.width() + 3 + 29 <= inner;
			//stacked cards can put how many you own on that row too. Side by side they should all match
			boolean small = after != null && !PixelScene.landscape() && step == 0 && beside
					&& set.width() + after.width() + 29 + 8 <= inner;
			//only the two words without a set
			lower = after == null ? 3 + set.height() + 5
					: 3 + (beside ? 9 : set.height() + 11) + (small ? 4 : 2 + after.height() + 4);
			height = Math.max( height, upper + Math.max( lower, least ) );

			float top = y + height - Math.max( lower, least );
			line.x = x + 4;
			line.y = top;
			line.size( inner, 1 );

			set.setPos( beside || side ? x + 4 : x + (width - set.width()) / 2, top + (beside ? 5 : 3) );
			float row = beside ? top + 3 : set.bottom() + 2;
			float left = beside ? right() - 4 - 29 : (side ? x + 4 : x + (int)((width - 29) / 2));
			for (int i = 0; i < boxes.length; i++) boxes[i].setPos( left + i*10, row );
			if (small)              after.setPos( left - 4 - after.width(), row + (9 - after.height()) / 2 );
			else if (after != null) after.setPos( side ? x + 4 : x + (width - after.width()) / 2, row + 11 );

			PixelScene.align( icon );
			PixelScene.align( name );
			PixelScene.align( tier );
			PixelScene.align( badge );
			PixelScene.align( desc );
			if (cost != null) PixelScene.align( cost );
			PixelScene.align( set );
			if (after != null) PixelScene.align( after );

			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			edge.setRect( x + 2, y + 2, width - 4, height - 4 );
			glow.setRect( x - 1, y - 1, width + 2, height + 2 );
			halo.setRect( x - 2, y - 2, width + 4, height + 4 );
			flash.x = dim.x = x + 1;
			flash.y = dim.y = y + 1;
			flash.size( width - 2, height - 2 );
			dim.size( width - 2, height - 2 );
		}
	}

	private static class Frame extends Component {

		private ColorBlock[] sides;

		private Frame( int color ){
			color( color );
		}

		@Override
		protected void createChildren() {
			sides = new ColorBlock[4];
			for (int i = 0; i < 4; i++){
				sides[i] = new ColorBlock( 1, 1, 0xFFFFFFFF );
				add( sides[i] );
			}
		}

		private void color( int color ){
			for (ColorBlock side : sides) side.hardlight( color & 0xFFFFFF );
		}

		private void alpha( float value ){
			for (ColorBlock side : sides) side.alpha( value );
		}

		@Override
		protected void layout() {
			sides[0].x = sides[1].x = sides[2].x = x;
			sides[0].y = y;
			sides[1].y = y + height - 1;
			sides[2].y = sides[3].y = y + 1;
			sides[3].x = x + width - 1;
			sides[0].size( width, 1 );
			sides[1].size( width, 1 );
			sides[2].size( 1, height - 2 );
			sides[3].size( 1, height - 2 );
		}
	}

	public static class StepBox extends Component {

		private final ColorBlock rim;
		private final ColorBlock fill;
		private final BitmapText number;

		public StepBox( int step, int color, boolean have, boolean adds ){
			//the 2, 3 or 4 of a set. filled once you have it, a white rim if this would be it
			boolean lit = have || adds;
			rim = new ColorBlock( 9, 9, adds ? 0xFFFFFFFF : lit ? 0xFF000000 | color : 0xFF45484C );
			add( rim );
			fill = new ColorBlock( 7, 7, lit ? 0xFF000000 | color : 0xFF1F2124 );
			add( fill );
			number = new BitmapText( Integer.toString( step ), PixelScene.pixelFont );
			number.measure();
			//the font has a black edge of its own, this paints it like the box
			int back = lit ? color : 0x1F2124;
			int ink = lit ? 0x1F2124 : 0x999999;
			number.color( back );
			number.rm = ((ink >> 16) - (back >> 16)) / 255f;
			number.gm = (((ink >> 8) & 0xFF) - ((back >> 8) & 0xFF)) / 255f;
			number.bm = ((ink & 0xFF) - (back & 0xFF)) / 255f;
			add( number );
			setSize( 9, 9 );
		}

		@Override
		protected void layout() {
			rim.x = x;
			rim.y = y;
			fill.x = x + 1;
			fill.y = y + 1;
			number.x = x + (9 - number.width()) / 2;
			number.y = y + 1;
			PixelScene.align( number );
		}
	}
}
