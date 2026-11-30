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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Vesk;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeadKeeperSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

//sleeps while its lantern scouts. the lantern isn't a Char
public class DeadKeeper extends GraveMob {

	public static final int LANTERN_RADIUS = 2;
	private static final int LEASH = 10;
	private static final float AMBUSH = 1.5f;

	private int lantern = -1;
	//asleep: where the lantern is headed. awake: last sighting
	private int goal = -1;
	//one step a turn at most, even if hunting acts again
	private boolean flown = false;
	private int flaps = 0;
	private boolean spotted = false;
	private boolean ambushed = false;
	private final HashSet<Class> stirred = new HashSet<>();

	private static boolean[] scratch;

	{
		spriteClass = DeadKeeperSprite.class;
		properties.add(Property.INORGANIC);

		HP = HT = 40;
		defenseSkill = 10;

		EXP = 7;
		maxLvl = 14;

		loot = Generator.Category.ARMOR;
		lootChance = 0.2f;

		SLEEPING = new Sleeping();
		WANDERING = new Wandering();
		HUNTING = new Hunting();
		FLEEING = new Fleeing();
		state = SLEEPING;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 5, 13 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 7);
	}

	public int lanternCell(){
		return isAlive() && lantern != -1 && Dungeon.level.insideMap(lantern) ? lantern : -1;
	}

	//stands in for the lantern when someone examines its cell
	public static class ScoutLantern {

		public String name(){
			return Messages.get(DeadKeeper.class, "lantern_name");
		}

		public String desc(){
			return Messages.get(DeadKeeper.class, "lantern_desc");
		}

		public Image image(){
			return new Image(Assets.Sprites.SCOUT_LANTERN, 0, 0, 12, 14);
		}
	}

	public boolean everSpotted(){
		return spotted;
	}

	public boolean lights( int cell ){
		return lanternCell() != -1
				&& Dungeon.level.distance(lantern, cell) <= LANTERN_RADIUS
				&& cast()[cell];
	}

	public void shine( boolean[] glow ){
		if (lanternCell() != -1){
			BArray.or(glow, cast(), glow);
		}
	}

	private boolean[] cast(){
		if (scratch == null || scratch.length != Dungeon.level.length()){
			scratch = new boolean[Dungeon.level.length()];
		}
		int w = Dungeon.level.width();
		ShadowCaster.castShadow(lantern % w, lantern / w, w, scratch, Dungeon.level.losBlocking, LANTERN_RADIUS);
		return scratch; //only good until the next call
	}

	private void moveLantern( int cell ){
		int old = lantern;
		if (old == cell) return;
		lantern = cell;
		spot();
		if (nearHero(old) || nearHero(cell)){
			Dungeon.observe();
		}
	}

	private static boolean nearHero( int cell ){
		//14 is the furthest the hero can ever see
		return cell != -1 && cell < Dungeon.level.length()
				&& Dungeon.level.distance(Dungeon.hero.pos, cell) <= 14 + LANTERN_RADIUS;
	}

	private boolean fly( int dest, boolean leashed ){
		if (flown || dest == -1 || dest == lantern) return false;
		//it flies, so chasms and traps are nothing to it
		boolean[] open = openAir(leashed);
		PathFinder.buildDistanceMap(dest, open);
		int best = -1;
		int bestDist = PathFinder.distance[lantern];
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = lantern + i;
			if (Dungeon.level.insideMap(cell) && (open[cell] || cell == dest)
					&& PathFinder.distance[cell] < bestDist){
				best = cell;
				bestDist = PathFinder.distance[cell];
			}
		}
		if (best == -1) return false;
		flown = true;
		//flies 3 steps in every 5, so its 0.6x the hero's speed and can be outrun
		flaps = (flaps + 1) % 5;
		if (flaps != 0 && flaps != 3) moveLantern(best);
		return true;
	}

	private boolean[] openAir( boolean leashed ){
		boolean[] open = BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null);
		if (leashed){
			for (int i = 0; i < open.length; i++){
				if (open[i] && Dungeon.level.distance(pos, i) > LEASH) open[i] = false;
			}
		}
		return open;
	}

	private void scout(){
		if (Dungeon.level.distance(pos, lantern) > LEASH){
			fly(pos, false);
			return;
		}
		if (goal != -1 && Dungeon.level.distance(pos, goal) <= LEASH && fly(goal, true)){
			return;
		}
		PathFinder.buildDistanceMap(lantern, openAir(true));
		ArrayList<Integer> spots = new ArrayList<>();
		for (int i = 0; i < PathFinder.distance.length; i++){
			if (i != lantern && PathFinder.distance[i] != Integer.MAX_VALUE) spots.add(i);
		}
		goal = spots.isEmpty() ? -1 : Random.element(spots);
		fly(goal, true);
	}

	private void comeBack(){
		goal = -1;
		fly(pos, false);
	}

	private Char inLantern(){
		Char found = null;
		for (Char ch : Actor.chars()){
			if (ch.alignment == Alignment.ALLY && ch.invisible <= 0 && ch.isAlive() && lights(ch.pos)){
				if (ch == Dungeon.hero) return ch;
				found = ch;
			}
		}
		return found;
	}

	private boolean scouting(){
		return alignment == Alignment.ENEMY && buff(Amok.class) == null;
	}

	//any time its light is on them counts for the badge, mid fight too
	private void spot(){
		//a held keeper sees nothing
		if (!spotted && paralysed == 0 && scouting() && inLantern() != null) spotted = true;
	}

	private void wake(){
		notice();
		state = WANDERING;
		spend(TIME_TO_WAKE_UP);
	}

	@Override
	protected boolean act() {
		flown = false;
		for (Class effect : stirred.toArray(new Class[0])){
			boolean on = effect == ToxicGas.class && Blob.volumeAt(pos, ToxicGas.class) > 0;
			for (Buff b : buffs()){
				if (b.getClass() == effect) on = true;
			}
			if (!on) stirred.remove(effect);
		}
		//map check is for one carried over from another floor
		if (!Dungeon.level.insideMap(lantern) || Dungeon.level.distance(pos, lantern) > 2*LEASH){
			moveLantern(pos);
		}
		//they may have walked into it since last turn
		spot();
		return super.act();
	}

	@Override
	public void die( Object cause ) {
		if (alignment == Alignment.ENEMY && !spotted){
			Badges.validateLightSleeper();
		}
		super.die(cause);
	}

	@Override
	public void destroy() {
		super.destroy();
		moveLantern(-1);
	}

	@Override
	protected Char chooseEnemy() {
		//escaped prisoner comes first, like for living guards
		if (Vesk.isKeeper(this) && state != SLEEPING && state != FLEEING
				&& buff(Terror.class) == null && buff(Dread.class) == null){
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof Vesk && fieldOfView[m.pos]){
					((Vesk) m).spottedBy(this);
					state = HUNTING;
					return m;
				}
			}
		}
		return super.chooseEnemy();
	}

	@Override
	public void aggro( Char ch ) {
		super.aggro(ch);
		if (ch != null) goal = ch.pos;
	}

	@Override
	public void beckon( int cell ) {
		//noise only moves the lantern, so it can still be ambushed
		if (state != SLEEPING || !scouting()) super.beckon(cell);
		goal = cell;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		//+50% on the hero's first sneak attack while it sleeps
		if (!ambushed && state == SLEEPING && surprisedBy(enemy)){
			ambushed = true;
			damage = Math.round(damage * AMBUSH);
		}
		return super.defenseProc( enemy, damage );
	}

	@Override
	public void damage( int dmg, Object src ) {
		//checked while its still alive, a dead keeper lights nothing
		spot();
		AiState before = state;
		boolean wasAlerted = alerted;
		//only an effect's first tick wakes it
		boolean oldNews = (src instanceof ToxicGas || buffs().contains(src))
				&& !stirred.add(src.getClass());

		if (!oldNews && state == SLEEPING && !isInvulnerable(src.getClass())){
			goal = pos;
			//weapons are handled above, this is for magic
			if (!ambushed && (src instanceof Wand || src instanceof ClericSpell || src instanceof ArmorAbility)){
				ambushed = true;
				dmg = Math.round(dmg * AMBUSH);
			}
		}
		super.damage( dmg, src );

		if (oldNews){
			state = before;
			alerted = wasAlerted;
		}
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.GUARD_ARM.count);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.GUARD_ARM.count++;
		return super.createLoot();
	}

	private class Sleeping extends Mob.Sleeping {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (!scouting()) return super.act( enemyInFOV, justAlerted );

			//once each, or a long one would keep waking it
			boolean fresh = false;
			for (Buff b : buffs()){
				if (b.type == Buff.buffType.NEGATIVE && stirred.add(b.getClass())) fresh = true;
			}
			if (fresh){
				goal = pos;
				wake();
				return true;
			}

			Char seen = inLantern();
			if (seen == null){
				scout();
				seen = inLantern();
			}
			if (seen != null){
				spotted = true;
				goal = seen.pos;
				wake();
				return true;
			}

			enemySeen = false;
			spend( TICK );
			return true;
		}
	}

	private class Wandering extends Mob.Wandering {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (!scouting()){
				boolean result = super.act( enemyInFOV, justAlerted );
				if (state != HUNTING) comeBack();
				return result;
			}
			if (enemyInFOV){
				//noticing is free, the lantern waits for the hunting turn
				goal = enemy.pos;
				return noticeEnemy();
			}
			return follow();
		}
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (!scouting()){
				comeBack();
			} else if (enemyInFOV){
				goal = enemy.pos;
				fly(goal, false);
			} else {
				state = WANDERING;
				return follow();
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}

	private class Fleeing extends Mob.Fleeing {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			comeBack();
			return super.act( enemyInFOV, justAlerted );
		}
	}

	private boolean follow(){
		enemySeen = false;
		if (goal == -1) goal = pos;

		Char seen = inLantern();
		if (seen != null) goal = seen.pos;
		boolean flew = fly(goal, false);
		seen = inLantern();

		if (seen != null){
			spotted = true;
			goal = seen.pos;
		} else if (!flew || lantern == goal){
			state = SLEEPING;
			enemy = null;
			goal = -1;
			spend( TICK );
			return true;
		}

		int oldPos = pos;
		if (getCloser( lantern )){
			spend( moveTime(1) );
			return moveSprite( oldPos, pos );
		}
		spend( TICK );
		return true;
	}

	private static final String LANTERN  = "lantern";
	private static final String GOAL     = "goal";
	private static final String SPOTTED  = "spotted";
	private static final String AMBUSHED = "ambushed";
	private static final String STIRRED  = "stirred";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LANTERN, lantern);
		bundle.put(GOAL, goal);
		bundle.put(SPOTTED, spotted);
		bundle.put(AMBUSHED, ambushed);
		bundle.put(STIRRED, stirred.toArray(new Class[0]));
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		lantern = bundle.getInt(LANTERN);
		goal = bundle.getInt(GOAL);
		spotted = bundle.getBoolean(SPOTTED);
		ambushed = bundle.getBoolean(AMBUSHED);
		Collections.addAll(stirred, bundle.getClassArray(STIRRED));
	}
}
