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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonGear;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKinship;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.HighGrass;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AdultDragonSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//it feeds, flies, sees and takes orders the same way the teen does, but its 2x2
public class AdultDragon extends BabyDragon {

	{
		spriteClass = AdultDragonSprite.class;

		age = 21;

		//takes up room like a golem, so no doors or narrow halls
		properties.add( Property.LARGE );
		//nothing can shove it, swap it or warp it off, so its four tiles never split up
		properties.add( Property.IMMOVABLE );
		baseSpeed = 1f;
	}

	//health and damage: 90% when it has just grown up, 2% more every year, 118% at 35
	private float growth() {
		return 0.9f + 0.02f * (age - 21);
	}

	//0.9x your base health up to level 12, rising to 1.4x at level 30. 116 at level 20 and age 21
	@Override
	public int maxHp() {
		float share = GameMath.gate( 0.9f, 0.9f + 0.028f * (Dungeon.hero.lvl - 12), 1.4f );
		int base = Math.round( heroBaseHP() * share * growth() );
		return Math.round( boost( base, 10, upgradeFeeds ) * (1f + 0.1f * rank( THICK_HIDE )) );
	}

	//grows with you, lower before level 20 and higher after
	@Override
	public int minDamage() {
		return boost( Math.round( (4 + 3*Dungeon.hero.lvl/4) * growth() ), 2, strengthFeeds ); //17 at level 20
	}

	@Override
	public int maxDamage() {
		return boost( Math.round( (6 + 3*Dungeon.hero.lvl/2) * growth() ), 2, strengthFeeds ); //32 at level 20
	}

	@Override
	public int maxBlock() {
		return 4 + Dungeon.hero.lvl/2 + upgradeFeeds + 3 * rank( IRON_SCALES );
	}

	@Override
	public void updateStats() {
		super.updateStats();
		//big and easy to hit
		defenseSkill = Dungeon.hero.lvl + dodgeBonus();
	}

	//its position is the bottom left of the four tiles it fills
	public int[] tiles( int anchor ) {
		int w = Dungeon.level.width();
		return new int[]{ anchor, anchor + 1, anchor - w, anchor - w + 1 };
	}

	//itself or one of its parts
	public boolean mine( Char ch ) {
		return ch == this || (ch instanceof DragonPart && ((DragonPart) ch).dragon == this);
	}

	//how far the closest of its tiles would be from a cell, standing there
	public int gap( int anchor, int cell ) {
		int best = Integer.MAX_VALUE;
		for (int tile : tiles( anchor )) {
			best = Math.min( best, Dungeon.level.distance( tile, cell ) );
		}
		return best;
	}

	//the tile closest to something, it breathes from there
	public int closestTile( int cell ) {
		int best = pos;
		for (int tile : tiles( pos )) {
			if (Dungeon.level.trueDistance( tile, cell ) < Dungeon.level.trueDistance( best, cell )) {
				best = tile;
			}
		}
		return best;
	}

	//true if it could stand there
	public boolean fits( int anchor ) {
		if (!Dungeon.level.insideMap( anchor ) || !Dungeon.level.insideMap( anchor - Dungeon.level.width() + 1 )) {
			return false;
		}
		for (int tile : tiles( anchor )) {
			if (!Dungeon.level.passable[tile] && !(flying && Dungeon.level.avoid[tile])) return false;
			Char ch = Actor.findChar( tile );
			if (ch != null && !mine( ch )) return false;
		}
		return true;
	}

	//every spot it could stand with nobody else in the way
	private boolean[] room() {
		Level level = Dungeon.level;
		boolean[] open = new boolean[level.length()];
		for (int i = 0; i < open.length; i++) {
			open[i] = level.passable[i] || (flying && level.avoid[i]);
		}
		for (Char ch : Actor.chars()) {
			if (!mine( ch )) open[ch.pos] = false;
		}
		int w = level.width();
		boolean[] room = new boolean[level.length()];
		for (int i = 0; i < room.length; i++) {
			room[i] = level.insideMap( i ) && level.insideMap( i - w + 1 )
					&& open[i] && open[i + 1] && open[i - w] && open[i - w + 1];
		}
		return room;
	}

