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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.input.PointerEvent;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PointF;

//outlines the tile under the mouse cursor, desktop only
public class HoverCell extends Group {

	private static final int COLOR        = 0xFFFFFF;
	private static final int TARGET_COLOR = 0xFF9933;

	//top, bottom, left, right
	private final ColorBlock[] edges = new ColorBlock[4];

	private int cell = -1;

	public HoverCell() {
		for (int i = 0; i < edges.length; i++) {
			edges[i] = new ColorBlock(1, 1, 0xFFFFFFFF);
			add(edges[i]);
		}
		edges[0].size(DungeonTilemap.SIZE, 1);
		edges[1].size(DungeonTilemap.SIZE, 1);
		edges[2].size(1, DungeonTilemap.SIZE - 2);
		edges[3].size(1, DungeonTilemap.SIZE - 2);
		visible = false;
	}

	@Override
	public void update() {
		super.update();

		int hovered = hoveredCell();
		if (hovered == -1) {
			visible = false;
			cell = -1;
			return;
		}

		visible = true;
		if (hovered != cell) {
			cell = hovered;
			PointF p = DungeonTilemap.tileToWorld(cell);
			edges[0].x = p.x;                              edges[0].y = p.y;
			edges[1].x = p.x;                              edges[1].y = p.y + DungeonTilemap.SIZE - 1;
			edges[2].x = p.x;                              edges[2].y = p.y + 1;
			edges[3].x = p.x + DungeonTilemap.SIZE - 1;    edges[3].y = p.y + 1;
		}

		//orange while the game is asking for a target, so it is clear what a click will pick
		int color = GameScene.isCellSelecting() ? TARGET_COLOR : COLOR;
		for (ColorBlock edge : edges) {
			edge.hardlight(color);
			edge.alpha(0.6f);
		}
	}

	private static int hoveredCell() {
		if (!DeviceCompat.isDesktop() || !SPDSettings.hoverCell()
				|| !GameScene.cellSelectorHovered() || GameScene.interfaceBlockingHero()) {
			return -1;
		}

		PointF p = Camera.main.screenToCamera(
				(int) PointerEvent.currentHoverPos().x,
				(int) PointerEvent.currentHoverPos().y);
		int x = (int) Math.floor(p.x / DungeonTilemap.SIZE);
		int y = (int) Math.floor(p.y / DungeonTilemap.SIZE);
		if (x < 0 || y < 0 || x >= Dungeon.level.width() || y >= Dungeon.level.height()) {
			return -1;
		}
		int cell = x + y * Dungeon.level.width();
		//nothing to point at in tiles the hero has never seen
		if (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell]) {
			return -1;
		}
		return cell;
	}
}
