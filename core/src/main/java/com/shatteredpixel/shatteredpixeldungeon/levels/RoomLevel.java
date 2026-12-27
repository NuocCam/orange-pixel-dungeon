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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

//a single room of the room mode. A fight keeps the doors shut, any other room can be left at once
public class RoomLevel extends Level {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	//# wall, b a wall with a drain, ~ water, " high grass, , grass, d moss, < where you come in
	//the doors go in the second row. Six maps for battles, the last two for elites
	public static final String[][] MAPS = {
		{
			"###############",
			"##b#########b##",
			"##...........##",
			"#..~~.....~~..#",
			"#..~##...##~..#",
			"#...##...##...#",
			"#......d......#",
			"#..\"\".....\"\"..#",
			"#..\"##...##\"..#",
			"#...##...##...#",
			"#,...........,#",
			"##,....<....,##",
			"###############"
		}, {
			"###############",
			"##b#########b##",
			"#.............#",
			"#..\"\".....,,..#",
			"#..\"#.....#...#",
			"#...#.~~~.#...#",
			"#.....~~~.....#",
			"#...#.~~~.#...#",
			"#...#.....#\"..#",
			"#..,,.....\"\"..#",
			"#.............#",
			"##.....<.....##",
			"###############"
		}, {
			"###############",
			"###b#######b###",
			"#.............#",
			"#.,,.......,,.#",
			"#.............#",
			"#..####.####..#",
			"#.............#",
			"#..~~.....~~..#",
			"#..~~.###.~~..#",
			"#\"\"...###...\"\"#",
			"#\"...........\"#",
			"#......<......#",
			"###############"
		}, {
			"###############",
			"##b#########b##",
			"#....,...,....#",
			"#..#.......#..#",
			"#..#..~~~..#..#",
			"#..#..~~~..#..#",
			"#......d......#",
			"#\"\"..#...#..\"\"#",
			"#\"...#...#...\"#",
			"#..~.......~..#",
			"#..~~.....~~..#",
			"#......<......#",
			"###############"
		}, {
			"###############",
			"##b#########b##",
			"#.............#",
			"#..#...#...#..#",
			"#.......,.....#",
			"#....#~~~#....#",
			"#..#..~~~..#..#",
			"#......\"......#",
			"#..\"#.\"\"\".#\"..#",
			"#..\"\".....\"\"..#",
			"#.............#",
			"#......<......#",
			"###############"
		}, {
			"###############",
			"##b#########b##",
			"#~~.........~~#",
			"#~...##.##...~#",
			"#....#...#....#",
			"#.............#",
			"###..\"\"\"\"\"..###",
			"#....\"\"\"\"\"....#",
			"#....#...#....#",
			"#,...##.##...,#",
			"#~...........~#",
			"#~~....<....~~#",
			"###############"
		}, {
			"###############",
			"###b#######b###",
			"##...........##",
			"#...#.....#...#",
			"#.............#",
			"#..#..~~~..#..#",
			"#.....~~~.....#",
			"#..#..~~~..#..#",
			"#.............#",
			"#...#\",.,\"#...#",
			"#.............#",
			"##.....<.....##",
			"###############"
		}, {
			"###############",
			"##b#########b##",
			"#......d......#",
			"#.##.......##.#",
			"#.#..~~~~~..#.#",
			"#....~~~~~....#",
			"#\"\"....#....\"\"#",
			"#....~~~~~....#",
			"#.#..~~~~~..#.#",
			"#.##.......##.#",
			"#,...........,#",
			"#......<......#",
			"###############"
		}
	};

	//the quiet rooms: $ is for sale, k the keeper, p his pot, e the crystals, f the font
	private static final String[] SHOP_MAP = {
			"#############",
			"##b#######b##",
			"#...........#",
			"#..$$$.$$$..#",
			"#..$..k..$..#",
			"#...........#",
			"#.p.........#",
			"#.e.....,,..#",
			"#,....<....,#",
			"#############"
	};

