package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HoardChest;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

//the dragon's hoard, a hidden room for a hoarder. added on top like the collapsing vault
public class DragonVaultRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	@Override
	public int minHeight() { return 7; }
	@Override
	public int maxWidth() { return 7; }
	@Override
	public int maxHeight() { return 7; }

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return false;
	}

	//the door goes in the middle of a wall, so a corner statue cant stand in front of it
	@Override
	public boolean canConnect(Point p) {
		return super.canConnect(p) && (p.x == left+3 || p.y == top+3);
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Door door = entrance();
		door.set( Door.Type.HIDDEN );

		Painter.set( level, left+1, top+1, Terrain.STATUE_SP );
		Painter.set( level, right-1, top+1, Terrain.STATUE_SP );
		Painter.set( level, left+1, bottom-1, Terrain.STATUE_SP );
		Painter.set( level, right-1, bottom-1, Terrain.STATUE_SP );

		Carpet carpet = new Carpet();
		carpet.setRect( left+2, top+2, 3, 3 );
		level.customTiles.add( carpet );

		int middle = level.pointToCell( center() );
		Painter.set( level, middle, Terrain.PEDESTAL );
		HoardChest chest = new HoardChest();
		chest.pos = middle;
		level.mobs.add( chest );

		//a couple of loose stones by the way in
		boolean side = door.x == left || door.x == right;
		int inX = side ? (door.x == left ? left+1 : right-1) : door.x;
		int inY = side ? door.y : (door.y == top ? top+1 : bottom-1);
		Painter.set( level, inX + (side ? 0 : 1), inY + (side ? 1 : 0), Terrain.EMPTY_DECO );
		Painter.set( level, inX - (side ? 0 : 1), inY - (side ? 1 : 0), Terrain.EMPTY_DECO );

		//you know where it is when you arrive, just not the way in
		for (int x = left; x <= right; x++) {
			for (int y = top; y <= bottom; y++) {
				level.mapped[x + y*level.width()] = true;
			}
		}
	}

	//while a hoarder has its dragon, on half of the floors, or 2 in 3 with deep hoard
	public static void spawn( ArrayList<Room> initRooms ){
		if (Dungeon.branch != 0 || Dungeon.depth < 2 || Dungeon.depth > 24 || Dungeon.depth % 5 == 0) return;
		DragonWhistle whistle = Dungeon.hero.belongings.getItem( DragonWhistle.class );
		//the stairs send it back to the whistle, so thats where it is while a floor is made
		if (whistle == null || whistle.away == null || whistle.away.subclass != BabyDragon.HOARDER) return;

		Random.pushGenerator( Dungeon.seedCurDepth() + 5717 );
		boolean vault = whistle.away.rank( BabyDragon.DEEP_HOARD ) > 0 ? Random.Int( 3 ) < 2 : Random.Int( 2 ) == 0;
		Random.popGenerator();
		if (vault) initRooms.add( new DragonVaultRoom() );
	}

}
