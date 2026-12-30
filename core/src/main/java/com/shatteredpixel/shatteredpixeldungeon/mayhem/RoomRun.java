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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedLargeArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SuperNovaTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShoreKeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LostBackpack;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EmberCenser;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MedicKit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SandalsOfNature;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SoulJar;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChampionLaurel;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChaoticCenser;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CrackedSpyglass;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.OmenStone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PetrifiedSeed;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SaltCube;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SkullChalice;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.VialOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Wishbone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WondrousResin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AssassinsBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BoneHalberd;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dirk;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gauntlet;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Glaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Hookblade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Katana;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Lance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Machete;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarFan;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarScythe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.EventLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.GooRoomLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RoomLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShoreLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CollapsingVaultRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.events.LastGrave;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

//a run through single rooms. Like Dungeon, everything about it is static
public class RoomRun {

	//room types
	public static final int BATTLE		= 0;
	public static final int ELITE		= 1;
	public static final int SHOP		= 2;
	public static final int BLESSING	= 3;
	public static final int BOSS		= 4;
	public static final int SMITH		= 5;
	public static final int MASTER		= 6;
	public static final int EVENT		= 7;
	public static final int PUZZLE		= 8;

	//omens
	public static final int NONE		= 0;
	public static final int FORKED		= 1;
	public static final int LIGHTLESS	= 2;
	public static final int HUNGRY		= 3;

	//thomas's weapon sets, the lowest tier of each first
	public static final String[] SET_NAMES = {"shadows", "reapers", "long_reach", "duels", "oddities"};
	public static final Class[][] WEAPON_SETS = {
			{Dirk.class, Sai.class, AssassinsBlade.class, Gauntlet.class},
			{Sickle.class, Machete.class, BoneHalberd.class, WarScythe.class},
			{Quarterstaff.class, Whip.class, Lance.class, Glaive.class},
			{Hookblade.class, WarFan.class, Katana.class, Greataxe.class},
			{RitualDagger.class, Flail.class, RunicBlade.class}
	};

	//archibald's sets of artifacts and trinkets. What isnt in one or below, everyone has
	public static final String[] RELIC_NAMES = {"trail", "candlelight", "satchel", "curiosities", "trophies", "keepsakes"};
	public static final Class[][] RELIC_SETS = {
			{SandalsOfNature.class, EtherealChains.class, TalismanOfForesight.class},
			{EmberCenser.class, SoulJar.class, DriedRose.class},
			{MedicKit.class, UnstableSpellbook.class, TimekeepersHourglass.class},
			{WondrousResin.class, ShardOfOblivion.class, ChaoticCenser.class},
			{ChampionLaurel.class, RatSkull.class, PetrifiedSeed.class},
			{VialOfBlood.class, SaltCube.class, DimensionalSundial.class}
	};
	//these do nothing in rooms yet
	public static final Class[] UNUSED = {SkeletonKey.class, ChaliceOfBlood.class, LloydsBeacon.class,
			SkullChalice.class, MimicTooth.class, ExoticCrystals.class, CrackedSpyglass.class,
			MossyClump.class, OmenStone.class, TrapMechanism.class, Wishbone.class};

	public static long id;
	public static int purse;
	public static int gold;
	public static int found;
	//gold you brought along, it never pays
	public static int pouch;
	public static int elites;
	public static int bosses;
	public static int tide;
	public static int omen;
	public static int type;
	//what waits behind each door of this room
	public static int[] doors;
	//the one behind the event or puzzle door you took, and all this run has met
	public static Class event;
	public static ArrayList<Class> met = new ArrayList<>();
	//how you treated the wounded gnoll, until your next battle
	public static int gnoll;
	//what your last run carried, for its grave
	public static ArrayList<Class> grave = new ArrayList<>();
	//paid out, so it can't be saved again
	public static boolean over;
	public static ArrayList<Class> locked = new ArrayList<>();
	//the talents you came through the gate with, by their keys
	public static HashSet<String> web = new HashSet<>();
	//the augment sets you bought before the gate, by name, and sigrun's pages by their keys
	public static HashSet<String> sets = new HashSet<>();
	//class level and ability picks you came through the gate with. 0 on the shore
	public static int classLevel;
	public static int ability;

