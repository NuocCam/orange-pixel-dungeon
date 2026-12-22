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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Slasher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.jungle.Wolf;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

//once a region, one of its own kind chained up in a cell of its own. Free it and it follows you
public class Captive extends NPC {

	public static final int CHAINS = 5;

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

	//chains worked loose so far, one turn each
	private int loosened = 0;
	private boolean agreed = false;

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, Dungeon.hero.pos );
		if (c != Dungeon.hero) return true;

		//asked once, after that each bump works another chain loose
		if (agreed){
			workChains();
			return false;
		}

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
						Messages.capitalize( Messages.get( Captive.class, "ask", template.name() ) ),
						Messages.get( Captive.class, "free" ),
						Messages.get( Captive.class, "leave" ) ){
					@Override
					protected void onSelect( int index ) {
						if (index == 0){
							agreed = true;
							workChains();
						}
					}
				} );
			}
		} );
		return true;
	}

	private void workChains(){
		Hero hero = Dungeon.hero;
		if (hero.visibleEnemies() > 0){
			GLog.w( Messages.get( this, "not_now" ) );
			return;
		}
		loosened++;
		//a turn per chain, the hero moves on once the tug is done
		hero.spend( 1f );
		hero.busy();
		hero.sprite.operate( pos );
		Sample.INSTANCE.play( Assets.Sounds.CHAINS, 0.6f, Random.Float( 0.9f, 1.1f ) );
		if (sprite != null){
			sprite.emitter().burst( Speck.factory( Speck.ROCK ), 2 );
			sprite.showStatus( CharSprite.NEUTRAL, loosened + "/" + CHAINS );
		}
		if (loosened >= CHAINS){
			free();
		}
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
	private static final String LOOSENED = "loosened";
	private static final String AGREED = "agreed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( LOOSENED, loosened );
		bundle.put( AGREED, agreed );
	}

	@Override
	@SuppressWarnings("unchecked")
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		setKind( (Class<? extends Mob>) bundle.getClass( KIND ) );
		loosened = bundle.getInt( LOOSENED );
		agreed = bundle.getBoolean( AGREED );
	}
}