	//puts a part on its other three tiles, or brings them along
	public void fillOut( Level level ) {
		int w = level.width();
		int[] others = { pos + 1, pos - w, pos - w + 1 };
		ArrayList<DragonPart> parts = parts( level );
		for (int i = 0; i < others.length; i++) {
			DragonPart part;
			if (i < parts.size()) {
				part = parts.get( i );
				if (part.pos != others[i]) {
					part.pos = others[i];
					if (part.sprite != null) part.sprite.place( part.pos );
				}
			} else {
				part = new DragonPart();
				part.dragon = this;
				part.pos = others[i];
				level.mobs.add( part );
				if (sprite != null && ShatteredPixelDungeon.scene() instanceof GameScene) {
					GameScene.addSprite( part );
				}
			}
			part.HP = HP;
			part.HT = HT;
			//does nothing if theyre in already
			if (Actor.chars().contains( this )) Actor.add( part );
		}
	}

	private ArrayList<DragonPart> parts( Level level ) {
		ArrayList<DragonPart> found = new ArrayList<>();
		for (Mob mob : level.mobs) {
			if (mob instanceof DragonPart && ((DragonPart) mob).dragon == this) {
				found.add( (DragonPart) mob );
			}
		}
		return found;
	}

	public void removeParts() {
		for (DragonPart part : parts( Dungeon.level )) {
			Actor.remove( part );
			if (part.sprite != null) {
				part.sprite.killAndErase();
				part.sprite = null;
			}
			Dungeon.level.mobs.remove( part );
		}
	}

	@Override
	protected boolean act() {
		//something may have put it down by hand, like arriving on a floor. only a wall or
		//somebody else in one of its tiles counts, a trap showing up under it doesnt
		boolean stuck = false;
		for (int tile : tiles( pos )) {
			Char ch = Actor.findChar( tile );
			if ((Dungeon.level.solid[tile] && !Dungeon.level.passable[tile]) || (ch != null && !mine( ch ))) {
				stuck = true;
			}
		}
		if (stuck) {
			boolean[] room = room();
			int best = -1;
			for (int i = 0; i < room.length; i++) {
				if (room[i] && (best == -1 || Dungeon.level.trueDistance( i, pos ) < Dungeon.level.trueDistance( best, pos ))) {
					best = i;
				}
			}
			if (best != -1) {
				pos = best;
				if (sprite != null) sprite.place( pos );
			}
		}
		fillOut( Dungeon.level );
		flatten();
		return super.act();
	}

	@Override
	public void move( int step, boolean travelling ) {
		super.move( step, travelling );
		fillOut( Dungeon.level );
		flatten();
	}

	//its own tile is pressed like anyone's, the grass under the other three goes down too
	private void flatten() {
		if (flying) return;
		for (int cell : tiles( pos )) {
			int terr = Dungeon.level.map[cell];
			if (terr == Terrain.HIGH_GRASS || terr == Terrain.FURROWED_GRASS) HighGrass.trample( Dungeon.level, cell );
		}
	}

	//an order to a spot puts its bottom left tile there, so you know where it ends up
	@Override
	public void defendPos( int cell ) {
		boolean[] room = room();
		room[pos] = true;
		PathFinder.buildDistanceMap( pos, room );
		super.defendPos( landing( cell ) );
		//all four tiles of where its headed
		for (int tile : tiles( defendingPos )) {
			mark( tile );
		}
	}

	//the picked tile as its bottom left corner, or another corner if that wont fit, or else
	//as near as it can walk. needs PathFinder's map made from where its standing
	private int landing( int cell ) {
		int w = Dungeon.level.width();
		for (int spot : new int[]{ cell, cell - 1, cell + w, cell + w - 1 }) {
			if (Dungeon.level.insideMap( spot ) && PathFinder.distance[spot] != Integer.MAX_VALUE) {
				return spot;
			}
		}
		int best = pos;
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
			if (gap( i, cell ) < gap( best, cell ) || (gap( i, cell ) == gap( best, cell )
					&& Dungeon.level.trueDistance( i, cell ) < Dungeon.level.trueDistance( best, cell ))) {
				best = i;
			}
		}
		return best;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (rooted || !Dungeon.level.insideMap( target )) return false;

