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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Slasher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.jungle.Wolf;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

//once a region, one of its own kind chained up on a floor away from the stairs. Free it and it follows you
public class Captive extends NPC {

	public static final float FREE_TIME = 5f;

	private Class<? extends Mob> kind;
	//what it would be if it were loose, for its look, name and health
	private Mob template;

	//so the journal can make one without being told what it is
	{
		setKind( Gnoll.class );
	}

	public Captive setKind( Class<? extends Mob> kind ){
		this.kind = kind;
		template = Reflection.newInstance( kind );
		spriteClass = template.spriteClass;
		HP = HT = template.HT;
		return this;
	}

	//the region's plain fighter, nothing whose tricks would be lost on our side
	public static Class<? extends Mob> kindFor( int depth ){
		switch ((depth-1)/5){
			case 0: default:    return Dungeon.jungle ? Wolf.class : Gnoll.class;
			case 1:             return Dungeon.graveyard ? Slasher.class : Skeleton.class;
			case 2:             return Brute.class;
			case 3:             return Monk.class;
			case 4:             return Succubus.class;
		}
	}

	//one of the three floors after each region's first, picked from the seed so a reload changes nothing
	public static boolean spawnsAt( int depth ){
		if (Dungeon.branch != 0 || Dungeon.bossLevel() || depth > 24) return false;
		int region = (depth-1)/5;
		Random.pushGenerator( Dungeon.seed ^ (0x434150544956L + region) );
			int floor = 5*region + 2 + Random.Int(3);
		Random.popGenerator();
		return depth == floor;
	}

	public static void place( Level level ){
		Captive captive = new Captive().setKind( kindFor( Dungeon.depth ) );
		for (int tries = 0; tries < 50; tries++){
			int cell = level.randomRespawnCell( captive );
			if (cell != -1 && level.findMob(cell) == null && level.distance(cell, level.entrance()) > 8
					&& level.traps.get(cell) == null && level.plants.get(cell) == null
					&& !level.water[cell]){
				captive.pos = cell;
				level.mobs.add( captive );
				if (level.map[cell] == Terrain.HIGH_GRASS || level.map[cell] == Terrain.FURROWED_GRASS){
					level.map[cell] = Terrain.GRASS;
					level.losBlocking[cell] = false;
				}
				return;
			}
		}
	}

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		//faded and blue-grey, so it reads as chained and not as a threat
		s.tint( 0.45f, 0.5f, 0.6f, 0.45f );
		return s;
	}

	@Override
	public String name() {
		return Messages.get( this, "name", template.name() );
	}

	@Override
	public String description() {
		return Messages.get( this, "desc", template.name() );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		//nothing to gain from killing it, and no way to lose it by a stray blast
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, Dungeon.hero.pos );
		if (c != Dungeon.hero) return true;

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
						Messages.get( Captive.class, "ask", template.name() ),
						Messages.get( Captive.class, "free" ),
						Messages.get( Captive.class, "leave" ) ){
					@Override
					protected void onSelect( int index ) {
						if (index == 0) startFreeing();
					}
				} );
			}
		} );
		return true;
	}

	private void startFreeing(){
		if (Dungeon.hero.visibleEnemies() > 0){
			GLog.w( Messages.get( this, "not_now" ) );
			return;
		}
		Dungeon.hero.sprite.operate( pos );
		Dungeon.hero.spendAndNext( FREE_TIME );
		//loose once the hero is done with the chains
		Actor.addDelayed( new Actor() {
			{ actPriority = VFX_PRIO; }
			@Override
			protected boolean act() {
				Actor.remove( this );
				if (Captive.this.isAlive() && Dungeon.level.mobs.contains( Captive.this )) free();
				return true;
			}
		}, FREE_TIME );
	}

	private void free(){
		FreedCaptive ally = new FreedCaptive().setKind( kind );
		ally.pos = pos;
		destroy();
		if (sprite != null) sprite.killAndErase();
		GameScene.add( ally );
		GLog.p( Messages.get( this, "freed", template.name() ) );
	}

	private static final String KIND = "kind";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
	}

	@Override
	@SuppressWarnings("unchecked")
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		setKind( (Class<? extends Mob>) bundle.getClass( KIND ) );
	}
}
