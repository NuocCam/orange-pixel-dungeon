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
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Augment;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

//the journal's page for the room mode: what you took and how far you got. It only reads the bank
public class MayhemTab extends Component {

	private static final int AUGMENTS = 0, RECORDS = 1;

	//kept while the game is open, like the other journal tabs
	public static int page = AUGMENTS;

	private RedButton[] pages;
	private ScrollPane list;
	//augments in the list which can be tapped
	private final ArrayList<Entry> entries = new ArrayList<>();
	private float pos;

	@Override
	protected void createChildren() {
		pages = new RedButton[2];
		for (int i = 0; i < pages.length; i++){
			final int which = i;
			pages[i] = new RedButton( Messages.get( this, i == AUGMENTS ? "augments" : "records" ), 7 ){
				@Override
				protected void onClick() {
					page = which;
					updateList();
				}
			};
			add( pages[i] );
		}

		list = new ScrollPane( new Component() ){
			@Override
			public void onClick( float x, float y ) {
				for (Entry entry : entries){
					if (entry.inside( x, y )){
						Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
						entry.info();
						return;
					}
				}
			}
		};
		add( list );
	}

	@Override
	protected void layout() {
		super.layout();
		for (int i = 0; i < pages.length; i++){
			pages[i].setRect( x + i*width/2, y, width/2, 16 );
			PixelScene.align( pages[i] );
		}
		list.setRect( x, y + 18, width, height - 18 );
	}

