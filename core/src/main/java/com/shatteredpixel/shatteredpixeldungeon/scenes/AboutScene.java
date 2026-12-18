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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.badlogic.gdx.Gdx;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;
import com.watabou.utils.RectF;

public class AboutScene extends PixelScene {

	@Override
	public void create() {
		super.create();

		final float colWidth = landscape() ? 120 : 130;
		final float fullWidth = colWidth * (landscape() ? 2 : 1);

		int w = Camera.main.width;
		int h = Camera.main.height;

		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground( w, h );
		add( BG );

		//darkens the arches
		add(new ColorBlock(w, h, 0x44000000));

		ScrollPane list = new ScrollPane( new Component() );
		add( list );

		Component content = list.content();
		content.clear();


		final int ORANGE_COLOR = 0xFF9933;
		CreditsBlock orange = new CreditsBlock(true, ORANGE_COLOR,
				"Orange Pixel Dungeon",
				new Image(Assets.Interfaces.ORANGE_AVATAR),
				"Developed by: _NuocCam_\nA fork of Shattered Pixel Dungeon",
				null,
				null);
		orange.setRect((w - colWidth)/2f, insets.top + 6, colWidth, 0);
		content.add(orange);

		ContactsBlock contacts = new ContactsBlock(ORANGE_COLOR);
		contacts.setRect(orange.left(), orange.bottom() + 2, colWidth, 0);
		content.add(contacts);

		final float top0 = contacts.bottom() + 12;
		addLine(top0 - 6, content);

		//*** Shattered Pixel Dungeon Credits ***

		CreditsBlock shpx = new CreditsBlock(true, Window.SHPX_COLOR,
				"Shattered Pixel Dungeon",
				Icons.SHPX.get(),
				"Developed by: _Evan Debenham_\nBased on Pixel Dungeon's open source",
				"ShatteredPixel.com",
				"https://ShatteredPixel.com");
		if (landscape()){
			shpx.setRect((w - fullWidth)/2f - 6, top0 + 20, 120, 0);
		} else {
			shpx.setRect((w - fullWidth)/2f, top0, 120, 0);
		}
		content.add(shpx);

		CreditsBlock aleks = new CreditsBlock(false, Window.SHPX_COLOR,
				"Splash & Dungeon Art:",
				Icons.ALEKS.get(),
				"Aleksandar Komitov",
				"alekskomitov.com",
				"https://www.alekskomitov.com/");
		aleks.setSize(colWidth/2f, 0);
		if (landscape()){
			aleks.setPos(shpx.right(), top0);
		} else {
			aleks.setPos(w/2f - colWidth/2f, shpx.bottom()+6);
		}
		content.add(aleks);

		CreditsBlock lumine = new CreditsBlock(false, Window.SHPX_COLOR,
				"Composer:",
				Icons.LUMINE.get(),
				"Lumine Haaristo",
				"youtube.com/@Lumine...",
				"https://www.youtube.com/@LumineThomasHaaristo");
		lumine.setRect(aleks.right(), aleks.top(), colWidth/2f, 0);
		content.add(lumine);

		CreditsBlock pumpkin = new CreditsBlock(false, Window.SHPX_COLOR,
				"Item Pixel Art:",
				Icons.PUMPKINVOLT.get(),
				"PumpkinVolt",
				null,
				null);
		pumpkin.setSize(colWidth/2f, 0);
		pumpkin.setRect(aleks.left(), aleks.bottom()+6, colWidth/2f, 0);
		content.add(pumpkin);

		CreditsBlock celesti = new CreditsBlock(false, Window.SHPX_COLOR,
				"Sound Effects:",
				Icons.CELESTI.get(),
				"Celesti",
				"celesti-whispers.itch.io",
				"https://celesti-whispers.itch.io/");
		celesti.setRect(pumpkin.right(), pumpkin.top(), colWidth/2f, 0);
		content.add(celesti);

		CreditsBlock alastair = new CreditsBlock(false, Window.SHPX_COLOR,
				"Additional Pixel Art:",
				Icons.ALASTAIR.get(),
				"Alastair Braun",
				null,
				null);
		alastair.setSize(colWidth/2f, 0);
		alastair.setRect(pumpkin.left(), celesti.bottom()+6, colWidth/2f, 0);
		content.add(alastair);

		//*** Pixel Dungeon Credits ***

		final int WATA_COLOR = 0x55AAFF;
		CreditsBlock wata = new CreditsBlock(true, WATA_COLOR,
				"Pixel Dungeon",
				Icons.WATA.get(),
				"Developed by: _Watabou_\nInspired by Brian Walker's Brogue",
				"watabou.itch.io",
				"https://watabou.itch.io/");
		if (landscape()){
			wata.setRect(shpx.left(), alastair.bottom() + 8, colWidth, 0);
		} else {
			wata.setRect(shpx.left(), alastair.bottom() + 8, colWidth, 0);
		}
		content.add(wata);

		addLine(wata.top() - 4, content);

		CreditsBlock cube = new CreditsBlock(false, WATA_COLOR,
				"Music:",
				Icons.CUBE_CODE.get(),
				"Cube Code",
				null,
				null);
		cube.setSize(colWidth/2f, 0);
		if (landscape()){
			cube.setPos(wata.right() + colWidth/4f, wata.top() + (wata.height() - cube.height())/2f);
		} else {
			cube.setPos(aleks.left() + colWidth/4f, wata.bottom()+6);
		}
		content.add(cube);

		//*** libGDX Credits ***

		final int GDX_COLOR = 0xE44D3C;
		CreditsBlock gdx = new CreditsBlock(true,
				GDX_COLOR,
				"libGDX",
				Icons.LIBGDX.get(),
				"ShatteredPD is powered by _libGDX_!",
				"libgdx.com",
				"https://libgdx.com/");
		if (landscape()){
			gdx.setRect(wata.left(), wata.bottom() + 8, colWidth, 0);
		} else {
			gdx.setRect(wata.left(), cube.bottom() + 8, colWidth, 0);
		}
		content.add(gdx);

		addLine(gdx.top() - 4, content);

		CreditsBlock arcnor = new CreditsBlock(false, GDX_COLOR,
				"Pixel Dungeon GDX:",
				Icons.ARCNOR.get(),
				"Edu García",
				"gamedev.place/@arcnor",
				"https://mastodon.gamedev.place/@arcnor");
		arcnor.setSize(colWidth/2f, 0);
		if (landscape()){
			arcnor.setPos(gdx.right(), gdx.top() + (gdx.height() - arcnor.height())/2f);
		} else {
			arcnor.setPos(aleks.left(), gdx.bottom()+6);
		}
		content.add(arcnor);

		CreditsBlock purigro = new CreditsBlock(false, GDX_COLOR,
				"Shattered GDX Help:",
				Icons.PURIGRO.get(),
				"Kevin MacMartin",
				"github.com/prurigro",
				"https://github.com/prurigro/");
		purigro.setRect(arcnor.right()+2, arcnor.top(), colWidth/2f, 0);
		content.add(purigro);

		//*** Transifex Credits ***

		CreditsBlock transifex = new CreditsBlock(true,
				Window.TITLE_COLOR,
				null,
				null,
				"ShatteredPD is community-translated via _Transifex_! Thank you so much to all of Shattered's volunteer translators!",
				"transifex.com/shattered-pixel/...",
				"https://explore.transifex.com/shattered-pixel/shattered-pixel-dungeon/");
		transifex.setRect((Camera.main.width - colWidth)/2f, purigro.bottom() + 12, colWidth, 0);
		content.add(transifex);

		addLine(transifex.top() - 4, content);

		addLine(transifex.bottom() + 4, content);

		//*** Freesound Credits ***

		CreditsBlock freesound = new CreditsBlock(true,
				Window.TITLE_COLOR,
				null,
				null,
				"Shattered Pixel Dungeon uses the following sound samples from _freesound.org_:\n\n" +

				"Creative Commons Attribution License:\n" +
				"_SFX ATTACK SWORD 001.wav_ by _JoelAudio_\n" +
				"_Pack: Slingshots and Longbows_ by _saturdaysoundguy_\n" +
				"_Cracking/Crunching, A.wav_ by _InspectorJ_\n" +
				"_Extracting a sword.mp3_ by _Taira Komori_\n" +
				"_Pack: Uni Sound Library_ by _timmy h123_\n\n" +

				"Creative Commons Zero License:\n" +
				"_Pack: Movie Foley: Swords_ by _Black Snow_\n" +
				"_machine gun shot 2.flac_ by _qubodup_\n" +
				"_m240h machine gun burst 4.flac_ by _qubodup_\n" +
				"_Pack: Onomatopoeia_ by _Adam N_\n" +
				"_Pack: Watermelon_ by _lolamadeus_\n" +
				"_metal chain_ by _Mediapaja2009_\n" +
				"_Pack: Sword Clashes Pack_ by _JohnBuhr_\n" +
				"_Pack: Metal Clangs and Pings_ by _wilhellboy_\n" +
				"_Pack: Stabbing Stomachs & Crushing Skulls_ by _TheFilmLook_\n" +
				"_Sheep bleating_ by _zachrau_\n" +
				"_Lemon,Juicy,Squeeze,Fruit.wav_ by _Filipe Chagas_\n" +
				"_Lemon,Squeeze,Squishy,Fruit.wav_ by _Filipe Chagas_",
				"freesound.org",
				"https://www.freesound.org");
		freesound.setRect(transifex.left()-10, transifex.bottom() + 8, colWidth+20, 0);
		content.add(freesound);

		content.setSize( fullWidth, freesound.bottom()+10 + insets.bottom );

		list.setRect( 0, 0, w, h );
		list.scrollTo(0, 0);

		ExitButton btnExit = new ExitButton();
		int ofs = PixelScene.landscape() ? 0 : 4;
		btnExit.setPos( Camera.main.width - btnExit.width() - ofs, ofs );
		add( btnExit );

		//fadeIn();
	}
	
	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchScene(TitleScene.class);
	}

	private void addLine( float y, Group content ){
		ColorBlock line = new ColorBlock(Camera.main.width, 1, 0xFF333333);
		line.y = y;
		content.add(line);
	}

	private static class CreditsBlock extends Component {

		boolean large;
		RenderedTextBlock title;
		Image avatar;
		Flare flare;
		RenderedTextBlock body;

		Link link;

		//many elements can be null, but body is assumed to have content.
		private CreditsBlock(boolean large, int highlight, String title, Image avatar, String body, String linkText, String linkUrl){
			super();

			this.large = large;

			if (title != null) {
				this.title = PixelScene.renderTextBlock(title, large ? 8 : 6);
				if (highlight != -1) this.title.hardlight(highlight);
				add(this.title);
			}

			if (avatar != null){
				this.avatar = avatar;
				add(this.avatar);
			}

			if (large && highlight != -1 && this.avatar != null){
				this.flare = new Flare( 7, 24 ).color( highlight, true ).show(this.avatar, 0);
				this.flare.angularSpeed = 20;
			}

			this.body = PixelScene.renderTextBlock(body, 6);
			if (highlight != -1) this.body.setHightlighting(true, highlight);
			if (large) this.body.align(RenderedTextBlock.CENTER_ALIGN);
			add(this.body);

			if (linkText != null && linkUrl != null){
				this.link = new Link(linkText, highlight, new Callback() {
					@Override
					public void call() {
						ShatteredPixelDungeon.platform.openURI( linkUrl );
					}
				});
				add(this.link);
			}

		}

		@Override
		protected void layout() {
			super.layout();

			float topY = top();

			if (title != null){
				title.maxWidth((int)width());
				title.setPos( x + (width() - title.width())/2f, topY);
				topY += title.height() + (large ? 2 : 1);
			}

			if (large){

				if (avatar != null){
					avatar.x = x + (width()-avatar.width())/2f;
					avatar.y = topY;
					PixelScene.align(avatar);
					if (flare != null){
						flare.point(avatar.center());
					}
					topY = avatar.y + avatar.height() + 2;
				}

				body.maxWidth((int)width());
				body.setPos( x + (width() - body.width())/2f, topY);
				topY += body.height() + 2;

			} else {

				if (avatar != null){
					avatar.x = x;
					body.maxWidth((int)(width() - avatar.width - 1));

					float fullAvHeight = Math.max(avatar.height(), 16);
					if (fullAvHeight > body.height()){
						avatar.y = topY + (fullAvHeight - avatar.height())/2f;
						PixelScene.align(avatar);
						body.setPos( avatar.x + avatar.width() + 1, topY + (fullAvHeight - body.height())/2f);
						topY += fullAvHeight + 1;
					} else {
						avatar.y = topY + (body.height() - fullAvHeight)/2f;
						PixelScene.align(avatar);
						body.setPos( avatar.x + avatar.width() + 1, topY);
						topY += body.height() + 2;
					}

				} else {
					topY += 1;
					body.maxWidth((int)width());
					body.setPos( x, topY);
					topY += body.height()+2;
				}

			}

			if (link != null){
				if (large) topY += 1;
				link.setPos( x + (width() - link.width())/2f, topY);
				topY += link.height();
			}

			topY -= 2;

			height = Math.max(height, topY - top());
		}
	}

	//underlined text that does something when tapped
	private static class Link extends Component {

		private RenderedTextBlock text;
		private ColorBlock underline;
		private PointerArea hotArea;

		private Link( String label, int highlight, Callback action ){
			super();

			int color = 0xFFFFFFFF;
			if (highlight != -1) color = 0xFF000000 | highlight;
			underline = new ColorBlock(1, 1, color);
			add(underline);

			text = PixelScene.renderTextBlock(label, 6);
			//or the _ in the discord name gets eaten as highlighting
			text.setHightlighting(false);
			if (highlight != -1) text.hardlight(highlight);
			add(text);

			hotArea = new PointerArea(0, 0, 0, 0){
				@Override
				protected void onClick( PointerEvent event ) {
					action.call();
				}
			};
			add(hotArea);

			label(label);
		}

		private void label( String label ){
			text.text(label);
			width = text.width();
			height = text.height() + 2;
			layout();
		}

		@Override
		protected void layout() {
			super.layout();

			text.setPos(x, y);

			underline.size(text.width(), PixelScene.align(0.49f));
			underline.x = text.left();
			underline.y = text.bottom() + 1;

			hotArea.x = text.left() - 1;
			hotArea.y = text.top() - 1;
			hotArea.width = text.width() + 2;
			hotArea.height = text.height() + 2;
		}
	}

	//Orange's own links, in two short rows so they fit a phone as well as a PC
	private static class ContactsBlock extends Component {

		private static final String GITHUB_URL = "https://github.com/NuocCam/orange-pixel-dungeon";
		private static final String FACEBOOK_URL = "https://www.facebook.com/nguyentrungdung11346/";
		private static final String DISCORD_NAME = "_nuoccam";

		private static final float COPIED_TIME = 2f;

		private Link github;
		private Link facebook;
		private RenderedTextBlock discordLabel;
		private Link discord;

		private float copiedLeft = 0;

		private ContactsBlock( int highlight ){
			super();

			github = new Link("GitHub", highlight, new Callback() {
				@Override
				public void call() {
					ShatteredPixelDungeon.platform.openURI( GITHUB_URL );
				}
			});
			add(github);

			facebook = new Link("Facebook", highlight, new Callback() {
				@Override
				public void call() {
					ShatteredPixelDungeon.platform.openURI( FACEBOOK_URL );
				}
			});
			add(facebook);

			discordLabel = PixelScene.renderTextBlock("Discord:", 6);
			add(discordLabel);

			//Discord can't open a profile from a username, so tapping copies the name instead
			discord = new Link(DISCORD_NAME, highlight, new Callback() {
				@Override
				public void call() {
					Gdx.app.getClipboard().setContents( DISCORD_NAME );
					discord.label("copied!");
					copiedLeft = COPIED_TIME;
					layout();
				}
			});
			add(discord);
		}

		@Override
		public void update() {
			super.update();

			if (copiedLeft > 0){
				copiedLeft -= Game.elapsed;
				if (copiedLeft <= 0){
					discord.label(DISCORD_NAME);
					layout();
				}
			}
		}

		@Override
		protected void layout() {
			super.layout();

			float rowWidth = github.width() + 8 + facebook.width();
			github.setPos( PixelScene.align(x + (width() - rowWidth)/2f), y);
			facebook.setPos( github.right() + 8, y);

			float topY = github.bottom() + 2;
			rowWidth = discordLabel.width() + 2 + discord.width();
			discordLabel.setPos( PixelScene.align(x + (width() - rowWidth)/2f), topY);
			discord.setPos( discordLabel.right() + 2, topY);

			height = discord.bottom() - y;
		}
	}
}
