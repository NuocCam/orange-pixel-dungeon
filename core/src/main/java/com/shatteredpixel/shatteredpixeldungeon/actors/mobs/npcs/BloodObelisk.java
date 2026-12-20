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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BloodObeliskSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

//bleed on it and the floor turns to a blood moon: harder enemies, more loot, by your own choice
public class BloodObelisk extends NPC {

	{
		spriteClass = BloodObeliskSprite.class;
		properties.add( Property.IMMOVABLE );
	}

	private boolean spent = false;

	public boolean spent(){
		return spent;
	}

	//a fifth of your health, never enough to kill you
	public static int cost(){
		return Math.max( 0, Math.min( Dungeon.hero.HT/5, Dungeon.hero.HP - 1 ) );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		if (spent || Dungeon.level.feeling != Level.Feeling.NONE){
			GLog.i( Messages.get( this, "spent" ) );
			return true;
		}
		final int cost = cost();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
						Messages.get( BloodObelisk.class, "intro", cost ),
						Messages.get( BloodObelisk.class, "bleed", cost ),
						Messages.get( BloodObelisk.class, "leave" ) ){
					@Override
					protected void onSelect( int index ) {
						if (index == 0) bleed();
					}
				} );
			}
		} );
		return true;
	}

	private void bleed(){
		int cost = cost();
		Dungeon.hero.HP -= cost;
		Dungeon.hero.sprite.showStatus( 0xCC0000, Integer.toString( -cost ) );
		Dungeon.hero.sprite.emitter().burst( BloodParticle.BURST, 8 );
		spent = true;
		((BloodObeliskSprite) sprite).spend();

		Level level = Dungeon.level;
		level.feeling = Level.Feeling.BLOOD_MOON;
		//what's here now counts as here when the moon rose
		for (Mob m : level.mobs){
			if (m.alignment == Alignment.ENEMY) m.moonBorn = true;
		}
		Notes.add( Notes.Landmark.BLOOD_MOON_FLOOR );
		GameScene.feelingChanged();
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		GLog.n( Level.Feeling.BLOOD_MOON.desc() );
	}

	private static final String SPENT = "spent";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SPENT, spent );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		spent = bundle.getBoolean( SPENT );
	}
}
