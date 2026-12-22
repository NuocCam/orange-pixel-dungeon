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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonGear;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Locale;

//the dragon's profile, built the same way as the hero's: its stats and orders first, its talents second
public class WndDragon extends WndTabbed {

	public static final int INFO = 0;
	public static final int TALENTS = 1;

	private static final int WIDTH = 120;
	private static final int GAP = 6;
	private static final int BTN_HEIGHT = 16;

	public static int lastIdx = INFO;

	private final BabyDragon dragon;

	private ScrollPane info;
	private ScrollPane talents;

	public WndDragon( BabyDragon dragon ){
		this( dragon, lastIdx );
	}

	public WndDragon( BabyDragon dragon, int tab ){
		super();
		this.dragon = dragon;

		//panes first, so the buttons built into them sit above their scroll areas
		info = new ScrollPane( new Component() );
		float infoHeight = buildInfo( info.content() );
		talents = new ScrollPane( new Component() );
		float talentHeight = buildTalents( talents.content() );

		//both pages share one height, anything taller than the screen scrolls
		int maxHeight = (int)PixelScene.uiCamera.height - 50;
		int height = (int)Math.min( maxHeight, Math.ceil( Math.max( infoHeight, talentHeight ) ) );
		resize( WIDTH, height );

		info.content().setSize( WIDTH, infoHeight );
		add( info );
		info.setRect( 0, 0, WIDTH, height );

		talents.content().setSize( WIDTH, talentHeight );
		add( talents );
		talents.setRect( 0, 0, WIDTH, height );

		add( new IconTab( Icons.get( Icons.RANKINGS ) ){
			@Override
			protected void select( boolean value ){
				super.select( value );
				if (selected) lastIdx = INFO;
				info.visible = info.active = selected;
			}
		} );
		add( new IconTab( Icons.get( Icons.TALENT ) ){
			@Override
			protected void select( boolean value ){
				super.select( value );
				if (selected) lastIdx = TALENTS;
				talents.visible = talents.active = selected;
			}
		} );
		layoutTabs();

		select( tab );
	}

	@Override
	public void offset( int xOffset, int yOffset ){
		super.offset( xOffset, yOffset );
		//the panes have their own cameras, which need to follow the window
		info.setPos( 0, 0 );
		talents.setPos( 0, 0 );
	}

	//-- info page: title, stat rows like the hero's, then orders

	private float pos;

	private float buildInfo( Component content ){
		IconTitle title = new IconTitle();
		title.icon( dragon.sprite() );
		title.label( Messages.get( this, "title", dragon.age, dragon.name() ).toUpperCase( Locale.ENGLISH ) );
		title.color( Window.TITLE_COLOR );
		title.setRect( 0, 0, WIDTH - 16, 0 );
		content.add( title );

		IconButton infoButton = new IconButton( Icons.get( Icons.INFO ) ){
			@Override
			protected void onClick(){
				super.onClick();
				GameScene.show( new WndInfoMob( dragon ) );
			}

			{
				hotArea.blockLevel = PointerArea.NEVER_BLOCK;
			}
		};
		infoButton.setRect( title.right(), 0, 16, 16 );
		content.add( infoButton );

		pos = title.bottom() + 2*GAP;

		if (dragon instanceof AdultDragon ? dragon.age < BabyDragon.MAX_AGE : !dragon.readyToGrow()){
			statSlot( content, Messages.get( this, "age" ), dragon.age + "  (" + dragon.ageExp + "/" + BabyDragon.maxExp( dragon.age, dragon.kind ) + ")" );
		} else {
			statSlot( content, Messages.get( this, "age" ), Integer.toString( dragon.age ) );
		}
		statSlot( content, Messages.get( this, "health" ), dragon.HP + "/" + dragon.HT );
		float dealt = DragonGear.dealt( dragon.gear );
		statSlot( content, Messages.get( this, "damage" ),
				Math.round( dragon.minDamage() * dealt ) + "-" + Math.round( dragon.maxDamage() * dealt ) );
		statSlot( content, Messages.get( this, "armor" ), "0-" + (dragon.maxBlock() + Barkskin.currentLevel( dragon )) );

		pos += GAP;

		statSlot( content, Messages.get( this, "fed" ), Math.min( dragon.fed(), BabyDragon.MAX_FEEDS ) + "/" + BabyDragon.MAX_FEEDS );
		float gearTop = pos;
		RenderedTextBlock worn = statSlot( content, Messages.get( this, "gear" ), dragon.gear >= 0
				? Messages.titleCase( DragonGear.of( dragon.gear, dragon.kind ).name() ) : Messages.get( this, "no_gear" ) );
		//what it wears can be tapped for a closer look
		if (dragon.gear >= 0){
			worn.hardlight( Window.TITLE_COLOR );
			Button row = new Button(){
				{
					hotArea.blockLevel = PointerArea.NEVER_BLOCK;
				}

				@Override
				protected void onClick(){
					showGear();
				}
			};
			row.setRect( 0, gearTop - GAP/2f, WIDTH, pos - gearTop );
			content.add( row );
		}

		ArrayList<PaneButton> buttons = orders();
		if (buttons.isEmpty()) return pos;

		pos += GAP - 2;
		float w = (WIDTH - 1) / 2f;
		//two to a row, so the labels fit in either language
		for (int i = 0; i < buttons.size(); i++){
			PaneButton btn = buttons.get( i );
			btn.setRect( (i % 2) * (w + 1), pos + (i / 2) * (BTN_HEIGHT + 1), w, BTN_HEIGHT );
			content.add( btn );
		}
		return pos + ((buttons.size() + 1) / 2) * (BTN_HEIGHT + 1) - 1;
	}