	//the last room which gave its obols and experience
	public static int paid;
	//offers in a row without a fight, and if a shop was offered in rooms 6-9
	public static int dry;
	public static boolean shopOffered;
	//one smith door a region, of either kind
	public static boolean smithOffered;
	//rooms of this region with a fixed find: two strength potions, the armor, the healing potion
	public static int[] finds;
	public static Class weapon;
	public static Class trinket;
	//the first elite room of a run has one
	public static boolean artifactGiven;
	//the last region whose shop had energy crystals
	public static int crystals;

	//the omen of the gate you came through, until the run starts
	private static int gate;
	//a run from the debug window, it pays nothing
	public static boolean debug;
	//what the debug window asked for, until the run is built
	private static int jumpRoom;
	private static int[] jumpRanks;
	private static Class jumpEvent;
	//the run has no save yet, so the bank still holds what it took
	private static boolean unsaved;

	//how the run ended, for its window
	public static boolean won;
	public static Class killer;
	public static Bank.Run result;

	public static void start(){
		Dungeon.room = 1;
		type = BATTLE;
		//its own generator, the level ones have to stay as they are
		id = new java.util.Random().nextLong();
		purse = gold = found = pouch = elites = bosses = tide = 0;
		over = false;
		//what the run takes from the shore, it doesnt look at the bank again until it pays
		Bank.load();
		locked = unbought( true );
		event = null;
		met = new ArrayList<>();
		gnoll = 0;
		grave = new ArrayList<>();
		if (!Bank.lastRuns.isEmpty()) grave.addAll( Arrays.asList( Bank.lastRuns.get( Bank.lastRuns.size()-1 ).gear ) );
		//what you have switched off since doesnt come back out of it
		ArrayList<Class> switched = unbought( true );
		switched.removeAll( unbought( false ) );
		grave.removeAll( switched );
		artifactGiven = false;
		debug = jumpRoom > 0 && DeviceCompat.isDebug();
		web = new HashSet<>();
		for (int talent : Web.owned( GamesInProgress.selectedClass )) web.add( Web.key[talent] );
		sets = new HashSet<>();
		for (AugmentSet set : AugmentSet.values()){
			if (set.price > 0 && Bank.on( set.key() )) sets.add( set.name() );
		}
		for (Class page : ShoreKeeper.Sigrun.PAGES){
			String key = ShoreKeeper.Sigrun.key( page );
			if (Bank.on( key )) sets.add( key );
		}
		//only the warrior has a class so far
		boolean warrior = GamesInProgress.selectedClass == HeroClass.WARRIOR;
		classLevel = warrior ? Bank.classLevel( HeroClass.WARRIOR ) : 0;
		ability = warrior ? ClassLevel.picks( HeroClass.WARRIOR ) : 0;
		omen = gate;
		gate = NONE;
		unsaved = !debug && omen != NONE;
		paid = dry = crystals = 0;
		shopOffered = smithOffered = false;
		rollFinds();
		doors = rollDoors( 2 );
	}

	//what a run started now would have locked: what isnt bought, and with off what is switched off too
	public static ArrayList<Class> unbought( boolean off ){
		ArrayList<Class> result = new ArrayList<>();
		for (int i = 0; i < SET_NAMES.length; i++){
			String key = "set_" + SET_NAMES[i];
			if (off ? !Bank.on( key ) : !Bank.owned.contains( key )) result.addAll( Arrays.asList( WEAPON_SETS[i] ) );
		}
		for (int i = 0; i < RELIC_NAMES.length; i++){
			String key = "set_" + RELIC_NAMES[i];
			if (off ? !Bank.on( key ) : !Bank.owned.contains( key )) result.addAll( Arrays.asList( RELIC_SETS[i] ) );
		}
		result.addAll( Arrays.asList( UNUSED ) );
		return result;
	}