		boolean[] room = room();
		room[pos] = true;
		PathFinder.buildDistanceMap( pos, room );

		int best = pos;
		int bestGap = Math.max( 1, gap( pos, target ) );
		if (target == defendingPos) {
			//sent to a spot, it goes right onto it
			if (PathFinder.distance[target] != Integer.MAX_VALUE) best = target;
			else                                                  best = landing( target );
		} else {
			//otherwise the nearest it can get, by the shortest way. touching is as near as it gets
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

			//cant walk up to what its after, so it goes where it can breathe on it from
			if (bestGap > 1 && state == HUNTING && enemy != null && target == enemy.pos) {
				int stood = pos;
				int w = Dungeon.level.width();
				int shot = -1;
				boolean[] sight = new boolean[room.length];
				for (int i = 0; i < room.length; i++) {
					if (PathFinder.distance[i] == Integer.MAX_VALUE || Dungeon.level.distance( i, enemy.pos ) > 7
							|| (shot != -1 && PathFinder.distance[i] >= PathFinder.distance[shot])) {
						continue;
					}
					//stands there for a moment to try the shot
					pos = i;
					ShadowCaster.castShadow( i % w, i / w, w, sight, Dungeon.level.losBlocking, viewDistance );
					if (sight[enemy.pos] && clearShot( enemy )) shot = i;
					pos = stood;
				}
				if (shot != -1) best = shot;
			}
		}

		if (best != pos) {
			int step = PathFinder.getStep( pos, best, room );
			if (step == -1) return false;
			move( step );
			return true;
		}

