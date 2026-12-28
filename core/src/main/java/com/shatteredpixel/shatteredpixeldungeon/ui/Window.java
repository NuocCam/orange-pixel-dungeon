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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShadowBox;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

public class Window extends Group implements Signal.Listener<KeyEvent> {

	protected int width;
	protected int height;

	protected int xOffset;
	protected int yOffset;
	
	protected PointerArea blocker;
	protected ShadowBox shadow;
	protected NinePatch chrome;

	//when a room mode window last closed, and for how long this one has been drawn
	private static float closed;
	private float drawn = -1;
	private ColorBlock dim;
	//seconds before it shows up, it takes the taps all the same
	protected float delay;
	//covers the screen, so it comes out of black instead of sliding up
	protected boolean full;

	public static final int WHITE = 0xFFFFFF;
	//set by the interface style, see updateColors()
	public static int TITLE_COLOR = 0xFFFF44;
	public static int HIGHLIGHT_COLOR = 0xFFFF44;
	//backings for item slots and the plain indicator tag
	public static int SLOT_COLOR = 0x9953564D;
	public static int SLOT_EQUIPPED = 0x9991938C;
	public static int SLOT_INACTIVE = 0x9942443D;
	public static int TAG_COLOR = 0xA3A695;
	//scroll bar thumb, and the dark fill over locked talent tiers
	public static int THUMB_COLOR = 0xFF7B8073;
	public static int SHADE_COLOR = 0xFF222222;

	static {
		updateColors();
	}

	public static void updateColors(){
		if (SPDSettings.orangeInterface()){
			//orange titles, highlighted words in a lighter amber
			TITLE_COLOR = 0xFF9933;
			HIGHLIGHT_COLOR = 0xFFC447;
			SLOT_COLOR = 0x995E3E2C;
			SLOT_EQUIPPED = 0x99A0683C;
			SLOT_INACTIVE = 0x99402A1F;
			TAG_COLOR = 0xE6803A;
			THUMB_COLOR = 0xFFB45A22;
			SHADE_COLOR = 0xFF22160F;
		} else {
			TITLE_COLOR = 0xFFFF44;
			HIGHLIGHT_COLOR = 0xFFFF44;
			SLOT_COLOR = 0x9953564D;
			SLOT_EQUIPPED = 0x9991938C;
			SLOT_INACTIVE = 0x9942443D;
			TAG_COLOR = 0xA3A695;
			THUMB_COLOR = 0xFF7B8073;
			SHADE_COLOR = 0xFF222222;
		}
	}
	public static final int SHPX_COLOR = 0x33BB33;
	
	public Window() {
		this( 0, 0, Chrome.get( Chrome.Type.WINDOW ) );
	}
	
	public Window( int width, int height ) {
		this( width, height, Chrome.get( Chrome.Type.WINDOW ) );
	}

	public Window( int width, int height, NinePatch chrome ) {
		super();
		
		blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				if (Window.this.parent != null && !Window.this.chrome.overlapsScreenPoint(
					(int) event.current.x,
					(int) event.current.y )) {
					
					onBackPressed();
				}
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add( blocker );
		
		this.chrome = chrome;

		this.width = width;
		this.height = height;

		shadow = new ShadowBox();
		shadow.am = 0.5f;
		shadow.camera = PixelScene.uiCamera.visible ?
				PixelScene.uiCamera : Camera.main;
		add( shadow );

		chrome.x = -chrome.marginLeft();
		chrome.y = -chrome.marginTop();
		chrome.size(
			width - chrome.x + chrome.marginRight(),
			height - chrome.y + chrome.marginBottom() );
		add( chrome );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);
		
		camera = new Camera( 0, 0,
			(int)chrome.width,
			(int)chrome.height,
			PixelScene.defaultZoom );
		camera.x = (int)(insets.left + (screenW - camera.width * camera.zoom) / 2);
		camera.y = (int)(insets.top + (screenH - camera.height * camera.zoom) / 2);
		camera.y -= yOffset * camera.zoom;
		camera.scroll.set( chrome.x, chrome.y );
		Camera.add( camera );

		shadow.boxRect(
				camera.x / camera.zoom,
				camera.y / camera.zoom,
				chrome.width(), chrome.height );

