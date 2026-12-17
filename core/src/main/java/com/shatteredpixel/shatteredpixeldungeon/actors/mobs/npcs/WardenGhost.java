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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.GraveyardLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WardenGhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndWardenGhost;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Arrays;

//takes the wandmaker's place on graveyard runs
public class WardenGhost extends NPC {

	{
		spriteClass = WardenGhostSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public Notes.Landmark landmark() {
		return Notes.Landmark.WARDEN_GHOST;
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			return true;
		}
		return super.act();
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, Dungeon.hero.pos );

		if (c != Dungeon.hero || Quest.wand1 == null){
			return true;
		}

		if (Quest.ready()) {

			//candles may be lit before she's said a word
			String msg = Messages.get(this, "reward");
			if (!Quest.given) {
				msg = Messages.get(this, "unmet") + "\n\n" + msg;
				Quest.given = true;
			}
			final String msgFinal = msg;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show( new WndWardenGhost( WardenGhost.this, msgFinal ) );
				}
			});

		} else if (Quest.given) {

			final String msg = Messages.get(this, "reminder", Quest.litCount());
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndQuest(WardenGhost.this, msg));
				}
			});

		} else {

			final String msg1 = Messages.get(this, "intro_1");
			final String msg2 = Messages.get(this, "intro_2");
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndQuest(WardenGhost.this, msg1){
						@Override
						public void hide() {
							super.hide();
							GameScene.show(new WndQuest(WardenGhost.this, msg2));
						}
					});
				}
			});

			Quest.given = true;
		}

		return true;
	}

	public static class Quest {

		public static final int CANDLES = 4;

		public static boolean given;

		private static int[] lit = new int[0];

		public static Wand wand1;
		public static Wand wand2;

		public static int floor(){
			//floors 7-9, from the seed so it doesnt disturb levelgen
			return 7 + (int)((Dungeon.seed / 37 % 3 + 3) % 3);
		}

		public static void candleLit( int cell ){
			//vigil candles never go out
			for (int other : lit){
				if (other == cell) return;
			}
			lit = Arrays.copyOf(lit, lit.length+1);
			lit[lit.length-1] = cell;
		}

		public static int litCount(){
			return lit.length;
		}

		public static boolean ready(){
			//a cramped floor can have room for fewer than four
			int needed = CANDLES;
			if (Dungeon.level instanceof GraveyardLevel && ((GraveyardLevel) Dungeon.level).candles() != null){
				needed = Math.min( needed, Math.max( 1, ((GraveyardLevel) Dungeon.level).candles().vigilCount() ) );
			}
			return wand1 != null && litCount() >= needed;
		}

		public static void reset() {
			given = false;
			lit = new int[0];

			wand1 = null;
			wand2 = null;
		}

		private static final String NODE		= "warden_ghost";

		private static final String GIVEN		= "given";
		private static final String LIT			= "lit";
		private static final String WAND1		= "wand1";
		private static final String WAND2		= "wand2";

		public static void storeInBundle( Bundle bundle ) {
			Bundle node = new Bundle();

			node.put( GIVEN, given );
			node.put( LIT, lit );
			node.put( WAND1, wand1 );
			node.put( WAND2, wand2 );

			bundle.put( NODE, node );
		}

		public static void restoreFromBundle( Bundle bundle ) {
			reset();

			Bundle node = bundle.getBundle( NODE );
			if (!node.isNull()) {
				given = node.getBoolean( GIVEN );
				lit = node.getIntArray( LIT );
				wand1 = (Wand)node.get( WAND1 );
				wand2 = (Wand)node.get( WAND2 );
			}
		}

		public static void spawnGhost( Level level, Room room ) {
			if (Dungeon.branch != 0 || Dungeon.depth != floor()) return;

			WardenGhost npc = new WardenGhost();
			boolean validPos;
			//same spot rules as the wandmaker
			int tries = 0;
			int dist = 2;
			do {
				validPos = true;
				if (tries > 30 && dist > 0){
					tries = 0;
					dist--;
				}
				npc.pos = level.pointToCell(room.random(dist));
				if (npc.pos == level.entrance() || level.solid[npc.pos]){
					validPos = false;
				}
				for (int i : PathFinder.NEIGHBOURS4){
					if (level.map[npc.pos+i] == Terrain.DOOR){
						validPos = false;
					}
				}
				if (level.traps.get(npc.pos) != null
						|| !level.passable[npc.pos]
						|| level.map[npc.pos] == Terrain.EMPTY_SP){
					validPos = false;
				}
				tries++;
			} while (!validPos);
			level.mobs.add( npc );

			//wands are rolled like the wandmaker rolls his
			wand1 = (Wand) Generator.random(Generator.Category.WAND);
			wand1.cursed = false;
			wand1.upgrade();

			wand2 = (Wand) Generator.random(Generator.Category.WAND);
			ArrayList<Item> toUndo = new ArrayList<>();
			while (wand2.getClass() == wand1.getClass()) {
				toUndo.add(wand2);
				wand2 = (Wand) Generator.random(Generator.Category.WAND);
			}
			for (Item i :toUndo){
				Generator.undoDrop(i);
			}
			wand2.cursed = false;
			wand2.upgrade();
		}

		public static void complete() {
			wand1 = null;
			wand2 = null;

			Notes.remove( Notes.Landmark.WARDEN_GHOST );
			Statistics.questScores[1] += 2000;
			Badges.validateLastVigil();
		}
	}
}
