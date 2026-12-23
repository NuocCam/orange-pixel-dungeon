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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BigMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.RimeChitin;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimecrawlerSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//the frozen deep's boss, a centipede whose head, body and tail are each 2x2
public class Rimecrawler extends BigMob {

	{
		spriteClass = RimecrawlerSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 300 : 240;
		EXP = 30;
		defenseSkill = 10;

		HUNTING = new Hunting();

		properties.add(Property.BOSS);
		properties.add(Property.ICY);
		immunities.add(Sleep.class);
	}

	//the anchors its head has been on, newest first. the body is on the 3rd and the tail on the 5th
	private int[] trail = new int[]{ -1, -1, -1, -1, -1 };
	//how many of head, body and tail have gone down a hole while diving
	private int sunk = 0;

	//turns until it can use each again
	private int diveWait = 8;
	private int roarWait = 5;
	private int breathWait = 3;
	private int skillWait = 0;
	//turns since it came up, and whether it has bitten since
	private int since = 99;
	private boolean bitten = true;
	//where the breath it has drawn goes from and towards, -1 when not drawing
	private int breathFrom = -1;
	private int breathAim = -1;
	//turns it still holds it for
	private int breathLeft = 0;
	//bites since it last stepped round its prey, counted once its all out
	private int bites = 0;
	private boolean noticed = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 16, 24 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	private boolean hurtBadly(){
		return HP*2 < HT;
	}

	//*** body ***

	//where the head, body or tail is, -1 if it isn't above ground
	public int segment( int k ){
		if (k < sunk || trail[Math.max(0, 2*k-1)] == -1) return -1;
		//once the head is in, the rest moves up to the hole
		int i = 2*k - 2*Math.max(0, sunk-1);
		//only just coming out, its still in the hole
		if (trail[i] == -1) i--;
		return trail[i];
	}

	//where it came up, -1 once its all out
	public int den(){
		int last = 4;
		while (last > 0 && trail[last] == -1) last--;
		return last < 4 && segment((last+1)/2) == trail[last] ? trail[last] : -1;
	}

	public boolean diving(){
		return sunk > 0;
	}

	public int hole(){
		return trail[0];
	}

	//where the head was before its last step, -1 if it hasnt taken one
	public int behind(){
		return trail[1];
	}

	//where the breath it has drawn is aimed, -1 when not drawing
	public int drawing(){
		return breathFrom == -1 ? -1 : breathAim;
	}

	private int front(){
		for (int k = 0; k < 3; k++){
			if (segment(k) != -1) return segment(k);
		}
		return -1;
	}

	//going under only pauses its buffs
	@Override
	protected synchronized void onRemove() {
		if (under(this)){
			for (Buff buff : buffs()) Actor.remove(buff);
		} else {
			super.onRemove();
		}
	}

	//only pos counts as the whole of it, anywhere else is just the head
	@Override
	public int[] tiles( int anchor ) {
		if (anchor != pos || front() != anchor) return MobPart.square(anchor);
		return cover(segment(0), segment(1), segment(2));
	}

	//the tiles of some 2x2 squares, each once, -1 for none
	private static int[] cover( int... anchors ){
		ArrayList<Integer> found = new ArrayList<>();
		for (int anchor : anchors){
			if (anchor == -1) continue;
			for (int tile : MobPart.square(anchor)){
				if (!found.contains(tile)) found.add(tile);
			}
		}
		int[] tiles = new int[found.size()];
		for (int i = 0; i < tiles.length; i++) tiles[i] = found.get(i);
		return tiles;
	}

	//0 head, 1 body, 2 tail, the front one where they cross. -1 if none of it is there
	public int segmentAt( int tile ){
		for (int k = 0; k < 3; k++){
			if (segment(k) == -1) continue;
			for (int t : MobPart.square(segment(k))){
				if (t == tile) return k;
			}
		}
		return -1;
	}

	@Override
	protected void onAdd() {
		if (trail[0] == -1) trail[0] = pos;
		super.onAdd();
	}

	@Override
	public void move( int step, boolean travelling ) {
		//stumbles only where the rest of it can follow
		if (travelling && buff(Vertigo.class) != null){
			step = pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
			if (!canStep(step)) return;
			travelling = false;
		}
		if (step != pos){
			System.arraycopy(trail, 0, trail, 1, trail.length-1);
			trail[0] = step;
		}
		super.move(step, travelling);
		crush();
	}

