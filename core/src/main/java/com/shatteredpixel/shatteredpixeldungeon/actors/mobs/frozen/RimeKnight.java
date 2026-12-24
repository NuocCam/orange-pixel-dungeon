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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BigMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Rimesteel;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimeKnightSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//the frozen deep's boss, a 2x2 knight who comes out of the city gate
public class RimeKnight extends BigMob {

	{
		spriteClass = RimeKnightSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 300 : 240;
		EXP = 30;
		defenseSkill = 10;

		HUNTING = new Hunting();

		properties.add(Property.BOSS);
		properties.add(Property.ICY);
		immunities.add(Sleep.class);
		immunities.add(Vertigo.class);
	}

	//still standing in the gateway
	public boolean entering = false;
	//what he has marked out and is about to do, 0 for nothing
	private int move = 0;
	//the way he's doing it, as an offset
	private int dir = 1;
	private int[] cells = new int[0];
	private int dazed = 0;
	//turns until he can use each again
	private int crystalWait = 5;
	private int chargeWait = 8;
	private int stabWait = 6;
	private int sweepWait = 2;
	private int skillWait = 0;
	//steps spent lining up the next charge
	private int aligned = 0;
	//turns until the armor grows back, -1 while there's nothing to grow
	private int mendIn = -1;
	//fire takes twice as much off the armor
	private boolean burnt = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 18, 26 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	public int move(){
		return move;
	}

	public int dir(){
		return dir;
	}

	public int dazed(){
		return dazed;
	}

	private int armorMax(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 50 : 40;
	}

	//0 whole, 1 cracked, 2 nearly gone, -1 none
	public int armorLeft(){
		IceArmor armor = buff(IceArmor.class);
		if (armor == null || armor.shielding() <= 0) return -1;
		if (armor.shielding()*3 > armorMax()*2) return 0;
		if (armor.shielding()*3 > armorMax()) return 1;
		return 2;
	}

	private void wear(){
		Buff.affect(this, IceArmor.class).setShield(armorMax());
		mendIn = -1;
	}

