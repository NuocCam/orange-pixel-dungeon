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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.RelicShard;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;

//a rare floor off the main path that you walk into by surprise
public abstract class HiddenLevel extends Level {

	//every hidden floor shares this branch, with the depth of the floor above
	public static final int BRANCH = 2;

	//after the one every run gets, 1 in 66 for each set of stairs for the other floor
	public static final int ODDS = 66, MAX_PER_RUN = 2;

	//saves keep these by name, so dont rename or remove one
	public enum Kind {
		DRAGON_HOARD(DragonHoardLevel.class, 1, 10, 35),
		WOOLGATE(WoolgateLevel.class, 6, 24, 20),
		STILL_GALLERY(StillGalleryLevel.class, 3, 22, 20),
		FERRYMAN(FerrymanLevel.class, 2, 23, 15),
		PROVING_PIT(ProvingPitLevel.class, 3, 21, 15);

		private final Class<? extends HiddenLevel> level;
		private final int first, last;
		//how often it is the one every run gets, against the others
		private final int weight;

		Kind( Class<? extends HiddenLevel> level, int first, int last, int weight ) {
			this.level = level;
			this.first = first;
			this.last = last;
			this.weight = weight;
		}

		public Class<? extends HiddenLevel> levelClass() {
			return level;
		}

		public boolean canFollow( int depth ) {
			//first to last are the floors whose stairs can lead here, never next to a boss
			return depth >= first && depth <= last
					&& !Dungeon.bossLevel(depth) && !Dungeon.bossLevel(depth+1);
		}
	}

	//which floor's stairs lead to which hidden floor this run
	private static SparseArray<Kind> schedule = new SparseArray<>();

	//dragon is the oath: the first floor is always the hoard, everything after is rolled as usual
	public static SparseArray<Kind> roll( long seed, boolean dragon ) {
		SparseArray<Kind> result = new SparseArray<>();
		//mayhem ends on floor 10, so its floors have to come before the last boss
		int lastDepth = Dungeon.mayhem ? 8 : 23;
		//its own generator so nothing else in the run shifts around
		Random.pushGenerator( seed ^ 0x48494444454EL );
			//every run gets one, only the other floor is a long shot
			float[] weights = new float[Kind.values().length];
			for (Kind kind : Kind.values()) weights[kind.ordinal()] = kind.weight;
			Kind first = Kind.values()[Random.chances( weights )];
			if (dragon) first = Kind.DRAGON_HOARD;
			ArrayList<Integer> spots = new ArrayList<>();
			for (int depth = 1; depth <= lastDepth; depth++) {
				if (first.canFollow(depth)) spots.add(depth);
			}
			result.put( Random.element(spots), first );

			for (int depth = 1; depth <= lastDepth && result.size < MAX_PER_RUN; depth++) {
				ArrayList<Kind> eligible = new ArrayList<>();
				for (Kind kind : Kind.values()) {
					if (kind.canFollow(depth) && !result.containsValue(kind, true)) eligible.add(kind);
				}
				if (result.get(depth) != null) continue;
				//one roll for the stairs, then an equal pick of what's behind them
				if (!eligible.isEmpty() && Random.Int(ODDS) == 0) {
					result.put(depth, Random.element(eligible));
				}
			}
		Random.popGenerator();
		return result;
	}

	//for the scroll of debug
	public static void setFloor( int depth, Kind kind ) {
		schedule.put( depth, kind );
	}

	//the oath now hands out its egg at the start, so the run's floors are rolled as usual
	public static void initForRun() {
		schedule = roll( Dungeon.seed, false );
	}

	private static final String DEPTHS	= "hidden_depths";
	private static final String KINDS	= "hidden_floors";

	public static void storeSchedule( Bundle bundle ) {
		int[] depths = schedule.keyArray();
		String[] kinds = new String[depths.length];
		for (int i = 0; i < depths.length; i++) {
			kinds[i] = schedule.get(depths[i]).name();
		}
		bundle.put( DEPTHS, depths );
		bundle.put( KINDS, kinds );
	}