	//only now does the shore let go of the omen, a killed app mustnt eat it
	public static void saved(){
		if (!unsaved) return;
		unsaved = false;
		Bank.load();
		Bank.lastOmen = omen;
		Bank.nextOmen = NONE;
		Bank.save();
	}

	//the omen waiting at the gate, never the one you went through last
	public static int gateOmen(){
		Bank.load();
		if (Bank.nextOmen == NONE){
			do {
				Bank.nextOmen = Random.IntRange( FORKED, HUNGRY );
			} while (Bank.nextOmen == Bank.lastOmen);
			Bank.save();
		}
		return Bank.nextOmen;
	}

	//the shore between runs. Its rebuilt each time and takes no save slot
	public static void openShore(){
		//no slot, so nothing done there can ever touch a saved game
		GamesInProgress.curSlot = 0;
		GamesInProgress.selectedShore = true;
		web = new HashSet<>();
		sets = new HashSet<>();
		classLevel = ability = 0;
		jumpRoom = 0;
		descend();
	}

	//the debug window's way through the gate, with augments by their place in Augment.ALL
	public static boolean leaveDebug( int room, int[] ranks ){
		return leaveDebug( room, ranks, null );
	}

	//and into an event of this class, null for a plain room
	public static boolean leaveDebug( int room, int[] ranks, Class event ){
		if (!DeviceCompat.isDebug()) return false;
		//events are never behind the first doors or goo's
		jumpRoom = event != null && (room <= 2 || room == 10) ? 3 : room;
		jumpRanks = ranks.clone();
		jumpEvent = event;
		if (leaveShore( NONE )) return true;
		jumpRoom = 0;
		return false;
	}

	//builds the asked room in place of the first, with the level and finds you would likely have by then
	public static Level jump(){
		Hero hero = Dungeon.hero;
		int[] levels = {1, 1, 2, 2, 3, 4, 4, 5, 5, 5};
		for (int room = 1; room < jumpRoom; room++){
			Dungeon.room = room;
			for (Item item : finds()) item.collect( hero.belongings.backpack );
		}
		Dungeon.room = jumpRoom;
		Dungeon.depth = depthOf( jumpRoom );
		type = jumpRoom == 10 ? BOSS : BATTLE;
		if (jumpEvent != null){
			type = Arrays.asList( RoomPuzzle.ALL ).contains( jumpEvent ) ? PUZZLE : EVENT;
			event = jumpEvent;
			met.add( event );
			//something to find in the grave, without a run before this one
			if (event == LastGrave.class && grave.size() < 2){
				grave = new ArrayList<Class>( Arrays.asList( Whip.class, LeatherArmor.class, RingOfHaste.class ) );
			}
		}
		doors = rollDoors( jumpRoom + 1 );
		paid = jumpRoom - 1;
		while (hero.lvl < levels[jumpRoom-1]) hero.earnExp( hero.maxExp(), RoomRun.class );

		Level level = Dungeon.newLevel();

		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		//all of them on before any does its thing, so a grab bag only fills what is left
		for (int i = 0; i < jumpRanks.length; i++){
			if (jumpRanks[i] > 0) Buff.affect( hero, Augment.ALL[i] );
		}
		for (int i = 0; i < jumpRanks.length; i++){
			for (int rank = 1; rank <= jumpRanks[i]; rank++){
				Augment augment = (Augment) hero.buff( Augment.ALL[i] );
				augment.rank = rank;
				augment.onPick( hero );
				tracker.picks++;
				//the chosen ones count against the picks for your levels, extra ones first
				if (tracker.extra > 0) tracker.extra--;
				if (tracker.pending > 0) tracker.pending--;
			}
		}
		//walked into like through a door, without the first room's shield on top
		Buff.detach( hero, Barrier.class );
		RoomTracker.enter( hero, level );
		hero.updateHT( false );
		hero.HP = hero.HT;
		jumpRoom = 0;
		return level;
	}

	//through the gate into a new run, false when every slot is taken
	public static boolean leaveShore( int omen ){
		int slot = GamesInProgress.firstEmpty();
		if (slot == -1) return false;
		gate = omen;
		GamesInProgress.curSlot = slot;
		GamesInProgress.selectedShore = false;
		descend();
		return true;
	}

