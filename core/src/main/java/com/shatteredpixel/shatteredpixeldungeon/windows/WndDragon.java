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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//the dragon's profile, laid out like the hero's: its info and orders first, its talents second
public class WndDragon extends WndTabbed {

	public static final int INFO = 0;
	public static final int TALENTS = 1;

	private static final int WIDTH = 135;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP = 1;

	public static int lastIdx = INFO;

	private final BabyDragon dragon;

	private ScrollPane info;
	private ScrollPane talents;

	//the three class talents, then the three subclass ones once it has one
	private final RenderedTextBlock[] headers = new RenderedTextBlock[2];
	private final PaneButton[] names = new PaneButton[6];
	private final PaneButton[] plus = new PaneButton[6];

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

		//both pages share one height so the tabs don't jump about, anything taller scrolls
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

	//title, health and description, with the orders underneath while it's out on the floor
	private float buildInfo( Component content ){
		WndInfoMob.MobTitle title = new WndInfoMob.MobTitle( dragon );
		title.setRect( 0, 0, WIDTH, 0 );
		content.add( title );

		RenderedTextBlock text = PixelScene.renderTextBlock( dragon.info(), 6 );
		text.maxWidth( WIDTH );
		text.setPos( 0, title.bottom() + 2*GAP + 2 );
		content.add( text );

		float y = text.bottom() + 3*GAP;
		ArrayList<PaneButton> buttons = orders();
		float w = (WIDTH - GAP) / 2f;
		//two to a row, so the labels fit in either language
		for (int i = 0; i < buttons.size(); i++){
			PaneButton btn = buttons.get( i );
			btn.setRect( (i % 2) * (w + GAP), y + (i / 2) * (BTN_HEIGHT + GAP), w, BTN_HEIGHT );
			content.add( btn );
		}
		if (!buttons.isEmpty()) y += ((buttons.size() + 1) / 2) * (BTN_HEIGHT + GAP);
		return y;
	}

	private ArrayList<PaneButton> orders(){
		ArrayList<PaneButton> buttons = new ArrayList<>();
		final DragonWhistle whistle = Dungeon.hero.belongings.getItem( DragonWhistle.class );
		//a resting dragon is still in the whistle, so there's nothing to order about
		if (whistle == null || !Dungeon.level.mobs.contains( dragon )) return buttons;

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

	private float buildTalents( Component content ){
		String called = Messages.get( this, "class_" + dragon.kind );
		if (dragon.subclass >= 0) called += " - " + Messages.get( this, "sub_" + dragon.subclass );
		IconTitle title = new IconTitle( dragon.subclass >= 0 ? art( dragon.subclass, 2 )
				: new ItemSprite( ItemSpriteSheet.DRAGON_WHISTLE ), called );
		title.setRect( 0, 0, WIDTH, 0 );
		content.add( title );

		float y = tier( content, 0, title.bottom() + 3*GAP );
		if (dragon instanceof AdultDragon){
			if (dragon.subclass >= 0) y = tier( content, 1, y + 2*GAP );
			else                      y = picks( content, y + 2*GAP );
		}

		refreshTalents();
		return y - GAP;
	}

	//column and row on the talent sheet
	private static Image art( int x, int y ){
		return new Image( Assets.Interfaces.DRAGON_TALENTS, 16*x, 16*y, 16, 16 );
	}

	private float tier( Component content, int tier, float y ){
		headers[tier] = PixelScene.renderTextBlock( 7 );
		headers[tier].text( Messages.get( this, "tier_" + (tier+1), 0 ) );
		headers[tier].setPos( 0, y );
		content.add( headers[tier] );
		y = headers[tier].bottom() + 2*GAP;

		for (int i = 0; i < 3; i++){
			final int slot = 3*tier + i;
			final int talent = tier == 0 ? colourTalent( dragon.kind, i ) : 9 + dragon.subclass*3 + i;
			final int column = tier == 1 ? talent - 9 : talent >= BabyDragon.HEX_BITE ? talent - 12 : talent;
			final int row = tier;
			names[slot] = new PaneButton( "", 6 ){
				@Override
				protected void onClick(){
					GameScene.show( new WndTitledMessage( art( column, row ),
							Messages.get( WndDragon.class, "name_" + talent ),
							Messages.get( WndDragon.class, "desc_" + talent ) ) );
				}
			};
			names[slot].icon( art( column, row ) );
			names[slot].setRect( 0, y, WIDTH - BTN_HEIGHT - 1 - GAP, BTN_HEIGHT + 1 );
			content.add( names[slot] );

			plus[slot] = new PaneButton( "+" ){
				@Override
				protected void onClick(){
					dragon.learn( slot );
					refreshTalents();
				}
			};
			plus[slot].setRect( WIDTH - BTN_HEIGHT - 1, y, BTN_HEIGHT + 1, BTN_HEIGHT + 1 );
			content.add( plus[slot] );

			y += BTN_HEIGHT + 1 + GAP;
		}
		return y;
	}

	//a grown dragon without one picks here
	private float picks( Component content, float y ){
		RenderedTextBlock ask = PixelScene.renderTextBlock( Messages.get( this, "pick" ), 7 );
		ask.setPos( 0, y );
		content.add( ask );
		y = ask.bottom() + 2*GAP;

		for (int i = 0; i < 4; i++){
			final int sub = i;
			PaneButton btn = new PaneButton( Messages.get( this, "sub_" + sub ), 6 ){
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
								WndDragon.this.hide();
								GameScene.show( new WndDragon( dragon, TALENTS ) );
							}
						}
					} );
				}
			};
			btn.icon( art( sub, 2 ) );
			btn.setRect( (i % 2)*(WIDTH + GAP)/2f, y + (i / 2)*(BTN_HEIGHT + 4), (WIDTH - GAP)/2f, BTN_HEIGHT + 3 );
			content.add( btn );
		}
		return y + 2*(BTN_HEIGHT + 4);
	}

	private void refreshTalents(){
		for (int slot = 0; slot < names.length; slot++){
			if (names[slot] == null) continue;
			int talent = slot < 3 ? colourTalent( dragon.kind, slot ) : 9 + dragon.subclass*3 + slot - 3;
			int left = slot < 3 ? dragon.points() : dragon.subPoints();
			headers[slot/3].text( Messages.get( this, "tier_" + (slot/3 + 1), left ) );
			names[slot].text( Messages.get( this, "name_" + talent )
					+ " " + dragon.talentRanks[slot] + "/" + BabyDragon.MAX_RANK );
			plus[slot].visible = plus[slot].active = left > 0 && dragon.talentRanks[slot] < BabyDragon.MAX_RANK;
		}
	}

	private static int colourTalent( int kind, int i ){
		if (kind == BabyDragon.SHADOW) return BabyDragon.HEX_BITE + i;
		return kind*3 + i;
	}

	//lets a drag that starts on a button still scroll the page
	private static class PaneButton extends RedButton {

		{
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;
		}

		public PaneButton( String label ){
			super( label );
		}

		public PaneButton( String label, int size ){
			super( label, size );
		}
	}
}