	private boolean hurtBadly(){
		return HP*2 < HT;
	}

	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		return dazed > 0 || super.surprisedBy(enemy, attacking);
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return entering || super.isInvulnerable(effect);
	}

	//*** turns ***

	//frostmane is dead, the gate opens
	public static void arrive(){
		if (!(Dungeon.level instanceof FrozenBossLevel)) return;

		RimeKnight knight = new RimeKnight();
		knight.entering = true;
		knight.state = knight.HUNTING;
		knight.pos = ((FrozenBossLevel) Dungeon.level).gateway();
		knight.wear();
		GameScene.add(knight, 1);
		((FrozenBossLevel) Dungeon.level).gateUp = true;

		PixelScene.shake(3, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		GLog.w(Messages.get(RimeKnight.class, "gate"));
	}

	@Override
	protected boolean act() {
		if (entering){
			if (paralysed > 0){
				move = 0;
				if (sprite != null) sprite.idle();
				return super.act();
			}
			return move == 0 ? ready() : charge();
		}

		if (crystalWait > 0) crystalWait--;
		if (chargeWait > 0) chargeWait--;
		if (stabWait > 0) stabWait--;
		if (sweepWait > 0) sweepWait--;
		if (skillWait > 0) skillWait--;
		if (mendIn > 0) mendIn--;

		if (move != 0){
			if (paralysed > 0 || (rooted && move == RimeKnightSprite.CHARGE)){
				move = 0;
				if (sprite != null) sprite.idle();
			} else {
				return strike();
			}
		}

		if (paralysed > 0) return super.act();

		if (dazed > 0){
			if (--dazed > 0){
				spend(TICK);
				return true;
			}
			if (sprite instanceof RimeKnightSprite) ((RimeKnightSprite) sprite).recover();
		}

		if (mendIn == 0){
			wear();
			GLog.w(Messages.get(this, "armor"));
			spend(TICK);
			return true;
		}

		return super.act();
	}

	//in the gateway, picks a side of it and lowers his shield
	private boolean ready(){
		if (stunned(Dungeon.hero)){
			spend(TICK);
			return true;
		}

		int gate = ((FrozenBossLevel) Dungeon.level).gateway();
		//the side nearer the hero, either if they're in the middle
		int x = Dungeon.hero.pos % Dungeon.level.width();
		int middle = gate % Dungeon.level.width() + 1;
		pos = gate;
		if (x > middle || (x == middle && Random.Int(2) == 0)) pos++;
		fillOut(Dungeon.level);
		if (sprite != null) sprite.place(pos);

		dir = Dungeon.level.width();
		ArrayList<Integer> lane = lane(dir);
		float turns = warning(Dungeon.hero, lane, true);
		if (turns == 0 || turns > 3) turns = 3;
		mark(RimeKnightSprite.CHARGE, lane, turns);
		chargeWait = 14;
		return true;
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (skillWait <= 0 && enemyInFOV && !isCharmedBy(enemy) && !stunned(Dungeon.hero) && !stunned(enemy)){
				enemySeen = true;
				target = enemy.pos;
				int w = Dungeon.level.width();
				int[] ways = new int[]{ 1, -1, w, -w };

				if (crystalWait <= 0){
					ArrayList<Integer> spots = spots();
					if (!spots.isEmpty()) return raise(spots);
				}
				if (chargeWait <= 0 && !rooted){
					for (int way : ways){
						ArrayList<Integer> lane = lane(way);
						//2 steps or more
						if (lane.size() >= 4 && lane.contains(enemy.pos) && use(RimeKnightSprite.CHARGE, way, lane)){
							chargeWait = hurtBadly() ? 10 : 14;
							aligned = 0;
							return true;
						}
					}
				}
				if (stabWait <= 0 && gap(pos, enemy.pos) <= 3){
					int way = enemy.pos % w > pos % w ? 1 : -1;
					if (use(RimeKnightSprite.STAB, way, star())){
						stabWait = hurtBadly() ? 7 : 10;
						return true;
					}
				}
				if (sweepWait <= 0){
					for (int way : ways){
						ArrayList<Integer> area = area(way);
						if (area.contains(enemy.pos) && use(RimeKnightSprite.SWEEP, way, area)){
							sweepWait = hurtBadly() ? 4 : 5;
							return true;
						}
					}
				}
			}
			//with the charge ready he gets them into a lane first, rather than walking straight up.
			//only for a few steps, or he could go back and forth round a pillar forever
			if (chargeWait <= 0 && aligned < 3 && enemyInFOV && !rooted && !isCharmedBy(enemy) && gap(pos, enemy.pos) >= 2){
				int best = pos;
				for (int ofs : PathFinder.NEIGHBOURS8){
					int step = pos + ofs;
					if (aside(step, enemy.pos) < aside(best, enemy.pos) && fits(step)) best = step;
				}
				if (best != pos){
					aligned++;
					enemySeen = true;
					target = enemy.pos;
					int from = pos;
					move(best);
					spend(moveTime(1));
					return moveSprite(from, pos);
				}
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	//how many steps sideways until a cell is in one of the lanes from there
	private int aside( int anchor, int cell ){
		int w = Dungeon.level.width();
		int x = cell % w - anchor % w;
		int y = anchor / w - cell / w;
		return Math.min( Math.max(0, Math.max(-x, x - 1)), Math.max(0, Math.max(-y, y - 1)) );
	}

	//*** marks ***

	//starts it, if the one in the way can be given the time to get clear
	private boolean use( int skill, int way, ArrayList<Integer> marked ){
		Char who = Dungeon.hero;
		if (!marked.contains(who.pos) && enemy != null && enemy.isAlive()) who = enemy;
		float turns = warning(who, marked, true);
		if (marked.isEmpty() || turns == 0 || turns > 3) return false;

		dir = way;
		mark(skill, marked, turns);
		return true;
	}

	private void mark( int skill, ArrayList<Integer> marked, float turns ){
		move = skill;
		cells = new int[marked.size()];
		for (int i = 0; i < cells.length; i++){
			cells[i] = marked.get(i);
			GameScene.targetedCell(cells[i], turns);
		}
		//the warning is exact, so nothing gets to stretch or shorten it
		spendConstant(turns);

		if (sprite instanceof RimeKnightSprite){
			((RimeKnightSprite) sprite).ready(skill, dir);
		}
		if (skill == RimeKnightSprite.CHARGE)     GLog.w(Messages.get(this, "charge"));
		else if (skill == RimeKnightSprite.SWEEP) GLog.w(Messages.get(this, "sweep"));
		else if (skill == RimeKnightSprite.STAB)  GLog.w(Messages.get(this, "stab"));
		Dungeon.hero.interrupt();
	}

	private static boolean open( int cell ){
		return Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell];
	}

	//the 2 tiles he'd newly cover, k steps that way
	private int[] front( int way, int k ){
		int w = Dungeon.level.width();
		int a, b;
		if (way == 1){
			a = pos + 1;
			b = pos + 1 - w;
		} else if (way == -1){
			a = pos;
			b = pos - w;
		} else if (way == w){
			a = pos;
			b = pos + 1;
		} else {
			a = pos - w;
			b = pos - w + 1;
		}
		return new int[]{ a + way*k, b + way*k };
	}

	//everything in front of him up to a wall or pillar
	private ArrayList<Integer> lane( int way ){
		ArrayList<Integer> found = new ArrayList<>();
		for (int k = 1; open(front(way, k)[0]) && open(front(way, k)[1]); k++){
			for (int cell : front(way, k)) found.add(cell);
		}
		return found;
	}

	//2 deep and 4 wide
	private ArrayList<Integer> area( int way ){
		ArrayList<Integer> found = new ArrayList<>();
		for (int k = 1; k <= 2; k++){
			int[] two = front(way, k);
			int side = two[1] - two[0];
			for (int cell : new int[]{ two[0] - side, two[0], two[1], two[1] + side }){
				if (open(cell)) found.add(cell);
			}
		}
		return found;
	}

	//2 wide and 3 long off each of his sides, and 3 out from each corner
	private ArrayList<Integer> star(){
		int w = Dungeon.level.width();
		ArrayList<Integer> found = new ArrayList<>();
		for (int way : new int[]{ 1, -1, w, -w }){
			for (int line = 0; line < 2; line++){
				for (int k = 1; k <= 3 && open(front(way, k)[line]); k++){
					found.add(front(way, k)[line]);
				}
			}
		}
		int[] corners = tiles(pos);
		int[] out = new int[]{ w - 1, w + 1, -w - 1, -w + 1 };
		for (int i = 0; i < 4; i++){
			for (int k = 1; k <= 3 && open(corners[i] + k*out[i]); k++){
				found.add(corners[i] + k*out[i]);
			}
		}
		return found;
	}

	//*** strikes ***

	//whether there's anything to watch
	private boolean watched( int[] marked ){
		if (!(sprite instanceof RimeKnightSprite)) return false;
		if (inSight(Dungeon.level.heroFOV)) return true;
		for (int cell : marked){
			if (Dungeon.level.heroFOV[cell]) return true;
		}
		return false;
	}

	private boolean strike(){
		if (move == RimeKnightSprite.CHARGE) return charge();

		if (!watched(cells)){
			land();
			return true;
		}
		Callback hit = new Callback() {
			@Override
			public void call() {
				boolean ice = move != RimeKnightSprite.SWEEP;
				land();
				if (ice && stunned(Dungeon.hero)){
					//a frozen turn goes by in no time, so they get to see it
					((RimeKnightSprite) sprite).hold(new Callback() {
						@Override
						public void call() {
							next();
						}
					});
				} else {
					next();
				}
			}
		};
		sprite.visible = true;
		if (move == RimeKnightSprite.SWEEP) ((RimeKnightSprite) sprite).sweep(dir, hit);
		else                                ((RimeKnightSprite) sprite).stab(cells, hit);
		return false;
	}

	//the sweep and the stab come down
	private void land(){
		int skill = move;
		move = 0;

		ArrayList<Char> found = new ArrayList<>();
		for (int cell : cells){
			Char ch = MobPart.body(Actor.findChar(cell));
			if (ch != null && ch != this && !(ch instanceof RimeCrystal) && !found.contains(ch)) found.add(ch);
		}
		for (Char ch : found){
			if (skill == RimeKnightSprite.SWEEP) wound(ch, 35, 45, 20, "sweep_kill");
			else {
				wound(ch, 30, 40, 25, "stab_kill");
				//long enough for a free hit on whoever is next to him, from further off they're out as he gets there
				if (ch.isAlive()) Frost.freeze(ch, 1);
				if (stunned(ch) && sprite instanceof RimeKnightSprite) ((RimeKnightSprite) sprite).encase(ch);
			}
		}

		skillWait = 2;
		//the sword sticks for another turn if he hit nobody
		spend(skill == RimeKnightSprite.STAB && found.isEmpty() ? 2*TICK : TICK);
	}

	private void wound( Char ch, int min, int max, int frost, String kill ){
		int dmg = Math.max(0, Random.NormalIntRange(min, max) - ch.drRoll());
		ch.damage(dmg + Bifrost.burst(ch, dmg), this);
		caught(ch);
		if (ch.isAlive()){
			Bifrost.add(ch, frost);
		} else if (ch == Dungeon.hero){
			Dungeon.fail(this);
			GLog.n(Messages.get(this, kill));
		}
		if (ch == Dungeon.hero) Dungeon.hero.interrupt();
	}

	//*** charge ***

	private boolean charge(){
		final ArrayList<Char> found = new ArrayList<>();
		int steps = 0;
		for (int k = 1; open(front(dir, k)[0]) && open(front(dir, k)[1]); k++){
			for (int cell : front(dir, k)){
				Char ch = MobPart.body(Actor.findChar(cell));
				if (ch != null && ch != this && !found.contains(ch)) found.add(ch);
			}
			//he stops at whoever he hits, but never inside the gate
			if (!found.isEmpty() && (!entering || k >= 2)) break;
			steps = k;
		}
		if (entering){
			steps = Math.max(2, steps);
			//on past a dragon or the like, which can't be moved and mustn't be trampled
			while (holds(pos + dir*steps) && open(front(dir, steps+1)[0]) && open(front(dir, steps+1)[1])) steps++;
		}

		final int from = pos;
		final int to = pos + dir*steps;
		boolean crystal = false;
		for (Char ch : found) crystal |= ch instanceof RimeCrystal;
		final boolean daze = !entering && (crystal || found.isEmpty());

		if (entering){
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.play(Assets.Music.FROZEN_BOSS_KNIGHT, true);
				}
			});
		}

		spend(TICK);
		if (!watched(cells)){
			crash(to, found, daze);
			return true;
		}
		sprite.visible = true;
		((RimeKnightSprite) sprite).charge(from, to, dir, daze, new Callback() {
			@Override
			public void call() {
				crash(to, found, daze);
				next();
			}
		});
		return false;
	}

	private static boolean trampled( Char ch ){
		return ch instanceof WandOfWarding.Ward || ch instanceof WandOfRegrowth.Lotus;
	}

	//something is on that spot which he can neither shove off nor trample
	private boolean holds( int anchor ){
		for (int tile : tiles(anchor)){
			Char ch = Actor.findChar(tile);
			if (ch != null && !mine(ch) && !trampled(ch) && Char.hasProp(ch, Property.IMMOVABLE)) return true;
		}
		return false;
	}

	private void crash( int to, ArrayList<Char> found, boolean daze ){
		move = 0;
		skillWait = 2;

		boolean wall = found.isEmpty();
		for (Char ch : found){
			if (ch instanceof RimeCrystal) ((RimeCrystal) ch).shatter();
		}

		//before he fills the spot, or findChar finds his own parts there
		if (entering){
			clearOut(to);
			//wards get trampled
			for (int tile : tiles(to)){
				Char ch = Actor.findChar(tile);
				if (trampled(ch)) ch.die(this);
			}
		}
		pos = to;
		fillOut(Dungeon.level);
		if (sprite != null) sprite.place(pos);

		for (Char ch : found){
			if (ch instanceof RimeCrystal) continue;
			wound(ch, 28, 42, 30, "knockback_kill");
			//on down the lane, whoever is under him coming through the gate is moved below
			if (ch.isAlive() && gap(pos, ch.pos) > 0){
				int aim = ch.pos;
				for (int i = 0; i < 8 && Dungeon.level.insideMap(aim + dir); i++) aim += dir;
				WandOfBlastWave.throwChar(ch, new Ballistica(ch.pos, aim, Ballistica.MAGIC_BOLT), 4, false, true, this, false);
			}
		}

		Dungeon.level.occupyCell(this);

		if (daze){
			//2 whole turns of it
			dazed = 3;
			GLog.p(Messages.get(this, "dazed"));
			if (wall && !stunned(Dungeon.hero)) IcicleFall.shake(this, Dungeon.hero);
		}

		if (entering){
			entering = false;
			((FrozenBossLevel) Dungeon.level).gateUp = false;
			PixelScene.shake(4, 0.5f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			GLog.w(Messages.get(this, "slam"));
			enemySeen = true;
			target = Dungeon.hero.pos;
			notice();
		}
	}

	//*** crystals ***

	//tiles the hero can walk to, counting no further than 20
	private static int reach( boolean[] blocked ){
		boolean[] seen = new boolean[Dungeon.level.length()];
		ArrayList<Integer> queue = new ArrayList<>();
		queue.add(Dungeon.hero.pos);
		seen[Dungeon.hero.pos] = true;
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

	//where the next lot would come up
	private ArrayList<Integer> spots(){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			boolean clear = true;
			for (int tile : MobPart.square(cell)){
				clear &= Dungeon.level.insideMap(tile) && Dungeon.level.passable[tile] && tile != Dungeon.level.exit()
						&& Dungeon.level.heaps.get(tile) == null && Dungeon.level.plants.get(tile) == null
						&& Dungeon.level.traps.get(tile) == null
						&& (!(Dungeon.level instanceof FrozenBossLevel) || ((FrozenBossLevel) Dungeon.level).crystalGround(tile));
			}
			if (!clear) continue;
			for (Char ch : Actor.chars()){
				clear &= MobPart.gap(MobPart.square(cell), ch.pos) >= 2;
			}
			if (clear) cells.add(cell);
		}
		Random.shuffle(cells);

		boolean[] blocked = new boolean[Dungeon.level.length()];
		for (Char ch : Actor.chars()){
			if (mine(ch) || MobPart.body(ch) instanceof RimeCrystal) blocked[ch.pos] = true;
		}
		//fine if the hero was that shut in already
		boolean roomy = reach(blocked) >= 20;

		int count = hurtBadly() ? 3 : 2;
		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) count++;

		ArrayList<Integer> found = new ArrayList<>();
		for (int i = 0; i < cells.size() && found.size() < count; i++){
			int cell = cells.get(i);
			boolean near = false;
			for (int other : found){
				for (int tile : MobPart.square(other)) near |= MobPart.gap(MobPart.square(cell), tile) < 2;
			}
			if (near) continue;

			boolean[] filled = blocked.clone();
			for (int tile : MobPart.square(cell)) filled[tile] = true;
			if (roomy && reach(filled) < 20) continue;

			blocked = filled;
			found.add(cell);
		}
		return found;
	}

	private boolean raise( final ArrayList<Integer> spots ){
		crystalWait = hurtBadly() ? 10 : 16;
		skillWait = 2;
		GLog.w(Messages.get(this, "crystals"));
		Dungeon.hero.interrupt();
		spend(TICK);

		if (!watched(new int[0])){
			for (int cell : spots) RimeCrystal.grow(cell);
			return true;
		}
		sprite.visible = true;
		((RimeKnightSprite) sprite).stab(new int[0], new Callback() {
			@Override
			public void call() {
				for (int cell : spots) RimeCrystal.grow(cell);
				next();
			}
		});
		return false;
	}

	//*** boss bits ***

	@Override
	public void notice() {
		//nothing starts until the gate has shut behind him
		if (entering) return;
		if (sprite != null) super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).yell(Messages.get(ch, "seen_rime_knight_" + Random.IntRange(1, 3)));
					Sample.INSTANCE.play(Assets.Sounds.GHOST);
				}
			}
		}
	}

	@Override
	public void hurt( int tile, int dmg, Object src ) {
		if (!entering && !BossHealthBar.isAssigned()){
			notice();
		}

		//his armor counts for half, it grows back
		float before = HP + shielding()/2f;
		burnt = src instanceof Burning || src instanceof WandOfFireblast
				|| src instanceof Firebomb || src instanceof Blazing;
		super.hurt(tile, dmg, src);
		burnt = false;

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		float lost = before - (HP + shielding()/2f);
		if (lock != null && lost > 0 && !isImmune(src.getClass())){
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(lost/2f);
			else                                                    lock.addTime(lost);
		}
	}

	@Override
	public void die( Object cause ) {
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof RimeCrystal) ((RimeCrystal) mob).shatter();
		}

		super.die( cause );

		//2-4 rimesteel off his armor, round him
		ArrayList<Integer> spots = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS9){
			if (Dungeon.level.passable[pos + ofs] && !Dungeon.level.pit[pos + ofs]) spots.add(pos + ofs);
		}
		if (spots.isEmpty()) spots.add(pos);
		int shards = Random.chances(new float[]{0, 0, 6, 3, 1});
		for (int i = 0; i < shards; i++){
			Heap heap = Dungeon.level.drop( new Rimesteel(), Random.element(spots) );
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

		yell( Messages.get(this, "defeated") );
	}

	private static final String ENTERING = "entering";
	private static final String MOVE = "move";
	private static final String DIR = "dir";
	private static final String CELLS = "cells";
	private static final String DAZED = "dazed";
	private static final String CRYSTAL_WAIT = "crystal_wait";
	private static final String CHARGE_WAIT = "charge_wait";
	private static final String STAB_WAIT = "stab_wait";
	private static final String SWEEP_WAIT = "sweep_wait";
	private static final String SKILL_WAIT = "skill_wait";
	private static final String MEND_IN = "mend_in";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ENTERING, entering );
		bundle.put( MOVE, move );
		bundle.put( DIR, dir );
		bundle.put( CELLS, cells );
		bundle.put( DAZED, dazed );
		bundle.put( CRYSTAL_WAIT, crystalWait );
		bundle.put( CHARGE_WAIT, chargeWait );
		bundle.put( STAB_WAIT, stabWait );
		bundle.put( SWEEP_WAIT, sweepWait );
		bundle.put( SKILL_WAIT, skillWait );
		bundle.put( MEND_IN, mendIn );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		entering = bundle.getBoolean( ENTERING );
		move = bundle.getInt( MOVE );
		dir = bundle.getInt( DIR );
		cells = bundle.getIntArray( CELLS );
		dazed = bundle.getInt( DAZED );
		crystalWait = bundle.getInt( CRYSTAL_WAIT );
		chargeWait = bundle.getInt( CHARGE_WAIT );
		stabWait = bundle.getInt( STAB_WAIT );
		sweepWait = bundle.getInt( SWEEP_WAIT );
		skillWait = bundle.getInt( SKILL_WAIT );
		mendIn = bundle.getInt( MEND_IN );
		if (!entering) BossHealthBar.assignBoss( this );
	}

	//40 of ice over him which doesn't wear off by itself
	public static class IceArmor extends ShieldBuff {

		@Override
		public int absorbDamage( int dmg ) {
			if (!((RimeKnight) target).burnt) return super.absorbDamage(dmg);

			int taken = Math.min(dmg, (shielding()+1)/2);
			super.absorbDamage(Math.min(shielding(), 2*taken));
			return dmg - taken;
		}

		@Override
		public void detach() {
			((RimeKnight) target).mendIn = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 20 : 25;
			super.detach();
		}
	}

}
