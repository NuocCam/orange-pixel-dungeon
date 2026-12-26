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
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snitch;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PrismaticImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.RelicShard;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//a ring of sand with three prizes on pedestals. The lever starts three waves, and each wave you win pays out.
//the waves always come from the normal rotation of the floor below (sewers, prison, caves, city, halls),
//whatever region the run is in, as the jungle and the graveyard only exist on the main path
public class ProvingPitLevel extends HiddenLevel {

	{
		color1 = 0x6b5a3a;
		color2 = 0xc9b27a;
	}

	//# wall, b a wall with a banner, P a pedestal for a prize, l the lever, < in, > out
	public static final String[] MAP = {
		"######b#b######",
		"#####     #####",
		"###         ###",
		"#b           b#",
		"#             #",
		"#             #",
		"#    P P P    #",
		"#             #",
		"#             #",
		"#             #",
		"#             #",
		"##           ##",
		"###    l    ###",
		"##### < > #####",
		"###############"
	};

	public static final int W = 15;
	public static final int LEVER = 12*W + 7;
	//left to right, the prizes of the first, second and last wave
	public static final int[] PEDESTALS = {6*W + 5, 6*W + 7, 6*W + 9};

	//nothing yet, a wave on the floor, a break before the next one, all three won
	public static final int WAITING = 0, FIGHT = 1, BREAK = 2, DONE = 3;
	public static final int WAVES = 3;
	public static final int BREAK_TURNS = 12;
	//enemies arrive at least this far from where you stand
	public static final int SPAWN_DISTANCE = 6;

	public int phase = WAITING;
	//1 to 3, the one on the floor or the last one won
	public int wave = 0;
	public int breakLeft = 0;
	//enemies standing at the last count
	public int left = 0;
	public boolean shard = false;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PIT;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	public boolean sheetHasFeatures() {
		return true;
	}

	public static char at( int cell ) {
		return MAP[cell / W].charAt(cell % W);
	}

	@Override
	protected boolean build() {

		setSize(W, MAP.length);

		int entrance = 0, exit = 0;
		for (int cell = 0; cell < length(); cell++) {
			switch (at(cell)) {
				case '#':
					map[cell] = Terrain.WALL;
					break;
				case 'b':
					map[cell] = Terrain.WALL_DECO;
					break;
				case 'P':
					map[cell] = Terrain.PEDESTAL;
					break;
				case 'l':
					map[cell] = Terrain.EMPTY_WELL;
					break;
				case '<':
					entrance = cell;
					map[cell] = Terrain.EMPTY;
					break;
				case '>':
					exit = cell;
					map[cell] = Terrain.EMPTY;
					break;
				default:
					map[cell] = Terrain.EMPTY;
			}
		}

		addStairs( entrance, exit );

		return true;
	}

	@Override
	protected void createItems() {
		shard = takeShard() != null;
	}

	//kept, so a second call (an ankh brings the floor back) doesn't start a second timer
	private Actor director;

	//no enemies until the lever, and none that respawn. The one actor here only counts
	@Override
	public Actor addRespawner() {
		if (director == null) {
			director = new Actor() {
				{
					actPriority = BUFF_PRIO;
				}

				@Override
				protected boolean act() {
					spend( TICK );
					tick();
					return true;
				}
			};
		}
		//adding the same one again changes nothing
		Actor.addDelayed( director, 1 );
		return director;
	}

	@Override
	public boolean canUseSpot( Hero hero, int cell ) {
		return cell == LEVER && phase == WAITING;
	}

	@Override
	public void useSpot( Hero hero, int cell ) {
		//the thrown lever
		Level.set( LEVER, Terrain.EMPTY_DECO );
		GameScene.updateMap( LEVER );
		Sample.INSTANCE.play( Assets.Sounds.ALERT );
		GLog.i( Messages.get(this, "lever_pulled") );
		startWave( 1 );
		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(cell);
	}

	//once a turn
	public void tick() {
		if (phase == FIGHT) {
			//only counting while something is left standing
			if (left > 0) left = foes();
			if (left == 0) cleared();
		} else if (phase == BREAK) {
			breakLeft--;
			if (breakLeft == 3) GLog.w( Messages.get(this, "wave_soon") );
			if (breakLeft <= 0) startWave( wave + 1 );
		}
	}

