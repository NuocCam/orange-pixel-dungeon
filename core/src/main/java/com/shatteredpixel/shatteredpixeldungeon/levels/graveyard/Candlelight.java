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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.DeadKeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Gravekeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.WardenGhost;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.GravelightMatch;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.EyeOfNewt;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Arrays;

public class Candlelight implements Bundlable {

	public static final int RADIUS = 6;
	public static final int DARK_SIGHT = 3;
	public static final int DARK_SIGHT_CHALLENGE = 2;

	private int[] cells = new int[0];
	private boolean[] lit = new boolean[0];
	//vigil candles can't be put out
	private boolean[] vigils = new boolean[0];

	private boolean[] glow;
	private boolean[] scratch;

	public void add( int cell, boolean vigil ){
		if (has(cell)) {
			vigils[indexOf(cell)] |= vigil;
			return;
		}
		int n = cells.length;
		cells = Arrays.copyOf(cells, n+1);
		lit = Arrays.copyOf(lit, n+1);
		vigils = Arrays.copyOf(vigils, n+1);
		cells[n] = cell;
		vigils[n] = vigil;
	}

	private int indexOf( int cell ){
		for (int i = 0; i < cells.length; i++){
			if (cells[i] == cell) return i;
		}
		return -1;
	}

	public int[] cells(){
		return cells.clone();
	}

	public boolean has( int cell ){
		return indexOf(cell) != -1;
	}

	public boolean isLit( int cell ){
		int i = indexOf(cell);
		return i != -1 && lit[i];
	}

	public int vigilCount(){
		int count = 0;
		for (boolean vigil : vigils) if (vigil) count++;
		return count;
	}

	public boolean isVigil( int cell ){
		int i = indexOf(cell);
		return i != -1 && vigils[i];
	}

	public boolean seenAt( int cell ){
		return has(cell) && Dungeon.level.visited[cell];
	}

	public String name( int cell ){
		String key = isLit(cell) ? "lit_name" : "unlit_name";
		return Messages.get(this, isVigil(cell) ? "vigil_" + key : key);
	}

	public String desc( int cell ){
		String key = isLit(cell) ? "lit_desc" : "unlit_desc";
		return Messages.get(this, isVigil(cell) ? "vigil_" + key : key);
	}

	public Image image( int cell ){
		return CandleVisual.image(isLit(cell), isVigil(cell));
	}

	public boolean light( int cell ){
		int i = indexOf(cell);
		if (i == -1 || lit[i]) return false;
		lit[i] = true;
		if (vigils[i]) WardenGhost.Quest.candleLit(cell);
		if (Dungeon.level != null && Dungeon.level.candles() == this) Gravekeeper.onCandleLit(cell);
		redraw();
		//the boss room's six dont count
		if (!Dungeon.bossLevel() && allLit()) Badges.validateLamplighter();
		return true;
	}

	public void holyFlame( int cell, int range ){
		//holy bombs light around walls, not through them
		PathFinder.buildDistanceMap(cell, BArray.not(Dungeon.level.solid, null), range);
		ArrayList<Integer> reached = new ArrayList<>();
		for (int candle : cells){
			if (PathFinder.distance[candle] != Integer.MAX_VALUE) reached.add(candle);
		}
		for (int candle : reached){
			light(candle);
		}
	}

	public boolean snuff( int cell ){
		int i = indexOf(cell);
		if (i == -1 || !lit[i] || vigils[i]) return false;
		lit[i] = false;
		redraw();
		return true;
	}

	private void redraw(){
		if (Dungeon.level != null && Dungeon.level.candles() == this){
			Dungeon.observe();
		}
	}

	public ArrayList<Integer> litCells(){
		ArrayList<Integer> result = new ArrayList<>();
		for (int i = 0; i < cells.length; i++){
			if (lit[i]) result.add(cells[i]);
		}
		return result;
	}

	public boolean allLit(){
		for (boolean b : lit){
			if (!b) return false;
		}
		return true;
	}

	public void shapeSight( Hero hero, boolean[] fov ){
		shapeSight(hero.pos, ownRange(hero), fov);
	}

	//the dragon has no light of its own, just a bit more or less than your bare eyes
	public void shapeSight( BabyDragon dragon, boolean[] fov ){
		int bare = Dungeon.isChallenged(Challenges.DARKNESS) ? DARK_SIGHT_CHALLENGE : DARK_SIGHT;
		shapeSight(dragon.pos, Math.max(1, bare + dragon.sightChange()), fov);
	}

	private void shapeSight( int from, int range, boolean[] fov ){
		int w = Dungeon.level.width();
		if (glow == null || glow.length != fov.length){
			glow = new boolean[fov.length];
		} else {
			BArray.setFalse(glow);
		}

		addGlow(glow);

		//trimming instead of casting again keeps things like
		//the warden seeing through grass
		for (int i = 0; i < fov.length; i++){
			if (fov[i] && !glow[i] && !inCircle(from, i, range, w)){
				fov[i] = false;
			}
		}
	}