	private static final String[] FONT_MAP = {
			"#############",
			"##b#######b##",
			"#...........#",
			"#..~~...~~..#",
			"#..~#...#~..#",
			"#.....f.....#",
			"#..~#...#~..#",
			"#..~~...~~..#",
			"#,....<....,#",
			"#############"
	};

	//what a font can offer, in the same order as the art on the sheet
	public static final int HEALTH = 0, SIGHT = 1, STORM = 2, FORGE = 3;
	private static final String[] BLESSINGS = {"health", "sight", "storm", "forge"};

	//the two the font offers, and whether one was taken
	public int[] blessings;
	public int font = -1;
	public boolean dry;

	//where the shop puts its things, only needed while it is built
	private ArrayList<Integer> stalls = new ArrayList<>();
	private int keeper, crystals;

	//one for each door, in the same order as RoomRun.doors
	public int[] doorCells;
	public boolean cleared;
	//enemies still to come
	public int wave;

	//turns each enemy has had no way to you
	private HashMap<Mob, Integer> stuck = new HashMap<>();

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks(SewerLevel.SEWER_TRACK_LIST, SewerLevel.SEWER_TRACK_CHANCES, false);
	}

	//whether this room has a fight, the shop and the blessing have none
	public boolean fight() {
		return RoomRun.type == RoomRun.BATTLE || RoomRun.type == RoomRun.ELITE || RoomRun.type == RoomRun.BOSS;
	}

	protected String[] layout() {
		if (RoomRun.type == RoomRun.SHOP)       return SHOP_MAP;
		if (RoomRun.type == RoomRun.BLESSING)   return FONT_MAP;
		return MAPS[RoomRun.type == RoomRun.ELITE ? MAPS.length-2 + Random.Int(2) : Random.Int(MAPS.length-2)];
	}

	@Override
	protected boolean build() {

		String[] layout = layout();
		setSize(layout[0].length(), layout.length);

		boolean mirrored = Random.Int(2) == 0;
		int entrance = 0;
		for (int cell = 0; cell < length(); cell++) {
			int x = cell % width();
			switch (layout[cell / width()].charAt(mirrored ? width()-1 - x : x)) {
				case '.':
					map[cell] = Terrain.EMPTY;
					break;
				case 'b':
					map[cell] = Terrain.WALL_DECO;
					break;
				case '~':
					map[cell] = Terrain.WATER;
					break;
				case '"':
					map[cell] = Terrain.HIGH_GRASS;
					break;
				case ',':
					map[cell] = Terrain.GRASS;
					break;
				case 'd':
					map[cell] = Terrain.EMPTY_DECO;
					break;
				case '<':
					entrance = cell;
					map[cell] = Terrain.ENTRANCE;
					break;
				case '$':
					map[cell] = Terrain.EMPTY_SP;
					stalls.add(cell);
					break;
				case 'k':
					map[cell] = Terrain.EMPTY_SP;
					keeper = cell;
					break;
				case 'p':
					map[cell] = Terrain.ALCHEMY;
					Blob.seed(cell, 1, Alchemy.class, this);
					break;
				case 'e':
					map[cell] = Terrain.EMPTY;
					crystals = cell;
					break;
				case 'f':
					map[cell] = Terrain.PEDESTAL;
					font = cell;
					break;
			}
		}
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

		cleared = !fight();
		wave = 0;
		int middle = width() + width()/2;
		doorCells = RoomRun.doors.length == 1 ? new int[]{middle} : new int[]{middle - 3, middle + 3};
		for (int i = 0; i < doorCells.length; i++) {
			int door = doorCells[i];
			map[door] = cleared ? Terrain.UNLOCKED_EXIT : Terrain.LOCKED_EXIT;
			transitions.add(new LevelTransition(this, door, LevelTransition.Type.REGULAR_EXIT,
					RoomRun.depthOf(Dungeon.room + 1), 0, LevelTransition.Type.REGULAR_ENTRANCE));

			DoorSign sign = new DoorSign();
			sign.type = RoomRun.doors[i];
			sign.pos(door - width(), this);
			customTiles.add(sign);
		}

		if (font != -1) {
			blessings = new int[]{Random.Int(4), Random.Int(3)};
			if (blessings[1] >= blessings[0]) blessings[1]++;
			Font art = new Font();
			art.pos(font, this);
			customTiles.add(art);
		}

		//a room is one screen, you take it in as you walk in
		if (RoomRun.omen == RoomRun.LIGHTLESS) viewDistance = 4;
		else                                   Arrays.fill(visited, true);

		return true;
	}

	@Override
	protected void createMobs() {
		if (RoomRun.type == RoomRun.SHOP) {
			Mob shopkeeper = new Shopkeeper();
			shopkeeper.pos = keeper;
			mobs.add(shopkeeper);
		}
		if (cleared) return;

		int room = (Dungeon.room-1) % 10 + 1;
		boolean elite = RoomRun.type == RoomRun.ELITE;
		int count = elite || room <= 3 ? Random.IntRange(2, 3)
				: room <= 6 ? Random.IntRange(3, 4) : Random.IntRange(4, 5);
		if (!elite && room >= 5 && Random.Int(4) == 0) wave = 2;

		ArrayList<Mob> foes = pick(count);
		if (elite) {
			Mob leader = foes.get(0);
			for (int tries = 0; tries < 20 && !ProvingPitLevel.canLead(leader); tries++) leader = pick(1).get(0);
			foes.set(0, leader);
			ChampionEnemy.makeChampion(leader);
		}

		for (Mob mob : foes) {
			ArrayList<Integer> cells = free(entrance(), 5, mob);
			if (cells.isEmpty()) continue;
			mob.pos = Random.element(cells);
			mobs.add(mob);
		}
	}

	private ArrayList<Mob> pick( int count ) {
		ArrayList<Class<? extends Mob>> rotation = new ArrayList<>();
		ArrayList<Mob> picked = new ArrayList<>();
		while (picked.size() < count) {
			if (rotation.isEmpty()) rotation = MobSpawner.getMobRotation(Dungeon.depth);
			picked.add(Reflection.newInstance(rotation.remove(0)));
		}
		return picked;
	}

	//free cells at least this far from a spot, with space for who is going there
	private ArrayList<Integer> free( int from, int far, Char ch ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (passable[cell] && distance(from, cell) >= far
					&& map[cell] != Terrain.ENTRANCE && map[cell] != Terrain.UNLOCKED_EXIT
					&& findMob(cell) == null && Actor.findChar(cell) == null
					&& (openSpace[cell] || !Char.hasProp(ch, Char.Property.LARGE))) {
				cells.add(cell);
			}
		}
		return cells;
	}

	//the normal ones skip what you can see, here that is nearly everything
	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> cells = free(entrance(), 0, ch);
		return cells.isEmpty() ? -1 : Random.element(cells);
	}

	@Override
	public int randomDestination( Char ch ) {
		ArrayList<Integer> cells = free(entrance(), 0, ch);
		return cells.isEmpty() ? ch.pos : Random.element(cells);
	}

	@Override
	protected void createItems() {
		if (RoomRun.type == RoomRun.SHOP) {
			Weapon weapon = (Weapon) Generator.random(Generator.wepTiers[1]);
			weapon.enchant(null);
			weapon.cursed = false;
			weapon.level(0);
			MissileWeapon thrown = (MissileWeapon) Generator.random(Generator.misTiers[1]);
			thrown.enchant(null);
			thrown.cursed = false;
			thrown.level(0);

			ArrayList<Item> stock = new ArrayList<>();
			stock.add((Random.Int(2) == 0 ? weapon : new LeatherArmor()).identify(false));
			stock.add(thrown.identify(false));
			stock.add(new PotionOfHealing());
			for (int i = 0; i < 2; i++) stock.add(Generator.random(Generator.Category.POTION));
			for (int i = 0; i < 2; i++) stock.add(Generator.random(Generator.Category.SCROLL));
			stock.add(new Food());
			for (int i = 0; i < stock.size(); i++) drop(stock.get(i), stalls.get(i)).type = Heap.Type.FOR_SALE;

			int region = (Dungeon.room-1) / 10 + 1;
			if (RoomRun.crystals != region) {
				RoomRun.crystals = region;
				drop(new EnergyCrystal().quantity(5), crystals);
			}
		}

		//a room with a fight pays when it is won
		if (cleared) {
			for (Item item : RoomRun.finds()) lay(item);
		}
	}

	//as near the middle as there is space
	private void lay( Item item ) {
		int middle = width()/2 + width()*(height()/2);
		int best = -1;
		for (int cell = 0; cell < length(); cell++) {
			if (passable[cell] && !water[cell] && map[cell] != Terrain.HIGH_GRASS
					&& map[cell] != Terrain.ENTRANCE && map[cell] != Terrain.UNLOCKED_EXIT && heaps.get(cell) == null
					&& map[cell] != Terrain.PEDESTAL && findMob(cell) == null
					&& (best == -1 || trueDistance(cell, middle) < trueDistance(best, middle))) {
				best = cell;
			}
		}
		drop(item, best);
	}

	//kept, so a second call doesn't start a second one
	private Actor director;

	//nothing respawns. The one actor here only watches the fight
	@Override
	public Actor addRespawner() {
		if (director == null) {
			director = new Actor() {
				{
					//the doors must open before your next turn
					actPriority = HERO_PRIO + 1;
				}

				@Override
				protected boolean act() {
					spend( TICK );
					tick();
					return true;
				}
			};
		}
		Actor.addDelayed( director, 1 );
		return director;
	}

	//once a turn
	public void tick() {
		//a level up on a dead hero would give health back
		if (!Dungeon.hero.isAlive()) return;
		if (!cleared) {
			if (wave > 0 && foes() <= 1) arrive();
			if (wave == 0 && foes() == 0) clear();
			else fetch();
		}
		//a save cut off between its two files can leave a won room unpaid
		if (cleared && fight()) pay();
	}

	private int foes() {
		int count = 0;
		for (Mob mob : mobs) {
			if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive()) count++;
		}
		return count;
	}

	private void arrive() {
		for (Mob mob : pick(wave)) {
			ArrayList<Integer> cells = free(Dungeon.hero.pos, 6, mob);
			//nowhere far enough yet, it tries again next turn
			if (cells.isEmpty()) return;
			mob.pos = Random.element(cells);
			mob.state = mob.HUNTING;
			GameScene.add(mob);
			wave--;
		}
		GLog.w(Messages.get(this, "wave"));
	}

	//an enemy you can't get at would keep the doors shut for good, so it is moved next to one
	private void fetch() {
		for (Mob mob : mobs) {
			if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive()
					|| Char.hasProp(mob, Char.Property.IMMOVABLE)) continue;

			PathFinder.buildDistanceMap(Dungeon.hero.pos,
					Char.hasProp(mob, Char.Property.LARGE) ? BArray.and(passable, openSpace, null) : passable);
			if (PathFinder.distance[mob.pos] != Integer.MAX_VALUE) {
				stuck.remove(mob);
				continue;
			}

			Integer turns = stuck.get(mob);
			stuck.put(mob, turns == null ? 1 : turns+1);
			if (stuck.get(mob) < 50) continue;

			for (int cell : free(entrance(), 0, mob)) {
				if (adjacent(cell, doorCells[0])) {
					mob.pos = cell;
					if (mob.sprite != null) mob.sprite.place(cell);
					occupyCell(mob);
					mob.beckon(Dungeon.hero.pos);
					stuck.remove(mob);
					break;
				}
			}
		}
	}

	public void clear() {
		if (cleared) return;
		cleared = true;

		for (Item item : loot()) lay(item);

		for (int door : doorCells) {
			set(door, Terrain.UNLOCKED_EXIT, this);
			GameScene.updateMap(door);
		}
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		Dungeon.observe();
		GLog.p(Messages.get(this, "cleared"));

		pay();
	}

	//what a won fight leaves behind
	protected ArrayList<Item> loot() {
		ArrayList<Item> loot = RoomRun.finds();
		boolean elite = RoomRun.type == RoomRun.ELITE;
		//sure gear takes the place of a random find
		int random = elite ? 2 : 1;
		for (Item item : loot) {
			if (item instanceof Weapon || item instanceof Armor) random--;
		}
		for (int i = 0; i < random; i++) {
			Item item = Generator.random();
			if (item.isUpgradable() && item.level() > 1) item.level(1);
			loot.add(item);
		}
		loot.add(new Gold().random());
		if (elite && Random.Int(100) < 15) loot.add(new ScrollOfUpgrade());
		for (int i = Random.IntRange(1, 2); i > 0; i--) loot.add(new Dewdrop());
		return loot;
	}

	//obols and experience, once a room. Kept in the run, so they are saved together with you
	private void pay() {
		if (RoomRun.paid >= Dungeon.room) return;
		RoomRun.paid = Dungeon.room;

		if (RoomRun.type == RoomRun.BOSS) {
			RoomRun.purse += 10;
			RoomRun.bosses++;
		} else if (fight()) {
			boolean elite = RoomRun.type == RoomRun.ELITE;
			RoomRun.purse += (elite ? 3 : 1) + (RoomRun.omen == RoomRun.HUNGRY ? 1 : 0);
			if (elite) RoomRun.elites++;
		}

		int room = (Dungeon.room-1) % 10 + 1;
		int exp = room <= 4 ? 7 : room <= 9 ? 3 : 0;
		if (exp > 0) {
			if (Dungeon.hero.sprite != null) {
				Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), FloatingText.EXPERIENCE);
			}
			Dungeon.hero.earnExp(exp, getClass());
		}
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.REGULAR_EXIT || !cleared) return false;
		//quiet rooms pay on the way out
		pay();
		return super.activateTransition( hero, transition );
	}

	//tapping the sign over a door says what is behind it
	public boolean readSign( int cell ) {
		for (CustomTilemap sign : customTiles) {
			if (sign instanceof DoorSign && sign.tileX + sign.tileY*width() == cell) {
				GLog.i(((DoorSign) sign).desc(0, 0));
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean canUseSpot( Hero hero, int cell ) {
		return cell == font && !dry;
	}

	@Override
	public void useSpot( Hero hero, int cell ) {
		hero.curAction = null;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				String text = Messages.get(RoomLevel.class, "font_ask");
				String[] options = new String[blessings.length];
				for (int i = 0; i < blessings.length; i++) {
					String name = BLESSINGS[blessings[i]];
					options[i] = Messages.get(RoomLevel.class, name);
					text += "\n\n_" + options[i] + ":_ " + Messages.get(RoomLevel.class, name + "_desc");
					if (useless(blessings[i])) text += " " + Messages.get(RoomLevel.class, "useless");
				}
				Image icon = new Image(Assets.Environment.MAYHEM_ROOMS,
						blessings[0]*3*DungeonTilemap.SIZE, DungeonTilemap.SIZE, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
				GameScene.show(new WndOptions(icon, Messages.get(Font.class, "name"), text, options) {
					@Override
					protected void onSelect( int index ) {
						if (blessings[index] == FORGE) {
							forge();
						} else {
							bless(blessings[index]);
							if (blessings[index] == SIGHT) {
								GLog.i(ahead());
								GameScene.show(new WndMessage(ahead()));
							}
						}
					}
				});
			}
		});
	}

	//the forge asks what to work on first
	private void forge() {
		GameScene.show(new WndOptions(Messages.get(this, "forge"), Messages.get(this, "forge_desc"),
				Messages.get(this, "forge_enchant"), Messages.get(this, "forge_move")) {
			@Override
			protected void onSelect( int index ) {
				GameScene.selectItem(index == 0 ? enchanter : mover(null));
			}

			@Override
			protected boolean enabled( int index ) {
				if (index == 0) return true;
				for (Item from : Dungeon.hero.belongings) {
					if (!movable(from, null)) continue;
					for (Item to : Dungeon.hero.belongings) {
						if (movable(to, from)) return true;
					}
				}
				return false;
			}
		});
	}

	//nothing for it to do right now, it can be taken anyway
	public boolean useless( int kind ) {
		Hero hero = Dungeon.hero;
		switch (kind) {
			case HEALTH:
				//the same ailments a potion of healing cures
				return hero.HP >= hero.HT
						&& hero.buff(Poison.class) == null && hero.buff(Cripple.class) == null
						&& hero.buff(Weakness.class) == null && hero.buff(Vulnerable.class) == null
						&& hero.buff(Bleeding.class) == null && hero.buff(Bifrost.class) == null
						&& hero.buff(Blindness.class) == null && hero.buff(Drowsy.class) == null
						&& hero.buff(Slow.class) == null && hero.buff(Vertigo.class) == null;
			case SIGHT:
				//there is always news of the doors, except right before the boss
				if (Dungeon.room % 10 != 9) return false;
				for (Item item : hero.belongings) {
					if (!item.isIdentified() || ScrollOfRemoveCurse.uncursable(item)) return false;
				}
				return true;
			case STORM:
				return RoomTracker.charged(hero);
			default:
				for (Item item : hero.belongings) {
					if (ScrollOfEnchantment.enchantable(item)) return false;
				}
				return true;
		}
	}

	//all but the forge, which needs an item picked
	public void bless( int kind ) {
		Hero hero = Dungeon.hero;
		if (kind == HEALTH) {
			hero.HP = hero.HT;
			PotionOfHealing.cure(hero);
		} else if (kind == SIGHT) {
			ArrayList<Item> carried = new ArrayList<>();
			for (Item item : hero.belongings) carried.add(item);
			for (Item item : carried) {
				if (!item.isIdentified()) ScrollOfIdentify.IDItem(item);
			}
			ScrollOfRemoveCurse.uncurse(hero, carried.toArray(new Item[0]));
		} else if (kind == STORM) {
			//long enough to fill even the slowest ones
			RoomTracker.chargeTurns(hero, 2000);
			Item.updateQuickslot();
		}
		drain();
	}

	//names the doors two rooms ahead
	public String ahead() {
		if (Dungeon.room % 10 == 9) return Messages.get(RoomLevel.class, "ahead_none");

		String text = "";
		for (int i = 0; i < RoomRun.doors.length; i++) {
			int[] next = RoomRun.doorsAhead(i);
			String found = Messages.get(DoorSign.class, DoorSign.NAMES[next[0]]);
			if (next.length > 1) found += ", " + Messages.get(DoorSign.class, DoorSign.NAMES[next[1]]);
			if (i > 0) text += "\n";
			text += Messages.get(RoomLevel.class, "ahead",
					Messages.get(DoorSign.class, DoorSign.NAMES[RoomRun.doors[i]]), found);
		}
		return text;
	}

	public final WndBag.ItemSelector enchanter = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(RoomLevel.class, "enchant_prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return ScrollOfEnchantment.enchantable(item);
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null) return;
			if (item instanceof Weapon) ((Weapon) item).enchant();
			else                        ((Armor) item).inscribe();
			Item.updateQuickslot();
			drain();
		}
	};

	//first what to take the upgrades from, then where they go
	public WndBag.ItemSelector mover( final Item from ) {
		return new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(RoomLevel.class, from == null ? "move_from" : "move_to");
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return movable(item, from);
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null) return;
				if (from == null) GameScene.selectItem(mover(item));
				else              move(from, item);
			}
		};
	}

	//without a source, if upgrades can be taken from it. With one, if they can go there
	public static boolean movable( Item item, Item from ) {
		if (!(item instanceof MeleeWeapon || item instanceof Armor) || !item.isIdentified() || item.cursed) return false;
		if (from == null) return item.trueLevel() > 0;
		return item != from && (item instanceof Armor) == (from instanceof Armor);
	}

	//both stay yours, only the levels go over
	public void move( Item from, Item to ) {
		to.level(to.trueLevel() + from.trueLevel());
		from.level(0);
		//a seal holds one of them, or moving the seal would make it twice
		if (from instanceof Armor && ((Armor) from).checkSeal() != null) ((Armor) from).checkSeal().level(0);
		//level() alone leaves the wand in a staff behind
		if (from instanceof MagesStaff) ((MagesStaff) from).updateWand(false);
		if (to instanceof MagesStaff) ((MagesStaff) to).updateWand(false);
		Item.updateQuickslot();
		drain();
	}

	private void drain() {
		dry = true;
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		GLog.p(Messages.get(RoomLevel.class, "drained"));
	}

	//only the few dewdrops a fight pays, grass gives none
	@Override
	public float grassLootMultiplier() {
		return 0;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		SewerLevel.addSewerVisuals(this, visuals);
		if (font != -1) {
			//draws nothing itself, it only moves the light on the font
			visuals.add(new Gizmo() {
				private float time;
				private int shown;

				@Override
				public void update() {
					time += Game.elapsed;
					//one row down on the sheet, three frames for each blessing and the dry one last
					int frame = dry ? 28 : 16 + 3*blessings[0] + (int)(time*2) % 3;
					if (frame == shown) return;
					shown = frame;
					for (CustomTilemap tile : customTiles) {
						if (tile instanceof Font) ((Font) tile).frame(frame);
					}
				}
			});
		}
		return visuals;
	}

	//drawn over the fog, or the wall above a door would hide its sign
	@Override
	public Group addWallVisuals() {
		super.addWallVisuals();
		for (CustomTilemap sign : customTiles) {
			if (sign instanceof DoorSign) {
				Image image = new Image(Assets.Environment.MAYHEM_ROOMS,
						((DoorSign) sign).type * DungeonTilemap.SIZE, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
				image.x = sign.tileX * DungeonTilemap.SIZE;
				image.y = sign.tileY * DungeonTilemap.SIZE;
				GameScene.effectOverFog(image);
			}
		}
		return wallVisuals;
	}

	@Override
	public String tileName( int tile ) {
		//the doors are exits to the game, but not stairs
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(SewerLevel.class, "water_name");
			case Terrain.ENTRANCE:
				return Messages.get(this, "entrance_name");
			case Terrain.LOCKED_EXIT:
				return Messages.get(this, "shut_name");
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(this, "door_name");
		}
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.ENTRANCE:
				return Messages.get(this, "entrance_desc");
			case Terrain.LOCKED_EXIT:
				return Messages.get(this, "shut");
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(this, "door_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(SewerLevel.class, "empty_deco_desc");
		}
		return super.tileDesc(tile);
	}

	private static final String DOOR_CELLS	= "door_cells";
	private static final String CLEARED		= "cleared";
	private static final String WAVE		= "wave";
	private static final String FONT		= "font";
	private static final String BLESSING		= "blessings";
	private static final String DRY			= "dry";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DOOR_CELLS, doorCells );
		bundle.put( CLEARED, cleared );
		bundle.put( WAVE, wave );
		if (font != -1) {
			bundle.put( FONT, font );
			bundle.put( BLESSING, blessings );
			bundle.put( DRY, dry );
		}
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		doorCells = bundle.getIntArray( DOOR_CELLS );
		cleared = bundle.getBoolean( CLEARED );
		wave = bundle.getInt( WAVE );
		if (bundle.contains( FONT )) {
			font = bundle.getInt( FONT );
			blessings = bundle.getIntArray( BLESSING );
			dry = bundle.getBoolean( DRY );
		}
		if (RoomRun.omen == RoomRun.LIGHTLESS) viewDistance = 4;
	}

	//the light over the pedestal
	public static class Font extends CustomTilemap {

		{
			texture = Assets.Environment.MAYHEM_ROOMS;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			//dry until the level says which light it holds
			v.map( new int[]{28}, 1 );
			return v;
		}

		public void frame( int frame ) {
			if (vis != null) vis.map( new int[]{frame}, 1 );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get(this, "desc");
		}
	}

	//what waits behind the door below it
	public static class DoorSign extends CustomTilemap {

		//in the order of the room types, the same as on the sheet
		private static final String[] NAMES = {"battle", "elite", "shop", "blessing", "boss"};

		public int type;

		{
			texture = Assets.Environment.MAYHEM_ROOMS;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map( new int[]{type}, 1 );
			return v;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get(this, NAMES[type]);
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get(this, NAMES[type] + "_desc");
		}

		private static final String TYPE = "type";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( TYPE, type );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			type = bundle.getInt( TYPE );
		}
	}
}
