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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.watabou.utils.RectF;

public class FakePastySprite extends MimicSprite {

	//the picture and shadow a pasty lying on the floor has
	private boolean disguised = false;
	private RectF twitch;

	@Override
	protected int texOffset() {
		//the fifth row of the mimic sheet
		return 64;
	}

	public FakePastySprite() {
		super();

		//hidden, it's cut straight from the item sheet, holiday looks and all
		int image = new Pasty().image;
		RectF still = ItemSpriteSheet.getFrame(image);
		//same spot on the sheet, flipping to it is the twitch
		twitch = new RectF(still);

		advancedHiding = new Animation( 1, true );
		advancedHiding.frames( still );

		hiding = new Animation( 1, true );
		hiding.frames( still, still, still, still, still, twitch );
	}

	@Override
	public void play( Animation anim ) {
		boolean disguise = anim == hiding || anim == advancedHiding;
		if (disguise != disguised){
			disguised = disguise;
			texture( disguise ? ItemSpriteSheet.getTex(new Pasty().image) : Assets.Sprites.MIMIC );
			shadowWidth = 1f;
			shadowOffset = disguise ? 0.5f : -0.4f;
			flipHorizontal = false;
			//the new sheet needs a frame set, even for the same animation
			curAnim = null;
		}
		super.play( anim );
	}

	@Override
	public void frame( RectF frame ) {
		if (disguised){
			flipHorizontal = frame == twitch;
		}
		super.frame( frame );
	}
}