	private RenderedTextBlock statSlot( Component content, String label, String value ){
		int size = 8;
		RenderedTextBlock txt;
		do {
			txt = PixelScene.renderTextBlock( label, size );
			size--;
		} while (txt.width() >= WIDTH * 0.55f);
		txt.setPos( 0, pos + (6 - txt.height())/2 );
		PixelScene.align( txt );
		content.add( txt );

		size = 8;
		do {
			txt = PixelScene.renderTextBlock( value, size );
			size--;
		} while (txt.width() >= WIDTH * 0.45f);
		txt.setPos( WIDTH * 0.55f, pos + (6 - txt.height())/2 );
		PixelScene.align( txt );
		content.add( txt );

		pos += GAP + txt.height();
		return txt;
	}

	//the piece's own window, with a way to take it off
	private void showGear(){
		GameScene.show( new WndInfoItem( DragonGear.of( dragon.gear, dragon.kind ) ){
			{
				RedButton off = new RedButton( Messages.get( WndDragon.class, "take_off" ) ){
					@Override
					protected void onClick(){
						hide();
						WndDragon.this.hide();
						takeOff();
					}
				};
				off.setRect( 0, height + 2, width, BTN_HEIGHT );
				add( off );
				resize( width, (int)off.bottom() );
			}
		} );
	}

	private void takeOff(){
		DragonGear old = dragon.takeOff( Dungeon.hero );
		if (old != null){
			Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
			GLog.i( Messages.get( DragonGear.class, "taken_off", old.name() ) );
		}
	}

