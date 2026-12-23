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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Speed;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BigMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DeepWater;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FrostmaneSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnowballSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//the frozen deep's miniboss, a 2x2 ape which bowls snowballs and leaps
public class Frostmane extends BigMob {

	{
		spriteClass = FrostmaneSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 150 : 120;
		EXP = 25;
		defenseSkill = 12;

		HUNTING = new Hunting();

		properties.add(Property.BOSS);
		properties.add(Property.ICY);
		immunities.add(Sleep.class);
	}

	//turns until it can use each again, and until a leap may follow a snowball which hit
	private int ballWait = 6;
	private int leapWait = 8;
	private int noLeap = 0;
	private int shoveWait = 0;
	//where it's about to come down, -1 when not leaping
	private int leapPos = -1;
	//something crashed, the roof shakes next turn
	private boolean shake = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 24;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	public boolean leaping(){
		return leapPos != -1;
	}

	@Override
	protected boolean act() {
		if (ballWait > 0) ballWait--;
		if (leapWait > 0) leapWait--;
		if (noLeap > 0) noLeap--;
		if (shoveWait > 0) shoveWait--;

		if (leapPos != -1){
			if (paralysed > 0 || rooted){
				leapPos = -1;
				if (sprite != null) sprite.idle();
			} else {
				return leap();
			}
		}

		if (paralysed > 0) return super.act();

		//it only ever does one thing a turn
		if (shake && !stunned(Dungeon.hero)){
			shake = false;
			IcicleFall.shake(this, Dungeon.hero);
			spend(TICK);
			return true;
		}

		SnowRoll roll = buff(SnowRoll.class);
		if (roll != null && roll.index == 0){
			if (sprite instanceof FrostmaneSprite) ((FrostmaneSprite) sprite).toss(roll.path[1]);
			spend(TICK);
			return true;
		}

		return super.act();
	}

