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

import com.badlogic.gdx.utils.GdxRuntimeException;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

//what the shore keeps between runs, one file for the whole profile
public class Bank {

	public static final String BANK_FILE = "mayhem.dat";

	public static int obols;
	//talent points bought
	public static int points;
	public static HashSet<String> owned;
	//bought things which are switched off, by their keys in owned
	public static HashSet<String> off;
	public static HashMap<HeroClass, HashSet<String>> web;
	//both by the order of the hero classes
	public static int[] classExp;
	public static int[] ability;
	public static HeroClass last;
	//the last weapon asked for at the gate, by its place in ClassLevel.BLADES
	public static int blade;
	public static int lastOmen;
	//the one waiting at the gate
	public static int nextOmen;
	//the one of dagna's goods you wear, "" for none, and the trinket her trinket is
	public static String good;
	public static Class trinket;
	//the last ten runs
	public static ArrayList<Run> lastRuns;
	//all of them and the furthest room, by the order of the hero classes
	public static int[] runs;
	public static int[] bestRoom;
	//runs which were offered each augment, and which ended with it. By its place in Augment.ALL
	public static int[] seen;
	public static int[] taken;
	//ids of the last runs, none of them pays twice
	private static ArrayList<Long> paid;

	private static boolean loaded;

	public static class Run implements Bundlable {

		public HeroClass hero;
		public int room;
		public boolean won;
		public Class[] augments = new Class[0];
		public int[] ranks = new int[0];
		//what it carried, for the grave the next run can find
		public Class[] gear = new Class[0];

		//only for the window right after a run, not saved
		public int rooms, purse, fromGold, total, exp, levelBefore, level;

		private static final String HERO		= "hero";
		private static final String ROOM		= "room";
		private static final String WON			= "won";
		private static final String AUGMENTS	= "augments";
		private static final String RANKS		= "ranks";
		private static final String GEAR		= "gear";

		@Override
		public void storeInBundle( Bundle bundle ) {
			bundle.put( HERO, hero );
			bundle.put( ROOM, room );
			bundle.put( WON, won );
			bundle.put( AUGMENTS, augments );
			bundle.put( RANKS, ranks );
			bundle.put( GEAR, gear );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			hero = bundle.getEnum( HERO, HeroClass.class );
			room = bundle.getInt( ROOM );
			won = bundle.getBoolean( WON );
			augments = bundle.getClassArray( AUGMENTS );
			ranks = bundle.getIntArray( RANKS );
			//runs from before there were graves
			if (bundle.contains( GEAR )) gear = bundle.getClassArray( GEAR );
		}
	}

	public static void load(){
		if (loaded) return;
		clear();
		loaded = true;
		if (!FileUtils.fileExists( BANK_FILE )) return;

		try {
			restore( FileUtils.bundleFromFile( BANK_FILE ) );
		} catch (Exception e){
			ShatteredPixelDungeon.reportException( e );
			try {
				//kept aside, the next save writes over the broken one
				FileUtils.getFileHandle( BANK_FILE ).copyTo( FileUtils.getFileHandle( BANK_FILE + ".broken" ) );
			} catch (GdxRuntimeException locked){
				//cant even be read right now, so nothing may write over it
				loaded = false;
			}
			clear();
		}
	}

	public static void unload(){
		loaded = false;
	}

	private static void clear(){
		obols = points = lastOmen = nextOmen = blade = 0;
		owned = new HashSet<>();
		off = new HashSet<>();
		good = "";
		trinket = null;
		web = new HashMap<>();
		for (HeroClass cls : HeroClass.values()) web.put( cls, new HashSet<String>() );
		classExp = new int[HeroClass.values().length];
		ability = new int[classExp.length];
		runs = new int[classExp.length];
		bestRoom = new int[classExp.length];
		last = HeroClass.WARRIOR;
		lastRuns = new ArrayList<>();
		seen = new int[Augment.ALL.length];
		taken = new int[seen.length];
		paid = new ArrayList<>();
	}

	private static final String OBOLS		= "obols";
	private static final String POINTS		= "points";
	private static final String OWNED		= "owned";
	private static final String OFF			= "off";
	private static final String WEB			= "web_";
	private static final String CLASS_EXP	= "class_exp_";
	private static final String ABILITY		= "ability_";
	private static final String LAST		= "last";
	private static final String BLADE		= "blade";
	private static final String LAST_OMEN	= "last_omen";
	private static final String NEXT_OMEN	= "next_omen";
	private static final String LAST_RUNS	= "last_runs";
	private static final String SEEN		= "seen";
	private static final String TAKEN		= "taken";
	private static final String PAID		= "paid";
	private static final String RUNS		= "runs";
	private static final String BEST_ROOM	= "best_room";
	private static final String GOOD		= "good";
	private static final String TRINKET		= "trinket";