	private void addGlow( boolean[] bright ){
		for (int i = 0; i < cells.length; i++){
			if (lit[i]){
				BArray.or(bright, cast(cells[i], RADIUS), bright);
			}
		}

		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof DeadKeeper){
				((DeadKeeper) mob).shine(bright);
			}
		}
	}

	public boolean[] brightCells(){
		boolean[] bright = new boolean[Dungeon.level.length()];
		addGlow(bright);

		Hero hero = Dungeon.hero;
		if (matchBurning(hero)){
			int w = Dungeon.level.width();
			int range = Math.min(Light.DISTANCE, ownRange(hero));
			boolean[] seen = cast(hero.pos, Math.round(hero.viewDistance * sightBonus(hero)));
			for (int i = 0; i < bright.length; i++){
				if (seen[i] && inCircle(hero.pos, i, range, w)) bright[i] = true;
			}
		}
		return bright;
	}

	public boolean candleLit( int cell ){
		for (int i = 0; i < cells.length; i++){
			if (lit[i] && Dungeon.level.distance(cells[i], cell) <= RADIUS
					&& cast(cells[i], RADIUS)[cell]){
				return true;
			}
		}
		return false;
	}

	//every cell a lit candle reaches, for callers that check a lot of cells at once
	public boolean[] candleLitMap(){
		boolean[] result = new boolean[Dungeon.level.length()];
		for (int i = 0; i < cells.length; i++){
			if (!lit[i]) continue;
			boolean[] reach = cast(cells[i], RADIUS);
			for (int cell = 0; cell < result.length; cell++){
				if (reach[cell] && Dungeon.level.distance(cells[i], cell) <= RADIUS) result[cell] = true;
			}
		}
		return result;
	}

	public boolean realLight( int cell ){
		if (candleLit(cell)) return true;

		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof DeadKeeper && ((DeadKeeper) mob).lights(cell)){
				return true;
			}
		}

		//the match works even while blind
		Hero hero = Dungeon.hero;
		return matchBurning(hero)
				&& inReach(hero, cell, Math.min(Light.DISTANCE, ownRange(hero)));
	}

	private boolean matchBurning( Hero hero ){
		return matchGlows() && hero.buff(GravelightMatch.MatchFlame.class) != null;
	}

	public boolean canTapLight( Hero hero, int cell ){
		//unseen ones don't count, so tapping in the dark gives nothing away
		return GravelightMatch.canLight(hero) && has(cell) && !isLit(cell)
				&& Dungeon.level.visited[cell];
	}

	public void playerLights( Hero hero, int cell ){
		if (!light(cell)) return;
		hero.spend(1f);
		hero.busy();
		((HeroSprite) hero.sprite).read();
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}

	public boolean softLight( int cell ){
		if (realLight(cell)) return true;
		Hero hero = Dungeon.hero;
		return hero.buff(Blindness.class) == null && inReach(hero, cell, ownRange(hero));
	}

	//a shorter cast would come out a bit different next to walls
	private boolean inReach( Hero hero, int cell, int range ){
		return inCircle(hero.pos, cell, range, Dungeon.level.width())
				&& cast(hero.pos, Math.round(hero.viewDistance * sightBonus(hero)))[cell];
	}

	public boolean matchGlows(){
		return !Dungeon.bossLevel();
	}

	private int ownRange( Hero hero ){
		float range = Dungeon.isChallenged(Challenges.DARKNESS) ? DARK_SIGHT_CHALLENGE : DARK_SIGHT;
		if (hero.buff(Light.class) != null || matchBurning(hero)){
			range = Math.max(range, Light.DISTANCE);
		}
		return Math.round(range * sightBonus(hero));
	}

	private static float sightBonus( Hero hero ){
		return (1f + 0.25f*hero.pointsInTalent(Talent.FARSIGHT)) * EyeOfNewt.visionRangeMultiplier();
	}

	private static boolean inCircle( int from, int to, int range, int w ){
		int dx = Math.abs(from % w - to % w);
		int dy = Math.abs(from / w - to / w);
		int far = Math.max(dx, dy);
		if (far > range) return false;
		if (far == 0) return true;
		//ShadowCaster fills in the corners at 2
		return Math.min(dx, dy) <= (range == 2 ? 2 : ShadowCaster.rounding[range][far]);
	}

	//result is only good until the next call
	private boolean[] cast( int from, int range ){
		if (scratch == null || scratch.length != Dungeon.level.length()){
			scratch = new boolean[Dungeon.level.length()];
		}
		int w = Dungeon.level.width();
		ShadowCaster.castShadow(from % w, from / w, w, scratch, Dungeon.level.losBlocking, range);
		return scratch;
	}

	private static final String CELLS	= "cells";
	private static final String LIT		= "lit";
	private static final String VIGILS	= "vigils";

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( CELLS, cells );
		bundle.put( LIT, lit );
		bundle.put( VIGILS, vigils );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		cells = bundle.getIntArray( CELLS );
		lit = bundle.getBooleanArray( LIT );
		vigils = bundle.getBooleanArray( VIGILS );
	}
}