	//walks through the crystals, and is the better for it
	private void crush(){
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (!(mob instanceof RimeCrystal)) continue;
			for (int tile : tiles(pos)){
				if (mob.pos != tile) continue;
				((RimeCrystal) mob).shatter();
				int heal = Math.min(8, HT - HP);
				if (heal > 0){
					HP += heal;
					if (sprite != null){
						sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
					}
					fillOut(Dungeon.level);
				}
				break;
			}
		}
	}

	//tiles the hero can walk to, counting no further than 20
	private static int reach( int from, boolean[] blocked ){
		boolean[] seen = new boolean[Dungeon.level.length()];
		ArrayList<Integer> queue = new ArrayList<>();
		queue.add(from);
		seen[from] = true;
		for (int i = 0; i < queue.size() && queue.size() < 21; i++){
			for (int ofs : PathFinder.NEIGHBOURS8){
				int next = queue.get(i) + ofs;
				if (!Dungeon.level.insideMap(next) || seen[next] || blocked[next]
						|| !Dungeon.level.passable[next]) continue;
				seen[next] = true;
				queue.add(next);
			}
		}
		return queue.size()-1;
	}

	//true if filling those tiles would shut the hero, standing at from, into a small space
	private boolean seals( int from, int[] taken ){
		boolean[] blocked = new boolean[Dungeon.level.length()];
		for (int tile : taken) blocked[tile] = true;
		if (reach(from, blocked) >= 20) return false;

		//fine if he was that shut in already
		boolean[] now = new boolean[Dungeon.level.length()];
		if (Dungeon.level.mobs.contains(this)){
			for (int tile : tiles(pos)) now[tile] = true;
		}
		return reach(Dungeon.hero.pos, now) >= 20;
	}

	//nothing but its own tiles and crystals
	private boolean free( int cell ){
		Char ch = Actor.findChar(cell);
		return ch == null || mine(ch) || ch instanceof RimeCrystal;
	}

	//whether the head may step there, the rest following
	public boolean canStep( int step ){
		if (!Dungeon.level.adjacent(pos, step)) return false;
		for (int tile : MobPart.square(step)){
			if (!Dungeon.level.insideMap(tile)) return false;
		}
		int[] taken = cover(step, trail[1], trail[3]);
		for (int tile : taken){
			if (!Dungeon.level.passable[tile] || !free(tile)) return false;
		}
		return !seals(Dungeon.hero.pos, taken);
	}

	//tiles two 2x2 squares have in common
	private static int shared( int a, int b ){
		int w = Dungeon.level.width();
		return Math.max(0, 2 - Math.abs(a % w - b % w)) * Math.max(0, 2 - Math.abs(a / w - b / w));
	}

	//one tile in common is just a bend, more is walking over itself
	private static boolean onto( int step, int body, int tail ){
		return (body != -1 && shared(step, body) >= 2) || (tail != -1 && shared(step, tail) >= 2);
	}

	//where the head can go, over itself only if there's nothing else
	public ArrayList<Integer> steps(){
		ArrayList<Integer> found = new ArrayList<>();
		ArrayList<Integer> over = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS8){
			int step = pos + ofs;
			if (!canStep(step)) continue;
			if (onto(step, trail[1], trail[3])) over.add(step);
			else                                found.add(step);
		}
		return found.isEmpty() ? over : found;
	}

	//where the head fits, starting with one of these steps
	private boolean[] room( ArrayList<Integer> steps ){
		boolean[] open = new boolean[Dungeon.level.length()];
		for (int i = 0; i < open.length; i++) open[i] = Dungeon.level.passable[i];
		for (Char ch : Actor.chars()){
			if (!mine(ch) && !(ch instanceof RimeCrystal)) open[ch.pos] = false;
		}
		boolean[] room = new boolean[open.length];
		for (int i = 0; i < room.length; i++){
			room[i] = Dungeon.level.insideMap(i) && MobPart.clear(open, MobPart.square(i));
		}
		//and any way there has to start with a step it may take
		for (int ofs : PathFinder.NEIGHBOURS8){
			if (!steps.contains(pos + ofs)) room[pos + ofs] = false;
		}
		room[pos] = true;
		return room;
	}

	//its head doesnt turn more than 90 degrees from its neck
	private static boolean ahead( int head, int body, int target ){
		if (body == -1) return true;
		int w = Dungeon.level.width();
		//doubled, from the middle of the 2x2
		int x = 2*(target % w - head % w) - 1;
		int y = 2*(target / w - head / w) + 1;
		return (head % w - body % w)*x + (head / w - body / w)*y >= 0;
	}

	//next to the head but out of its reach
	private boolean behindIt( int target ){
		return MobPart.gap(MobPart.square(pos), target) == 1 && !ahead(pos, segment(1), target);
	}

	//the first step of a way round to where it can bite there, without any sharp turns. -1 if it takes too many
	private int circle( int target, int most ){
		int w = Dungeon.level.width();
		boolean[] room = room(steps());
		boolean[] seen = new boolean[9*room.length];
		//where the head is, where it was, the first step and how many so far
		ArrayList<int[]> queue = new ArrayList<>();
		queue.add(new int[]{ pos, trail[1] == -1 ? pos : trail[1], -1, 0 });
		for (int i = 0; i < queue.size(); i++){
			int[] at = queue.get(i);
			if (at[3] >= most) break;
			int x = at[0] % w - at[1] % w;
			int y = at[0] / w - at[1] / w;
			for (int j = 0; j < 8; j++){
				int step = at[0] + PathFinder.NEIGHBOURS8[j];
				if (!Dungeon.level.insideMap(step) || !room[step] || step == pos || seen[9*step + j]
						|| x*(step % w - at[0] % w) + y*(step / w - at[0] / w) < 0) continue;
				seen[9*step + j] = true;
				int first = at[2] == -1 ? step : at[2];
				if (MobPart.gap(MobPart.square(step), target) == 1 && ahead(step, at[1], target)) return first;
				queue.add(new int[]{ step, at[0], first, at[3]+1 });
			}
		}
		return -1;
	}

	@Override
	protected boolean getCloser( int target ) {
		if (rooted || diving() || !Dungeon.level.insideMap(target)) return false;

		//close up, it comes in from where it can bite
		int away = MobPart.gap(MobPart.square(pos), target);
		if (behindIt(target) || (away > 1 && away <= 3)){
			int turn = circle(target, 20);
			if (turn != -1){
				move(turn);
				return true;
			}
		}

		ArrayList<Integer> steps = steps();
		boolean[] room = room(steps);
		PathFinder.buildDistanceMap(pos, room);

		//the nearest the head can get, by the shortest way
		int best = pos;
		int bestGap = Math.max(1, MobPart.gap(MobPart.square(pos), target));
		int bestWalk = 0;
		for (int i = 0; i < room.length; i++){
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;
			int gap = Math.max(1, MobPart.gap(MobPart.square(i), target));
			if (gap < bestGap || (gap == bestGap && PathFinder.distance[i] < bestWalk)){
				best = i;
				bestGap = gap;
				bestWalk = PathFinder.distance[i];
			}
		}
		if (best == pos) return false;

		//round its own body if there's a way, else through
		boolean[] round = room.clone();
		for (int i = 0; i < round.length; i++){
			if (round[i] && i != pos && i != best && onto(i, segment(1), segment(2))) round[i] = false;
		}
		int step = towards(best, round, steps);
		if (step == -1) step = towards(best, room, steps);
		if (step == -1) return false;
		move(step);
		return true;
	}

	//whichever of the steps is nearest the goal and nearer than it is now, -1 if none
	private int towards( int goal, boolean[] room, ArrayList<Integer> steps ){
		PathFinder.buildDistanceMap(goal, room);
		int best = -1;
		for (int step : steps){
			if (PathFinder.distance[step] < PathFinder.distance[pos]
					&& (best == -1 || PathFinder.distance[step] < PathFinder.distance[best])){
				best = step;
			}
		}
		return best;
	}

	//only the head bites
	@Override
	protected boolean canAttack( Char enemy ) {
		if (diving() || mine(enemy) || !ahead(pos, segment(1), enemy.pos)) return false;
		for (int tile : MobPart.square(pos)){
			if (Dungeon.level.adjacent(tile, enemy.pos)) return true;
		}
		return false;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		//whoever it just froze isn't breathed on right after
		if (!bitten) breathWait = Math.max(breathWait, 2);
		bitten = true;
		bites++;
		return super.doAttack(enemy);
	}

	//it hauls its body out in the same turn once the bite has landed or missed. the tail only follows on a chase
	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		boolean hit = super.attack(enemy, dmgMulti, dmgBonus, accMulti);
		if (trail[2] == -1) coil(enemy);
		return hit;
	}

	//a step which keeps its prey in reach, as far from where its been as it can get
	private boolean coil( Char enemy ){
		if (!bitten || rooted || paralysed > 0 || diving() || HP <= 0
				|| !enemy.isAlive() || isCharmedBy(enemy) || !canAttack(enemy)) return false;

		ArrayList<Integer> clean = steps();
		int best = -1;
		float bestAway = 0;
		for (int ofs : PathFinder.NEIGHBOURS8){
			int step = pos + ofs;
			if (!canStep(step) || MobPart.gap(MobPart.square(step), enemy.pos) != 1
					|| !ahead(step, trail[1] == -1 ? pos : trail[1], enemy.pos)) continue;
			float away = Random.Float(0.1f);
			//still coming out it may go over itself, when no clean step will do
			if (clean.contains(step))  away += 100;
			else if (trail[4] != -1)   continue;
			if (step != trail[1]){
				away++;
				if (trail[1] != -1) away += Dungeon.level.trueDistance(step, trail[1]);
				if (trail[3] != -1) away += Dungeon.level.trueDistance(step, trail[3]);
			}
			if (best == -1 || away > bestAway){
				best = step;
				bestAway = away;
			}
		}
		if (best == -1) return false;

		int from = pos;
		move(best);
		bites = 0;
		if (sprite != null) moveSprite(from, pos);
		if (sprite instanceof RimecrawlerSprite) ((RimecrawlerSprite) sprite).lookAt(enemy.pos);
		return true;
	}

	//*** turns ***

	@Override
	protected boolean act() {
		if (diveWait > 0) diveWait--;
		if (roarWait > 0) roarWait--;
		if (breathWait > 0) breathWait--;
		if (skillWait > 0) skillWait--;
		since++;

		if (paralysed > 0){
			breathFrom = -1;
			return super.act();
		}

		//it only ever does one thing a turn
		if (diving()){
			//a death mark holds it at 0 hp, it stays as it is until that ends
			if (!rooted && HP > 0) sink();
			if (Dungeon.level.mobs.contains(this)) spend(TICK);
			return true;
		}

		if (breathFrom != -1){
			if (--breathLeft <= 0) blow();
			//the warning is exact, so nothing gets to stretch or shorten it
			spendConstant(TICK);
			return true;
		}

		return super.act();
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (skillWait <= 0 && !stunned(Dungeon.hero) && (enemy == null || !stunned(enemy))){
				if (diveWait <= 0 && since > 3 && !rooted && HP > 0){
					dive();
					return true;
				}
				if (enemyInFOV && !isCharmedBy(enemy)){
					enemySeen = true;
					if (roarWait <= 0 && (bitten || since > 3) && roar()){
						if (trail[2] == -1) coil(enemy);
						return true;
					}
					if (breathWait <= 0 && since > 3 && inhale(enemy)) return true;
					//too long a way round to get at it
					if (behindIt(enemy.pos) && since > 3 && !rooted && HP > 0 && circle(enemy.pos, 3) == -1){
						dive();
						return true;
					}
				}
			}

			//all out, it still steps round whoever its biting every 4th turn
			if (enemyInFOV && trail[4] != -1 && bites >= 3 && coil(enemy)){
				enemySeen = true;
				target = enemy.pos;
				spend(moveTime(1));
				return true;
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	//*** dive ***

	//head first, one part a turn
	private void dive(){
		skillWait = 2;
		GLog.w(Messages.get(this, "dive"));
		Dungeon.hero.interrupt();
		sink();
		if (Dungeon.level.mobs.contains(this)) spend(TICK);
	}

	private void sink(){
		sunk++;
		if (sprite instanceof RimecrawlerSprite) ((RimecrawlerSprite) sprite).dive();
		if (front() == -1){
			burrow();
		} else {
			pos = front();
			fillOut(Dungeon.level);
		}
	}

	//all of it is in, so it leaves the floor until it comes up again
	private void burrow(){
		//the tunnel has it before it leaves the floor, the health bar never finds it missing
		Tunnel tunnel = Tunnel.get();
		tunnel.boss = this;
		tunnel.at = trail[0];
		tunnel.seen = Dungeon.hero.pos;
		tunnel.turns = 0;

		Dungeon.hero.interrupt();
		if (TargetHealthIndicator.instance != null && MobPart.body(TargetHealthIndicator.instance.target()) == this){
			TargetHealthIndicator.instance.target(null);
		}
		Buff.detach(this, Burning.class);
		removeParts();
		//the sprite finishes going under by itself
		if (sprite instanceof RimecrawlerSprite) ((RimecrawlerSprite) sprite).burrowed();
		else if (sprite != null)                 sprite.killAndErase();
		sprite = null;
		//whatever is on it waits for it to come up
		Actor.remove(this);
		clearTime();
		Dungeon.level.mobs.remove(this);
	}

	//only the head is out, the rest follows as it walks
	private void comeUp( int anchor ){
		trail = new int[]{ anchor, -1, -1, -1, -1 };
		sunk = 0;
		pos = anchor;
		since = 0;
		bitten = false;
		bites = 0;
		//counted from here, so it gets a while up whatever it did down there
		diveWait = hurtBadly() ? 8 : 12;
		state = HUNTING;

		Dungeon.level.mobs.add(this);
		if (ShatteredPixelDungeon.scene() instanceof GameScene) GameScene.addSprite(this);
		//before its added, same as in GameScene.add
		fillOut(Dungeon.level);
		Actor.addDelayed(this, TICK);
		Dungeon.level.occupyCell(this);
		if (sprite instanceof RimecrawlerSprite) ((RimecrawlerSprite) sprite).emerge();
	}

	//*** breath ***

	private boolean inhale( Char enemy ){
		int[] head = MobPart.square(pos);
		int from = MobPart.closest(head, enemy.pos);
		if (MobPart.gap(head, enemy.pos) > 6 || !ahead(pos, segment(1), enemy.pos)
				|| new Ballistica(from, enemy.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos != enemy.pos){
			return false;
		}

		breathFrom = from;
		breathAim = enemy.pos;
		ArrayList<Integer> cells = cone();
		//held as long as the hero needs to walk out of it, chilled or not
		float turns = cells.contains(Dungeon.hero.pos) ? warning(Dungeon.hero, cells, true) : 1;
		if (turns == 0 || turns > 3){
			breathFrom = -1;
			return false;
		}

		breathLeft = (int)turns;
		breathWait = 7;
		skillWait = 2;
		for (int cell : cells){
			GameScene.targetedCell(cell, turns);
		}
		if (sprite instanceof RimecrawlerSprite) ((RimecrawlerSprite) sprite).inhale(breathAim);
		GLog.w(Messages.get(this, "breath"));
		Dungeon.hero.interrupt();
		spendConstant(TICK);
		return true;
	}

	//the tiles the drawn breath reaches
	private ArrayList<Integer> cone(){
		ConeAOE cone = new ConeAOE(new Ballistica(breathFrom, breathAim, Ballistica.WONT_STOP),
				6, 50, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : cone.cells){
			boolean head = false;
			for (int tile : MobPart.square(pos)) head |= tile == cell;
			if (!head && !Dungeon.level.solid[cell]) cells.add(cell);
		}
		return cells;
	}

	private void blow(){
		ArrayList<Integer> cells = cone();
		int w = Dungeon.level.width();
		int fx = breathFrom % w;
		int fy = breathFrom / w;
		breathFrom = -1;

		ArrayList<Char> caught = new ArrayList<>();
		for (int cell : cells){
			Char ch = MobPart.body(Actor.findChar(cell));
			if (ch != null && ch != this && !(ch instanceof RimeCrystal) && !caught.contains(ch)) caught.add(ch);
		}
		if (sprite instanceof RimecrawlerSprite) ((RimecrawlerSprite) sprite).gust(cells);

		for (Char ch : caught){
			int dmg = Math.max(0, Random.NormalIntRange(16, 26) - ch.drRoll());
			ch.damage(dmg + Bifrost.burst(ch, dmg), this);
			BigMob.caught(ch);
			if (ch.isAlive()){
				Bifrost.add(ch, 25);
				Buff.prolong(ch, Chill.class, 4f);

				//on away from the jaws
				int x = ch.pos % w;
				int y = ch.pos / w;
				int aimX = (int)GameMath.gate(0, x + 4*(x - fx), w-1);
				int aimY = (int)GameMath.gate(0, y + 4*(y - fy), Dungeon.level.height()-1);
				Ballistica away = new Ballistica(ch.pos, aimX + aimY*w, Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(ch, away, 4, false, true, this, false);
				if (ch == Dungeon.hero) Dungeon.hero.interrupt();
			} else if (ch == Dungeon.hero){
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "breath_kill"));
			}
		}
		PixelScene.shake(2, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.GAS);
	}

	//*** roar ***

	private boolean roar(){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			boolean wet = Dungeon.level.water[cell]
					|| (Dungeon.level instanceof FrozenLevel && ((FrozenLevel) Dungeon.level).ice().at(cell));
			if (wet && Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && cell != Dungeon.level.exit()
					&& Actor.findChar(cell) == null && Dungeon.level.heaps.get(cell) == null
					&& Dungeon.level.distance(cell, Dungeon.hero.pos) >= 2){
				cells.add(cell);
			}
		}
		Random.shuffle(cells);

		ArrayList<Integer> crystals = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof RimeCrystal) crystals.add(mob.pos);
		}
		//what's in the hero's way, crystals too this time
		ArrayList<Integer> taken = new ArrayList<>(crystals);
		for (int tile : tiles(pos)) taken.add(tile);

		int grown = 0;
		for (int i = 0; i < cells.size() && grown < 5; i++){
			int cell = cells.get(i);
			boolean near = false;
			for (int other : crystals) near |= Dungeon.level.distance(cell, other) < 2;
			if (near) continue;

			taken.add(cell);
			int[] filled = new int[taken.size()];
			for (int j = 0; j < filled.length; j++) filled[j] = taken.get(j);
			if (seals(Dungeon.hero.pos, filled)){
				taken.remove(taken.size()-1);
				continue;
			}
			crystals.add(cell);
			RimeCrystal.grow(cell);
			grown++;
		}
		if (grown == 0) return false;

		roarWait = hurtBadly() ? 10 : 16;
		skillWait = 2;
		if (sprite instanceof RimecrawlerSprite) ((RimecrawlerSprite) sprite).roar();
		PixelScene.shake(3, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		GLog.w(Messages.get(this, "roar"));
		Dungeon.hero.interrupt();
		spend(TICK);
		return true;
	}

	//*** boss bits ***

	@Override
	public void notice() {
		if (sprite != null) super.notice();
		if (!BossHealthBar.isAssigned()) {
			noticed = true;
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).yell(Messages.get(ch, "seen_rimecrawler_" + Random.IntRange(1, 3)));
					Sample.INSTANCE.play(Assets.Sounds.GHOST);
				}
			}
		}
	}

	@Override
	public void hurt( int tile, int dmg, Object src ) {
		if (!BossHealthBar.isAssigned()){
			notice();
		}

		//the body is the armoured bit
		if (segmentAt(tile) == 1) dmg = (dmg+1)/2;

		int preHP = HP;
		super.hurt(tile, dmg, src);

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && preHP > HP && !isImmune(src.getClass())){
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime((preHP - HP)/2f);
			else                                                    lock.addTime(preHP - HP);
		}
	}

	@Override
	public void die( Object cause ) {
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof RimeCrystal) ((RimeCrystal) mob).shatter();
		}
		Tunnel.close();

		super.die( cause );

		//shards of its plate land round the head
		ArrayList<Integer> spots = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS9){
			if (Dungeon.level.passable[pos + ofs] && !Dungeon.level.pit[pos + ofs]) spots.add(pos + ofs);
		}
		if (spots.isEmpty()) spots.add(pos);
		int shards = Random.chances(new float[]{0, 0, 6, 3, 1});
		for (int i = 0; i < shards; i++){
			Heap heap = Dungeon.level.drop( new RimeChitin(), Random.element(spots) );
			if (heap.sprite != null) heap.sprite.drop( pos );
		}

		GameScene.bossSlain();
		Dungeon.level.unseal();

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.bossScores[2] += 3000;

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
		if (beacon != null) {
			beacon.upgrade();
		}

		GLog.n( Messages.get(this, "defeated") );
	}

	//true while its under the floor, when it isn't among the level's mobs
	public static boolean under( Char ch ){
		Tunnel tunnel = (Tunnel) Dungeon.level.blobs.get(Tunnel.class);
		return tunnel != null && tunnel.boss == ch;
	}

	private static final String TRAIL = "trail";
	private static final String SUNK = "sunk";
	private static final String DIVE_WAIT = "dive_wait";
	private static final String ROAR_WAIT = "roar_wait";
	private static final String BREATH_WAIT = "breath_wait";
	private static final String SKILL_WAIT = "skill_wait";
	private static final String SINCE = "since";
	private static final String BITTEN = "bitten";
	private static final String BREATH_FROM = "breath_from";
	private static final String BREATH_AIM = "breath_aim";
	private static final String BREATH_LEFT = "breath_left";
	private static final String BITES = "bites";
	private static final String NOTICED = "noticed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TRAIL, trail );
		bundle.put( SUNK, sunk );
		bundle.put( DIVE_WAIT, diveWait );
		bundle.put( ROAR_WAIT, roarWait );
		bundle.put( BREATH_WAIT, breathWait );
		bundle.put( SKILL_WAIT, skillWait );
		bundle.put( SINCE, since );
		bundle.put( BITTEN, bitten );
		bundle.put( BREATH_FROM, breathFrom );
		bundle.put( BREATH_AIM, breathAim );
		bundle.put( BREATH_LEFT, breathLeft );
		bundle.put( BITES, bites );
		bundle.put( NOTICED, noticed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		trail = bundle.getIntArray( TRAIL );
		sunk = bundle.getInt( SUNK );
		diveWait = bundle.getInt( DIVE_WAIT );
		roarWait = bundle.getInt( ROAR_WAIT );
		breathWait = bundle.getInt( BREATH_WAIT );
		skillWait = bundle.getInt( SKILL_WAIT );
		since = bundle.getInt( SINCE );
		bitten = bundle.getBoolean( BITTEN );
		breathFrom = bundle.getInt( BREATH_FROM );
		breathAim = bundle.getInt( BREATH_AIM );
		breathLeft = bundle.getInt( BREATH_LEFT );
		bites = bundle.getInt( BITES );
		noticed = bundle.getBoolean( NOTICED );
		if (noticed) BossHealthBar.assignBoss( this );
	}

	//*** underground ***

	//a patch of spikes the tunnel left behind, which hurts each creature once
	public static class Patch implements Bundlable {

		public int pos;
		//turns it still stands
		public int left = 4;
		private ArrayList<Integer> hit = new ArrayList<>();

		public boolean covers( int cell ){
			if (Dungeon.level.solid[cell] || cell == Dungeon.level.exit()) return false;
			for (int tile : MobPart.square(pos)){
				if (tile == cell) return true;
			}
			return false;
		}

		public boolean spent( Char ch ){
			return hit.contains(ch.id());
		}

		private void prick( Char ch ){
			ch = MobPart.body(ch);
			if (ch instanceof Rimecrawler || ch instanceof RimeCrystal || spent(ch)) return;
			hit.add(ch.id());
			if (IcicleFall.cut(ch, this)){
				Dungeon.fail(Rimecrawler.class);
				GLog.n(Messages.get(Rimecrawler.class, "spikes_kill"));
			}
		}

		private static final String POS = "pos";
		private static final String LEFT = "left";
		private static final String HIT = "hit";

		@Override
		public void storeInBundle( Bundle bundle ) {
			bundle.put(POS, pos);
			bundle.put(LEFT, left);
			int[] ids = new int[hit.size()];
			for (int i = 0; i < ids.length; i++) ids[i] = hit.get(i);
			bundle.put(HIT, ids);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			pos = bundle.getInt(POS);
			left = bundle.getInt(LEFT);
			for (int id : bundle.getIntArray(HIT)) hit.add(id);
		}
	}

	//holds it while its under the floor, and the spikes it leaves. it isn't a gas, volume stays 0
	public static class Tunnel extends Blob {

		//null once its up again
		public Rimecrawler boss;
		//the anchor of the 4 tiles its under
		public int at = -1;
		//where it last saw the hero
		private int seen = -1;
		private int turns = 0;
		//the break before it first comes up
		private int rest = 0;
		//tiles shaking, which turn to spikes next turn
		public int shook = -1;
		//where its marked to come up, and in how many turns
		public int emerge = -1;
		private int emergeIn = 0;

		public ArrayList<Patch> patches = new ArrayList<>();

		private static Tunnel get(){
			Tunnel tunnel = (Tunnel) Dungeon.level.blobs.get(Tunnel.class);
			if (tunnel == null){
				tunnel = new Tunnel();
				tunnel.spend(TICK);
				Dungeon.level.blobs.put(Tunnel.class, tunnel);
				GameScene.add(tunnel);
			}
			return tunnel;
		}

		//frostmane is dead, the real thing is on its way
		public static void rumble(){
			Tunnel tunnel = get();
			tunnel.boss = new Rimecrawler();
			tunnel.seen = tunnel.at = Dungeon.hero.pos;
			tunnel.rest = 8;
			PixelScene.shake(3, 1f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			GLog.w(Messages.get(Rimecrawler.class, "rumble"));
		}

		private static void close(){
			Tunnel tunnel = (Tunnel) Dungeon.level.blobs.get(Tunnel.class);
			if (tunnel != null){
				Dungeon.level.blobs.remove(Tunnel.class);
				Actor.remove(tunnel);
			}
		}

		//anything stepping onto spikes
		public static void walkedOn( Char ch ){
			Tunnel tunnel = (Tunnel) Dungeon.level.blobs.get(Tunnel.class);
			if (tunnel == null) return;
			for (Patch patch : tunnel.patches){
				if (patch.covers(ch.pos)) patch.prick(ch);
			}
		}

		//called once by the game scene, and again after a load
		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			GameScene.floorEffect( new RimecrawlerSprite.Floor( this ) );
		}

		@Override
		public boolean act() {
			spend(TICK);

			for (Patch patch : patches.toArray(new Patch[0])){
				pricks(patch);
				if (--patch.left <= 0) patches.remove(patch);
			}

			if (boss != null){
				if (shook != -1){
					//a new patch on the same spot takes the old ones place
					for (Patch patch : patches.toArray(new Patch[0])){
						if (patch.pos == shook) patches.remove(patch);
					}
					Patch patch = new Patch();
					patch.pos = shook;
					patches.add(patch);
					shook = -1;
					pricks(patch);
				}
				if (emerge != -1){
					if (--emergeIn <= 0) surface();
				//it waits below while the hero couldn't walk away
				} else if (!stunned(Dungeon.hero)){
					if (rest > 0){
						PixelScene.shake(1, 0.4f);
						if (Dungeon.hero.invisible <= 0) seen = Dungeon.hero.pos;
						if (--rest == 0 && !mark()) rest = 1;
					} else {
						dig();
					}
				}
			}

			if (boss == null && patches.isEmpty()) close();
			return true;
		}

		private void pricks( Patch patch ){
			for (int tile : MobPart.square(patch.pos)){
				Char ch = Actor.findChar(tile);
				if (ch != null && patch.covers(tile)) patch.prick(ch);
			}
		}

		//2 tiles at the hero, under anything
		private void dig(){
			Char hero = Dungeon.hero;
			if (hero.invisible <= 0) seen = hero.pos;
			turns++;

			int w = Dungeon.level.width();
			for (int i = 0; i < 2 && MobPart.gap(MobPart.square(at), seen) > 0; i++){
				int next = at + (int)Math.signum(seen % w - at % w) + w*(int)Math.signum(seen / w - at / w);
				//its bottom left and top right corners
				if (!Dungeon.level.insideMap(next) || !Dungeon.level.insideMap(next + 1 - w)) break;
				at = next;
			}

			if (((turns >= 3 && MobPart.gap(MobPart.square(at), seen) <= 2) || turns >= 6) && mark()) return;

			shook = at;
			for (int tile : MobPart.square(at)){
				if (!Dungeon.level.solid[tile]) GameScene.targetedCell(tile, TICK);
			}
		}

		//whether it could come up there
		private boolean open( int anchor ){
			for (int tile : MobPart.square(anchor)){
				if (!Dungeon.level.insideMap(tile) || !Dungeon.level.passable[tile] || tile == Dungeon.level.exit()
						|| Char.hasProp(Actor.findChar(tile), Property.IMMOVABLE)){
					return false;
				}
			}
			int from = Dungeon.hero.pos;
			if (MobPart.gap(MobPart.square(anchor), from) == 0) from = boss.spotOff(Dungeon.hero, anchor);
			return from != -1 && !boss.seals(from, MobPart.square(anchor));
		}

		//a spot over where it saw the hero, or the nearest there is. -1 for none
		private int spot(){
			ArrayList<Integer> best = new ArrayList<>();
			int bestGap = Integer.MAX_VALUE;
			float bestDist = 0;
			for (int i = 0; i < Dungeon.level.length(); i++){
				int[] square = MobPart.square(i);
				if (!Dungeon.level.insideMap(i)) continue;
				int gap = MobPart.gap(square, seen);
				float dist = gap == 0 ? 0 : Dungeon.level.trueDistance(i, seen);
				if (gap > bestGap || (gap == bestGap && dist > bestDist) || !open(i)) continue;
				//never somewhere the hero couldn't get off
				if (MobPart.gap(square, Dungeon.hero.pos) == 0 && boss.warning(Dungeon.hero, i, 0) == 0) continue;
				if (gap < bestGap || dist < bestDist){
					best.clear();
					bestGap = gap;
					bestDist = dist;
				}
				best.add(i);
			}
			return best.isEmpty() ? -1 : Random.element(best);
		}

		//picks where to come up and says so
		private boolean mark(){
			int anchor = spot();
			if (anchor == -1) return false;

			emerge = anchor;
			emergeIn = (int)Math.max(1, boss.warning(Dungeon.hero, anchor, 0));
			for (int tile : MobPart.square(anchor)){
				GameScene.targetedCell(tile, emergeIn);
			}
			GLog.w(Messages.get(Rimecrawler.class, "emerge"));
			Dungeon.hero.interrupt();
			return true;
		}

		private void surface(){
			int marked = emerge;
			int anchor = marked;
			//something got there first, or the hero walked into a corner
			if (!open(anchor)){
				anchor = spot();
				if (anchor == -1){
					emergeIn = 1;
					return;
				}
			}
			emerge = -1;

			ArrayList<Char> victims = new ArrayList<>();
			for (int tile : MobPart.square(anchor)){
				Char ch = MobPart.body(Actor.findChar(tile));
				if (ch != null && !victims.contains(ch) && MobPart.gap(MobPart.square(marked), tile) == 0){
					victims.add(ch);
				}
			}
			Rimecrawler up = boss;
			up.clearOut(anchor);
			up.comeUp(anchor);
			boss = null;

			for (Char ch : victims){
				//can't be dodged once you're over it
				int dmg = Math.max(0, Random.NormalIntRange(26, 38) - ch.drRoll());
				ch.damage(dmg + Bifrost.burst(ch, dmg), up);
				caught(ch);
				if (ch.isAlive()){
					Bifrost.add(ch, 25);
				} else if (ch == Dungeon.hero){
					Dungeon.fail(up);
					GLog.n(Messages.get(Rimecrawler.class, "emerge_kill"));
				}
				//thorns and the like can finish it off
				if (!up.isAlive()) return;
			}

			//and then it goes for whoever it froze
			Char prey = null;
			for (Char ch : victims){
				if (!ch.isAlive()) continue;
				Frost.freeze(ch, 2f);
				if (ch.buff(Frost.class) != null && (prey == null || ch == Dungeon.hero)) prey = ch;
			}
			if (prey != null){
				up.aggro(prey);
				up.enemySeen = true;
			}
			up.notice();
			PixelScene.shake(4, 0.7f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		}

		private static final String BOSS = "boss";
		private static final String AT = "at";
		private static final String SEEN = "seen";
		private static final String TURNS = "turns";
		private static final String REST = "rest";
		private static final String SHOOK = "shook";
		private static final String EMERGE = "emerge";
		private static final String EMERGE_IN = "emerge_in";
		private static final String PATCHES = "patches";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			//half way under or out its on the floor too, and that one is saved
			if (boss != null && !Dungeon.level.mobs.contains(boss)) bundle.put(BOSS, boss);
			bundle.put(AT, at);
			bundle.put(SEEN, seen);
			bundle.put(TURNS, turns);
			bundle.put(REST, rest);
			bundle.put(SHOOK, shook);
			bundle.put(EMERGE, emerge);
			bundle.put(EMERGE_IN, emergeIn);
			bundle.put(PATCHES, patches);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			if (bundle.contains(BOSS)) boss = (Rimecrawler) bundle.get(BOSS);
			at = bundle.getInt(AT);
			seen = bundle.getInt(SEEN);
			turns = bundle.getInt(TURNS);
			rest = bundle.getInt(REST);
			shook = bundle.getInt(SHOOK);
			emerge = bundle.getInt(EMERGE);
			emergeIn = bundle.getInt(EMERGE_IN);
			for (Bundlable patch : bundle.getCollection(PATCHES)) patches.add((Patch) patch);
		}
	}

}
