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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.FreedCaptive;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Masterwork;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.FoodPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.VialOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatshield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HandAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomTracker;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.WoundedGnoll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndAugmentPick;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBlacksmith;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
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

import java.io.IOException;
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

	//the quiet rooms: $ is for sale, h the sand for an hourglass, R his best thing, k the keeper, p his pot, e the crystals
	//B a bookshelf, o a barrel, _ a laid floor, f the font
	private static final String[] SHOP_MAP = {
			"#############",
			"##b##BBB##b##",
			"#o..__k_h..o#",
			"#._$_$_$_$_.#",
			"#._________.#",
			"#.$_$_R_$_$.#",
			"#._________.#",
			"#.$_$_$_$_$.#",
			"#.p......oo.#",
			"#.e...<....,#",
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

	//F the furnace, k the smith, S a statue
	//c crate, s sacks, n candles, w a bench with his work, t and T the coal, q the water
	private static final String[] SMITH_MAP = {
			"#############",
			"##b#######b##",
			"#cs_kF_tT_qc#",
			"#._________.#",
			"#._w_____w_.#",
			"#._________.#",
			"#._w_____w_.#",
			"#...........#",
			"#n....<....n#",
			"#############"
	};

	private static final String[] MASTER_MAP = {
			"#############",
			"##b#b###b#b##",
			"#cs_kF_tT_qc#",
			"#___________#",
			"#__w_____w__#",
			"#___________#",
			"#__w_____w__#",
			"#___________#",
			"#n....<....n#",
			"#############"
	};

	//what a font can offer, in the same order as the art on the sheet
	public static final int HEALTH = 0, SIGHT = 1, STORM = 2, FORGE = 3;
	private static final String[] BLESSINGS = {"health", "sight", "storm", "forge"};

	//the two the font offers, and whether one was taken
	public int[] blessings;
	public int font = -1;
	public boolean dry;

	//the smith works once, and a master's work may come out a masterwork
	public boolean forged, masterwork;

	//where the shop puts its things, only needed while it is built
	private ArrayList<Integer> stalls = new ArrayList<>();
	private int keeper, crystals, sandStall;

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

	//whether this room has a fight, the shop, the blessing and the smiths have none
	public boolean fight() {
		return RoomRun.type == RoomRun.BATTLE || RoomRun.type == RoomRun.ELITE || RoomRun.type == RoomRun.BOSS;
	}

	protected String[] layout() {
		if (RoomRun.type == RoomRun.SHOP)       return SHOP_MAP;
		if (RoomRun.type == RoomRun.BLESSING)   return FONT_MAP;
		if (RoomRun.type == RoomRun.SMITH)      return SMITH_MAP;
		if (RoomRun.type == RoomRun.MASTER)     return MASTER_MAP;
		return MAPS[RoomRun.type == RoomRun.ELITE ? MAPS.length-2 + Random.Int(2) : Random.Int(MAPS.length-2)];
	}

	@Override
	protected boolean build() {

		String[] layout = layout();
		setSize(layout[0].length(), layout.length);

		//a smith isnt mirrored, or the troll would have his back to the fire
		boolean mirrored = Random.Int(2) == 0 && layout != SMITH_MAP && layout != MASTER_MAP;
		if (layout == SMITH_MAP || layout == MASTER_MAP) {
			Smithy smithy = new Smithy();
			smithy.setRect(1, 2, 11, 7);
			customTiles.add(smithy);
			if (layout == MASTER_MAP) RoomDecor.addBig(this, 6 + 5*width(), RoomDecor.RUG);
		}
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
				case 'R':
					map[cell] = Terrain.PEDESTAL;
					stalls.add(cell);
					break;
				case 'B':
					map[cell] = Terrain.BOOKSHELF;
					break;
				case 'o':
					map[cell] = Terrain.REGION_DECO;
					break;
				case 'k':
					map[cell] = Terrain.EMPTY_SP;
					keeper = cell;
					break;
				case 'h':
					map[cell] = Terrain.EMPTY_SP;
					sandStall = cell;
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
				case '_':
					map[cell] = Terrain.EMPTY_SP;
					break;
				case 'c': case 's': case 'n':
					map[cell] = Terrain.CUSTOM_DECO;
					RoomDecor decor = new RoomDecor();
					char c = layout[cell / width()].charAt(x);
					decor.set(c == 'c' ? RoomDecor.CRATE : c == 's' ? RoomDecor.SACKS : RoomDecor.CANDLES);
					decor.pos(cell, this);
					customTiles.add(decor);
					break;
				case 'w': case 't': case 'T': case 'q':
					map[cell] = Terrain.CUSTOM_DECO;
					break;
				case 'F':
					map[cell] = Terrain.CUSTOM_DECO;
					SmithFurnace furnace = new SmithFurnace();
					furnace.pos(cell, this);
					customTiles.add(furnace);
					break;
				default:
					extra(layout[cell / width()].charAt(mirrored ? width()-1 - x : x), cell);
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
			//blessed hands shows a third
			if (RoomRun.web.contains("blessed_hands")) {
				int third;
				do {
					third = Random.Int(4);
				} while (third == blessings[0] || third == blessings[1]);
				blessings = new int[]{blessings[0], blessings[1], third};
			}
			Font art = new Font();
			art.pos(font, this);
			customTiles.add(art);
		}

		if (RoomRun.type == RoomRun.MASTER) masterwork = Random.Int(10) < 6;

		//a room is one screen, you take it in as you walk in
		if (RoomRun.omen == RoomRun.LIGHTLESS) viewDistance = 4;
		else                                   Arrays.fill(visited, true);

		return true;
	}

	//a letter of a map which only the level itself knows
	protected void extra( char c, int cell ) {
	}

	@Override
	protected void createMobs() {
		if (RoomRun.type == RoomRun.SHOP) {
			Mob shopkeeper = new Shopkeeper();
			shopkeeper.pos = keeper;
			mobs.add(shopkeeper);
		}
		if (RoomRun.type == RoomRun.SMITH || RoomRun.type == RoomRun.MASTER) {
			Mob smith = new Smith();
			smith.pos = keeper;
			mobs.add(smith);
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
			DimensionalSundial.applyToNewMob(mob);
			mobs.add(mob);
		}

		if (RoomRun.type == RoomRun.BATTLE && RoomRun.gnoll != 0) gnoll();
	}

	//the one from the event room is back, by your side or for your hide
	private void gnoll() {
		boolean fed = RoomRun.gnoll == WoundedGnoll.FED;
		for (int i = !fed && (Dungeon.room-1) % 10 + 1 >= 6 ? 2 : 1; i > 0; i--) {
			Mob gnoll = fed ? new FreedCaptive() : new Gnoll();
			ArrayList<Integer> cells = free(entrance(), fed ? 1 : 5, gnoll);
			if (fed) {
				for (int c = cells.size()-1; c >= 0; c--) {
					if (!adjacent(cells.get(c), entrance())) cells.remove(c);
				}
			}
			if (cells.isEmpty()) continue;
			gnoll.pos = Random.element(cells);
			if (!fed) {
				gnoll.state = gnoll.HUNTING;
				gnoll.aggro(Dungeon.hero);
				DimensionalSundial.applyToNewMob(gnoll);
			}
			mobs.add(gnoll);
		}
		GLog.i(Messages.get(WoundedGnoll.class, fed ? "friend" : "foe"));
		RoomRun.gnoll = 0;
	}

	public ArrayList<Mob> pick( int count ) {
		ArrayList<Class<? extends Mob>> rotation = new ArrayList<>();
		ArrayList<Mob> picked = new ArrayList<>();
		while (picked.size() < count) {
			if (rotation.isEmpty()) rotation = MobSpawner.getMobRotation(Dungeon.depth);
			picked.add(Reflection.newInstance(rotation.remove(0)));
		}
		return picked;
	}

	//where nothing and nobody may be put, a puzzle's vault
	public boolean offLimits( int cell ) {
		return false;
	}

	//free cells at least this far from a spot, with space for who is going there
	private ArrayList<Integer> free( int from, int far, Char ch ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (passable[cell] && !offLimits(cell) && distance(from, cell) >= far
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
			weapon.enchant();
			weapon.cursed = false;
			weapon.level(0);
			MissileWeapon thrown = (MissileWeapon) Generator.random(Generator.misTiers[1]);
			thrown.enchant(null);
			thrown.cursed = false;
			thrown.level(0);

			Item rare = Generator.random(Random.oneOf(Generator.Category.WAND, Generator.Category.RING, Generator.Category.ARTIFACT));
			rare.level(0);
			rare.cursed = false;
			//the bag which takes the most off you, a new kind or a bigger one of yours
			Item bag = null;
			int best = -1;
			for (Bag offer : new Bag[]{new ScrollHolder(), new PotionBandolier(), new MagicalHolster(),
					new VelvetPouch(), new FoodPouch()}) {
				Bag yours = offer.yours(Dungeon.hero.belongings);
				if (yours != null && yours.slots() == yours.fullSize()) continue;
				int takes = 0;
				for (Item item : Dungeon.hero.belongings.backpack.items) {
					if (offer.canHold(item)) takes++;
				}
				//a full one of yours beats one youd hardly use
				if (yours != null && yours.items.size() >= yours.capacity()) takes += yours.items.size();
				int score = 2*takes + (yours == null ? 1 : 0);
				if (score > best) {
					best = score;
					bag = offer;
				}
			}

			//gear, then things to drink and read around the rare one, then supplies
			ArrayList<Item> stock = new ArrayList<>();
			stock.add(weapon.identify(false));
			stock.add(new LeatherArmor().inscribe().identify(false));
			stock.add(thrown.identify(false));
			stock.add(bag != null ? bag : new Honeypot());
			stock.add(new PotionOfHealing());
			stock.add(Generator.random(Generator.Category.POTION));
			stock.add(rare.identify(false));
			for (int i = 0; i < 2; i++) stock.add(Generator.random(Generator.Category.SCROLL));
			stock.add(Generator.random(Generator.Category.POTION));
			stock.add(new Food());
			Bag pack = Dungeon.hero.belongings.backpack;
			stock.add(pack.slots() < pack.fullSize() ? new Belongings.Backpack() : new Food());
			stock.add(new Bomb.DoubleBomb());
			stock.add(Random.Int(2) == 0 ? new Stylus() : new StoneOfAugmentation());
			for (int i = 0; i < stock.size(); i++) drop(stock.get(i), stalls.get(i)).type = Heap.Type.FOR_SALE;
			//its own place by the keeper, every stall is taken
			TimekeepersHourglass hourglass = Dungeon.hero.belongings.getItem(TimekeepersHourglass.class);
			if (hourglass != null && hourglass.takesSand()) {
				drop(new TimekeepersHourglass.sandBag(), sandStall).type = Heap.Type.FOR_SALE;
			}

			int region = (Dungeon.room-1) / 10 + 1;
			if (RoomRun.crystals != region) {
				RoomRun.crystals = region;
				drop(new EnergyCrystal().quantity(5), crystals);
			}
		}

		//its there from the start, the doors stay shut until you earned it
		for (Item item : cleared ? RoomRun.finds() : loot()) lay(item);

		DriedRose rose = Dungeon.hero.belongings.getItem(DriedRose.class);
		if (!fight() && rose != null && rose.takesPetal()) lay(new DriedRose.Petal());
	}

	//anywhere dry with some space around. Never on a laid floor, it would look like its for sale
	protected void lay( Item item ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int space = 3; space > 0 && cells.isEmpty(); space--) {
			for (int cell = 0; cell < length(); cell++) {
				if (!passable[cell] || offLimits(cell) || water[cell] || findMob(cell) != null || distance(cell, entrance()) < space
						|| map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.UNLOCKED_EXIT
						|| map[cell] == Terrain.PEDESTAL || map[cell] == Terrain.EMPTY_SP) continue;
				boolean near = false;
				for (Heap heap : heaps.valueList()) near |= distance(cell, heap.pos) < space;
				if (!near) cells.add(cell);
			}
		}
		drop(item, Random.element(cells));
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

		//an augment to pick waits for a won room
		RoomTracker tracker = Dungeon.hero.buff(RoomTracker.class);
		if (cleared && tracker != null && tracker.pending > 0 && !tracker.hidden
				&& ShatteredPixelDungeon.scene() instanceof GameScene) {
			//windows belong on the render thread, and by then another turn may have queued one
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (!(ShatteredPixelDungeon.scene() instanceof GameScene) || GameScene.showingWindow()
							|| !Dungeon.hero.isAlive() || tracker.pending <= 0 || tracker.hidden) return;
					Dungeon.hero.interrupt();
					GameScene.show(new WndAugmentPick(0.6f));
				}
			});
		}
	}

	private int foes() {
		int count = 0;
		for (Mob mob : mobs) {
			if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive()) count++;
		}
		return count;
	}

	public void arrive() {
		for (Mob mob : pick(wave)) {
			//nowhere far enough yet, it tries again next turn
			if (!arrive(mob, 6)) return;
			wave--;
		}
		GLog.w(Messages.get(this, "wave"));
	}

	//one more enemy mid fight, false if there is no space this far from you
	public boolean arrive( Mob mob, int far ) {
		ArrayList<Integer> cells = free(Dungeon.hero.pos, far, mob);
		if (cells.isEmpty()) return false;
		mob.pos = Random.element(cells);
		mob.state = mob.HUNTING;
		DimensionalSundial.applyToNewMob(mob);
		GameScene.add(mob);
		return true;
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

		for (int door : doorCells) {
			set(door, Terrain.UNLOCKED_EXIT, this);
			GameScene.updateMap(door);
		}
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		Dungeon.observe();
		GLog.p(Messages.get(this, "cleared"));

		reward();
	}

	//what winning the fight brings
	protected void reward() {
		pay();
	}

	//what lies around in a room with a fight
	private ArrayList<Item> loot() {
		ArrayList<Item> loot = RoomRun.finds();
		boolean elite = RoomRun.type == RoomRun.ELITE;
		//sure gear takes the place of a random find
		int random = elite ? 2 : 1;
		for (Item item : loot) {
			if (item instanceof Weapon || item instanceof Armor) random--;
		}
		if (elite && !RoomRun.artifactGiven) {
			//one youve not had, or none if they are all gone
			Artifact artifact = Generator.randomArtifact();
			if (artifact != null) {
				artifact.level(0);
				artifact.cursed = false;
				loot.add(artifact.identify(false));
				RoomRun.artifactGiven = true;
				random--;
			}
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
		if (fight()) RoomTracker.won(Dungeon.hero);

		if (RoomRun.type == RoomRun.BOSS) {
			RoomRun.purse += 10;
			RoomRun.bosses++;
		} else if (fight()) {
			boolean elite = RoomRun.type == RoomRun.ELITE;
			RoomRun.purse += (elite ? 3 : 1) + (RoomRun.omen == RoomRun.HUNGRY ? 1 : 0);
			if (elite) {
				RoomRun.elites++;
				Buff.affect(Dungeon.hero, RoomTracker.class).rerolls++;
			}
		}

		int room = (Dungeon.room-1) % 10 + 1;
		int exp = room <= 4 ? 10 : room <= 9 ? 6 : 0;
		//only a fight gives it, in a quiet room just what you kill
		if (exp > 0 && fight()) {
			if (Dungeon.hero.sprite != null) {
				Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), FloatingText.EXPERIENCE);
			}
			Dungeon.hero.earnExp(exp, getClass());
		}
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.REGULAR_EXIT || !cleared) return false;
		//a quiet room counts as done on the way out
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
			//a vial of blood makes it more, and slow
			if (VialOfBlood.delayBurstHealing()) {
				Buff.affect(hero, Healing.class).setHeal(hero.HT, 0, VialOfBlood.maxHealPerTurn(), true);
			} else {
				hero.HP = hero.HT;
			}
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
			if (i > 0) text += "\n";
			text += ahead(i);
		}
		return text;
	}

	private static String ahead( int door ) {
		int[] next = RoomRun.doorsAhead(door);
		String found = Messages.get(DoorSign.class, DoorSign.NAMES[next[0]]);
		if (next.length > 1) found += ", " + Messages.get(DoorSign.class, DoorSign.NAMES[next[1]]);
		return Messages.get(RoomLevel.class, "ahead",
				Messages.get(DoorSign.class, DoorSign.NAMES[RoomRun.doors[door]]), found);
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

	public final WndBag.ItemSelector anvil = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Smith.class, "pick");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return item.isUpgradable() && item.isIdentified() && !item.cursed;
		}

		@Override
		public void onSelect( final Item item ) {
			//a second window could still be open
			if (item == null || forged) return;
			//the master says so before you spend him on one that can't
			if (RoomRun.type == RoomRun.MASTER && !Masterwork.allowed(item)) {
				GameScene.show(new WndOptions(new BlacksmithSprite(),
						Messages.titleCase(Messages.get(Blacksmith.class, "name")),
						Messages.capitalize(Messages.get(Smith.class, "only_up", item.name())),
						Messages.get(WndBlacksmith.class, "masterwork_yes"),
						Messages.get(WndBlacksmith.class, "masterwork_no")) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0 && !forged) hammer(item);
					}
				});
			} else {
				hammer(item);
			}
		}
	};

	public void hammer( Item item ) {
		forged = true;
		//a plain upgrade can lose the enchantment or glyph from +4 on
		if (item instanceof Weapon && ((Weapon) item).hasGoodEnchant()) {
			Weapon w = (Weapon) item;
			w.upgrade(true);
			//upgrade(true) skips the repair a scroll would do
			if (w.enchantment instanceof Crystal) ((Crystal) w.enchantment).repair(w, false, 100);
		} else if (item instanceof Armor && ((Armor) item).hasGoodGlyph()) {
			((Armor) item).upgrade(true);
		} else {
			item.upgrade();
		}

		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		ScrollOfUpgrade.upgrade(Dungeon.hero);
		Item.evoke(Dungeon.hero);
		Item.updateQuickslot();

		if (masterwork && Masterwork.allowed(item)) {
			Masterwork.mark(item);
			Enchanting.show(Dungeon.hero, item);
			if (Dungeon.hero.sprite.visible) {
				new Flare(6, 32).color(0xE46222, true).show(Dungeon.hero.sprite, 3f);
			}
			GLog.p(Messages.capitalize(Messages.get(Smith.class, "masterworked", item.name())));
		} else {
			GLog.i(Messages.capitalize(Messages.get(Smith.class, "upped", item.name())));
		}

		//saved at once, or killing the game would show the master's roll for free
		try {
			Dungeon.saveAll();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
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
		for (CustomTilemap tile : customTiles) {
			if (tile instanceof SmithFurnace) visuals.add(new FrozenLevel.Furnace(tile.tileX + tile.tileY*width()));
			if (tile instanceof Smithy) {
				//only to look at
				Item[] work = RoomRun.type == RoomRun.MASTER
						? new Item[]{new Greatsword(), new WarHammer(), new Greatshield(), new PlateArmor()}
						: new Item[]{new Shortsword(), new HandAxe(), new RoundShield(), new LeatherArmor()};
				int[] benches = {3 + 4*width(), 9 + 4*width(), 3 + 6*width(), 9 + 6*width()};
				for (int i = 0; i < work.length; i++) {
					ItemSprite sprite = new ItemSprite(work[i]);
					visuals.add(sprite);
					sprite.place(benches[i]);
				}
			}
		}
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
			case Terrain.REGION_DECO:
				return Messages.get(SewerLevel.class, "region_deco_name");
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
			case Terrain.BOOKSHELF:
				return Messages.get(SewerLevel.class, "bookshelf_desc");
			case Terrain.REGION_DECO:
				return Messages.get(SewerLevel.class, "region_deco_desc");
		}
		return super.tileDesc(tile);
	}

	private static final String DOOR_CELLS	= "door_cells";
	private static final String CLEARED		= "cleared";
	private static final String WAVE		= "wave";
	private static final String FONT		= "font";
	private static final String BLESSING		= "blessings";
	private static final String DRY			= "dry";
	private static final String FORGED		= "forged";
	private static final String MASTERWORK	= "masterwork";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DOOR_CELLS, doorCells );
		bundle.put( CLEARED, cleared );
		bundle.put( WAVE, wave );
		bundle.put( FORGED, forged );
		bundle.put( MASTERWORK, masterwork );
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
		forged = bundle.getBoolean( FORGED );
		masterwork = bundle.getBoolean( MASTERWORK );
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

	//the troll from the caves, with none of his quest or favor
	public static class Smith extends NPC {

		{
			spriteClass = BlacksmithSprite.class;

			properties.add(Property.IMMOVABLE);
		}

		@Override
		public String name() {
			return Messages.get(Blacksmith.class, "name");
		}

		@Override
		public String description() {
			return Messages.get(Blacksmith.class, "desc");
		}

		@Override
		public boolean interact( Char c ) {
			sprite.turnTo(pos, c.pos);
			if (c != Dungeon.hero) return true;

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					final RoomLevel level = (RoomLevel) Dungeon.level;
					boolean work = false;
					for (Item item : Dungeon.hero.belongings) {
						work |= level.anvil.itemSelectable(item);
					}
					if (level.forged) {
						GameScene.show(new WndQuest(Smith.this, Messages.get(Blacksmith.class, "get_lost")));
					} else if (!work) {
						GameScene.show(new WndQuest(Smith.this, Messages.get(Smith.class, "nothing")));
					} else {
						GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()),
								Messages.get(Smith.class, RoomRun.type == RoomRun.MASTER ? "ask_master" : "ask"),
								Messages.get(Smith.class, "pick"),
								Messages.get(Smith.class, "leave")) {
							@Override
							protected void onSelect( int index ) {
								if (index == 0) GameScene.selectItem(level.anvil);
							}
						});
					}
				}
			});
			return true;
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
	}

	//the floor and the still things of both smith rooms, the same art as in the caves
	public static class Smithy extends CustomTilemap {

		{
			texture = Assets.Environment.CAVES_QUEST;
		}

		private char at( int x, int y ) {
			return (RoomRun.type == RoomRun.MASTER ? MASTER_MAP : SMITH_MAP)[tileY + y].charAt(tileX + x);
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			//the master's floor goes from wall to wall
			boolean master = RoomRun.type == RoomRun.MASTER;
			int left = master ? 0 : 1, right = 10 - left, bottom = master ? 5 : 4;
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++) {
				int x = i % tileW, y = i / tileW;
				char c = at(x, y);
				if (c == 't')                                       data[i] = 16;
				else if (c == 'T')                                  data[i] = 17;
				else if (c == 'q')                                  data[i] = 18;
				else if (c == 'w')                                  data[i] = 21;
				else if (x < left || x > right || y > bottom)       data[i] = -1;
				else {
					data[i] = y == 0 ? 4 : y == bottom ? 12 : 8;
					if (x == right)         data[i] += 2;
					//the middle one of 8 has a ladder on it
					else if (x > left)      data[i] = y > 0 && y < bottom ? 5 : data[i] + 1;
				}
			}
			v.map( data, tileW );
			return v;
		}

		@Override
		public Image image( int tileX, int tileY ) {
			return "wtTq".indexOf(at(tileX, tileY)) == -1 ? null : super.image(tileX, tileY);
		}

		@Override
		public String name( int tileX, int tileY ) {
			return at(tileX, tileY) == 'w' ? Messages.get(this, "bench") : Messages.get(BlacksmithRoom.SmithyVisuals.class, "name");
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return at(tileX, tileY) == 'w' ? Messages.get(this, "bench_desc") : Messages.get(BlacksmithRoom.SmithyVisuals.class, "desc");
		}
	}

	//always lit, FrozenLevel.Furnace draws it
	public static class SmithFurnace extends FrozenLevel.FurnaceTile {

		@Override
		protected boolean burning() {
			return true;
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get(this, "desc");
		}
	}

	//what waits behind the door below it
	public static class DoorSign extends CustomTilemap {

		//in the order of the room types, the same as on the sheet
		private static final String[] NAMES = {"battle", "elite", "shop", "blessing", "boss", "smith", "master", "event", "puzzle"};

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
			String desc = Messages.get(this, NAMES[type] + "_desc");
			//a worn talisman sees one room further, but not past the boss
			TalismanOfForesight talisman = Dungeon.hero.belongings.getItem(TalismanOfForesight.class);
			if (talisman != null && talisman.isEquipped(Dungeon.hero) && !talisman.cursed && Dungeon.room % 10 < 9
					&& Dungeon.level instanceof RoomLevel) {
				int[] doors = ((RoomLevel) Dungeon.level).doorCells;
				for (int i = 0; i < doors.length; i++) {
					if (doors[i] - Dungeon.level.width() == this.tileX + this.tileY*Dungeon.level.width()) {
						desc += "\n\n" + ahead(i);
					}
				}
			}
			return desc;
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
