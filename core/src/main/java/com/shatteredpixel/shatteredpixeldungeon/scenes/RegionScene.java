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

import com.badlogic.gdx.Input;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BoarSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BruteSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FrostwingSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GravekeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GuardSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HailcallerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MantisSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MummySprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PallbearerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimebruteSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpinnerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ThiefSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WolfSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.ColorMath;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

import java.io.IOException;

//picking which way down, before floors 1, 6 and 11. The screen is cut in two along a slant,
// side by side in landscape and stacked in portrait
public class RegionScene extends PixelScene {

	//the floor being entered
	public static int depth;
	//the open side, static so a resize keeps it
	private static int picked = -1;

	//side 0 is the usual region, side 1 the other one
	private static final String[][] NAMES = {
			{"sewers", "jungle"}, {"prison", "graveyard"}, {"caves", "frozen"}};
	private static final String[][] ART = {
			{Assets.Splashes.SEWERS, Assets.Splashes.JUNGLE},
			{Assets.Splashes.PRISON, Assets.Splashes.GRAVEYARD},
			{Assets.Splashes.CAVES, Assets.Splashes.FROZEN}};
	//what each picture is centered on
	private static final int[][] FOCUS = {{485, 330}, {402, 420}, {340, 400}};

	{
		inGameScene = true;
	}

	private boolean land;
	//L runs across the cut and T along it
	private float W, H, L, T, slant;
	//screen edges inside the safe area, then where the sides' own things start and end
	private float left, top, right, bottom, roofY, floorY;

	private float split, speed;
	private final float[] on = new float[2], off = new float[2];
	private int leaving = -1;
	private float leftFor;

	private final Slant[] art = new Slant[2], shade = new Slant[2], seam = new Slant[7];
	private final RenderedTextBlock[] name = new RenderedTextBlock[2], line = new RenderedTextBlock[2];
	private final StyledButton[] descend = new StyledButton[2];
	private CharSprite[][] mobs;
	private NinePatch panel;
	private RenderedTextBlock title;
	private StyledButton fate;
	private ExitButton btnExit;
	private Signal.Listener<KeyEvent> keys;

	private float nameH, lineH, mobH, halfW, baseY, footY;
	private final float[] rowW = new float[2];
	//enemy size with no side open, on the open side and on the closed one. 0 for no room
	private float evenSize, openSize, closedSize;

	private final float[] px = new float[4], py = new float[4];

	public static boolean needed( int depth ){
		//everyone gets the same daily
		if (Dungeon.daily) return false;
		//nor for rooms. The hero check is because the flag is still the last run's while a normal one starts
		if (Dungeon.rooms && Dungeon.hero != null) return false;
		//the branch and floor list are still the last run's here
		if (depth == 1) return !SPDSettings.intro();
		return (depth == 6 || depth == 11)
				&& Dungeon.branch == 0 && !Dungeon.levelHasBeenGenerated(depth, 0);
	}

	public static void open( int depth ){
		RegionScene.depth = depth;
		picked = -1;
		if (Dungeon.hero != null){
			//so closing the game here doesn't undo the boss fight
			try {
				Dungeon.saveAll();
			} catch (IOException e) {
				ShatteredPixelDungeon.reportException(e);
			}
		}
		Game.switchScene(RegionScene.class);
	}

	//the side the seed would have taken
	public static int fate(){
		boolean other;
		if (depth == 1)         other = Dungeon.rollJungle(Dungeon.seed);
		else if (depth == 6)    other = Dungeon.rollGraveyard(Dungeon.seed);
		else                    other = Dungeon.rollFrozen(Dungeon.seed);
		return other ? 1 : 0;
	}

	public static void pick( int side ){
		if (depth == 1)         Dungeon.jungle = side == 1;
		else if (depth == 6)    Dungeon.graveyard = side == 1;
		else                    Dungeon.frozen = side == 1;
		Game.switchScene(InterlevelScene.class);
	}

