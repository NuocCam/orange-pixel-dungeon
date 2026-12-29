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
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.VaultGate;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

//the shared shape of orange's puzzle vaults: a one tile chamber against the far wall, a chest
// inside, and a golden gate in front of it. Positions are given as (u, v): u counts in from
// the far wall, v across from the middle
public abstract class OrangeVaultRoom extends SpecialRoom {

	protected int dx, dy;
	protected Point chest;
	//center() can roll differently each call, so it's only asked once
	private Point mid;

	@Override
	public int minWidth() { return 7; }
	@Override
	public int minHeight() { return 7; }
	@Override
	public int maxWidth() { return 9; }
	@Override
	public int maxHeight() { return 9; }

	@Override
	public boolean canPlaceWater( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceGrass( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceTrap( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceCharacter( Point p, Level l ) {
		return super.canPlaceCharacter( p, l ) && (chest == null || !p.equals( chest ));
	}

	protected Point at( int u, int v ){
		int x, y;
		if (dx != 0){
			x = (dx > 0 ? right - 1 : left + 1) - dx*u;
			y = mid.y + v;
		} else {
			x = mid.x + v;
			y = (dy > 0 ? bottom - 1 : top + 1) - dy*u;
		}
		return new Point( x, y );
	}

	//how many tiles from the far wall to the door's wall, and the half width across
	protected int depth(){
		return (dx != 0 ? width() : height()) - 2;
	}

	protected int halfAcross(){
		return ((dx != 0 ? height() : width()) - 2) / 2;
	}

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Door door = entrance();
		door.set( Door.Type.REGULAR );
		dx = door.x == left ? 1 : door.x == right ? -1 : 0;
		dy = door.y == top ? 1 : door.y == bottom ? -1 : 0;

		mid = center();

		//the chamber
		chest = at( 0, 0 );
		Painter.set( level, at( 0, -1 ), Terrain.WALL );
		Painter.set( level, at( 0, 1 ), Terrain.WALL );
		Painter.set( level, at( 1, -1 ), Terrain.WALL );
		Painter.set( level, at( 1, 1 ), Terrain.WALL );
		Painter.set( level, chest, Terrain.EMPTY_SP );
		level.drop( prize(), level.pointToCell( chest ) ).type = Heap.Type.CHEST;
		Blob.seed( level.pointToCell( at( 1, 0 ) ), 1, VaultGate.class, level );
		RoomDecor.add( level, level.pointToCell( at( 1, 0 ) ), RoomDecor.GATE );

		paintPuzzle( level );
	}

	protected abstract void paintPuzzle( Level level );

	//one good thing, never cursed
	public static Item prize(){
		Item item = Generator.random( Random.oneOf( Generator.Category.WEAPON, Generator.Category.ARMOR,
				Generator.Category.WAND, Generator.Category.RING ) );
		item.cursed = false;
		if (item instanceof Weapon && ((Weapon) item).hasCurseEnchant()) ((Weapon) item).enchant( null );
		if (item instanceof Armor && ((Armor) item).hasCurseGlyph()) ((Armor) item).inscribe( null );
		if (item.isUpgradable() && item.level() < 1 && Random.Int( 2 ) == 0) item.upgrade();
		return item;
	}
}