		//as close as it gets. if its been left behind, it paces a little now and then
		if (state == WANDERING && defendingPos == -1 && bestGap > 1 && Random.Int( 4 ) == 0) {
			ArrayList<Integer> spots = new ArrayList<>();
			for (int ofs : PathFinder.NEIGHBOURS8) {
				if (room[pos + ofs] && gap( pos + ofs, target ) <= bestGap + 2) {
					spots.add( pos + ofs );
				}
			}
			if (!spots.isEmpty()) {
				move( Random.element( spots ) );
				return true;
			}
		}
		return false;
	}

	//too big to scurry off
	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	//one attack covering a few of its tiles only hurts it once
	private Actor hitBy;
	private float hitAt = -1;
	private int hitTile;

	@Override
	public void damage( int dmg, Object src ) {
		hurt( pos, dmg, src );
	}

	public void hurt( int tile, int dmg, Object src ) {
		if (hitAt == Actor.now() && hitBy == Actor.acting() && hitTile != tile) return;
		hitBy = Actor.acting();
		hitAt = Actor.now();
		hitTile = tile;
		super.damage( dmg, src );
	}

	@Override
	public void destroy() {
		removeParts();
		super.destroy();
	}

	@Override
	protected boolean noFooting() {
		for (int tile : tiles( pos )) {
			if (Dungeon.level.pit[tile] || Dungeon.level.map[tile] == Terrain.DEEP_WATER) return true;
		}
		return false;
	}

	//turns until it can breathe again
	private float breathWait = 0;
	//hot blood at one rank only counts every other breath
	private boolean cooled = false;
	//what you told it to breathe on, even if it could walk up and bite
	private int ordered = -1;

	//once its chosen it stays chosen
	public void choose( int pick ) {
		if (subclass >= 0) return;
		subclass = pick;
		updateStats();
		if (sprite instanceof AdultDragonSprite) ((AdultDragonSprite) sprite).paint( kind, subclass );
		Item.updateQuickslot();
	}

	@Override
	public void earnExp( int exp ) {
		int before = earnedSubPoints(), was = age;
		adultExp += exp;
		ageUp();
		if (age > was) {
			updateStats();
			GLog.p( Messages.get(this, "grown", age) );
			levelUpFX();
		}
		if (earnedSubPoints() > before) {
			GLog.p( Messages.get(this, "talent_point") );
			Item.updateQuickslot();
		}
	}

	//a year for every 10 xp, worked out from the total so older dragons catch up
	private void ageUp() {
		age = Math.min( MAX_AGE, 21 + adultExp / ADULT_XP );
		ageExp = age < MAX_AGE ? adultExp % ADULT_XP : 0;
	}

	//years are short now, so a whole level is its next talent point
	@Override
	protected void levelUp() {
		for (int at : SUB_POINTS_AT) {
			if (adultExp < at) {
				earnExp( at - adultExp );
				return;
			}
		}
	}

	//saved through being sent away, or calling it back would reset the roar
	public static class RallyCooldown extends FlavourBuff {
		{
			revivePersists = true;
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return Dungeon.hero.lvl + 15 + 5 * rank( KEEN_EYES );
	}

	public static class DarkBolt {}

	//where the flames would spread to, up to 6 tiles. 3 items widen the fire cone
	public ConeAOE flames( int cell ) {
		return new ConeAOE( new Ballistica( closestTile( cell ), cell, Ballistica.WONT_STOP ), 6,
				(kind == FIRE && fed() >= 3 ? 90 : 60) + 10 * rank( WIDE_BREATH ),
				Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID );
	}

	//true if you or anyone else who isnt an enemy would get caught. a storm bolt flies past friends
	public boolean friendIn( ConeAOE cone ) {
		if (kind == STORM || kind == SHADOW) return false;
		for (int cell : cone.cells) {
			Char ch = Actor.findChar( cell );
			if (ch != null && !mine( ch ) && ch.alignment != Alignment.ENEMY) {
				return true;
			}
		}
		return false;
	}

	//where a fireball aimed at a cell would burst
	public int fireballLands( int cell ) {
		return new Ballistica( closestTile( cell ), cell, Ballistica.PROJECTILE ).collisionPos;
	}

	//next to any of its tiles
	private boolean touching( Char enemy ) {
		for (int tile : tiles( pos )) {
			if (Dungeon.level.adjacent( tile, enemy.pos )) return true;
		}
		return false;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (mine( enemy )) return false;
		if (breathOrdered( enemy )) return true;
		if (touching( enemy )) return true;
		if (breathWait > 0 || enemy.alignment != Alignment.ENEMY || fieldOfView == null
				|| !fieldOfView[enemy.pos]) {
			return false;
		}

		//only for what it cant walk up to. chooseEnemy reads this map while asking,
		//so put it back the way it was
		int[] kept = PathFinder.distance.clone();
		boolean[] room = room();
		room[pos] = true;
		PathFinder.buildDistanceMap( pos, room );
		boolean reachable = false;
		for (int i = 0; i < room.length && !reachable; i++) {
			reachable = PathFinder.distance[i] != Integer.MAX_VALUE && gap( i, enemy.pos ) <= 1;
		}
		System.arraycopy( kept, 0, PathFinder.distance, 0, kept.length );
		return !reachable && clearShot( enemy );
	}

	//true if flames or a fireball from where it stands would get it, and none of your side
	private boolean clearShot( Char enemy ) {
		if (Dungeon.level.distance( closestTile( enemy.pos ), enemy.pos ) > 6) return false;
		if (kind == STORM || kind == SHADOW) {
			//the bolt only needs a straight line
			return new Ballistica( closestTile( enemy.pos ), enemy.pos,
					Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID ).collisionPos == enemy.pos;
		}
		ConeAOE cone = flames( enemy.pos );
		if (!friendIn( cone )) {
			return cone.cells.contains( enemy.pos );
		}
		//the fireball flies like a spirit arrow, so whatever is first in line gets it
		Char first = Actor.findChar( fireballLands( enemy.pos ) );
		return first != null && first.alignment == Alignment.ENEMY;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (touching( enemy ) && !breathOrdered( enemy )) {
			return super.doAttack( enemy );
		} else if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		} else {
			breathe();
			return true;
		}
	}

	//the sprite calls this once the flames get there
	public void onZapComplete() {
		breathe();
		next();
	}

	//the two enemies nearest the one a storm bolt hits, within 2 tiles, three with 3 items. closest
	//first, and the same order for the sprite and for the damage
	public ArrayList<Char> arcs( Char main ) {
		ArrayList<Char> near = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch != main && !mine( ch ) && ch.alignment == Alignment.ENEMY && ch.isAlive()
					&& Dungeon.level.distance( main.pos, ch.pos ) <= 2) {
				near.add( ch );
			}
		}
		ArrayList<Char> out = new ArrayList<>();
		for (int n = 0; n < (fed() >= 3 ? 3 : 2) + rank( WIDE_BREATH ) / 2; n++) {
			Char best = null;
			for (Char ch : near) {
				if (out.contains( ch )) continue;
				int d = Dungeon.level.distance( main.pos, ch.pos );
				if (best == null || d < Dungeon.level.distance( main.pos, best.pos )
						|| (d == Dungeon.level.distance( main.pos, best.pos ) && ch.id() < best.id())) {
					best = ch;
				}
			}
			if (best != null) out.add( best );
		}
		return out;
	}

	private boolean breathOrdered( Char enemy ) {
		return enemy.id() == ordered && breathWait <= 0 && fieldOfView != null
				&& fieldOfView[enemy.pos] && clearShot( enemy );
	}

	public int breathWait() {
		return (int)Math.ceil( breathWait );
	}

	//a free order, like the others. false if it cant, and says why
	public boolean breatheAt( Char prey ) {
		if (breathWait > 0) {
			GLog.w( Messages.get( this, "breath_wait", breathWait() ) );
			return false;
		}
		if (prey == null || prey.alignment != Alignment.ENEMY || !Dungeon.level.heroFOV[prey.pos]) {
			GLog.w( Messages.get( this, "breath_none" ) );
			return false;
		}
		if (fieldOfView == null || !fieldOfView[prey.pos] || !clearShot( prey )) {
			GLog.w( Messages.get( this, "breath_blocked" ) );
			return false;
		}
		ordered = prey.id();
		clearDefensingPos();
		aggro( prey );
		target = prey.pos;
		state = HUNTING;
		return true;
	}

	public void breathe() {
		ordered = -1;
		spend( TICK );
		Invisibility.dispel( this );

		ArrayList<Char> caught = new ArrayList<>();
		ArrayList<Char> arced = new ArrayList<>();
		//a storm bolt needs no cone
		ConeAOE cone = kind == STORM || kind == SHADOW ? null : flames( enemy.pos );
		boolean fireball = cone != null && friendIn( cone );
		if (!fireball) {
			if (kind == STORM) {
				//one bolt at what it's fighting, which jumps on to two more nearby
				caught.add( enemy );
				arced = arcs( enemy );
				caught.addAll( arced );
				breathWait = fed() >= 6 ? 3 : 4;
			} else if (kind == SHADOW) {
				caught.add( enemy );
				breathWait = fed() >= 6 ? 5 : 6;
			} else {
				for (int cell : cone.cells) {
					Char ch = Actor.findChar( cell );
					if (ch != null && ch.alignment == Alignment.ENEMY) caught.add( ch );
				}
				breathWait = fed() >= 6 ? 5 : 6;
			}
		} else {
			//bursts where it lands, never on your side
			int landed = fireballLands( enemy.pos );
			for (int ofs : PathFinder.NEIGHBOURS9) {
				Char ch = Actor.findChar( landed + ofs );
				if (ch != null && ch.alignment == Alignment.ENEMY) caught.add( ch );
			}
			breathWait = 3;
		}
		//5/6 as long with the heartstone, never under 3
		if (gear == DragonGear.HEARTSTONE) breathWait = Math.max( 3, Math.round( breathWait * 5 / 6f ) );
		//hot blood, a turn sooner every other breath, then every breath
		//a breath already at 3 doesnt use up the one rank turn
		if (breathWait > 3 && (rank( HOT_BLOOD ) == 2 || (rank( HOT_BLOOD ) == 1 && (cooled = !cooled)))) {
			breathWait--;
		}
		//still finding its fire while you are young
		if (Dungeon.hero.lvl < 18) breathWait++;

		boolean feast = false;
		for (Char ch : caught) {
			int low = boost( Math.round( (8 + 4*Dungeon.hero.lvl/5) * growth() ), 2, strengthFeeds ); //22-41 at level 20
			int high = boost( Math.round( (14 + 8*Dungeon.hero.lvl/5) * growth() ), 2, strengthFeeds );
			//the bolt at its target hits a quarter harder, until 6 items
			if (kind == STORM && ch == enemy && fed() < 6) {
				low = Math.round( low * 1.25f );
				high = Math.round( high * 1.25f );
			}
			//all of it goes into the one target
			if (kind == SHADOW) {
				float dark = 1.5f * (1f + 0.1f * rank( WIDE_BREATH ));
				if (ch.HP == ch.HT) dark *= 1f + 0.25f * rank( AMBUSH );
				low = Math.round( low * dark );
				high = Math.round( high * dark );
			}
			//the extra bolts do half, or three quarters with 9 items
			if (fireball || arced.contains( ch )) {
				if (!fireball && fed() >= 9) {
					low = Math.round( low * 0.75f );
					high = Math.round( high * 0.75f );
				} else {
					low /= 2;
					high /= 2;
				}
			}
			int dmg = Math.round( Random.NormalIntRange( low, high ) * DragonGear.breathDealt( gear ) * RingOfKinship.dealtBy( this ) );
			//9 items, burning ones take a quarter more
			boolean burning = ch.buff( Burning.class ) != null;
			if (kind == FIRE && fed() >= 9 && burning) dmg = Math.round( dmg * 1.25f );
			if (burning) dmg = Math.round( dmg * smoulder() );
			dmg = Math.round( dmg * preyBonus( ch ) * (subclass == TYRANT ? 1.1f : 1f) );
			if (Char.hasProp( ch, Property.BOSS )) {
				dmg /= 2;
				//a stalker does 5/8 to bosses, but never past x1.3 together with marked prey
				if (subclass == STALKER) dmg = Math.round( dmg * Math.max( 1f, Math.min( 1.25f, 1.3f / preyMark( ch ) ) ) );
			}
			//straight through armor, and anything that shrugs off the element shrugs this off
			if (kind == FROST) {
				//9 items, whats already chilled freezes, bosses just chill. checked before the hit
				boolean chilled = ch.buff( Chill.class ) != null;
				ch.damage( dmg, new Chill() );
				if (ch.isAlive()) {
					if (chilled && fed() >= 9 && !Char.hasProp( ch, Property.BOSS ) && !Char.hasProp( ch, Property.MINIBOSS )) {
						Buff.affect( ch, Frost.class, 3f );
					} else {
						Buff.prolong( ch, Chill.class, fed() >= 3 ? 6f : 4f );
					}
				}
			} else if (kind == STORM) {
				ch.damage( dmg, new Shocking() );
			} else if (kind == SHADOW) {
				ch.damage( dmg, new DarkBolt() );
				if (ch.isAlive() && !Char.hasProp( ch, Property.BOSS )) {
					if (fed() >= 3) Buff.prolong( ch, Blindness.class, 2f );
					//9 items, under 15% and its over
					if (fed() >= 9 && !Char.hasProp( ch, Property.MINIBOSS ) && ch.HP < ch.HT * 0.15f) {
						ch.damage( ch.HP + ch.shielding(), new DarkBolt() );
					}
				}
			} else {
				ch.damage( dmg, new Burning() );
				if (ch.isAlive()) {
					Buff.affect( ch, Burning.class ).reignite( ch );
				}
			}
			if (burning && !ch.isAlive()) feast = true;
			//dread
			if (rank( DREAD ) > 0 && ch.isAlive() && Random.Int( 3 ) < rank( DREAD )) Buff.prolong( ch, Weakness.class, 3f );
		}
		//once for the whole breath, however many it killed
		if (feast) ashFeast();
	}

	@Override
	protected void spend( float time ) {
		float before = cooldown();
		//paying back an early order doesnt count towards the breath
		float back = owed;
		super.spend( time );
		breathWait = Math.max( 0, breathWait - (cooldown() - before - back) );
	}

	private static final String BREATH_WAIT = "breath_wait";
	private static final String COOLED = "cooled";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BREATH_WAIT, breathWait );
		bundle.put( COOLED, cooled );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		breathWait = bundle.getFloat( BREATH_WAIT );
		cooled = bundle.getBoolean( COOLED );
		ageUp();
	}

}