		KeyEvent.addKeyListener( this );
	}
	
	public void resize( int w, int h ) {
		this.width = w;
		this.height = h;
		
		chrome.size(
			width + chrome.marginHor(),
			height + chrome.marginVer() );
		
		camera.resize( (int)chrome.width, (int)chrome.height );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);

		camera.x = (int)(screenW - camera.screenWidth()) / 2;
		camera.x += insets.left;
		camera.x += xOffset * camera.zoom;

		camera.y = (int)(screenH - camera.screenHeight()) / 2;
		camera.y += insets.top;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	public Point getOffset(){
		return new Point(xOffset, yOffset);
	}

	public final void offset( Point offset ){
		offset(offset.x, offset.y);
	}

	//windows with scroll panes will likely need to override this and refresh them when offset changes
	public void offset( int xOffset, int yOffset ){
		camera.x -= this.xOffset * camera.zoom;
		this.xOffset = xOffset;
		camera.x += xOffset * camera.zoom;

		camera.y -= this.yOffset * camera.zoom;
		this.yOffset = yOffset;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	//ensures the window, with offset, does not go beyond a given margin
	public void boundOffsetWithMargin( int margin ){
		float x = camera.x / camera.zoom;
		float y = camera.y / camera.zoom;

		Camera sceneCam = PixelScene.uiCamera.visible ? PixelScene.uiCamera : Camera.main;

		int newXOfs = xOffset;
		if (newXOfs != 0) {
			if (x < margin) {
				newXOfs += margin - x;
			} else if (x + camera.width > sceneCam.width - margin) {
				newXOfs += (sceneCam.width - margin) - (x + camera.width);
			}
		}

		int newYOfs = yOffset;
		if (newYOfs != 0) {
			if (y < margin) {
				newYOfs += margin - y;
			} else if (y + camera.height > sceneCam.height - margin) {
				newYOfs += (sceneCam.height - margin) - (y + camera.height);
			}
		}

		offset(newXOfs, newYOfs);
	}
	
	public boolean waiting() {
		return delay > 0 && drawn < delay;
	}

	//room mode windows open softly. Its all done while drawing, so cameras and taps never move
	@Override
	public synchronized void draw() {
		if (!Dungeon.rooms || !(Game.scene() instanceof GameScene)) {
			super.draw();
			return;
		}

		if (drawn == -1) {
			//one taking the place of another is just there, or the screen blinks
			drawn = Math.abs(Game.timeTotal - closed) < 0.1f ? 0.2f : 0;
		} else {
			//a slow frame while it was built mustnt eat all of it
			drawn += Math.min(Game.elapsed, 0.035f);
		}
		float p = Math.min(1, (drawn - delay) / 0.18f);
		if (p < 0) return;

		if (dim == null) {
			dim = new ColorBlock(PixelScene.uiCamera.width, PixelScene.uiCamera.height, 0xFF000000);
			dim.camera = PixelScene.uiCamera;
		}

		if (full) {
			if (p >= 0.5f) super.draw();
			if (p < 1) {
				dim.alpha(1 - Math.abs(2*p - 1));
				dim.draw();
			}
			return;
		}

		dim.alpha(0.3f * p);
		dim.draw();
		if (p == 1) {
			super.draw();
			return;
		}

		NoosaScript script = NoosaScript.get();
		script.slide = Math.round(10 * (1-p)*(1-p) * camera.zoom);
		script.resetCamera();
		float shadowY = shadow.y;
		shadow.y += script.slide / camera.zoom;
		super.draw();
		//its own frame once more over the inside, thinning out
		float am = chrome.am;
		chrome.am = am * (1-p);
		chrome.draw();
		chrome.am = am;
		shadow.y = shadowY;
		script.slide = 0;
		script.resetCamera();
	}

	public void hide() {
		if (parent != null) {
			parent.erase(this);
		}
		destroy();
	}
	
	@Override
	public void destroy() {
		super.destroy();
		
		if (drawn != -1 && !waiting()) closed = Game.timeTotal;
		Camera.remove( camera );
		KeyEvent.removeKeyListener( this );
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
		if (event.pressed) {
			if (KeyBindings.getActionForKey( event ) == SPDAction.BACK
				|| KeyBindings.getActionForKey( event ) == SPDAction.WAIT){
				onBackPressed();
			}
		}
		
		return true;
	}
	
	public void onBackPressed() {
		hide();
	}

}
