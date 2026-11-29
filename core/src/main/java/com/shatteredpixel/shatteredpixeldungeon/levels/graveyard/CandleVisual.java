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

package com.shatteredpixel.shatteredpixeldungeon.levels.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

public class CandleVisual extends Group {

	private final int pos;

	private final Image candle;
	private final Emitter glint = new Emitter();
	private final Emitter fire = new Emitter();

	private boolean shownLit = false;

	//unlit, lit, then the same two for vigil candles
	public static Image image( boolean lit, boolean vigil ){
		Image image = new Image(Assets.Sprites.CANDLES);
		frame(image, lit, vigil);
		return image;
	}

	private static void frame( Image image, boolean lit, boolean vigil ){
		int index = (vigil ? 2 : 0) + (lit ? 1 : 0);
		image.frame(index * DungeonTilemap.SIZE, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
	}

	public CandleVisual( int pos ){
		this.pos = pos;

		PointF p = DungeonTilemap.tileCenterToWorld(pos);

		candle = image(false, Dungeon.level.candles().isVigil(pos));
		candle.x = p.x - DungeonTilemap.SIZE/2f;
		candle.y = p.y - DungeonTilemap.SIZE/2f;
		add(candle);

		glint.pos(p.x - 2, p.y - 4, 4, 4);
		glint.pour(Speck.factory(Speck.LIGHT), 2.5f);
		add(glint);

		fire.pos(p.x - 1, p.y - 4, 1, 0);
		fire.pour(FlameParticle.FACTORY, 0.2f);
		//inside the emitter, so it's drawn as light too
		fire.add(new Halo(12, 0xFFFFCC, 0.4f).point(p.x, p.y - 3));
		fire.visible = fire.active = false;
		add(fire);

		visible = false;
	}

	@Override
	public void update() {
		if (!(visible = Dungeon.level.visited[pos])) {
			return;
		}

		boolean lit = Dungeon.level.candles().isLit(pos);
		if (lit != shownLit){
			shownLit = lit;
			frame(candle, lit, Dungeon.level.candles().isVigil(pos));
		}
		fire.visible = fire.active = lit && Dungeon.level.heroFOV[pos];
		glint.visible = glint.active = !lit;

		super.update();
	}
}