	private static boolean stunned( Char ch ){
		Paralysis paralysis = ch.buff(Paralysis.class);
		Frost frost = ch.buff(Frost.class);
		return (paralysis != null && paralysis.cooldown() > 0) || (frost != null && frost.cooldown() > 0);
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && !isCharmedBy(enemy) && !shake && !stunned(enemy)
					&& Frostmane.this.buff(SnowRoll.class) == null && Frostmane.this.buff(IcicleFall.class) == null){
				enemySeen = true;
				int away = gap(pos, enemy.pos);
				if (leapWait <= 0 && noLeap <= 0 && !rooted && away >= 4 && crouch(enemy)) return true;
				if (ballWait <= 0 && away >= 2 && away <= 9 && lift(enemy)) return true;
				if (shoveWait <= 0 && away == 1 && (ballWait <= 0 || (leapWait <= 0 && noLeap <= 0))
						&& shove(enemy)) return true;
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	//*** snowball ***

	//starts one if there's a straight way for it to roll into the enemy
	private boolean lift( Char enemy ){
		int w = Dungeon.level.width();
		for (int aim : new int[]{ enemy.pos, enemy.pos - 1, enemy.pos + w, enemy.pos + w - 1 }){
			if (aim == pos) continue;

			//the line it rolls along, up to the wall. whoever is in the way now may move
			ArrayList<Integer> line = new ArrayList<>();
			line.add(pos);
			ArrayList<Integer> cells = new Ballistica(pos, aim, Ballistica.WONT_STOP).path;
			for (int i = 1; i < cells.size(); i++){
				line.add(cells.get(i));
				if (wall(cells.get(i))) break;
			}

			//where it would burst if nobody moved
			int first = 1;
			while (first < line.size()-1 && !blocked(line.get(first))) first++;
			if (line.size() < 2) continue;

			for (int tile : tiles(line.get(first))){
				if (MobPart.body(Actor.findChar(tile)) != MobPart.body(enemy)) continue;

				int[] path = new int[line.size()];
				for (int i = 0; i < path.length; i++) path[i] = line.get(i);
				Buff.affect(this, SnowRoll.class).start(path);
				ballWait = 6;
				spend(TICK);
				if (sprite instanceof FrostmaneSprite) ((FrostmaneSprite) sprite).lift(path[1]);
				GLog.w(Messages.get(this, "snowball"));
				Dungeon.hero.interrupt();
				return true;
			}
		}
		return false;
	}

	private boolean wall( int anchor ){
		for (int tile : tiles(anchor)){
			if (!Dungeon.level.insideMap(tile) || Dungeon.level.solid[tile]) return true;
		}
		return false;
	}

	//true if the ball would run into something there
	private boolean blocked( int anchor ){
		if (wall(anchor)) return true;
		for (int tile : tiles(anchor)){
			Char ch = Actor.findChar(tile);
			if (ch != null && !mine(ch)) return true;
		}
		return false;
	}

	//everyone within a tile of 2x2 tiles and of the ones which were marked, besides itself
	private ArrayList<Char> around( int anchor, int marked ){
		ArrayList<Char> found = new ArrayList<>();
		for (int tile : tiles(anchor)){
			for (int ofs : PathFinder.NEIGHBOURS9){
				Char ch = MobPart.body(Actor.findChar(tile + ofs));
				if (ch != null && ch != this && !found.contains(ch) && gap(marked, tile + ofs) <= 1){
					found.add(ch);
				}
			}
		}
		return found;
	}

	private void burst( int anchor ){
		int w = Dungeon.level.width();
		for (Char ch : around(anchor, anchor)){
			Bifrost.add(ch, 12);
			Buff.prolong(ch, Chill.class, 3f);

			//straight away from the middle of the ball, which is where its four tiles meet
			int x = ch.pos % w;
			int y = ch.pos / w;
			int aimX = (int)GameMath.gate(0, x + 2*x - (2*(anchor % w) + 1), w-1);
			int aimY = (int)GameMath.gate(0, y + 2*y - (2*(anchor / w) - 1), Dungeon.level.height()-1);
			Ballistica away = new Ballistica(ch.pos, aimX + aimY*w, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(ch, away, 6, false, true, this, false);

			if (ch == Dungeon.hero){
				//or the chill would set up a leap
				noLeap = 4;
				Dungeon.hero.interrupt();
			}
		}
		shake = true;

		for (int tile : tiles(anchor)){
			if (Dungeon.level.heroFOV[tile]) CellEmitter.get(tile).burst(SnowParticle.FACTORY, 10);
		}
		PixelScene.shake(3, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
	}

	public static class SnowRoll extends Buff {

		//the tiles its bottom left corner rolls over, and how far along it is
		private int[] path;
		private int index = 0;

		private SnowballSprite ball;

		private void start( int[] path ){
			this.path = path;
			//held for a turn, then it rolls
			spend(TICK);
			mark();
			fx(true);
		}

		@Override
		public boolean act() {
			Frostmane boss = (Frostmane) target;
			//2 tiles a turn
			boolean burst = boss.blocked(path[index]);
			for (int i = 0; i < 2 && !burst && index+1 < path.length && !boss.blocked(path[index+1]); i++){
				index++;
			}
			//goes off the moment it touches something
			burst |= index+1 >= path.length || boss.blocked(path[index+1]);

			if (ball != null) ball.roll(path[index]);
			if (burst){
				if (ball != null) ball.burst();
				ball = null;
				detach();
				boss.burst(path[index]);
			} else {
				mark();
				spend(TICK);
			}
			return true;
		}

		private void mark(){
			for (int cell = 0; cell < Dungeon.level.length(); cell++){
				if (!Dungeon.level.solid[cell] && reaches(cell)) GameScene.targetedCell(cell, TICK);
			}
		}

		//the tiles it rolls over next, and a tile round any spot it would go off
		public boolean reaches( int cell ){
			Frostmane boss = (Frostmane) target;
			//it rolls 2 tiles, and goes off there if the 3rd is in the way
			for (int i = index; i <= index+3 && i < path.length && !boss.wall(path[i]); i++){
				boolean bursts = i <= index+2 && (i+1 >= path.length || boss.blocked(path[i+1]));
				if (MobPart.gap(MobPart.square(path[i]), cell) <= (bursts ? 1 : 0)) return true;
			}
			return false;
		}

		@Override
		public void fx( boolean on ) {
			if (on && ball == null && path != null && target.sprite != null && target.sprite.parent != null){
				ball = new SnowballSprite();
				target.sprite.parent.add(ball);
				if (index == 0) ball.hold(path[0]);
				else            ball.place(path[index]);
			} else if (!on && ball != null){
				ball.killAndErase();
				ball = null;
			}
		}

		private static final String PATH = "path";
		private static final String INDEX = "index";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(PATH, path);
			bundle.put(INDEX, index);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			path = bundle.getIntArray(PATH);
			index = bundle.getInt(INDEX);
		}
	}

	//*** leap ***

	//gets ready to come down on the enemy, if it can be given the time to get clear
	private boolean crouch( Char enemy ){
		//come down on it, or beside it if it can't be shoved out from under
		int away = Char.hasProp(enemy, Property.IMMOVABLE) ? 1 : 0;
		ArrayList<Integer> spots = new ArrayList<>();
		for (int anchor = 0; anchor < Dungeon.level.length(); anchor++){
			if (gap(anchor, enemy.pos) != away) continue;

			boolean clear = true;
			for (int tile : tiles(anchor)){
				Char ch = Dungeon.level.insideMap(tile) ? Actor.findChar(tile) : null;
				if (!Dungeon.level.insideMap(tile) || !Dungeon.level.passable[tile]
						|| (ch != null && ch != enemy && !mine(ch))){
					clear = false;
				}
			}
			if (clear && warning(enemy, anchor) > 0) spots.add(anchor);
		}
		if (spots.isEmpty()) return false;

		leapPos = Random.element(spots);
		float delay = warning(enemy, leapPos);
		leapWait = 8;
		//the warning is exact, so nothing gets to stretch or shorten it
		spendConstant(delay);

		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell] && gap(leapPos, cell) <= 1){
				GameScene.targetedCell(cell, delay);
			}
		}
		if (sprite instanceof FrostmaneSprite) ((FrostmaneSprite) sprite).crouch(leapPos);
		GLog.w(Messages.get(this, "leap"));
		Dungeon.hero.interrupt();
		return true;
	}

	//turns until it lands, just enough for the enemy to walk clear. 0 if it can't get out
	private float warning( Char enemy, int anchor ){
		int steps = stepsOut(enemy, anchor);
		if (steps == -1) return 0;

		//chill isn't counted, which is what makes it dangerous
		float time = 1f/enemy.speed();
		if (enemy.buff(Slow.class) != null) time *= 2;
		if (enemy.buff(Speed.class) != null) time /= 2;
		//what's left of its own turn, the first step is free after that
		float left = GameMath.gate(0, enemy.cooldown(), 3);
		return Math.max(1, (float)Math.ceil(left + (steps-1)*time - 0.01f));
	}

	//fewest steps which get someone out of the 4x4 around a landing, -1 if there's no way
	private int stepsOut( Char ch, int anchor ){
		if (ch.rooted) return -1;

		int[] steps = new int[Dungeon.level.length()];
		ArrayList<Integer> queue = new ArrayList<>();
		queue.add(ch.pos);
		for (int i = 0; i < queue.size(); i++){
			int from = queue.get(i);
			for (int ofs : PathFinder.NEIGHBOURS8){
				int step = from + ofs;
				if (!Dungeon.level.insideMap(step) || Actor.findChar(step) != null
						|| !(Dungeon.level.passable[step] || (ch.flying && Dungeon.level.avoid[step]))){
					continue;
				}
				int end = Dungeon.level.stepEnd(ch, from, step);
				if (end == ch.pos || steps[end] != 0) continue;
				steps[end] = steps[from] + 1;
				if (gap(anchor, end) > 1) return steps[end];
				queue.add(end);
			}
		}
		return -1;
	}

	private boolean leap(){
		final int from = pos;
		final int to = landing();
		spend(TICK);
		if (sprite != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])){
			sprite.visible = true;
			sprite.jump(from, to, new Callback() {
				@Override
				public void call() {
					land(to);
					next();
				}
			});
			return false;
		}
		land(to);
		return true;
	}

	//where it aimed, or the nearest room if something which can't be moved got there first
	private int landing(){
		boolean taken = false;
		for (int tile : tiles(leapPos)){
			Char ch = Actor.findChar(tile);
			if (!Dungeon.level.passable[tile] || (ch != null && !mine(ch) && Char.hasProp(ch, Property.IMMOVABLE))){
				taken = true;
			}
		}
		if (!taken) return leapPos;

		int best = pos;
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (fits(i) && Dungeon.level.trueDistance(i, leapPos) < Dungeon.level.trueDistance(best, leapPos)){
				best = i;
			}
		}
		return best;
	}

	private void land( int to ){
		//something in the way may have moved him, only what was marked gets hurt
		int aim = leapPos;
		leapPos = -1;

		for (Char ch : around(to, aim)){
			//can't be dodged once you're under it
			int dmg = Math.max(0, Random.NormalIntRange(20, 32) - ch.drRoll());
			ch.damage(dmg + Bifrost.burst(ch, dmg), this);
			if (ch.isAlive()){
				Paralysis.prolong(ch, Paralysis.class, 1f);
			} else if (ch == Dungeon.hero){
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "leap_kill"));
			}
		}

		//whoever is right under it gets out of the way
		for (int tile : tiles(to)){
			Char ch = Actor.findChar(tile);
			if (ch == null || mine(ch) || Char.hasProp(ch, Property.IMMOVABLE)) continue;

			PathFinder.buildDistanceMap(tile, Dungeon.level.passable);
			int best = -1;
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (PathFinder.distance[i] != Integer.MAX_VALUE && gap(to, i) > 0 && Actor.findChar(i) == null
						&& Dungeon.level.passable[i] && !DeepWater.blocks(ch, i)
						&& (best == -1 || PathFinder.distance[i] < PathFinder.distance[best])){
					best = i;
				}
			}
			if (best != -1){
				if (ch.sprite != null) Actor.add(new Pushing(ch, ch.pos, best));
				ch.pos = best;
				Dungeon.level.occupyCell(ch);
				if (ch == Dungeon.hero){
					Dungeon.observe();
					GameScene.updateFog();
				}
			}
		}

		pos = to;
		fillOut(Dungeon.level);
		if (sprite != null){
			sprite.place(pos);
			if (sprite instanceof FrostmaneSprite) ((FrostmaneSprite) sprite).landed();
		}
		Dungeon.level.occupyCell(this);
		shake = true;
		PixelScene.shake(4, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
	}

	//*** shove ***

	//knocks someone who's right next to him back out to where a ball or a leap can get them
	private boolean shove( Char enemy ){
		if (enemy.rooted || Char.hasProp(enemy, Property.IMMOVABLE)) return false;

		int w = Dungeon.level.width();
		int x = enemy.pos % w;
		int y = enemy.pos / w;
		//from the middle of his four tiles to the enemy, doubled to stay whole
		int awayX = 2*x - (2*(pos % w) + 1);
		int awayY = 2*y - (2*(pos / w) - 1);

		int free = 0;
		int end = -1;
		double straight = 0;
		for (int ofs : PathFinder.NEIGHBOURS8){
			int cell = enemy.pos;
			int room = 0;
			while (room < 4){
				int next = cell + ofs;
				if (!Dungeon.level.insideMap(next) || !Dungeon.level.passable[next] || Actor.findChar(next) != null
						|| DeepWater.blocks(enemy, next) || gap(pos, next) < gap(pos, cell)){
					break;
				}
				cell = next;
				room++;
			}
			if (room < 3 || gap(pos, cell) <= 1) continue;

			int dx = cell % w - x;
			int dy = cell / w - y;
			double aim = (dx*awayX + dy*awayY) / Math.sqrt(dx*dx + dy*dy);
			if (room > free || (room == free && aim > straight)){
				free = room;
				end = cell;
				straight = aim;
			}
		}
		if (end == -1) return false;

		if (sprite instanceof FrostmaneSprite) ((FrostmaneSprite) sprite).shove(enemy.pos);
		if (Dungeon.level.heroFOV[enemy.pos]) Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
		if (enemy == Dungeon.hero){
			Dungeon.hero.interrupt();
			GLog.w(Messages.get(this, "shove"));
		}
		Ballistica away = new Ballistica(enemy.pos, end, Ballistica.MAGIC_BOLT);
		WandOfBlastWave.throwChar(enemy, away, free, false, false, this, false);
		shoveWait = 8;
		spend(TICK);
		return true;
	}

	//*** boss bits ***

	@Override
	public void notice() {
		if (sprite != null) super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					//the floor number would have it talk about another boss
					((DriedRose.GhostHero) ch).yell(Messages.get(ch, "seen_frostmane_" + Random.IntRange(1, 3)));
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
		super.die( cause );

		GameScene.bossSlain();
		Dungeon.level.unseal();

		Badges.validateBossSlain();
		Statistics.bossScores[2] += 3000;

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
		if (beacon != null) {
			beacon.upgrade();
		}

		yell( Messages.get(this, "defeated") );
	}

	private static final String BALL_WAIT = "ball_wait";
	private static final String LEAP_WAIT = "leap_wait";
	private static final String NO_LEAP = "no_leap";
	private static final String LEAP_POS = "leap_pos";
	private static final String SHAKE = "shake";
	private static final String SHOVE_WAIT = "shove_wait";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BALL_WAIT, ballWait );
		bundle.put( LEAP_WAIT, leapWait );
		bundle.put( NO_LEAP, noLeap );
		bundle.put( LEAP_POS, leapPos );
		bundle.put( SHAKE, shake );
		bundle.put( SHOVE_WAIT, shoveWait );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ballWait = bundle.getInt( BALL_WAIT );
		leapWait = bundle.getInt( LEAP_WAIT );
		noLeap = bundle.getInt( NO_LEAP );
		leapPos = bundle.getInt( LEAP_POS );
		shake = bundle.getBoolean( SHAKE );
		shoveWait = bundle.getInt( SHOVE_WAIT );
		BossHealthBar.assignBoss( this );
	}

}