	private ArrayList<PaneButton> orders(){
		ArrayList<PaneButton> buttons = new ArrayList<>();
		final DragonWhistle whistle = Dungeon.hero.belongings.getItem( DragonWhistle.class );
		if (whistle == null) return buttons;
		//a resting dragon is still in the whistle, so there's nothing to order about.
		//its gear still comes off though
		if (!Dungeon.level.mobs.contains( dragon )){
			if (whistle.away == dragon && dragon.gear >= 0) buttons.add( takeOffButton() );
			return buttons;
		}

		buttons.add( new PaneButton( Messages.get( this, "stay" ), 7 ){
			@Override
			protected void onClick(){
				hide();
				dragon.defendPos( dragon.pos );
				GLog.i( Messages.get( WndDragon.class, "staying" ) );
			}
		} );

		buttons.add( new PaneButton( Messages.get( this, "follow" ), 7 ){
			@Override
			protected void onClick(){
				hide();
				dragon.followHero();
				GLog.i( Messages.get( WndDragon.class, "following" ) );
			}
		} );

		buttons.add( new PaneButton( Messages.get( this, "guard" ), 7 ){
			@Override
			protected void onClick(){
				hide();
				GameScene.selectCell( new CellSelector.Listener(){
					@Override
					public void onSelect( Integer cell ){
						if (cell != null && Dungeon.level.mobs.contains( dragon )) dragon.directTocell( cell );
					}

					@Override
					public String prompt(){
						return Messages.get( DragonWhistle.class, "prompt" );
					}
				} );
			}
		} );

		//only a grown dragon has the fire for it
		if (dragon instanceof AdultDragon){
			final AdultDragon adult = (AdultDragon) dragon;
			int wait = adult.breathWait();
			PaneButton breathe = new PaneButton( wait > 0 ? Messages.get( this, "breathe_wait", wait )
					: Messages.get( this, "breathe" ), 7 ){
				@Override
				protected void onClick(){
					hide();
					GameScene.selectCell( new CellSelector.Listener(){
						@Override
						public void onSelect( Integer cell ){
							if (cell != null && Dungeon.level.mobs.contains( adult )){
								adult.breatheAt( Actor.findChar( cell ) );
							}
						}

						@Override
						public String prompt(){
							return Messages.get( WndDragon.class, "breathe_prompt" );
						}
					} );
				}
			};
			breathe.enable( wait <= 0 );
			buttons.add( breathe );
		}

		//gear comes off as easily as it goes on, like the warrior's seal
		if (dragon.gear >= 0) buttons.add( takeOffButton() );

		//its colour's move, once the floor 10 boss is down
		if (Statistics.whistleUnlocked){
			PaneButton move = new PaneButton( DragonWhistle.moveName( dragon.kind ), 7 ){
				@Override
				protected void onClick(){
					hide();
					whistle.useMove( Dungeon.hero );
				}
			};
			move.enable( whistle.moveReady );
			buttons.add( move );
		}
		return buttons;
	}

	private PaneButton takeOffButton(){
		return new PaneButton( Messages.get( this, "take_off" ), 7 ){
			@Override
			protected void onClick(){
				WndDragon.this.hide();
				takeOff();
			}
		};
	}

	//-- talents page: tiers of square talent buttons with stars for points, like the hero's

	private float buildTalents( Component content ){
		float y = tierTitle( content, 0, 0 );
		y = talentRow( content, 0, y );

		ColorBlock sep = new ColorBlock( WIDTH, 1, 0xFF000000 );
		sep.y = y + 4;
		content.add( sep );
		y += 9;

		if (!(dragon instanceof AdultDragon)){
			RenderedTextBlock later = PixelScene.renderTextBlock( Messages.get( this, "tier_2_locked" ), 6 );
			later.maxWidth( WIDTH );
			later.hardlight( 0x888888 );
			later.setPos( (WIDTH - later.width())/2f, y );
			content.add( later );
			return later.bottom();
		}

		if (dragon.subclass < 0) return picks( content, y );

		y = tierTitle( content, 1, y );
		return talentRow( content, 1, y );
	}

	private float tierTitle( Component content, int tier, float y ){
		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.titleCase( Messages.get( this, tier == 0 ? "tier_1" : "tier_2" ) ), 9 );
		title.hardlight( Window.TITLE_COLOR );

		//lit stars to spend, grey for spent ones, dark for ones still to come
		int open = tier == 0 ? dragon.points() : dragon.subPoints();
		int spent = 0;
		for (int i = 0; i < 3; i++) spent += dragon.talentRanks[3*tier + i];
		int total = BabyDragon.maxPoints( tier );

		float titleWidth = title.width() + 2 + total*6;
		title.setPos( (WIDTH - titleWidth)/2f, y );
		PixelScene.align( title );
		content.add( title );