	public static void save(){
		load();
		if (!loaded) return;
		Bundle bundle = new Bundle();
		bundle.put( OBOLS, obols );
		bundle.put( POINTS, points );
		bundle.put( OWNED, owned.toArray( new String[0] ) );
		bundle.put( OFF, off.toArray( new String[0] ) );
		for (HeroClass cls : HeroClass.values()){
			bundle.put( WEB + cls.name(), web.get( cls ).toArray( new String[0] ) );
			bundle.put( CLASS_EXP + cls.name(), classExp[cls.ordinal()] );
			bundle.put( ABILITY + cls.name(), ability[cls.ordinal()] );
		}
		bundle.put( LAST, last );
		bundle.put( BLADE, blade );
		bundle.put( LAST_OMEN, lastOmen );
		bundle.put( NEXT_OMEN, nextOmen );
		bundle.put( LAST_RUNS, lastRuns );
		bundle.put( SEEN, seen );
		bundle.put( TAKEN, taken );
		long[] ids = new long[paid.size()];
		for (int i = 0; i < ids.length; i++) ids[i] = paid.get( i );
		bundle.put( PAID, ids );
		bundle.put( RUNS, runs );
		bundle.put( BEST_ROOM, bestRoom );
		bundle.put( GOOD, good );
		if (trinket != null) bundle.put( TRINKET, trinket );

		try {
			FileUtils.bundleToFile( BANK_FILE, bundle );
		} catch (IOException e){
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static void restore( Bundle bundle ){
		obols = bundle.getInt( OBOLS );
		points = bundle.getInt( POINTS );
		owned.addAll( Arrays.asList( bundle.getStringArray( OWNED ) ) );
		if (bundle.contains( OFF )) off.addAll( Arrays.asList( bundle.getStringArray( OFF ) ) );
		for (HeroClass cls : HeroClass.values()){
			//a class added later isnt in an older file
			if (bundle.contains( WEB + cls.name() )){
				web.get( cls ).addAll( Arrays.asList( bundle.getStringArray( WEB + cls.name() ) ) );
			}
			classExp[cls.ordinal()] = bundle.getInt( CLASS_EXP + cls.name() );
			ability[cls.ordinal()] = bundle.getInt( ABILITY + cls.name() );
		}
		last = bundle.getEnum( LAST, HeroClass.class );
		blade = Math.max( 0, Math.min( bundle.getInt( BLADE ), ClassLevel.BLADES.length-1 ) );
		lastOmen = bundle.getInt( LAST_OMEN );
		nextOmen = bundle.getInt( NEXT_OMEN );
		for (Bundlable run : bundle.getCollection( LAST_RUNS )){
			lastRuns.add( (Run) run );
		}
		if (bundle.contains( RUNS )){
			int[] all = bundle.getIntArray( RUNS );
			System.arraycopy( all, 0, runs, 0, Math.min( all.length, runs.length ) );
			all = bundle.getIntArray( BEST_ROOM );
			System.arraycopy( all, 0, bestRoom, 0, Math.min( all.length, bestRoom.length ) );
		} else {
			//from before they were counted, the last ten are all there is
			for (Run run : lastRuns) count( run );
		}
		//augments added later go on the end
		int[] counts = bundle.getIntArray( SEEN );
		System.arraycopy( counts, 0, seen, 0, Math.min( counts.length, seen.length ) );
		counts = bundle.getIntArray( TAKEN );
		System.arraycopy( counts, 0, taken, 0, Math.min( counts.length, taken.length ) );
		for (long id : bundle.getLongArray( PAID )) paid.add( id );
		//both come out empty from a file of before dagna sold anything
		good = bundle.getString( GOOD );
		trinket = bundle.getClass( TRINKET );
	}

	private static void count( Run run ){
		int cls = run.hero.ordinal();
		runs[cls]++;
		bestRoom[cls] = Math.max( bestRoom[cls], run.room );
	}

	//a backup made before there was a bank leaves the present one alone
	public static void restoreBackup( Bundle backup ) throws IOException {
		if (!backup.contains( BANK_FILE )) return;
		unload();
		FileUtils.bundleToFile( BANK_FILE, backup.getBundle( BANK_FILE ) );
	}

	public static boolean buy( String what, int price ){
		load();
		if (owned.contains( what ) || obols < price) return false;
		obols -= price;
		owned.add( what );
		save();
		return true;
	}

	//bought and not switched off
	public static boolean on( String what ){
		load();
		return owned.contains( what ) && !off.contains( what );
	}

	public static void toggle( String what ){
		load();
		if (!off.remove( what )) off.add( what );
		save();
	}

	//all the experience it takes to get there, 8 and then 4 more for each level you have
	public static int expFor( int level ){
		return 2*(level-1)*(level+4);
	}

	public static int classLevel( HeroClass cls ){
		load();
		int level = 1;
		while (level < 30 && classExp[cls.ordinal()] >= expFor( level+1 )) level++;
		return level;
	}

	public static int abilityPoints( HeroClass cls ){
		return classLevel( cls ) / 3;
	}

	//equipped first, without what every hero of a class starts with or what was only lent
	private static Class[] gear( Hero hero ){
		Belongings b = hero.belongings;
		ArrayList<Item> items = new ArrayList<>( Arrays.asList( b.weapon, b.armor, b.artifact, b.misc, b.ring, b.secondWep ) );
		for (Item item : b) items.add( item );

		ArrayList<Class> result = new ArrayList<>();
		for (Item item : items){
			boolean kind = (item instanceof MeleeWeapon && ((MeleeWeapon) item).tier > 1)
					|| (item instanceof Armor && !(item instanceof ClothArmor))
					|| item instanceof Ring || item instanceof Wand || item instanceof Artifact;
			//class armor, the cloak and the tome are unique
			if (kind && !item.unique && !item.given && result.size() < 12 && !result.contains( item.getClass() )
					&& !Arrays.asList( RoomRun.UNUSED ).contains( item.getClass() )){
				result.add( item.getClass() );
			}
		}
		return result.toArray( new Class[0] );
	}

	//gold is what is left at the end and was picked up in rooms
	public static Run payOut( long id, Hero hero, int purse, int gold, int room, int elites, int bosses, int tide, boolean won ){
		load();
		int cls = hero.heroClass.ordinal();
		Run run = new Run();
		run.hero = hero.heroClass;
		run.room = room;
		run.won = won;
		run.levelBefore = run.level = classLevel( hero.heroClass );
		//a run from the debug window leaves no trace here
		if (RoomRun.debug || paid.contains( id )) return run;

		paid.add( id );
		if (paid.size() > 50) paid.remove( 0 );

		//nothing for a run which ends before room 2, or one on a typed in seed
		if (room >= 2 && Dungeon.customSeedText.isEmpty()){
			run.rooms = room;
			run.purse = purse;
			run.fromGold = Math.min( gold / 25, 5*((room-1) / 10 + 1) );
			run.total = (run.rooms + run.purse + run.fromGold) * (5 + tide) / 5;
			run.exp = (room + 2*elites + 8*bosses) * (10 + tide) / 10;

			//a new hero earns double up to half the level of your best one
			int best = 1;
			for (HeroClass other : HeroClass.values()) best = Math.max( best, classLevel( other ) );
			run.exp += Math.min( run.exp, Math.max( 0, expFor( best/2 ) - classExp[cls] ) / 2 );

			obols += run.total;
			classExp[cls] += run.exp;
			run.level = classLevel( hero.heroClass );
		}

		RoomTracker tracker = hero.buff( RoomTracker.class );
		long offered = tracker == null ? 0 : tracker.seen;
		ArrayList<Augment> augments = RoomTracker.augments( hero );
		run.augments = new Class[augments.size()];
		run.ranks = new int[augments.size()];
		for (int i = 0; i < augments.size(); i++){
			run.augments[i] = augments.get( i ).getClass();
			run.ranks[i] = augments.get( i ).rank;
			int index = Arrays.asList( Augment.ALL ).indexOf( run.augments[i] );
			taken[index]++;
			offered |= 1L << index;
		}
		for (int i = 0; i < seen.length; i++){
			if ((offered & (1L << i)) != 0) seen[i]++;
		}

		run.gear = gear( hero );
		lastRuns.add( run );
		if (lastRuns.size() > 10) lastRuns.remove( 0 );
		count( run );
		save();
		return run;
	}

}
