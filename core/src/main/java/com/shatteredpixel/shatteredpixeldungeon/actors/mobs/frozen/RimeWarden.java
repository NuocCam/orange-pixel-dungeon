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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.HearthLantern;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadFoundryLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimeWardenSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.Arrays;

public class RimeWarden extends Mob {

	{
		spriteClass = RimeWardenSprite.class;

		HP = HT = 180;
		defenseSkill = 12;
		EXP = 20;

		state = WANDERING;

		properties.add(Property.INORGANIC);
		properties.add(Property.ICY);
		properties.add(Property.BOSS);
	}

	@Override
	public boolean usesMagic() {
		return true;
	}

	private boolean thawed;
	//turns since it was last somewhere warm
	private int cold;
	private boolean hurt;
	//so losing the light is only said once
	private boolean sawLight;

	//waits left before the quench goes off, and turns until it can again
	private int winding;
	private int quenchWait;
	private int[] marks = new int[0];

	//magic, so antimagic helps
	public static class Quench{}

	public boolean winding(){
		return winding > 0;
	}

	public boolean thawed(){
		return thawed;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 11, 19 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 10);
	}

	@Override
	public float speed() {
		return super.speed() * (thawed ? 1f : 0.5f);
	}

	private boolean senses(){
		return HearthLantern.burning() || Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2;
	}

	@Override
	protected Char chooseEnemy() {
		Char found = super.chooseEnemy();
		if (found == Dungeon.hero && !senses()) return null;
		return found;
	}

	@Override
	protected boolean act() {
		Buff.affect(this, Ice.class);
		check();

		//silence unravels a quench which is winding up
		if (buff(Silence.class) != null) winding = 0;

		if (winding > 0){
			//once started it always finishes, being held only puts it off
			if (paralysed <= 0){
				if (--winding == 0) blast();
				else                mark();
				spendConstant(TICK);
				return true;
			}
			mark();
		}

		if (!senses()){
			recentlyAttackedBy.clear();
			if (state == HUNTING && enemy == Dungeon.hero){
				//target stays where the light last was
				state = WANDERING;
				enemy = null;
				if (sawLight && Dungeon.level.heroFOV[pos]) GLog.i(Messages.get(this, "lost"));
				sawLight = false;
			}
		} else if (HearthLantern.burning() && Dungeon.hero.invisible <= 0 && buff(Amok.class) == null){
			sawLight = true;
			state = HUNTING;
			if (enemy == null || !enemy.isAlive()) enemy = Dungeon.hero;
			target = Dungeon.hero.pos;
		}

		if (quenchWait <= 0 && buff(Silence.class) == null && thawed && state == HUNTING && paralysed <= 0
				&& enemy != null && enemy.isAlive() && enemy.invisible <= 0
				&& !isCharmedBy(enemy) && reaches(enemy.pos)){
			windUp();
			spendConstant(TICK);
			return true;
		}

		return super.act();
	}

	//within 2, and not through a wall
	private boolean reaches( int cell ){
		return !Dungeon.level.solid[cell] && Dungeon.level.distance(pos, cell) <= 2
				&& new Ballistica(pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == cell;
	}

	private void windUp(){
		int[] found = new int[25];
		int count = 0;
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (reaches(i)) found[count++] = i;
		}
		marks = Arrays.copyOf(found, count);
		//a chilled hero is slower to get going
		winding = enemy.cooldown() > 1 ? 3 : 2;
		mark();

		if (sprite != null) sprite.idle();
		if (Dungeon.level.heroFOV[pos]){
			GLog.w(Messages.get(this, "quench"));
			Dungeon.hero.interrupt();
		}
	}

	private void mark(){
		if (!Dungeon.level.heroFOV[pos] && !marked(Dungeon.hero.pos)) return;
		for (int cell : marks){
			GameScene.targetedCell(cell, winding*TICK);
		}
	}

	private boolean marked( int cell ){
		for (int c : marks){
			if (c == cell) return true;
		}
		return false;
	}

	private void blast(){
		quenchWait = 20;

		if (sprite != null){
			sprite.idle();
			if (sprite.visible){
				for (int cell : marks){
					if (Dungeon.level.heroFOV[cell]){
						CellEmitter.get(cell).burst(Speck.factory(Speck.STEAM), 3);
						CellEmitter.get(cell).burst(SnowParticle.FACTORY, 4);
					}
				}
				Sample.INSTANCE.play(Assets.Sounds.SHATTER);
				PixelScene.shake( 2, 0.4f );
			}
		}

		for (Char ch : Actor.chars()){
			if (ch == this || !ch.isAlive() || !marked(ch.pos)) continue;

			ch.damage(Random.NormalIntRange(14, 22), new Quench());
			if (ch == Dungeon.hero){
				//much more than an ordinary hit takes
				HearthLantern.drain(15);
				if (!ch.isAlive()){
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "quench_kill"));
				}
			}
			if (ch.isAlive()) Buff.prolong(ch, Chill.class, 3f);
		}
		marks = new int[0];

		//it was made to do this to furnaces
		if (Dungeon.level instanceof DeadFoundryLevel) ((DeadFoundryLevel) Dungeon.level).quench(pos);
	}

	@Override
	public void move(int step, boolean travelling) {
		super.move(step, travelling);
		check();
	}

	private boolean check(){
		boolean warm = buff(Burning.class) != null
				|| (Dungeon.level instanceof DeadFoundryLevel && ((DeadFoundryLevel) Dungeon.level).warm(pos));
		if (!warm) return false;

		cold = 0;
		if (!thawed){
			thawed = true;
			if (sprite instanceof RimeWardenSprite) ((RimeWardenSprite) sprite).thaw();
			if (Dungeon.level.heroFOV[pos]) GLog.w(Messages.get(this, "thaw"));
		}
		return true;
	}

	@Override
	public void damage(int dmg, Object src) {
		//the ice takes most of it
		if (!thawed && dmg > 0) dmg = Math.max(1, Math.round(dmg/4f));
		if (dmg > 0) hurt = true;
		super.damage(dmg, src);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		if (enemy == Dungeon.hero) HearthLantern.drain(10);
		Buff.prolong(enemy, Chill.class, 2f);
		return damage;
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (Dungeon.level instanceof DeadFoundryLevel){
			Blacksmith.Quest.beatBoss();
			((DeadFoundryLevel) Dungeon.level).relight();
		}
		Sample.INSTANCE.playDelayed(Assets.Sounds.ROCKS, 0.1f);
		PixelScene.shake( 3, 0.7f );

		GameScene.bossSlain();
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});
	}

	//the info window makes its own sprite and never links it
	@Override
	public CharSprite sprite() {
		RimeWardenSprite sprite = (RimeWardenSprite) super.sprite();
		sprite.stand(thawed);
		return sprite;
	}

	@Override
	public String description() {
		String desc = super.description() + "\n\n";
		if (thawed) return desc + Messages.get(this, "desc_thawed");
		else        return desc + Messages.get(this, "desc_frozen");
	}

	private static final String THAWED = "thawed";
	private static final String COLD   = "cold";
	private static final String HURT   = "hurt";
	private static final String SAW_LIGHT = "saw_light";
	private static final String WINDING = "winding";
	private static final String QUENCH_WAIT = "quench_wait";
	private static final String MARKS = "marks";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(THAWED, thawed);
		bundle.put(COLD, cold);
		bundle.put(HURT, hurt);
		bundle.put(SAW_LIGHT, sawLight);
		bundle.put(WINDING, winding);
		bundle.put(QUENCH_WAIT, quenchWait);
		bundle.put(MARKS, marks);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		thawed = bundle.getBoolean(THAWED);
		cold = bundle.getInt(COLD);
		hurt = bundle.getBoolean(HURT);
		sawLight = bundle.getBoolean(SAW_LIGHT);
		winding = bundle.getInt(WINDING);
		quenchWait = bundle.getInt(QUENCH_WAIT);
		if (bundle.contains(MARKS)) marks = bundle.getIntArray(MARKS);
	}

	//counts real turns, however fast or slow he is moving
	public static class Ice extends Buff {

		@Override
		public boolean act() {
			RimeWarden warden = (RimeWarden) target;
			if (!warden.check() && warden.thawed && ++warden.cold >= 3){
				warden.thawed = false;
				if (warden.sprite instanceof RimeWardenSprite) ((RimeWardenSprite) warden.sprite).freeze();
				if (Dungeon.level.heroFOV[warden.pos]) GLog.w(Messages.get(warden, "freeze"));
			}

			//2 a turn, or he could be shot down slowly without ever lighting a furnace
			if (!warden.thawed && !warden.hurt) warden.HP = Math.min(warden.HT, warden.HP + 2);
			warden.hurt = false;

			if (warden.quenchWait > 0) warden.quenchWait--;
			if (Dungeon.level instanceof DeadFoundryLevel) ((DeadFoundryLevel) Dungeon.level).warmUp();

			spend(TICK);
			return true;
		}
	}

}
