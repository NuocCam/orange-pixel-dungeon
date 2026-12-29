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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Shockwave;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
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
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

//Kiana's window. What your class level gives and where its ability points are, a tab for each hero
public class WndClassLevel extends WndTabbed {

	private static final int WIDTH		= 120;
	private static final int WIDTH_L	= 210;

	//the open tab, lives through a resize
	private static int tab;
	//when something was last bought or taken back. Not static, the clock starts over with each scene
	private float changed;

	private Group page;
	//of both roads: the road itself, then its two choices
	private final Slot[][] slots = new Slot[2][3];
	private int tall = 100;

	public WndClassLevel() {
		super();

		for (HeroClass cls : HeroClass.values()){
			final boolean later = cls != HeroClass.WARRIOR;
			add( new IconTab( HeroSprite.avatar( cls, 1 ) ){
				{
					//the others come later
					if (later) icon.brightness( 0.25f );
				}
			} );
		}
		redraw();
		select( tab );
	}

	@Override
	protected void onClick( Tab clicked ) {
		super.onClick( clicked );
		tab = tabs.indexOf( clicked );
		redraw();
	}

	@Override
	public void hide() {
		//it opens on the warrior
		tab = 0;
		super.hide();
	}

	private void redraw(){
		if (page != null){
			page.destroy();
			erase( page );
		}
		page = new Group();
		add( page );

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH;
		HeroClass cls = HeroClass.values()[tab];
		if (cls != HeroClass.WARRIOR){
			RenderedTextBlock later = text( Messages.get( this, "later", Messages.titleCase( cls.title() ) ), 6, 0xFFFFFF, width );
			place( later, (width - later.width())/2, (tall - later.height())/2 );
			resize( width, tall );
			layoutTabs();
			return;
		}

		int points = ClassLevel.left( cls );
		RenderedTextBlock free = text( Integer.toString( points ), 9, points > 0 ? TITLE_COLOR : 0x888888, 0 );
		place( free, width - free.width(), (16 - free.height())/2 );
		Image star = new Speck().image( Speck.STAR );
		if (points == 0) star.tint( 0, 0, 0, 0.6f );
		star.x = free.left() - star.width() - 2;
		star.y = (16 - star.height())/2;
		PixelScene.align( star );
		page.add( star );

		IconTitle title = new IconTitle( HeroSprite.avatar( cls, 1 ), Messages.titleCase( cls.title() ) );
		title.setRect( 0, 0, star.x - 2, 0 );
		page.add( title );

		int level = Bank.classLevel( cls );
		float done = 1;
		String exp = Messages.get( this, "highest" );
		if (level < 30){
			int have = Bank.classExp[cls.ordinal()] - Bank.expFor( level );
			int need = Bank.expFor( level+1 ) - Bank.expFor( level );
			done = have / (float)need;
			exp = Messages.get( this, "exp", have, need );
		}
		RenderedTextBlock mastery = text( Messages.get( ClassLevel.class, "name" ) + " " + level, 6, 0xFFFFFF, 0 );
		place( mastery, 0, title.bottom() + 1 );
		RenderedTextBlock expText = text( exp, 6, 0xBBBBBB, 0 );
		place( expText, width - expText.width(), mastery.top() );
		float pos = (float)Math.ceil( mastery.bottom() ) + 2;
		block( 0, pos, width, 4, 0xFF000000 );
		block( 1, pos+1, (width - 2) * done, 2, 0xFFFF9933 );
		pos += 6;

		String[] stats = {"health", "armor", "melee"};
		float[] shares = {ClassLevel.health( level ), ClassLevel.armor( level ), ClassLevel.melee( level )};
		RenderedTextBlock[] bonus = new RenderedTextBlock[3];
		float gap = width;
		for (int i = 0; i < stats.length; i++){
			bonus[i] = text( "+" + Messages.decimalFormat( "#.##", 100*shares[i] ) + "% " + Messages.get( this, stats[i] ), 6, 0xFFFFFF, 0 );
			gap -= bonus[i].width();
		}
		gap /= 4;
		float x = gap;
		for (RenderedTextBlock stat : bonus){
			place( stat, x, pos );
			x = stat.right() + gap;
		}
		pos = (float)Math.ceil( bonus[0].bottom() ) + 3;

		float bottom;
		if (PixelScene.landscape()){
			int half = (width - 5)/2;
			block( 0, pos, width, 1, 0xFF000000 );
			bottom = Math.max( road( ClassLevel.CHARGE, 0, pos+1, half ),
					road( ClassLevel.SEAL, width - half, pos+1, half ) );
			block( half + 2, pos+1, 1, bottom - pos - 1, 0xFF000000 );
		} else {
			bottom = pos;
			for (int road = ClassLevel.CHARGE; road <= ClassLevel.SEAL; road++){
				block( 0, bottom, width, 1, 0xFF000000 );
				bottom = road( road, 0, bottom+1, width ) + 1;
			}
			bottom -= 1;
		}

		tall = (int)Math.ceil( bottom );
		resize( width, tall );
		layoutTabs();
	}