	@Override
	public void create() {
		super.create();

		W = Camera.main.width;
		H = Camera.main.height;
		land = W > H;
		L = land ? W : H;
		T = land ? H : W;
		slant = land ? 0.28f : 0.22f;

		RectF insets = getCommonInsets();
		left = insets.left;
		top = insets.top;
		right = W - insets.right;
		bottom = H - insets.bottom;
		//under the title and above the fate button
		roofY = top + 24;
		floorY = bottom - 23;

		int pair = depth / 5;
		for (int s = 0; s < 2; s++){
			add(art[s] = new Slant(ART[pair][s]));
		}
		Object dark = TextureCache.createGradient(
				0x00000000, 0x99000000, 0x99000000, 0x22000000, 0x99000000, 0xCC000000, 0xDD000000);
		for (int s = 0; s < 2; s++){
			add(shade[s] = new Slant(dark));
		}
		int[] glow = {0xFF000000, 0xFF3A2410, 0xFFFF9933, 0xFFFFE0A0, 0xFFFF9933, 0xFF3A2410, 0xFF000000};
		for (int i = 0; i < seam.length; i++){
			add(seam[i] = new Slant(TextureCache.createSolid(glow[i])));
		}

		//goes in before the buttons, so they get their taps first
		add(new PointerArea(0, 0, W, H){
			@Override
			protected void onClick( PointerEvent event ) {
				if (leaving != -1) return;
				PointF p = Camera.main.screenToCamera((int)event.current.x, (int)event.current.y);
				int side;
				if (land)   side = p.x < edge(p.y) ? 0 : 1;
				else        side = p.y < edge(p.x) ? 0 : 1;
				picked = picked == side ? -1 : side;
				Sample.INSTANCE.play(Assets.Sounds.CLICK);
			}
		});

		int textW;
		if (land) {
			//what the closed side has left at its narrowest
			textW = (int)Math.min(118, L*0.36f - Math.max(left, W - right) - slant*(T/2f - roofY) - 9);
		} else {
			textW = (int)Math.min(140, right - left - 10);
		}

		int nameSize = 15;
		for (int s = 0; s < 2; s++){
			name[s] = renderTextBlock(Messages.get(this, NAMES[pair][s]), nameSize);
			if (name[s].width() > textW) nameSize = 11;
		}
		for (int s = 0; s < 2; s++){
			final int side = s;
			if (nameSize != 15){
				name[s] = renderTextBlock(Messages.get(this, NAMES[pair][s]), nameSize);
			}
			name[s].maxWidth(textW);
			name[s].align(RenderedTextBlock.CENTER_ALIGN);
			add(name[s]);

			line[s] = renderTextBlock(Messages.get(this, NAMES[pair][s] + "_line"), 6);
			line[s].maxWidth(textW);
			line[s].align(RenderedTextBlock.CENTER_ALIGN);
			add(line[s]);

			descend[s] = new StyledButton(Chrome.Type.TOAST_TR, Messages.get(this, "descend"), 8){
				@Override
				protected void onClick() {
					leave(side);
				}
			};
			descend[s].textColor(0xFFB55A);
			descend[s].icon(Icons.get(Icons.STAIRS));
			descend[s].setSize(Math.max(68, descend[s].reqWidth() + 10), 18);
			add(descend[s]);

			nameH = Math.max(nameH, name[s].height());
			lineH = Math.max(lineH, line[s].height());
		}

		if (pair == 0){
			mobs = new CharSprite[][]{
					{new RatSprite(), new GnollSprite(), new CrabSprite()},
					{new WolfSprite(), new BoarSprite(), new MantisSprite()}};
		} else if (pair == 1){
			mobs = new CharSprite[][]{
					{new SkeletonSprite(), new ThiefSprite(), new GuardSprite()},
					{new MummySprite(), new PallbearerSprite(), new GravekeeperSprite()}};
		} else {
			mobs = new CharSprite[][]{
					{new BatSprite(), new BruteSprite(), new SpinnerSprite()},
					{new FrostwingSprite(), new RimebruteSprite(), new HailcallerSprite()}};
		}
		for (int s = 0; s < 2; s++){
			for (CharSprite mob : mobs[s]){
				//the right side looks back at the left one
				mob.flipHorizontal = s == 1;
				mob.frame(mob.frame());
				add(mob);
				rowW[s] += mob.width;
				mobH = Math.max(mobH, mob.height);
			}
		}

		//three enemies with 6 between them
		float wide = Math.max(rowW[0], rowW[1]);
		//name, line, room for the button and a gap on either side of it
		float textH = nameH + 3 + lineH;
		halfW = Math.max(wide*2 + 12, Math.max(descend[0].width(), textW)) / 2f;
		if (land){
			float tall = (floorY - roofY - textH - 27) / mobH;
			//same sums as textW, with more of the screen
			float spare = Math.max(left, W - right) + slant*(T/2f - roofY) + 9 + 12;
			openSize = size(Math.min(tall, (L*0.64f - spare) / wide));
			evenSize = size(Math.min(tall, (L*0.5f - spare) / wide));
			closedSize = size(Math.min(tall, (L*0.36f - spare) / wide));
			baseY = Math.max(roofY, Math.min(H*0.34f, floorY - textH - 27 - mobH*openSize));
			footY = Math.max(Math.min(bottom - 30, floorY), baseY + textH + 27 + mobH*openSize);
		} else {
			float fit = (right - left - 20) / wide;
			float cut = slant*halfW + 4;
			float open = Math.min(L*0.64f - cut - roofY, floorY - L*0.36f - cut);
			float even = Math.min(L*0.5f - cut - roofY, floorY - L*0.5f - cut);
			openSize = size(Math.min(fit, (open - textH - 27) / mobH));
			evenSize = size(Math.min(fit, (even - textH - 4) / mobH));
		}
		if (openSize < 1 || evenSize < 1){
			for (CharSprite[] row : mobs){
				for (CharSprite mob : row) mob.visible = false;
			}
			openSize = evenSize = closedSize = 0;
		}

		title = renderTextBlock(Messages.get(this, "title"), land ? 9 : 8);
		title.hardlight(0xE4DCCB);
		panel = Chrome.get(Chrome.Type.TOAST);
		panel.size(title.width() + 14, 17);
		add(panel);
		add(title);

		fate = new StyledButton(Chrome.Type.TOAST, Messages.get(this, "fate"), 6){
			@Override
			protected void onClick() {
				leave(fate());
			}
		};
		fate.icon(new ItemSprite(ItemSpriteSheet.GAMBLERS_DIE));
		fate.setSize(Math.max(84, fate.reqWidth() + 10), 18);
		add(fate);

		btnExit = new ExitButton(){
			@Override
			protected void onClick() {
				onBackPressed();
			}
		};
		int ofs = land ? 0 : 4;
		btnExit.setPos(right - btnExit.width() - ofs, top + ofs);
		btnExit.visible = btnExit.active = InterlevelScene.mode != InterlevelScene.Mode.FALL;
		add(btnExit);

		KeyEvent.addKeyListener(keys = new Signal.Listener<KeyEvent>() {
			@Override
			public boolean onSignal( KeyEvent event ) {
				if (!event.pressed || leaving != -1) return false;
				GameAction action = KeyBindings.getActionForKey(event);
				if (action == (land ? SPDAction.W : SPDAction.N)){
					picked = 0;
				} else if (action == (land ? SPDAction.E : SPDAction.S)){
					picked = 1;
				} else if (picked != -1
						&& (event.code == Input.Keys.ENTER || event.code == Input.Keys.NUMPAD_ENTER)){
					leave(picked);
				} else {
					return false;
				}
				Sample.INSTANCE.play(Assets.Sounds.CLICK);
				return true;
			}
		});

		split = want();
		for (int s = 0; s < 2; s++){
			on[s] = picked == s ? 1 : 0;
			off[s] = picked == 1-s ? 1 : 0;
		}
		place();

		fadeIn();
	}