	public void updateList(){
		for (int i = 0; i < pages.length; i++){
			pages[i].textColor( i == page ? Window.TITLE_COLOR : Window.WHITE );
		}

		Component content = list.content();
		content.clear();
		entries.clear();
		pos = 2;
		Bank.load();
		if (page == AUGMENTS) {
			//by set, with its steps, then each augment of it. The ones without a set come last
			AugmentSet[] sets = AugmentSet.values();
			for (int s = 0; s <= sets.length; s++){
				AugmentSet set = s < sets.length ? sets[s] : null;
				RenderedTextBlock title = text( set == null ? Messages.get( AugmentSet.class, "none" ) : set.title(),
						9, set == null ? 0x9A9A9A : set.color, 0, pos );
				title.setPos( (width - title.width())/2, pos );
				PixelScene.align( title );
				pos = title.bottom() + 3;

				for (int step = 2; set != null && step <= 4; step++){
					WndAugmentPick.StepBox box = new WndAugmentPick.StepBox( step, set.color, true, false );
					box.setPos( 1, pos );
					list.content().add( box );
					RenderedTextBlock desc = text( set.desc( step ), 6, 0xBBBBBB, 13, pos + 1 );
					pos = Math.max( box.bottom(), desc.bottom() ) + 3;
				}

				for (int i = 0; i < Augment.ALL.length; i++){
					Augment augment = (Augment) Reflection.newInstance( Augment.ALL[i] );
					if (augment.set() != set) continue;
					line();

					boolean seen = Bank.seen[i] > 0;
					Image icon = augment.image();
					//dark until it was offered to you once
					if (!seen) icon.brightness( 0.2f );
					icon.x = 1;
					icon.y = pos;
					list.content().add( icon );

					RenderedTextBlock name = text( seen ? augment.name() : "???", 7,
							seen ? Augment.TIER_COLORS[augment.tier()] : 0x666666, 20, pos );
					float bottom = name.bottom();
					if (seen){
						bottom = text( Messages.get( this, "taken", Bank.taken[i] ), 6, 0x999999, 20, bottom + 2 ).bottom();
						Entry entry = new Entry( augment, i );
						entry.setRect( 0, pos, width, Math.max( 16, bottom - pos ) );
						entries.add( entry );
					} else {
						//one line, level with the middle of the icon
						name.setPos( 20, pos + (16 - name.height())/2 );
						PixelScene.align( name );
					}
					pos = Math.max( pos + 16, bottom ) + 2;
				}
				pos += 6;
			}
		} else {
			for (HeroClass cls : HeroClass.values()){
				int runs = Bank.runs[cls.ordinal()];

				Image avatar = HeroSprite.avatar( cls, 1 );
				avatar.x = 2;
				avatar.y = pos + 1;
				if (runs == 0) avatar.brightness( 0.3f );
				list.content().add( avatar );

				RenderedTextBlock name = text( Messages.titleCase( cls.title() ), 7,
						runs == 0 ? 0x666666 : Window.TITLE_COLOR, 20, pos );
				RenderedTextBlock level = text( Messages.get( this, "level", Bank.classLevel( cls ) ), 6,
						runs == 0 ? 0x666666 : 0xFFFFFF, 20, name.bottom() + 2 );
				pos = level.bottom() + 2;
				if (runs > 0){
					pos = text( Messages.get( this, "runs", runs, Bank.bestRoom[cls.ordinal()] ), 6, 0xBBBBBB, 20, pos ).bottom() + 2;
				}
				pos += 3;
			}

			line();
			RenderedTextBlock title = text( Messages.get( this, "last" ), 9, Window.TITLE_COLOR, 0, pos );
			title.setPos( (width - title.width())/2, pos );
			PixelScene.align( title );
			pos = title.bottom() + 4;

			if (Bank.lastRuns.isEmpty()){
				pos = text( Messages.get( this, "none" ), 6, 0x999999, 2, pos ).bottom() + 2;
			}
			//newest first
			for (int i = Bank.lastRuns.size()-1; i >= 0; i--){
				Bank.Run run = Bank.lastRuns.get( i );
				line();

				Image avatar = HeroSprite.avatar( run.hero, 1 );
				avatar.x = 2;
				avatar.y = pos;
				list.content().add( avatar );

				RenderedTextBlock room = text( Messages.get( this, run.won ? "won" : "lost", run.room ), 7,
						run.won ? Window.TITLE_COLOR : 0xFFFFFF, 20, pos );
				room.setPos( 20, pos + (15 - room.height())/2 );
				PixelScene.align( room );
				pos += 17;

				//the build it ended with, the rank in the corner
				float across = 20;
				for (int a = 0; a < run.augments.length; a++){
					if (across + 17 > width){
						across = 20;
						pos += 18;
					}
					Augment augment = (Augment) Reflection.newInstance( run.augments[a] );
					Image icon = augment.image();
					icon.x = across;
					icon.y = pos;
					list.content().add( icon );

					BitmapText rank = new BitmapText( Integer.toString( run.ranks[a] ), PixelScene.pixelFont );
					rank.measure();
					rank.x = across + 16 - rank.width();
					rank.y = pos + 16 - rank.baseLine();
					PixelScene.align( rank );
					list.content().add( rank );

					Entry entry = new Entry( augment, Arrays.asList( Augment.ALL ).indexOf( run.augments[a] ) );
					entry.setRect( across, pos, 16, 16 );
					entries.add( entry );
					across += 17;
				}
				if (run.augments.length > 0) pos += 19;
			}
		}

		content.setSize( width, pos );
		list.setSize( list.width(), list.height() );
		list.scrollTo( 0, 0 );
	}

	private RenderedTextBlock text( String line, int size, int color, float left, float top ){
		RenderedTextBlock text = PixelScene.renderTextBlock( line, size );
		text.maxWidth( (int)(width - left - 1) );
		text.hardlight( color );
		text.setPos( left, top );
		PixelScene.align( text );
		list.content().add( text );
		return text;
	}

	private void line(){
		ColorBlock line = new ColorBlock( width, 1, 0xFF222222 );
		line.y = pos;
		list.content().add( line );
		pos += 3;
	}

	private static class Entry extends Component {

		private final Augment augment;
		private final int index;

		private Entry( Augment augment, int index ){
			this.augment = augment;
			this.index = index;
		}

		private void info(){
			about( augment, "\n\n" + Messages.get( MayhemTab.class, "taken", Bank.taken[index] ) );
		}
	}

	//every rank of an augment and what it costs you, sigrun's shop shows it too
	public static void about( Augment augment, String more ){
		String text = "";
		for (int rank = 1; rank <= augment.most(); rank++){
			if (rank > 1) text += "\n";
			text += Messages.get( WndAugmentPick.class, "at_rank", rank ) + ": " + augment.desc( rank );
		}
		if (augment.costly()) text += "\n\n" + augment.cost( augment.most() );
		GameScene.show( new WndTitledMessage( augment.image(), augment.name(), text + more ) );
	}
}