	private int foes() {
		int count = 0;
		for (Mob mob : mobs) {
			if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive()) count++;
		}
		return count;
	}

	private boolean hasAlly() {
		for (Mob mob : mobs) {
			if (mob.alignment == Char.Alignment.ALLY && mob.isAlive() && follower(mob)) return true;
		}
		return false;
	}

	//a real follower, not a ward, an image or a summon that only lasts a while
	private static boolean follower( Mob mob ) {
		return !(mob instanceof MirrorImage || mob instanceof PrismaticImage || mob instanceof WandOfWarding.Ward
				|| mob instanceof WandOfLivingEarth.EarthGuardian || mob instanceof Feint.AfterImage
				|| mob instanceof MobPart || mob instanceof SpiritHawk.HawkAlly
				|| mob instanceof ShadowClone.ShadowAlly || mob instanceof PowerOfMany.LightAlly);
	}

	public static int waveSize( int wave, boolean ally ) {
		return 2 + wave + (ally ? 1 : 0);
	}

	//who can get the champion's strength
	public static boolean canLead( Mob mob ) {
		//the ones that split would hand the champion form to every piece
		return ChampionEnemy.canBeChampion(mob) && !(mob instanceof Swarm || mob instanceof Slime);
	}

	//nothing that steals, runs, hides, flies about or can't be fought
	public static boolean fair( Mob mob ) {
		return mob.alignment == Char.Alignment.ENEMY
				&& !Char.hasProp(mob, Char.Property.IMMOVABLE) && !Char.hasProp(mob, Char.Property.BOSS)
				&& !mob.rooted
				&& !(mob instanceof Thief || mob instanceof Snitch || mob instanceof Bat || mob instanceof Guard
					|| mob instanceof Mimic);
	}

	private Mob pick( ArrayList<Class<? extends Mob>> rotation ) {
		Mob mob;
		int tries = 0;
		do {
			if (rotation.isEmpty()) rotation.addAll( MobSpawner.getMobRotation( Dungeon.depth + 1 ) );
			mob = Reflection.newInstance( rotation.remove(0) );
			tries++;
		} while (!fair(mob) && tries < 10);
		DimensionalSundial.applyToNewMob( mob );
		return mob;
	}

	private static boolean anyLeader( ArrayList<Mob> foes ) {
		for (Mob mob : foes) if (canLead(mob)) return true;
		return false;
	}

	public void startWave( int number ) {
		wave = number;
		phase = FIGHT;

		int count = waveSize( number, hasAlly() );
		ArrayList<Class<? extends Mob>> rotation = new ArrayList<>();
		ArrayList<Mob> foes = new ArrayList<>();
		for (int i = 0; i < count; i++) foes.add( pick(rotation) );

		//the strongest of the last wave comes with a champion's strength. Applied by hand,
		//so the champion count of the dungeon stays where it was
		if (number == WAVES) {
			//the last one is swapped for another until somebody can lead
			for (int tries = 0; tries < 10 && !anyLeader(foes); tries++) foes.set( count - 1, pick(rotation) );
			Mob boss = null;
			for (Mob mob : foes) if (canLead(mob) && (boss == null || mob.HT > boss.HT)) boss = mob;
			if (boss != null) {
				if (Random.Int(2) == 0) Buff.affect( boss, ChampionEnemy.Giant.class );
				else                    Buff.affect( boss, ChampionEnemy.Blazing.class );
				GLog.w( Messages.get(ChampionEnemy.class, "warn") );
			}
		}

		//free ring cells, as far from you as that many will fit
		ArrayList<Integer> cells = new ArrayList<>();
		for (int far = SPAWN_DISTANCE; far >= 0; far -= 2) {
			PathFinder.buildDistanceMap( Dungeon.hero.pos, passable );
			cells.clear();
			for (int cell = 0; cell < length(); cell++) {
				if (passable[cell] && map[cell] != Terrain.PEDESTAL && Actor.findChar(cell) == null
						&& PathFinder.distance[cell] != Integer.MAX_VALUE && PathFinder.distance[cell] >= far) {
					cells.add(cell);
				}
			}
			if (cells.size() >= count) break;
		}
		Random.shuffle( cells );

		left = 0;
		for (Mob mob : foes) {
			mob.pos = -1;
			for (int i = 0; i < cells.size(); i++) {
				//the big ones need room around them
				if (Char.hasProp(mob, Char.Property.LARGE) && !openSpace[cells.get(i)]) continue;
				mob.pos = cells.remove(i);
				break;
			}
			//no room for it, so it stays out
			if (mob.pos == -1) continue;
			mob.state = mob.HUNTING;
			GameScene.add( mob );
			if (heroFOV[mob.pos]) Splash.at( DungeonTilemap.tileCenterToWorld( mob.pos ).offset( 0, 5 ), -PointF.PI/2, PointF.PI, 0xFFC9B27A, 8 );
			left++;
		}

		GLog.w( Messages.get(this, "wave_start", number, WAVES, left) );
	}

	//the prize for winning a wave
	public static Item reward( int wave ) {
		Item item;
		switch (wave) {
			case 1:
				do {
					item = Generator.random( Generator.Category.POTION );
				} while (Challenges.isItemBlocked(item));
				return item;
			case 2:
				do {
					item = Generator.random( Generator.Category.SCROLL );
				} while (item instanceof ScrollOfUpgrade);
				return item;
			default:
				//from the floor below this one
				int set = (Dungeon.depth + 1) / 5;
				item = Random.Int(2) == 0 ? Generator.randomWeapon(set) : Generator.randomArmor(set);
				item.level(1 + Dungeon.depth / 10);
				item.cursed = false;
				if (item instanceof Weapon && ((Weapon) item).hasCurseEnchant()) ((Weapon) item).enchant(null);
				if (item instanceof Armor && ((Armor) item).hasCurseGlyph()) ((Armor) item).inscribe(null);
				return item.identify();
		}
	}

	private void cleared() {
		int cell = PEDESTALS[wave - 1];
		drop( reward(wave), cell );
		if (wave >= WAVES && shard) drop( RelicShard.random( RelicShard.HIDDEN ), cell );
		if (heroFOV[cell]) CellEmitter.get(cell).start(Speck.factory(Speck.LIGHT), 0.05f, 12);
		Sample.INSTANCE.play( Assets.Sounds.LEVELUP );

		if (wave >= WAVES) {
			phase = DONE;
			GLog.p( Messages.get(this, "all_done") );
		} else {
			phase = BREAK;
			breakLeft = BREAK_TURNS;
			GLog.p( Messages.get(this, "wave_clear", wave) );
		}
	}

	//shut while a wave stands, open before the lever and in every break
	public boolean exitOpen() {
		return phase != FIGHT;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT && !exitOpen()) {
			GLog.w( Messages.get(this, "exit_shut") );
			return false;
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_WELL:
			case Terrain.EMPTY_DECO:
				return Messages.get(this, "lever_name");
			case Terrain.WALL_DECO:
				return Messages.get(this, "banner_name");
			case Terrain.PEDESTAL:
				return Messages.get(this, "pedestal_name");
		}
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_WELL:
				return Messages.get(this, "lever_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(this, "lever_down_desc");
			case Terrain.WALL_DECO:
				return Messages.get(this, "banner_desc");
			case Terrain.PEDESTAL:
				return Messages.get(this, "pedestal_desc");
		}
		return super.tileDesc(tile);
	}

	private static final String PHASE		= "phase";
	private static final String WAVE		= "wave";
	private static final String BREAK_LEFT	= "break_left";
	private static final String LEFT		= "left";
	private static final String SHARD		= "shard";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( WAVE, wave );
		bundle.put( BREAK_LEFT, breakLeft );
		bundle.put( LEFT, left );
		bundle.put( SHARD, shard );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		wave = bundle.getInt( WAVE );
		breakLeft = bundle.getInt( BREAK_LEFT );
		left = bundle.getInt( LEFT );
		shard = bundle.getBoolean( SHARD );
	}
}