	//enemies only come in sizes which keep their pixels square
	private float size( float fit ){
		return Math.min(2, (float)Math.floor(fit*defaultZoom) / defaultZoom);
	}

	private void leave( int side ){
		leaving = picked = side;
		fate.active = btnExit.active = false;
		descend[0].active = descend[1].active = false;
	}

	//where the cut is heading
	private float want(){
		//past the far edge when leaving, so the chosen side covers everything
		if (leaving == 0) return L*1.2f + T*slant/2f;
		if (leaving == 1) return -L*0.2f - T*slant/2f;
		if (picked == 0) return L*0.64f;
		if (picked == 1) return L*0.36f;
		return L/2f;
	}

	@Override
	public void update() {
		super.update();

		float time = Math.min(Game.elapsed, 0.05f);
		if (leaving != -1){
			leftFor += time;
			if (leftFor >= 0.35f && !Game.switchingScene()){
				pick(leaving);
			}
		}

		//a damped spring, so a tap halfway through turns it around without a jump
		float want = want();
		for (int i = 0; i < 4; i++){
			speed += (13*13*(want - split) - 2*13*speed) * time/4f;
			split += speed * time/4f;
		}
		float fade = 1 - (float)Math.pow(0.72, time*30);
		for (int s = 0; s < 2; s++){
			on[s] += ((picked == s ? 1 : 0) - on[s]) * fade;
			off[s] += ((picked == 1-s ? 1 : 0) - off[s]) * fade;
		}
		place();
	}