		float left = title.right() + 2;
		for (int i = 0; i < total; i++){
			Image star = new Speck().image( Speck.STAR );
			if (i >= open && i < open + spent)  star.tint( 0.75f, 0.75f, 0.75f, 0.9f );
			else if (i >= open + spent)         star.tint( 0f, 0f, 0f, 0.9f );
			star.x = left;
			star.y = title.top();
			PixelScene.align( star );
			content.add( star );
			left += 6;
		}
		return title.bottom() + 4;
	}

	private float talentRow( Component content, int tier, float y ){
		float gap = (WIDTH - 3*TalentButton.WIDTH) / 4f;
		float x = gap;
		for (int i = 0; i < 3; i++){
			TalentButton btn = new TalentButton( 3*tier + i );
			btn.setPos( x, y );
			PixelScene.align( btn );
			content.add( btn );
			x += TalentButton.WIDTH + gap;
		}
		return y + TalentButton.HEIGHT;
	}

	//a grown dragon without one picks here
	private float picks( Component content, float y ){
		RenderedTextBlock ask = PixelScene.renderTextBlock( Messages.get( this, "pick" ), 9 );
		ask.hardlight( Window.TITLE_COLOR );
		ask.setPos( (WIDTH - ask.width())/2f, y );
		content.add( ask );
		y = ask.bottom() + 4;

		//a column each, so the names under them never touch
		float col = WIDTH / 4f;
		float bottom = y + 24;
		for (int i = 0; i < 4; i++){
			final int sub = i;
			FramedButton btn = new FramedButton( art( sub, 2 ) ){
				@Override
				protected void onClick(){
					GameScene.show( new WndOptions( art( sub, 2 ),
							Messages.get( WndDragon.class, "sub_" + sub ),
							Messages.get( WndDragon.class, "subdesc_" + sub ),
							Messages.get( WndDragon.class, "choose" ),
							Messages.get( WndDragon.class, "cancel" ) ){
						@Override
						protected void onSelect( int index ){
							if (index == 0){
								((AdultDragon) dragon).choose( sub );
								reopen();
							}
						}
					} );
				}
			};
			btn.setRect( i*col + (col - 24)/2f, y, 24, 24 );
			content.add( btn );

			int size = 6;
			RenderedTextBlock name;
			do {
				name = PixelScene.renderTextBlock( Messages.get( this, "sub_" + i ), size );
				size--;
			} while (name.width() > col - 1 && size > 3);
			name.setPos( i*col + (col - name.width())/2f, y + 26 );
			PixelScene.align( name );
			content.add( name );
			bottom = Math.max( bottom, name.bottom() );
		}
		return bottom;
	}

	private void reopen(){
		hide();
		GameScene.show( new WndDragon( dragon, TALENTS ) );
	}

	//column and row on the talent sheet
	private static Image art( int x, int y ){
		return new Image( Assets.Interfaces.DRAGON_TALENTS, 16*x, 16*y, 16, 16 );
	}

	private int talentId( int slot ){
		if (slot >= 3) return 9 + dragon.subclass*3 + slot - 3;
		if (dragon.kind == BabyDragon.SHADOW) return BabyDragon.HEX_BITE + slot;
		return dragon.kind*3 + slot;
	}

	private static Image talentArt( int talent ){
		if (talent >= BabyDragon.HEX_BITE) return art( talent - 12, 0 );
		if (talent >= 9) return art( talent - 9, 1 );
		return art( talent, 0 );
	}

	//the hero's talent button, drawn from the same sheet, for one of the dragon's six slots
	private class TalentButton extends Button {

		static final int WIDTH = 20;
		static final int HEIGHT = 26;

		private final int slot;
		private final int talent;

		private Image bg;
		private Image icon;
		private ColorBlock fill;

		TalentButton( int slot ){
			super();
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;
			this.slot = slot;
			this.talent = talentId( slot );

			bg.frame( 20*(BabyDragon.MAX_RANK - 1), 0, WIDTH, HEIGHT );
			icon = talentArt( talent );
			add( icon );
			width = WIDTH;
			height = HEIGHT;
		}

		@Override
		protected void createChildren(){
			super.createChildren();
			fill = new ColorBlock( 0, 4, 0xFF000000 | Window.HIGHLIGHT_COLOR );
			add( fill );
			bg = new Image( Assets.Interfaces.talentButton() );
			add( bg );
		}

		@Override
		protected void layout(){
			width = WIDTH;
			height = HEIGHT;
			super.layout();

			fill.x = x + 2;
			fill.y = y + WIDTH - 1;
			fill.size( dragon.talentRanks[slot] / (float)BabyDragon.MAX_RANK * (WIDTH - 4), 5 );

			bg.x = x;
			bg.y = y;
			if (icon != null){
				icon.x = x + 2;
				icon.y = y + 2;
				PixelScene.align( icon );
			}
		}

		@Override
		protected void onPointerDown(){
			icon.brightness( 1.5f );
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp(){
			icon.resetColor();
			bg.resetColor();
		}

		@Override
		protected String hoverText(){
			return Messages.titleCase( Messages.get( WndDragon.class, "name_" + talent ) );
		}

		@Override
		protected void onClick(){
			super.onClick();
			int left = slot < 3 ? dragon.points() : dragon.subPoints();
			boolean canLearn = left > 0 && dragon.talentRanks[slot] < BabyDragon.MAX_RANK;
			GameScene.show( new WndDragonTalent( talent, dragon.kind, dragon.talentRanks[slot], canLearn ){
				@Override
				protected void onLearn(){
					if (dragon.learn( slot )){
						Sample.INSTANCE.play( Assets.Sounds.LEVELUP, 0.7f, 1.2f );
						reopen();
					}
				}
			} );
		}
	}

	//an icon in the game's button frame
	private static class FramedButton extends IconButton {

		private NinePatch bg;

		{
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;
		}

		FramedButton( Image icon ){
			super( icon );
		}

		@Override
		protected void createChildren(){
			super.createChildren();
			//before the icon is added, so it sits behind it
			bg = Chrome.get( Chrome.Type.RED_BUTTON );
			add( bg );
		}

		@Override
		protected void layout(){
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
		}

		@Override
		protected void onPointerDown(){
			super.onPointerDown();
			bg.brightness( 1.2f );
		}

		@Override
		protected void onPointerUp(){
			super.onPointerUp();
			bg.resetColor();
		}
	}

	//lets a drag that starts on a button still scroll the page
	private static class PaneButton extends RedButton {

		{
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;
		}

		public PaneButton( String label, int size ){
			super( label, size );
		}
	}

	//the hero's talent info window, for one of the dragon's talents
	private abstract static class WndDragonTalent extends Window {

		WndDragonTalent( int talent, int kind, int rank, boolean canLearn ){
			super();
			int width = 120;

			IconTitle titlebar = new IconTitle();
			titlebar.icon( talentArt( talent ) );
			String title = Messages.titleCase( Messages.get( WndDragon.class, "name_" + talent ) );
			if (rank > 0) title += " +" + rank;
			titlebar.label( title, Window.TITLE_COLOR );
			titlebar.setRect( 0, 0, width, 0 );
			add( titlebar );

			//a wider breath means something else for the ones that breathe a bolt
			String desc = "desc_" + talent;
			if (talent == BabyDragon.WIDE_BREATH && (kind == BabyDragon.STORM || kind == BabyDragon.SHADOW)) desc += "_" + kind;
			RenderedTextBlock text = PixelScene.renderTextBlock( Messages.get( WndDragon.class, desc ), 6 );
			text.maxWidth( width );
			text.setPos( 0, titlebar.bottom() + 4 );
			add( text );
			resize( width, (int)(text.bottom() + 2) );

			if (canLearn){
				RedButton learn = new RedButton( Messages.titleCase( Messages.get( WndInfoTalent.class, "upgrade" ) ) ){
					@Override
					protected void onClick(){
						super.onClick();
						hide();
						onLearn();
					}
				};
				learn.icon( Icons.get( Icons.TALENT ) );
				learn.setRect( 0, text.bottom() + 4, width, 18 );
				add( learn );
				resize( width, (int)learn.bottom() + 1 );
			}
		}

		protected abstract void onLearn();
	}
}
