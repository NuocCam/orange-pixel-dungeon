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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.HashMap;

//an enemy on more than one tile, 2x2 unless tiles() says otherwise. Its position is the
//bottom left tile, a MobPart stands on each of the others
public abstract class BigMob extends Mob {

	{
		properties.add( Property.LARGE );
		//nothing can shove it, swap it or warp it off, so its tiles never split up
		properties.add( Property.IMMOVABLE );
	}

	//every tile it fills standing there, the anchor first
	public int[] tiles( int anchor ) {
		return MobPart.square( anchor );
	}

	//itself or one of its parts
	public boolean mine( Char ch ) {
		return ch == this || (ch instanceof MobPart && ((MobPart) ch).whole == this);
	}

	//how far the closest of its tiles would be from a cell, standing there
	public int gap( int anchor, int cell ) {
		return MobPart.gap( tiles( anchor ), cell );
	}

	//its tile closest to something
	public int closestTile( int cell ) {
		return MobPart.closest( tiles( pos ), cell );
	}

	//true if it could stand there
	public boolean fits( int anchor ) {
		for (int tile : tiles( anchor )) {
			if (!Dungeon.level.insideMap( tile )) return false;
			if (!Dungeon.level.passable[tile] && !(flying && Dungeon.level.avoid[tile])) return false;
			Char ch = Actor.findChar( tile );
			if (ch != null && !mine( ch )) return false;
		}
		return true;
	}

	//every spot it could stand
	private boolean[] room() {
		Level level = Dungeon.level;
		boolean[] open = new boolean[level.length()];
		for (int i = 0; i < open.length; i++) {
			open[i] = level.passable[i] || (flying && level.avoid[i]);
		}
		for (Char ch : Actor.chars()) {
			if (!mine( ch )) open[ch.pos] = false;
		}
		boolean[] room = new boolean[level.length()];
		for (int i = 0; i < room.length; i++) {
			room[i] = level.insideMap( i ) && MobPart.clear( open, tiles( i ) );
		}
		return room;
	}

	//puts a part on each of its other tiles, or brings them along
	public void fillOut( Level level ) {
		int[] tiles = tiles( pos );
		ArrayList<MobPart> parts = parts( level );
		for (int i = 1; i < tiles.length; i++) {
			MobPart part;
			if (i-1 < parts.size()) {
				part = parts.get( i-1 );
				if (part.pos != tiles[i]) {
					part.pos = tiles[i];
					if (part.sprite != null) part.sprite.place( part.pos );
				}
			} else {
				part = new MobPart();
				part.whole = this;
				part.alignment = alignment;
				part.pos = tiles[i];
				level.mobs.add( part );
				if (sprite != null && ShatteredPixelDungeon.scene() instanceof GameScene) {
					GameScene.addSprite( part );
				}
			}
			part.HP = HP;
			part.HT = HT;
			//not while a floor is still loading
			if (Actor.findById( id() ) == this) Actor.add( part );
		}
	}

	private ArrayList<MobPart> parts( Level level ) {
		ArrayList<MobPart> found = new ArrayList<>();
		for (Mob mob : level.mobs) {
			if (mob instanceof MobPart && ((MobPart) mob).whole == this) {
				found.add( (MobPart) mob );
			}
		}
		return found;
	}

	public void removeParts() {
		for (MobPart part : parts( Dungeon.level )) {
			Actor.remove( part );
			if (part.sprite != null) {
				part.sprite.killAndErase();
				part.sprite = null;
			}
			Dungeon.level.mobs.remove( part );
		}
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		//its parts go on the moment it does
		fillOut( Dungeon.level );
	}

	@Override
	public void move( int step, boolean travelling ) {
		super.move( step, travelling );
		fillOut( Dungeon.level );
	}

	@Override
	protected boolean getCloser( int target ) {
		if (rooted || !Dungeon.level.insideMap( target )) return false;

		boolean[] room = room();
		room[pos] = true;
		PathFinder.buildDistanceMap( pos, room );

		//the nearest it can get, by the shortest way. touching is as near as it gets
		int best = pos;
		int bestGap = Math.max( 1, gap( pos, target ) );
		int bestWalk = 0;
		for (int i = 0; i < room.length; i++) {
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
			int away = Math.max( 1, gap( i, target ) );
			if (away < bestGap || (away == bestGap && PathFinder.distance[i] < bestWalk)) {
				best = i;
				bestGap = away;
				bestWalk = PathFinder.distance[i];
			}
		}

		if (best == pos) return false;
		int step = PathFinder.getStep( pos, best, room );
		if (step == -1) return false;
		move( step );
		return true;
	}

	//too big to scurry off
	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (mine( enemy )) return false;
		for (int tile : tiles( pos )) {
			if (Dungeon.level.adjacent( tile, enemy.pos )) return true;
		}
		return false;
	}

	@Override
	protected Char chooseEnemy() {
		//amok mustn't turn it on its own parts
		Char ch = super.chooseEnemy();
		return mine( ch ) ? null : ch;
	}

	//true if any of its tiles is
	public boolean inSight( boolean[] fov ) {
		for (int tile : tiles( pos )) {
			if (fov[tile]) return true;
		}
		return false;
	}

	//one attack or blast covering a few of its tiles only hurts it once: in a moment each
	//kind of damage only counts on the first tile it lands on
	private final HashMap<Class<?>, Integer> hitTiles = new HashMap<>();
	private Actor hitBy;
	private float hitAt = -1;
	private int hitTurn;

	@Override
	public void damage( int dmg, Object src ) {
		hurt( pos, dmg, src );
	}

	public void hurt( int tile, int dmg, Object src ) {
		//the hero's turns too, time stands still between his swings under a time freeze
		if (hitAt != Actor.now() || hitBy != Actor.acting() || hitTurn != Dungeon.hero.turns) {
			hitTiles.clear();
			hitAt = Actor.now();
			hitBy = Actor.acting();
			hitTurn = Dungeon.hero.turns;
		}
		Integer first = hitTiles.get( src.getClass() );
		if (first == null) {
			hitTiles.put( src.getClass(), tile );
		} else if (first != tile) {
			return;
		}

		ArrayList<MobPart> parts = parts( Dungeon.level );
		super.damage( dmg, src );
		for (MobPart part : parts) {
			part.HP = HP;
		}
	}

	@Override
	public void destroy() {
		removeParts();
		super.destroy();
	}

}
