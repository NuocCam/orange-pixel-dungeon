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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WardsmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Wardsmith extends Mob {

	{
		spriteClass = WardsmithSprite.class;

		HP = HT = 55;
		defenseSkill = 22;

		EXP = 10;
		maxLvl = 21;

		loot = Generator.Category.STONE;
		lootChance = 0.25f;

		HUNTING = new Hunting();
	}

	@Override
	public boolean usesMagic() {
		return true;
	}

	//actor id of the warded mob, 0 for none
	public int bound;
	public int cooldown;

	private static final String BOUND = "bound";
	private static final String COOLDOWN = "cooldown";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BOUND, bound );
		bundle.put( COOLDOWN, cooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		bound = bundle.getInt( BOUND );
		cooldown = bundle.getInt( COOLDOWN );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 15 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	@Override
	protected boolean act() {
		if (cooldown > 0) cooldown--;
		boolean result = super.act();
		if (isAlive() && bound != 0 && !sealing()) unbind();
		return result;
	}

	@Override
	public void die( Object cause ) {
		unbind();
		super.die( cause );
	}

	//a smith that is charmed, afraid, frozen or corrupted lets go of its ward
	private boolean sealing() {
		return alignment == Alignment.ENEMY && state == HUNTING && paralysed <= 0
				&& buff( Charm.class ) == null && buff( Amok.class ) == null
				&& buff( Terror.class ) == null && buff( Dread.class ) == null
				&& buff( Silence.class ) == null;
	}

	private Char warded() {
		Actor a = bound == 0 ? null : Actor.findById( bound );
		return a instanceof Char ? (Char)a : null;
	}

	private void unbind() {
		Char t = warded();
		if (t != null) Buff.detach( t, Ward.class );
		bound = 0;
		cooldown = 3;
	}

	//the ward only lasts 2 turns, so it is renewed every turn the smith sees its mob
	private void seal( Char t ) {
		if (t.buff( Ward.class ) == null && (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[t.pos])) {
			GLog.i( Messages.get( this, "bind", t.name() ) );
		}
		Buff.prolong( t, Ward.class, 2f );
	}

	public void onZapComplete() {
		Char t = warded();
		if (t != null) seal( t );
		next();
	}

	private Char pickTarget() {
		Char best = null;
		for (Mob m : Dungeon.level.mobs) {
			int d = Dungeon.level.distance( pos, m.pos );
			if (m != this && d <= 5 && fieldOfView[m.pos]
					&& !(m instanceof Wardsmith) && m.isAlive() && m.alignment == Alignment.ENEMY
					&& m.state != m.SLEEPING && m.state != m.PASSIVE && m.buff( Ward.class ) == null
					&& !hasProp( m, Property.BOSS ) && !hasProp( m, Property.MINIBOSS ) && !hasProp( m, Property.IMMOVABLE )
					&& (best == null || d < Dungeon.level.distance( pos, best.pos ))) {
				best = m;
			}
		}
		return best;
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			Char t = warded();
			if (bound != 0 && (t == null || !t.isAlive() || t.alignment != Alignment.ENEMY
					|| fieldOfView == null || !fieldOfView[t.pos] || Dungeon.level.distance( pos, t.pos ) > 7)) {
				unbind();
				t = null;
			}

			if (bound == 0 && cooldown <= 0 && enemyInFOV && fieldOfView != null && sealing()) {
				t = pickTarget();
				if (t != null) {
					bound = t.id();
					spend( TICK );
					if (sprite != null && (sprite.visible || (t.sprite != null && t.sprite.visible))) {
						sprite.zap( t.pos );
						return false;
					}
					seal( t );
					return true;
				}
			}

			if (t != null) {
				seal( t );
				//it holds its spot while nobody is next to it, and fights back when someone steps up
				if (!Dungeon.level.adjacent( pos, Dungeon.hero.pos )
						&& (enemy == null || !Dungeon.level.adjacent( pos, enemy.pos ))) {
					enemySeen = enemyInFOV;
					spend( TICK );
					return true;
				}
			}

			return super.act( enemyInFOV, justAlerted );
		}
	}

	public static class Ward extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			announced = false;
		}

		@Override
		public void fx( boolean on ) {
			//champions keep their own aura, so they only get a puff of sparks
			if (!target.buffs( ChampionEnemy.class ).isEmpty()) {
				if (on) target.sprite.emitter().burst( FlameParticle.FACTORY, 6 );
				return;
			}
			if (on) target.sprite.aura( 0xFF8800, 5 );
			else target.sprite.clearAura();
		}

		@Override
		public int icon() {
			return BuffIndicator.ANKH;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 1f, 0.55f, 0f );
		}

	}

}