	//where the cut crosses, k along it
	private float edge( float k ){
		return split - (k - T/2f)*slant;
	}

	//corners of a piece running from a0 to b0 at one end of the cut, and a1 to b1 at the other
	private void cut( float a0, float b0, float a1, float b1 ){
		if (land){
			px[0] = a0; px[1] = b0; px[2] = b1; px[3] = a1;
			py[0] = py[1] = 0; py[2] = py[3] = H;
		} else {
			px[0] = px[3] = 0; px[1] = px[2] = W;
			py[0] = a0; py[1] = a1; py[2] = b1; py[3] = b0;
		}
	}

	//left edge for something w wide which spans y0 to y1, kept on its side of the slant
	private float across( int s, float w, float y0, float y1 ){
		if (!land) return (left + right - w)/2f;
		float cx = s == 0 ? (left + edge(H/2f))/2f : (edge(H/2f) + right)/2f;
		float min = s == 0 ? left + 2 : edge(y0) + 5;
		float max = s == 0 ? edge(y1) - 5 : right - 2;
		return Math.max(min, Math.min(max - w, cx - w/2f));
	}

	private void place(){
		//texts and buttons are gone before the screen is
		float ui = 1 - Math.min(1, leftFor/0.2f);

		for (int s = 0; s < 2; s++){
			float from = s == 0 ? 0 : Math.max(0, split - T*slant/2f);
			float to = s == 0 ? Math.min(L, split + T*slant/2f) : L;
			Slant a = art[s];
			float sc, ox, oy;
			if (land){
				sc = Math.max(W/a.width, H/a.height);
				ox = GameMath.gate(to - a.width*sc, (from + to)/2f - FOCUS[depth/5][s]*sc, from);
				oy = (H - a.height*sc)/2f;
			} else {
				//grows along with the side as it takes over
				sc = Math.max(W/a.width, Math.max(L*0.64f + T*slant/2f, to - from)/a.height);
				ox = GameMath.gate(W - a.width*sc, W/2f - FOCUS[depth/5][s]*sc, 0);
				oy = GameMath.gate(to - a.height*sc, (from + to - a.height*sc)/2f, from);
			}
			if (s == 0) cut(Math.min(0, edge(0)), edge(0), Math.min(0, edge(T)), edge(T));
			else        cut(edge(0), Math.max(L, edge(0)), edge(T), Math.max(L, edge(T)));
			for (int c = 0; c < 4; c++){
				a.corner(c, px[c], py[c], (px[c] - ox)/(a.width*sc), (py[c] - oy)/(a.height*sc));
			}
			a.brightness(mix(mix(0.8f, 1.05f, on[s]), 0.28f, off[s]));

			//the button has faded out before the space for it closes
			float show = Math.max(0, on[s]*2 - 1);
			float mobSize = mix(evenSize, openSize, on[s]);
			//a closed side too narrow for them loses them, as portrait always does
			if (land && closedSize >= 1) mobSize = mix(mobSize, closedSize, off[s]);
			float row = rowW[s]*mobSize + 12;

			float y, mobFoot;
			if (land){
				y = baseY;
				mobFoot = footY;
			} else {
				float gap = 23*Math.min(1, on[s]*2);
				float tall = nameH + 3 + lineH + gap + (mobH*mobSize + 4)*(1 - off[s]);
				float cx = (left + right)/2f;
				float roof = s == 0 ? roofY : edge(cx - halfW) + 4;
				float base = s == 0 ? edge(cx + halfW) - 4 : floorY;
				y = Math.max(roof, (roof + base - tall)/2f);
				mobFoot = y + nameH + 3 + lineH + gap + 4 + mobH*mobSize;
			}

			int colour = ColorMath.interpolate(0xFFFFFF, 0xFFB55A, on[s]);
			name[s].hardlight(ColorMath.interpolate(colour, 0x8A8A8A, off[s]));
			name[s].alpha(ui);
			name[s].setPos(across(s, name[s].width(), y, y + nameH), y);
			align(name[s]);

			float lineY = y + nameH + 3;
			line[s].hardlight(ColorMath.interpolate(0xE4DCCB, 0x777777, off[s]));
			line[s].alpha(ui);
			line[s].setPos(across(s, line[s].width(), lineY, lineY + line[s].height()), lineY);
			align(line[s]);

			StyledButton b = descend[s];
			float btnY = lineY + lineH + 5 + 4*(1 - show);
			b.visible = show*ui > 0.02f;
			b.active = leaving == -1 && picked == s && show > 0.5f;
			b.alpha(show*ui);
			b.setRect(across(s, b.width(), btnY, btnY + b.height()), btnY, b.width(), b.height());
			align(b);

			//a soft shadow behind it all, so it reads over any picture
			float g0 = y - 22, g1 = mobFoot + 22;
			if (s == 0) cut(Math.min(0, edge(0)), edge(0), Math.min(0, edge(T)), edge(T));
			else        cut(edge(0), Math.max(L, edge(0)), edge(T), Math.max(L, edge(T)));
			for (int c = 0; c < 4; c++){
				shade[s].corner(c, px[c], py[c], (py[c] - g0)/(g1 - g0), 0.5f);
			}
			shade[s].alpha(ui);

			float x = across(s, row, mobFoot - mobH*mobSize, mobFoot);
			float alpha = !land || closedSize < 1 ? 1 - off[s] : 1;
			if (leaving == 1-s) alpha *= ui;
			for (CharSprite mob : mobs[s]){
				mob.scale.set(mobSize);
				mob.x = x;
				mob.y = mobFoot - mob.height();
				align(mob);
				mob.brightness(mix(1, 0.3f, off[s]));
				mob.alpha(alpha);
				x += mob.width() + 6;
			}
		}

		for (int i = 0; i < seam.length; i++){
			float q = i - seam.length/2f;
			cut(edge(0) + q, edge(0) + q + 1, edge(T) + q, edge(T) + q + 1);
			for (int c = 0; c < 4; c++){
				seam[i].corner(c, px[c], py[c], 0.5f, 0.5f);
			}
		}

		float mid = (left + right)/2f;
		float titleX = (land ? edge(top + 12) : mid) - panel.width/2f;
		float titleMax = (btnExit.visible ? btnExit.left() : right) - 2 - panel.width;
		panel.x = Math.max(left + 2, Math.min(titleMax, titleX));
		panel.y = top + 4;
		align(panel);
		panel.alpha(ui);
		title.setPos(panel.x + (panel.width - title.width())/2f, panel.y + (17 - title.height())/2f);
		align(title);
		title.alpha(ui);

		float fateX = (land ? edge(bottom - 12) : mid) - fate.width()/2f;
		fateX = Math.max(left + 2, Math.min(right - 2 - fate.width(), fateX));
		fate.setRect(fateX, bottom - 21, fate.width(), fate.height());
		align(fate);
		fate.alpha(ui);
		btnExit.icon().alpha(ui);
	}

	private static float mix( float a, float b, float p ){
		return a + (b - a)*p;
	}

	@Override
	protected void onBackPressed() {
		//no climbing back up a pit
		if (leaving != -1 || InterlevelScene.mode == InterlevelScene.Mode.FALL) return;

		if (Dungeon.hero == null){
			ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
		} else {
			//the hero is still stood on the stairs
			InterlevelScene.mode = InterlevelScene.Mode.NONE;
			InterlevelScene.curTransition = null;
			Game.switchScene(GameScene.class);
		}
	}

	@Override
	public void destroy() {
		KeyEvent.removeKeyListener(keys);
		super.destroy();
	}

	//an image with its corners put anywhere, so a side can be cut along the slant
	private static class Slant extends Image {

		Slant( Object tx ){
			super(tx);
		}

		void corner( int i, float x, float y, float u, float v ){
			vertices[i*4]       = x;
			vertices[i*4 + 1]   = y;
			vertices[i*4 + 2]   = u;
			vertices[i*4 + 3]   = v;
			dirty = true;
		}

		//x, y and the size don't say where it really is
		@Override
		public boolean isVisible() {
			return visible;
		}
	}
}
