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

package com.shatteredpixel.shatteredpixeldungeon.mayhem;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DeepWater;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.LinkedHashMap;
import java.util.Map;

//the warrior's ability in a room run: rush at an enemy, hit and stun it, and get a shield
public class ShieldCharge {

	public static boolean has( Hero hero ){
		return Dungeon.rooms && Dungeon.room > 0 && hero.heroClass == HeroClass.WARRIOR;
	}

	public static boolean ready( Hero hero ){
		return hero.buff( Used.class ) == null;
	}

	//turns until it comes back, only boss rooms count them
	public static int turns( Hero hero ){
		Used used = hero.buff( Used.class );
		return used != null && RoomRun.type == RoomRun.BOSS ? used.turns : 0;
	}

	public static int range( int picks ){
		int rank = ClassLevel.rank( picks, ClassLevel.CHARGE );
		return rank == 3 ? 5 : rank >= 1 ? 4 : 3;
	}

	//percent of max health, and the same number is the least it gives
	private static int shield( int picks ){
		return ClassLevel.rank( picks, ClassLevel.CHARGE ) >= 2 ? 3 : 2;
	}

	public static String desc( int picks ){
		String desc = Messages.get( ShieldCharge.class, "desc", range( picks ), shield( picks ), shield( picks ) );
		for (int step = ClassLevel.WRECKING_BALL; step <= ClassLevel.STAND_FAST; step++){
			if (ClassLevel.has( picks, ClassLevel.CHARGE, step )) desc += "\n\n" + ClassLevel.desc( ClassLevel.CHARGE, step );
		}
		return desc;
	}

	//why it cant be used on this one, null when it can
	public static String refusal( Hero hero, Char enemy ){
		String why = null;
		//the same ones a lunge or a leap turn down, vertigo isnt one of them
		if (!ready( hero ))     why = "used";
		else if (hero.rooted)   why = "rooted";
		else if (enemy == null || enemy.alignment != Char.Alignment.ENEMY
				|| !Dungeon.level.heroFOV[enemy.pos] || hero.isCharmedBy( enemy )) why = "no_enemy";
		else if (Dungeon.level.distance( hero.pos, enemy.pos ) > range( RoomRun.ability )) why = "too_far";
		else if (landing( hero, enemy, new LinkedHashMap<Char, Integer>() ) == -1) why = "blocked";
		return why == null ? null : Messages.get( ShieldCharge.class, why );
	}

	//walls, shut doors, chasms and deep water you cant stand in
	private static boolean open( Char ch, int cell ){
		Level level = Dungeon.level;
		return (level.passable[cell] || level.avoid[cell]) && !level.solid[cell] && !level.pit[cell]
				&& !DeepWater.blocks( ch, cell );
	}

	//bosses and their parts, never stunned
	private static boolean boss( Char ch ){
		return ch instanceof MobPart || Char.hasProp( ch, Char.Property.BOSS );
	}

	//where you come down, -1 if you cant get there. Fills in who you go through, and where
	//they step to, -1 if they cant
	private static int landing( Hero hero, Char enemy, Map<Char, Integer> aside ){
		Ballistica line = new Ballistica( hero.pos, enemy.pos, Ballistica.WONT_STOP );
		int dist = line.path.indexOf( enemy.pos );
		boolean wrecking = ClassLevel.has( RoomRun.ability, ClassLevel.CHARGE, ClassLevel.WRECKING_BALL );

		int end = 0;
		for (int i = 1; i < dist; i++){
			int cell = line.path.get( i );
			if (!open( hero, cell )) break;
			Char ch = Actor.findChar( cell );
			if (ch == null){
				end = i;
				continue;
			}
			if (!wrecking || boss( ch ) || Char.hasProp( ch, Char.Property.IMMOVABLE )) break;

			//allies are passed, never pushed
			if (ch.alignment != Char.Alignment.ENEMY) continue;
			aside.put( ch, -1 );
			if (ch.rooted) continue;
			int dir = 0;
			while (PathFinder.CIRCLE8[dir] != cell - line.path.get( i-1 )) dir++;
			for (int turn = 2; turn <= 6; turn += 4){
				int side = cell + PathFinder.CIRCLE8[(dir + turn) % 8];
				if (open( ch, side ) && Actor.findChar( side ) == null && !aside.containsValue( side )
						&& !line.path.subList( 0, dist + 1 ).contains( side )
						&& (!Char.hasProp( ch, Char.Property.LARGE ) || Dungeon.level.openSpace[side])){
					aside.put( ch, side );
					end = i;
					break;
				}
			}
		}

		//you have to get at least next to the one you picked
		if (end < dist - 1) return -1;
		return line.path.get( end );
	}

