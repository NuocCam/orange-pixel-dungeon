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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonFeed;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonGear;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.OldWyrmSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a rare old dragon deep in the city. it draws breath a turn before it lets the fire go
public class OldWyrm extends Mob {

	{
		spriteClass = OldWyrmSprite.class;

		HP = HT = 220;
		defenseSkill = 18;

		EXP = 30;
		maxLvl = 26;

		properties.add(Property.MINIBOSS);
		properties.add(Property.FIERY);
		immunities.add(Burning.class);
	}

	private static final int BREATH_EVERY = 5;
	private static final int BREATH_RANGE = 5;

	private int breathWait = 2;
	//the tiles it is about to breathe on, marked for a turn
	private int[] aimed = null;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 36;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	protected boolean act() {
		//stunned or frozen, the breath is lost
		if (paralysed > 0) {
			if (aimed != null) {
				aimed = null;
				breathWait = BREATH_EVERY;
			}
			return super.act();
		}

		if (aimed != null) {
			breathe();
			return true;
		}

		if (breathWait > 0) breathWait--;

		if (breathWait <= 0 && state == HUNTING && enemy != null && enemy.isAlive() && enemy.invisible <= 0
				&& fieldOfView != null && fieldOfView[enemy.pos]
				&& Dungeon.level.distance( pos, enemy.pos ) <= BREATH_RANGE) {
			drawBreath( enemy.pos );
			return true;
		}

		return super.act();
	}

	private void drawBreath( int target ) {
		ConeAOE cone = new ConeAOE( new Ballistica( pos, target, Ballistica.WONT_STOP ), BREATH_RANGE, 60,
				Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID );
		ArrayList<Integer> cells = new ArrayList<>( cone.cells );
		cells.remove( (Integer) pos );
		aimed = new int[cells.size()];
		for (int i = 0; i < aimed.length; i++) {
			aimed[i] = cells.get( i );
			if (Dungeon.level.heroFOV[aimed[i]]) GameScene.targetedCell( aimed[i], 1f );
		}

		if (Dungeon.level.heroFOV[pos]) {
			sprite.turnTo( pos, target );
			GLog.w( Messages.get( this, "inhale" ) );
		}
		spend( TICK );
	}

	private void breathe() {
		int[] cells = aimed;
		aimed = null;
		breathWait = BREATH_EVERY;

		boolean seen = false;
		for (int cell : cells) {
			if (Dungeon.level.solid[cell]) continue;
			GameScene.add( Blob.seed( cell, 2, Fire.class ) );
			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.get( cell ).burst( FlameParticle.FACTORY, 8 );
				seen = true;
			}
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this && ch.isAlive()) {
				ch.damage( Random.NormalIntRange( 18, 34 ), this );
				if (ch.isAlive()) Buff.affect( ch, Burning.class ).reignite( ch );
				if (ch == Dungeon.hero && !ch.isAlive()) {
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "breath_kill" ) );
				}
			}
		}
		if (seen) {
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			//only the animation, not a melee hit
			if (sprite != null) sprite.attack( cells.length > 0 ? cells[cells.length/2] : pos, new Callback() {
				@Override
				public void call() {
					sprite.idle();
				}
			} );
		}
		spend( TICK );
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );

		//something for your dragon, or something to make up for not having one
		BabyDragon dragon = null;
		DragonWhistle whistle = Dungeon.hero.belongings.getItem( DragonWhistle.class );
		if (whistle != null) {
			dragon = whistle.away != null ? whistle.away : whistle.dragon();
		}
		if (whistle != null) {
			Dungeon.level.drop( new DragonFeed().quantity( 2 ), pos ).sprite.drop();
			int colour = dragon != null ? dragon.kind : BabyDragon.FIRE;
			Dungeon.level.drop( DragonGear.of( Random.Int( 3 ), colour ), pos ).sprite.drop();
		} else {
			Dungeon.level.drop( new ElixirOfDragonsBlood(), pos ).sprite.drop();
			Dungeon.level.drop( Generator.random( Generator.Category.WEP_T5 ), pos ).sprite.drop();
		}
	}

	//about 1 run in 4 meets one, on floor 17 or 18
	public static boolean spawnsAt( int depth ) {
		if (Statistics.oldWyrmSpawned || Dungeon.branch != 0) return false;
		if (depth == 17) return Random.Int( 8 ) == 0;
		if (depth == 18) return Random.Int( 7 ) == 0;
		return false;
	}

	private static final String BREATH_WAIT = "breath_wait";
	private static final String AIMED = "aimed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BREATH_WAIT, breathWait );
		if (aimed != null) bundle.put( AIMED, aimed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		breathWait = bundle.getInt( BREATH_WAIT );
		aimed = bundle.contains( AIMED ) ? bundle.getIntArray( AIMED ) : null;
	}
}
