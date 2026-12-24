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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.journal.GraveyardRecords;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KamikazeSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Kamikaze extends GraveMob {

	private int charge = 0;
	//not saved, so loading gives the warning again
	private boolean warned = false;

	{
		spriteClass = KamikazeSprite.class;

		HP = HT = 20;
		defenseSkill = 10;
		baseSpeed = 1.5f;

		EXP = 6;
		maxLvl = 13;

		loot = Bomb.class;
		lootChance = 0.1f;
	}

	public static class Blast {}

	public boolean charging(){
		return charge > 0;
	}

	@Override
	protected boolean act() {
		if (charge > 0){
			if (paralysed > 0){
				cancel();
			} else {
				//this skips Mob.act, which would clear these
				alerted = false;
				hideIcons();
				if (--charge == 0) {
					int centre = pos;
					//an amok one hurts everyone
					Alignment side = buff(Amok.class) != null ? null : alignment;
					float scale = AscensionChallenge.statModifier(this);
					//armor doesn't help against it, so it can't hit as hard on the way up
					if (Dungeon.hero.buff(AscensionChallenge.class) != null) scale = Math.min(scale, 3f);

					Sample.INSTANCE.play( Assets.Sounds.BLAST );
					if (Dungeon.level.heroFOV[centre]){
						CellEmitter.center(centre).burst(BlastParticle.FACTORY, 30);
					}

					//no xp, loot or tally for blowing itself up
					alignment = Alignment.NEUTRAL;
					die(this);

					boolean heroDied = false;
					for (int offset : PathFinder.NEIGHBOURS9){
						Char ch = Actor.findChar(centre + offset);
						if (ch == null || !ch.isAlive()
								|| ch.alignment == side || ch.alignment == Alignment.NEUTRAL){
							continue;
						}
						ch.damage(Math.round(damageRoll() * scale), new Blast());
						if (ch == Dungeon.hero && !ch.isAlive()) heroDied = true;
					}

					if (heroDied){
						Badges.validateDeathFromEnemyMagic();
						Dungeon.fail( this );
						GLog.n( Messages.get(this, "blast_kill") );
					}
				} else {
					waitForHero();
				}
				return true;
			}
		}
		return super.act();
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		charge = 2; //2 hero actions to get away
		warned = false;
		hideIcons();
		if (sprite != null){
			sprite.turnTo(pos, enemy.pos);
			updateSpriteState();
		}
		markBlast();
		warnIfSeen();
		waitForHero();
		return true;
	}

	private void hideIcons(){
		if (sprite != null){
			sprite.hideAlert();
			sprite.hideLost();
			sprite.hideInvestigate();
		}
	}

	public void warnIfSeen(){
		if (charge > 0 && !warned && isAlive() && Dungeon.level.heroFOV[pos]){
			warned = true;
			markBlast();
			GLog.w(Messages.get(this, "charge"));
			Dungeon.hero.interrupt();
		}
	}

	private void markBlast(){
		for (int offset : PathFinder.NEIGHBOURS9){
			if (!Dungeon.level.solid[pos + offset]){
				GameScene.targetedCell(pos + offset, Dungeon.hero.cooldown() + (charge-1)*TICK);
			}
		}
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		//no champion reach, the blast is only 1 tile
		return Dungeon.level.adjacent(pos, enemy.pos);
	}

	private void waitForHero(){
		//just behind the hero, so rounding can't put it first
		spendConstant(Dungeon.hero.cooldown() + 0.002f);
	}

	private void cancel(){
		if (charge > 0){
			charge = 0;
			if (sprite != null) sprite.idle();
		}
	}

	@Override
	public boolean add( Buff buff ) {
		boolean added = super.add(buff);
		if (added && (buff instanceof Paralysis || buff instanceof Frost
				|| buff instanceof MagicalSleep || buff instanceof AllyBuff
				|| buff instanceof Terror || buff instanceof Dread || buff instanceof Charm)){
			cancel();
		}
		return added;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 14, 24 );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 2);
	}

	@Override
	public void die( Object cause ) {
		if (alignment == Alignment.ENEMY){
			GraveyardRecords.kamikazeStopped();
			Badges.validateShortFuse();
		}
		super.die(cause);
	}

	@Override
	public Item createLoot() {
		return new Bomb();
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (charge > 0 && sprite instanceof KamikazeSprite){
			((KamikazeSprite)sprite).charge();
		}
	}

	private static final String CHARGE = "charge";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(CHARGE, charge);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		charge = bundle.getInt(CHARGE);
	}
}