	public static void restoreSchedule( Bundle bundle ) {
		//runs from before hidden floors get thiers from the seed
		if (!bundle.contains(DEPTHS)) {
			schedule = roll( Dungeon.seed, bundle.getBoolean(Dungeon.DRAGON_OATH) );
			return;
		}
		schedule = new SparseArray<>();
		int[] depths = bundle.getIntArray( DEPTHS );
		String[] kinds = bundle.getStringArray( KINDS );
		for (int i = 0; i < depths.length; i++) {
			schedule.put(depths[i], Kind.valueOf(kinds[i]));
		}
	}

	//a hidden floor you can still walk into from here, mayhem's toll is worthless without one
	public static boolean anyAhead( int depth ) {
		for (int d : schedule.keyArray()) {
			if (d >= depth && !Dungeon.levelHasBeenGenerated(d, BRANCH) && !Dungeon.levelHasBeenGenerated(d+1, 0)) return true;
		}
		return false;
	}

	//the hidden floors this run has actually been to, by the depth of the floor above
	public static SparseArray<Kind> visited() {
		SparseArray<Kind> result = new SparseArray<>();
		for (int depth : schedule.keyArray()) {
			if (Dungeon.levelHasBeenGenerated(depth, BRANCH)) result.put(depth, schedule.get(depth));
		}
		return result;
	}

	public static Kind kindAt( int depth ) {
		return schedule.get( depth );
	}

	//every hidden floor has a name, as the journal and run summary show it
	public static String floorName( int depth ) {
		Kind kind = schedule.get( depth );
		return kind == null ? Messages.get(HiddenLevel.class, "name") : Messages.get(kind.levelClass(), "name");
	}

	public static HiddenLevel create( int depth ) {
		Kind kind = schedule.get(depth);
		return kind == null ? null : Reflection.newInstance(kind.level);
	}

	public static boolean leadsHere( LevelTransition transition ) {
		//true if taking these stairs down should land on a hidden floor instead
		int depth = Dungeon.depth;
		return Dungeon.branch == 0
				&& transition.type == LevelTransition.Type.REGULAR_EXIT
				&& transition.destDepth == depth+1 && transition.destBranch == 0
				&& schedule.get(depth) != null
				//only ever once, and not if you've already been past it
				&& !Dungeon.levelHasBeenGenerated(depth, BRANCH)
				&& !Dungeon.levelHasBeenGenerated(depth+1, 0);
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.REGULAR_EXIT) {
			GLog.w( Messages.get(this, "sealed") );
			return false;
		}
		if (locked) return false;
		//an ankh left your things somewhere on this floor, and theres no coming back for them
		if (hero.belongings.lostInventory()) {
			GLog.w( Messages.get(this, "backpack") );
			return false;
		}
		if (!readyToLeave(hero)) return false;

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(
						Messages.titleCase(tileName(Terrain.EXIT)),
						Messages.get(HiddenLevel.this, "leave") + leaveWarning(),
						Messages.get(HiddenLevel.this, "leave_yes"),
						Messages.get(HiddenLevel.this, "leave_no")) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) {
							onLeave();
							HiddenLevel.super.activateTransition(hero, transition);
						}
					}
				});
			}
		});
		return false;
	}

	public String leaveWarning() {
		return ""; //extra text for the leaving prompt
	}

	public String cleanseWarning() {
		return null; //text to confirm before a curse on this floor's treasure gets broken
	}

	public void onCleanse() {
		//a curse on this floor's treasure is about to be weakened
	}

	protected boolean readyToLeave( Hero hero ) {
		return true; //false if the floor just did something, the exit has to be used again
	}

	protected void onLeave() {
		//last call before the floor is gone for good
	}

	//the first hidden floor a run walks into has a relic shard, null on any after it
	protected static RelicShard takeShard() {
		if (Dungeon.LimitedDrops.RELIC_HIDDEN.dropped()) return null;
		Dungeon.LimitedDrops.RELIC_HIDDEN.drop();
		return RelicShard.random( RelicShard.HIDDEN );
	}

	protected void addStairs( int entrance, int exit ) {
		//the only way out goes on to the next floor
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		map[entrance] = Terrain.ENTRANCE;

		transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT,
				Dungeon.depth+1, 0, LevelTransition.Type.REGULAR_ENTRANCE));
		map[exit] = Terrain.EXIT;
	}

	@Override
	public Mob createMob() {
		return null; //no monsters unless a floor wants them
	}

	@Override
	protected void createMobs() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

}