	//its name, what it does, and a row of three talent buttons. Returns where it ends
	private float road( final int road, float left, float top, int width ){
		int picks = ClassLevel.picks( HeroClass.WARRIOR );
		int rank = ClassLevel.rank( picks, road );

		RenderedTextBlock name = text( ClassLevel.name( road ), 9, TITLE_COLOR, width );
		place( name, left + (width - name.width())/2, top + 2 );
		String does = road == ClassLevel.CHARGE ? Messages.get( this, "charge", ShieldCharge.range( picks ) )
				: rank == 0 ? Messages.get( this, "seal" ) : Messages.get( this, "seal_more", rank );
		RenderedTextBlock line = text( does, 6, 0xFFFFFF, width );
		line.align( RenderedTextBlock.CENTER_ALIGN );
		place( line, left + (width - line.width())/2, name.bottom() + 2 );

		int column = width / 3;
		RenderedTextBlock choose = text( Messages.get( this, "choose" ), 5, 0x999999, 2*column );
		place( choose, left + column + (2*column - choose.width())/2, line.bottom() + 3 );
		float row = (float)Math.ceil( choose.bottom() ) + 1;

		boolean chosen = ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 );
		float bottom = row;
		for (int i = 0; i < 3; i++){
			final int step = i == 0 ? 0 : i + 3;
			//the road itself buys its next rank, the others are steps 4 and 5
			int next = i > 0 ? step : rank + 1;
			boolean pulse = next <= (i == 0 || chosen ? 3 : 5) && ClassLevel.canBuy( HeroClass.WARRIOR, road, next );
			Slot slot = new Slot( icon( road, step ), i == 0 ? 3 : 2,
					i == 0 ? rank : ClassLevel.has( picks, road, step ) ? 2 : 0, i > 0 && rank < 3, pulse ){
				@Override
				protected void onClick() {
					GameScene.show( new WndAbility( road, step ) );
				}
			};
			page.add( slot );
			slot.setRect( (int)(left + i*column + (column - 20)/2), row, 20, 26 );
			slots[road][i] = slot;

			RenderedTextBlock under = text( i == 0 ? Messages.get( this, "rank_of", rank, 3 ) : ClassLevel.name( road, step ),
					6, 0xFFFFFF, column - 2 );
			under.align( RenderedTextBlock.CENTER_ALIGN );
			place( under, left + i*column + (column - under.width())/2, slot.bottom() + 1 );
			bottom = Math.max( bottom, under.bottom() );
		}
		return (float)Math.ceil( bottom ) + 1;
	}

	//step 0 is the road itself
	private static Image icon( int road, int step ){
		if (road == ClassLevel.CHARGE){
			if (step == 0) return new BuffIcon( BuffIndicator.ARMOR, true );
			return new HeroIcon( step == ClassLevel.WRECKING_BALL ? new Shockwave() : new Endure() );
		}
		if (step == 0) return new ItemSprite( ItemSpriteSheet.SEAL );
		if (step == ClassLevel.VETERANS_BLADE) return new ItemSprite( ItemSpriteSheet.SHORTSWORD );
		return new TalentIcon( Talent.IRON_WILL );
	}

	private static String points( int count ){
		return count == 1 ? Messages.get( WndClassLevel.class, "point" ) : Messages.get( WndClassLevel.class, "points", count );
	}

	private RenderedTextBlock text( String line, int size, int color, int across ){
		RenderedTextBlock text = PixelScene.renderTextBlock( line, size );
		if (across > 0) text.maxWidth( across );
		text.hardlight( color );
		page.add( text );
		return text;
	}

	private void place( RenderedTextBlock text, float x, float y ){
		text.setPos( x, y );
		PixelScene.align( text );
	}

	private void block( float x, float y, float across, float tall, int color ){
		ColorBlock block = new ColorBlock( across, tall, color );
		block.x = x;
		block.y = y;
		page.add( block );
	}

	//a talent button, its frame split in as many parts as it takes points
	private static class Slot extends Button {

		private final ColorBlock fill;
		private final Image bg, icon;
		private final boolean dim, pulse;

		private Slot( Image icon, int parts, int filled, boolean dim, boolean pulse ){
			super();
			this.icon = icon;
			this.dim = dim;
			this.pulse = pulse;

			fill = new ColorBlock( 16f*filled/parts, 5, 0xFF000000 | Window.HIGHLIGHT_COLOR );
			add( fill );
			bg = new Image( Assets.Interfaces.talentButton() );
			bg.frame( 20*(parts-1), 0, 20, 26 );
			add( bg );
			add( icon );
			restore();
		}

		private void restore(){
			icon.resetColor();
			bg.resetColor();
			if (dim){
				icon.alpha( 0.3f );
				bg.alpha( 0.3f );
			}
		}

		@Override
		protected void layout() {
			super.layout();
			fill.x = x + 2;
			fill.y = y + 19;
			bg.x = x;
			bg.y = y;
			icon.x = x + 2 + (16 - icon.width())/2;
			icon.y = y + 2 + (16 - icon.height())/2;
			PixelScene.align( icon );
		}

		@Override
		public void update() {
			super.update();
			//can be bought right now
			if (pulse) icon.tint( 1, 1, 1, (float)Math.abs( Math.cos( Math.PI*Game.timeTotal ) )/3f );
		}

		@Override
		protected void onPointerDown() {
			icon.brightness( 1.5f );
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			restore();
		}
	}

	//what one button is about, and buying or giving it back. Step 0 is the road itself
	private class WndAbility extends Window {

		private RedButton buy, back;
		private RenderedTextBlock said, why;

		private WndAbility( final int road, int step ){
			super();

			int width = PixelScene.landscape() ? 180 : 120;
			int picks = ClassLevel.picks( HeroClass.WARRIOR );
			int rank = ClassLevel.rank( picks, road );
			boolean chosen = ClassLevel.has( picks, road, 4 ) || ClassLevel.has( picks, road, 5 );

			String name = step == 0 ? ClassLevel.name( road ) : ClassLevel.name( road, step );
			if (step == 0 && rank > 0) name += " +" + rank;
			IconTitle title = new IconTitle( icon( road, step ), name );
			title.setRect( 0, 0, width, 0 );
			add( title );

			String desc;
			if (step != 0){
				desc = ClassLevel.desc( road, step );
			} else {
				desc = road == ClassLevel.CHARGE ? Messages.get( WndClassLevel.class, "charge", ShieldCharge.range( picks ) )
						: Messages.get( WndClassLevel.class, "seal" );
				desc += "\n";
				for (int i = 1; i <= 3; i++){
					String line = ClassLevel.name( road, i ) + ": " + ClassLevel.desc( road, i );
					desc += "\n" + (rank >= i ? "_" + line + "_" : line);
				}
			}
			said = PixelScene.renderTextBlock( desc, 6 );
			said.maxWidth( width );
			said.setPos( 0, title.bottom() + 4 );
			add( said );
			float pos = said.bottom();

			if (step == 0){
				RenderedTextBlock when = PixelScene.renderTextBlock(
						Messages.get( WndClassLevel.class, road == ClassLevel.CHARGE ? "once_room" : "start_item" ), 6 );
				when.hardlight( 0x999999 );
				when.setPos( 0, pos + 4 );
				add( when );
				pos = when.bottom();
			}

			//what there is to buy, and what there is to give back
			final int next = step == 0 ? (rank < 3 ? rank + 1 : 0) : ClassLevel.has( picks, road, step ) ? 0 : step;
			final int last = step == 0 ? rank : next == 0 ? step : 0;
			final int slot = step == 0 ? 0 : step - 3;

			if (next != 0 && ClassLevel.canBuy( HeroClass.WARRIOR, road, next )){
				buy = new RedButton( next > 3 && chosen ? Messages.get( WndClassLevel.class, "swap" )
						: Messages.get( WndClassLevel.class, "buy", points( ClassLevel.cost( next ) ) ) ){
					@Override
					protected void onClick() {
						if (tooSoon()) return;
						float before = slots[road][slot].fill.width();
						ClassLevel.buy( HeroClass.WARRIOR, road, next );
						WndAbility.this.hide();
						redraw();
						Sample.INSTANCE.play( Assets.Sounds.LEVELUP, 0.7f, 1.2f );
						burst( slots[road][slot], before );
					}
				};
				buy.icon( Icons.get( Icons.TALENT ) );
				add( buy );
				buy.setRect( 0, pos + 4, width, 18 );
				pos = buy.bottom();
			} else if (next != 0){
				why = PixelScene.renderTextBlock( next > 3 && rank < 3 ? Messages.get( WndClassLevel.class, "need_rank", 3 )
						: Messages.get( WndClassLevel.class, "poor", points( ClassLevel.cost( next ) ) ), 6 );
				why.maxWidth( width );
				why.hardlight( 0xFFB454 );
				why.setPos( (width - why.width())/2, pos + 6 );
				PixelScene.align( why );
				add( why );
				pos = why.bottom() + 2;
			}

			if (last != 0){
				back = new RedButton( Messages.get( WndClassLevel.class, step == 0 && chosen ? "back_more" : "back" ), 8 ){
					@Override
					protected void onClick() {
						if (tooSoon()) return;
						ClassLevel.takeBack( HeroClass.WARRIOR, road, last );
						WndAbility.this.hide();
						redraw();
					}
				};
				add( back );
				back.setRect( 0, pos + (buy != null ? 2 : 4), width, 18 );
				pos = back.bottom();
			}

			resize( width, (int)Math.ceil( pos ) );
		}
	}

	//a double tap would buy twice or undo
	private boolean tooSoon(){
		if (Game.timeTotal - changed < 0.4f) return true;
		changed = Game.timeTotal;
		return false;
	}

	//stars over what just filled, as a talent does
	private void burst( Slot slot, float before ){
		Emitter emitter = (Emitter) recycle( Emitter.class );
		emitter.revive();
		emitter.pos( slot.fill.x + (slot.fill.width() + before)/2f, slot.fill.y + slot.fill.height()/2f );
		emitter.burst( Speck.factory( Speck.STAR ), 12 );
		bringToFront( emitter );
	}
}
