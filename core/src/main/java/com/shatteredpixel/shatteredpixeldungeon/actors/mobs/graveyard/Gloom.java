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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.journal.GraveyardRecords;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GloomSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Gloom extends GraveMob {

	private boolean casting = false;
	private boolean ready = false;

	{
		spriteClass = GloomSprite.class;
		properties.add(Property.INORGANIC);

		HP = HT = 25;
		defenseSkill = 14;

		EXP = 8;
		maxLvl = 13;

		loot = Generator.Category.SCROLL;
		lootChance = 1f;
	}

	@Override
	public boolean usesMagic() {
		return true;
	}

	//used so resistances can tell it's magic
	public static class DarkMagic {}

	public boolean casting(){
		return casting;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 10 );
	}

	//only for its claws while silenced
	@Override
	public int attackSkill( Char target ) {
		return buff(Silence.class) != null ? 12 : super.attackSkill(target);
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected boolean act() {
		if (state == SLEEPING && inRealLight()){
			state = WANDERING;
			target = pos;
		}
		//any turn without casting loses the spell
		ready = casting;
		casting = false;
		boolean result = super.act();
		if (!casting && sprite instanceof GloomSprite){
			((GloomSprite)sprite).stopCasting();
		}
		return result;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		//silenced it has only its claws
		if (buff(Silence.class) != null) return super.canAttack(enemy);
		Candlelight candles = candles();
		if (candles != null && (candles.realLight(pos) || candles.realLight(enemy.pos))){
			return false;
		}
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (buff(Silence.class) != null) return super.doAttack(enemy);
		casting = true;
		revealToHero();
		if (sprite != null){
			sprite.turnTo(pos, enemy.pos);
			updateSpriteState();
		}
		spend( TICK );

		//never misses, and ignores armor
		if (ready){
			Sample.INSTANCE.play( Assets.Sounds.CURSED, 0.6f );
			if (enemy.sprite != null && enemy.sprite.visible){
				enemy.sprite.emitter().burst( ShadowParticle.CURSE, 6 );
			}
			enemy.damage( Math.round(damageRoll() * AscensionChallenge.statModifier(this)), new DarkMagic() );

			if (enemy == Dungeon.hero && !enemy.isAlive()){
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail( this );
				GLog.n( Messages.get(this, "magic_kill") );
			}
		}
		return true;
	}

	@Override
	protected boolean getCloser( int target ) {
		Candlelight candles = candles();
		if (candles == null) return super.getCloser( target );

		//only steps through the dark, unless it is getting out
		boolean[] bright = candles.brightCells();
		if (bright[pos]){
			PathFinder.buildDistanceMap(pos, Dungeon.level.passable);
			int out = -1;
			for (int i = 0; i < bright.length; i++){
				if (!bright[i] && Dungeon.level.passable[i] && Actor.findChar(i) == null
						&& PathFinder.distance[i] != Integer.MAX_VALUE
						&& (out == -1 || PathFinder.distance[i] < PathFinder.distance[out])){
					out = i;
				}
			}
			return out != -1 && super.getCloser( out );
		}

		if (rooted || target == pos || !Dungeon.level.insideMap(target)) return false;
		boolean[] dark = BArray.and(Dungeon.level.passable, BArray.not(bright, null), null);
		int step = Dungeon.findStep( this, target, dark, fieldOfView, true );
		if (step == -1) return false;
		move( step );
		return true;
	}

	@Override
	protected boolean getFurther( int target ) {
		Candlelight candles = candles();
		if (candles == null) return super.getFurther( target );

		boolean[] bright = candles.brightCells();
		if (bright[pos]) return getCloser( target );

		if (rooted || target == pos) return false;
		boolean[] dark = BArray.and(Dungeon.level.passable, BArray.not(bright, null), null);
		int step = Dungeon.flee( this, target, dark, fieldOfView, true );
		if (step == -1) return false;
		move( step );
		return true;
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (casting && sprite instanceof GloomSprite){
			((GloomSprite)sprite).cast();
		}
	}

	@Override
	public void die( Object cause ) {
		if (alignment == Alignment.ENEMY){
			GraveyardRecords.rareSlain(Gloom.class);
			Badges.validateRareRemains();
		}
		super.die(cause);
	}

	private static final String CASTING = "casting";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(CASTING, casting);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		casting = bundle.getBoolean(CASTING);
	}
}