	private static void descend(){
		Bank.load();
		GamesInProgress.selectedClass = Bank.last;
		GamesInProgress.selectedRooms = true;
		Game.switchScene( InterlevelScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				Dungeon.hero = null;
				Dungeon.daily = Dungeon.dailyReplay = false;
				ActionIndicator.clearAction();
				Dungeon.initSeed();
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			}

			@Override
			public void afterCreate() {
			}
		} );
	}

	//what a region hands out for sure, rolled when it starts
	public static void rollFinds(){
		int first = Dungeon.room;
		Random.pushGenerator( id - first );
		try {
			int strength1 = first + Random.IntRange( 1, 4 );
			int strength2 = first + Random.IntRange( 5, 8 );
			//only the sewers give a new hero something to wear and heal with
			if (first == 1) {
				finds = new int[]{strength1, strength2, Random.IntRange( 2, 3 ), Random.IntRange( 4, 6 )};
				Generator.Category tier2 = Generator.Category.WEP_T2;
				weapon = tier2.classes[Random.chances( unlocked( tier2.classes, tier2.defaultProbs ) )];
			} else {
				finds = new int[]{strength1, strength2, 0, 0};
			}
			//after the others, so they roll as before
			finds = Arrays.copyOf( finds, 5 );
			finds[4] = first + Random.IntRange( 2, 5 );
			Generator.Category trinkets = Generator.Category.TRINKET;
			trinket = trinkets.classes[Random.chances( unlocked( trinkets.classes, trinkets.defaultProbs ) )];
		} finally {
			Random.popGenerator();
		}
	}

	//the fixed finds of the room you are in
	public static ArrayList<Item> finds(){
		ArrayList<Item> items = new ArrayList<>();
		int room = Dungeon.room;
		int inRegion = (room-1) % 10 + 1;
		if (inRegion % 2 == 0 && inRegion < 10)     items.add( new Food() );
		if (room == finds[0] || room == finds[1])   items.add( new PotionOfStrength() );
		if (room == finds[3])                       items.add( new PotionOfHealing() );
		//light enough for a new hero
		if (room == 1) {
			Weapon w = (Weapon) Reflection.newInstance( weapon );
			w.masteryPotionBonus = true;
			items.add( w.identify( false ) );
		}
		if (room == finds[2]) {
			Armor a = new LeatherArmor();
			a.masteryPotionBonus = true;
			items.add( a.identify( false ) );
		}
		//runs saved before there was a trinket have four
		if (finds.length > 4 && room == finds[4] && Dungeon.hero.belongings.getItem( Trinket.class ) == null) {
			items.add( ((Trinket) Reflection.newInstance( trinket )).identify( false ) );
		}
		return items;
	}

	//a copy of the odds, with nothing for what is still locked
	public static float[] unlocked( Class[] classes, float[] probs ){
		float[] result = probs.clone();
		for (int i = 0; i < result.length; i++){
			if (locked.contains( classes[i] )) result[i] = 0;
		}
		return result;
	}

	public static int[] rollDoors( int nextRoom ){
		int room = (nextRoom-1) % 10 + 1;
		if (room == 10) {
			dry = 0;
			return new int[]{BOSS};
		}
		if (room <= 2) {
			if (room == 1) shopOffered = smithOffered = false;
			dry = 0;
			return new int[]{BATTLE};
		}

		Random.pushGenerator( id + nextRoom );
		try {
			float smith = room >= 4 && !smithOffered ? 1 : 0;
			//a rat skull draws elites too, 1 without it
			float skull = Math.min( 2, RatSkull.exoticChanceMultiplier() );
			float[] weights = {40, room >= 4 ? 14*skull : 0, 8, 7, 0, 2*smith, smith, 14, 12};
			//the same quiet room is never entered twice in a row
			if (type == SHOP || type == BLESSING || type == EVENT || type == PUZZLE) weights[type] = 0;

			int first = Random.chances( weights );
			int[] offer = {first};
			if (Random.Int( 3 ) != 0 || omen == FORKED) {
				weights[first] = 0;
				if (first == SMITH || first == MASTER) weights[SMITH] = weights[MASTER] = 0;
				offer = new int[]{first, Random.chances( weights )};
			}

			//the last chance for a shop in this half of the region
			if (room == 9 && !shopOffered && !offers( offer, SHOP )) {
				offer[offer.length-1] = SHOP;
			}
			//never three rooms in a row without a fight on offer
			if (dry >= 2 && !offers( offer, BATTLE ) && !offers( offer, ELITE )) {
				if (offer.length == 1)  offer = new int[]{offer[0], BATTLE};
				else                    offer[offer[0] == SHOP ? 1 : 0] = BATTLE;
			}

			if (room >= 6 && offers( offer, SHOP )) shopOffered = true;
			if (offers( offer, SMITH ) || offers( offer, MASTER )) smithOffered = true;
			dry = offers( offer, BATTLE ) || offers( offer, ELITE ) ? 0 : dry+1;
			return offer;
		} finally {
			Random.popGenerator();
		}
	}

	//one not met yet this run, from its own generator so loading changes nothing
	public static void pickEvent(){
		ArrayList<Class> fit = new ArrayList<>();
		for (Class c : type == PUZZLE ? RoomPuzzle.ALL : RoomEvent.ALL){
			if (((RoomEvent) Reflection.newInstance( c )).fits()) fit.add( c );
		}
		ArrayList<Class> fresh = new ArrayList<>( fit );
		fresh.removeAll( met );
		//all of them met, they start over
		if (fresh.isEmpty()){
			met.removeAll( fit );
			fresh = fit;
		}
		Random.pushGenerator( id + 1000L*Dungeon.room );
		event = fresh.get( Random.Int( fresh.size() ) );
		Random.popGenerator();
		met.add( event );
	}

	//the doors behind one of these, the same roll moveOn makes once you take it
	public static int[] doorsAhead( int door ){
		int wasType = type;
		int wasDry = dry;
		boolean wasOffered = shopOffered;
		boolean wasSmith = smithOffered;
		type = doors[door];
		int[] ahead = rollDoors( Dungeon.room + 2 );
		type = wasType;
		dry = wasDry;
		shopOffered = wasOffered;
		smithOffered = wasSmith;
		return ahead;
	}

	//won, died or gave up. Nothing on disk may continue it from here
	public static void end( boolean victory, Object cause ){
		if (over) return;
		over = true;
		won = victory;
		if (won) Badges.validateMageseekerUnlock();
		killer = cause == null ? null : cause.getClass();
		//the bank before the save goes, a killed app mustnt lose the money
		result = Bank.payOut( id, Dungeon.hero, purse, Math.min( Math.max( 0, Dungeon.gold - pouch ), found ),
				Dungeon.room, elites, bosses, tide, won );
		//or the next new game could be another one of these
		GamesInProgress.selectedRooms = false;
		Dungeon.deleteGame( GamesInProgress.curSlot, true );

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.gameOver();
			}
		} );
	}

	//erasing an unfinished run is giving up on it, so it pays first
	public static void erase( int slot ){
		GamesInProgress.curSlot = slot;
		try {
			Dungeon.loadGame( slot );
			end( false, null );
		} catch (IOException e){
			ShatteredPixelDungeon.reportException( e );
			Dungeon.deleteGame( slot, true );
		}
		//still in the menus, a new run there mustnt take itself for one of these
		Dungeon.rooms = false;
	}

	private static boolean offers( int[] doors, int type ){
		for (int door : doors){
			if (door == type) return true;
		}
		return false;
	}

	public static int depthOf( int room ){
		//rooms 1-9 count as floors 1-4 of the region, room 10 is its boss floor
		int[] floors = {1, 1, 2, 2, 3, 3, 4, 4, 4, 5};
		return floors[(room-1) % 10] + 5*((room-1) / 10);
	}

	public static Level newLevel(){
		if (Dungeon.room == 0)  return new ShoreLevel();
		if (type == BOSS)       return new GooRoomLevel();
		if (type == EVENT || type == PUZZLE) return new EventLevel();
		return new RoomLevel();
	}

	public static void moveOn( int door ) throws IOException {
		Mob.holdAllies( Dungeon.level );
		//the old room, still under its own number
		Dungeon.saveAll();

		//these remember a cell by depth, and two rooms in a row can share one
		Buff.detach( Dungeon.hero, TalismanOfForesight.HeapAwareness.class );
		Buff.detach( Dungeon.hero, RevealedArea.class );
		Buff.detach( Dungeon.hero, RevealedLargeArea.class );
		Buff.detach( Dungeon.hero, PitfallTrap.DelayedPit.class );
		Buff.detach( Dungeon.hero, SuperNovaTracker.class );
		Buff.detach( Dungeon.hero, ChaoticCenser.GasSpewer.class );
		Buff.detach( Dungeon.hero, WarpBeacon.WarpBeaconTracker.class );
		Buff.detach( Dungeon.hero, CollapsingVaultRoom.VaultRock.class );
		//keys don't carry over either
		Notes.clearKeys();
		Buff.detach( Dungeon.hero, SkeletonKey.KeyReplacementTracker.class );

		String oldFile = GamesInProgress.depthFile( GamesInProgress.curSlot, Dungeon.room, 0 );
		type = doors[door];
		Dungeon.room++;
		Dungeon.depth = depthOf( Dungeon.room );
		if (Dungeon.room % 10 == 1){
			rollFinds();
			//it stays in its own region
			gnoll = 0;
		}
		if (type == EVENT || type == PUZZLE) pickEvent();
		doors = rollDoors( Dungeon.room + 1 );
		Level level = Dungeon.newLevel();

		//nor for what an ankh made you drop
		if (Dungeon.hero.buff( LostInventory.class ) != null){
			level.drop( new LostBackpack(), level.entrance() );
		}

		//theres no coming back for a thrown boomerang
		for (HeavyBoomerang.CircleBack b : Dungeon.hero.buffs( HeavyBoomerang.CircleBack.class )){
			MissileWeapon boomerang = b.cancel();
			if (!boomerang.spawnedForEffect && !boomerang.collect()){
				level.drop( boomerang, level.entrance() );
			}
		}

		//switching saves, so the price and the gains go in together with the new room
		RoomTracker.enter( Dungeon.hero, level );
		Dungeon.switchLevel( level, -1 );

		//only once the game file really is in the new room, a failed save mustnt cost the run
		GamesInProgress.setUnknown( GamesInProgress.curSlot );
		GamesInProgress.Info info = GamesInProgress.check( GamesInProgress.curSlot );
		if (info != null && info.room == Dungeon.room){
			FileUtils.deleteFile( oldFile );
		}
	}

	private static final String ROOM_RUN	= "room_run";
	private static final String ID			= "id";
	private static final String PURSE		= "purse";
	private static final String GOLD		= "gold";
	private static final String FOUND		= "found";
	private static final String POUCH		= "pouch";
	private static final String ELITES		= "elites";
	private static final String BOSSES		= "bosses";
	private static final String TIDE		= "tide";
	private static final String OMEN		= "omen";
	private static final String TYPE		= "type";
	private static final String DOORS		= "doors";
	private static final String LOCKED		= "locked";
	private static final String PAID		= "paid";
	private static final String DRY			= "dry";
	private static final String SHOP_OFFERED	= "shop_offered";
	private static final String SMITH_OFFERED	= "smith_offered";
	private static final String FINDS		= "finds";
	private static final String WEAPON		= "weapon";
	private static final String CRYSTALS	= "crystals";
	private static final String TRINKET		= "trinket";
	private static final String ARTIFACT	= "artifact";
	private static final String WEB			= "web";
	private static final String SETS		= "sets";
	private static final String PAGES		= "pages";
	private static final String CLASS_LEVEL	= "class_level";
	private static final String ABILITY		= "ability";
	private static final String DEBUG		= "debug";
	private static final String EVENT_CLASS	= "event";
	private static final String MET			= "met";
	private static final String GRAVE		= "grave";
	private static final String GNOLL		= "gnoll";

	public static void store( Bundle bundle ){
		Bundle run = new Bundle();
		gold = Dungeon.gold;
		run.put( ID, id );
		run.put( PURSE, purse );
		run.put( GOLD, gold );
		run.put( FOUND, found );
		run.put( POUCH, pouch );
		run.put( ELITES, elites );
		run.put( BOSSES, bosses );
		run.put( TIDE, tide );
		run.put( OMEN, omen );
		run.put( TYPE, type );
		run.put( DOORS, doors );
		run.put( LOCKED, locked.toArray( new Class[0] ) );
		run.put( PAID, paid );
		run.put( DRY, dry );
		run.put( SHOP_OFFERED, shopOffered );
		run.put( SMITH_OFFERED, smithOffered );
		run.put( FINDS, finds );
		run.put( WEAPON, weapon );
		run.put( CRYSTALS, crystals );
		if (trinket != null) run.put( TRINKET, trinket );
		run.put( ARTIFACT, artifactGiven );
		run.put( WEB, web.toArray( new String[0] ) );
		run.put( SETS, sets.toArray( new String[0] ) );
		run.put( PAGES, true );
		run.put( CLASS_LEVEL, classLevel );
		run.put( ABILITY, ability );
		run.put( DEBUG, debug );
		if (event != null) run.put( EVENT_CLASS, event );
		run.put( MET, met.toArray( new Class[0] ) );
		run.put( GRAVE, grave.toArray( new Class[0] ) );
		run.put( GNOLL, gnoll );
		bundle.put( ROOM_RUN, run );
	}

	public static void restore( Bundle bundle ){
		Bundle run = bundle.getBundle( ROOM_RUN );
		id = run.getLong( ID );
		purse = run.getInt( PURSE );
		gold = run.getInt( GOLD );
		found = run.getInt( FOUND );
		pouch = run.getInt( POUCH );
		elites = run.getInt( ELITES );
		bosses = run.getInt( BOSSES );
		tide = run.getInt( TIDE );
		omen = run.getInt( OMEN );
		type = run.getInt( TYPE );
		doors = run.getIntArray( DOORS );
		locked = new ArrayList<Class>( Arrays.asList( run.getClassArray( LOCKED ) ) );
		paid = run.getInt( PAID );
		dry = run.getInt( DRY );
		shopOffered = run.getBoolean( SHOP_OFFERED );
		smithOffered = run.getBoolean( SMITH_OFFERED );
		finds = run.getIntArray( FINDS );
		weapon = run.getClass( WEAPON );
		crystals = run.getInt( CRYSTALS );
		trinket = run.getClass( TRINKET );
		//a run from before archibald sold anything gets no artifact either
		artifactGiven = !run.contains( ARTIFACT ) || run.getBoolean( ARTIFACT );
		//runs from before the shore dont have it
		web = new HashSet<>();
		if (run.contains( WEB )) web.addAll( Arrays.asList( run.getStringArray( WEB ) ) );
		sets = new HashSet<>();
		if (run.contains( SETS )) sets.addAll( Arrays.asList( run.getStringArray( SETS ) ) );
		//a run from before sigrun sold pages has all of them
		if (!run.contains( PAGES )){
			for (Class page : ShoreKeeper.Sigrun.PAGES) sets.add( ShoreKeeper.Sigrun.key( page ) );
		}
		classLevel = run.contains( CLASS_LEVEL ) ? run.getInt( CLASS_LEVEL ) : 1;
		ability = run.getInt( ABILITY );
		debug = run.getBoolean( DEBUG );
		//nor do they have events
		gnoll = run.getInt( GNOLL );
		event = run.contains( EVENT_CLASS ) ? run.getClass( EVENT_CLASS ) : null;
		met = new ArrayList<>();
		if (run.contains( MET )) met.addAll( Arrays.asList( run.getClassArray( MET ) ) );
		//a puzzle which has been taken out since
		while (met.remove( null ));
		grave = new ArrayList<>();
		if (run.contains( GRAVE )) grave.addAll( Arrays.asList( run.getClassArray( GRAVE ) ) );
		over = false;
		unsaved = false;
	}

}