	public static boolean use( final Hero hero, final Char enemy ){
		String why = refusal( hero, enemy );
		if (why != null){
			GLog.w( why );
			if (hero.rooted) PixelScene.shake( 1, 1f );
			return false;
		}

		final LinkedHashMap<Char, Integer> aside = new LinkedHashMap<>();
		final int dest = landing( hero, enemy, aside );
		final Callback hit = new Callback() {
			@Override
			public void call() {
				strike( hero, enemy );
			}
		};

		hero.busy();
		Sample.INSTANCE.play( Assets.Sounds.MISS );
		hero.sprite.jump( hero.pos, dest, 0, 0.1f, new Callback() {
			@Override
			public void call() {
				//they are out of the way before you land and hit
				for (Map.Entry<Char, Integer> passed : aside.entrySet()){
					Char ch = passed.getKey();
					int side = passed.getValue();
					if (side != -1){
						ch.sprite.jump( ch.pos, side, 0, 0.1f, null );
						ch.pos = side;
						Dungeon.level.occupyCell( ch );
					}
					if (ch.isAlive()) stun( ch );
				}

				if (dest != hero.pos){
					if (Dungeon.level.map[hero.pos] == Terrain.OPEN_DOOR) Door.leave( hero.pos );
					hero.pos = dest;
					Dungeon.level.occupyCell( hero );
					Dungeon.observe();
				}
				PixelScene.shake( 2, 0.2f );

				//a trap on the way down can kill or move either of you, then there is no swing
				if (inReach( hero, enemy )) hero.sprite.attack( enemy.pos, hit );
				else                        hit.call();
			}
		} );
		return true;
	}

	private static boolean inReach( Hero hero, Char enemy ){
		return hero.isAlive() && enemy.isAlive() && Dungeon.level.adjacent( hero.pos, enemy.pos );
	}

	private static void strike( Hero hero, Char enemy ){
		//not before the jump lands, or a save halfway keeps only the loss
		Buff.affect( hero, Used.class );

		//before the hit, so the shield is there for whatever it gets back
		int share = shield( RoomRun.ability );
		RoomTracker.grantShield( hero, Math.max( share, hero.HT * share / 100f ) );
		if (ClassLevel.has( RoomRun.ability, ClassLevel.CHARGE, ClassLevel.STAND_FAST )){
			Buff.prolong( hero, StandFast.class, StandFast.DURATION );
		}

		if (inReach( hero, enemy )){
			Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
			hero.attack( enemy, 1f, 0f, Char.INFINITE_ACCURACY );
			if (enemy.isAlive() && !boss( enemy )) stun( enemy );
		}

		Invisibility.dispel();
		hero.spendAndNext( hero.attackDelay() );
	}

	//it loses its next two turns, however soon the first one comes
	private static void stun( Char ch ){
		Buff.prolong( ch, Paralysis.class, ch.cooldown() + 1.5f );
		CellEmitter.center( ch.pos ).burst( Speck.factory( Speck.STAR ), 4 );
	}

	//20% more armor, it counts in the limit like the rest
	public static class StandFast extends FlavourBuff {

		public static final float DURATION = 5f;

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 2f, 1.2f, 0.3f );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
		}
	}

	//its gone for this room. In a boss room it comes back after 40 turns of the fight
	public static class Used extends Buff {

		{
			revivePersists = true;
		}

		public int turns = 40;

		@Override
		public boolean act() {
			for (Mob mob : Dungeon.level.mobs){
				if (Char.hasProp( mob, Char.Property.BOSS ) && mob.isAlive() && mob.state != mob.SLEEPING){
					turns--;
					break;
				}
			}
			if (turns <= 0){
				//the healing and shield limits start again with it
				Buff.affect( target, RoomTracker.class ).refill();
				detach();
			}
			spend( TICK );
			return true;
		}

		private static final String TURNS = "turns";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( TURNS, turns );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			turns = bundle.getInt( TURNS );
		}
	}
}
