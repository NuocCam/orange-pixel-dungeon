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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomPuzzle;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.BoneDie;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.Vigil;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.FallingVault;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.puzzles.SmallPit;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

//a quiet room with something odd or locked in it
public class EventLevel extends RoomLevel {

	public RoomEvent event;

	@Override
	protected String[] layout() {
		return event.map();
	}

	@Override
	protected boolean build() {
		event = (RoomEvent) Reflection.newInstance( RoomRun.event );
		event.level = this;
		boolean built = super.build();
		event.paint();
		return built;
	}

	@Override
	public boolean offLimits( int cell ) {
		return event.offLimits( cell );
	}

	@Override
	protected void extra( char c, int cell ) {
		event.build( c, cell );
	}

	//asked on every step, so no speed gets him over a cell unnoticed
	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero) event.stepped( ch.pos );
	}

	//a fight in an event, the doors open again once its enemies are gone
	public void shut() {
		cleared = false;
		for (int door : doorCells) {
			set( door, Terrain.LOCKED_EXIT, this );
			GameScene.updateMap( door );
		}
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		Dungeon.observe();
	}

	//after all you are handed on the way in, and before a hasted hero can pick anything up
	@Override
	public Actor addRespawner() {
		if (event instanceof RoomPuzzle) ((RoomPuzzle) event).enter();
		return super.addRespawner();
	}

	@Override
	public void tick() {
		if (Dungeon.hero.isAlive()) event.turn();
		super.tick();
	}

	@Override
	public void clear() {
		if (!event.busy()) super.clear();
	}

	@Override
	public String tileName( int tile ) {
		String name = event.tileName( tile );
		return name != null ? name : super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		String desc = event.tileDesc( tile );
		return desc != null ? desc : super.tileDesc( tile );
	}

	//an event's fight pays nothing of its own
	@Override
	protected void reward() {
		//the pit's waves count as one fight
		if (!(event instanceof SmallPit) || ((SmallPit) event).wave == 1) RoomTracker.won( Dungeon.hero );
		event.won();
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		if (event instanceof Vigil) ((Vigil) event).addSmoke( visuals );
		return visuals;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		//a pot left on her table is paid as you go
		if (cleared && transition.type == LevelTransition.Type.REGULAR_EXIT && event instanceof BoneDie) {
			event.choose( BoneDie.TAKE );
		}
		//a prize carried out through frozen time hasnt been noticed yet
		if (event instanceof RoomPuzzle) {
			event.turn();
			if (cleared && transition.type == LevelTransition.Type.REGULAR_EXIT) ((RoomPuzzle) event).keep();
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	public boolean canUseSpot( Hero hero, int cell ) {
		//what fell on it is picked up first
		return event.at( cell ) != null && heaps.get( cell ) == null;
	}

	@Override
	public void useSpot( Hero hero, final int cell ) {
		hero.curAction = null;
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				event.use( cell );
			}
		} );
	}

	private static final String EVENT = "event";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( EVENT, event );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		event = (RoomEvent) bundle.get( EVENT );
		//counterweights were taken out, a saved one goes on as a plain locked vault
		if (event == null){
			event = new FallingVault();
			event.restoreFromBundle( bundle.getBundle( EVENT ) );
		}
		event.level = this;
	}
}
