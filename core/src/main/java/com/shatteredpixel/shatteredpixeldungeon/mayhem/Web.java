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

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;

//the talent web of the shore: what is in it and what each hero owns
public class Web {

	//made by tools/balance/mayhem_web.py
	public static final String WEB_FILE = "mayhem/web.json";

	//a kind is also its price in points
	public static final int START = 0, SMALL = 1, NAMED = 2, KEYSTONE = 3;

	public static final int LIMIT = 20;

	//the named ones which do something so far
	private static final String[] AWAKE = {"iron_stomach", "bulwark", "quick_hands", "riposte", "first_blood",
			"cutpurse", "hunters_eye", "long_shot", "kindling", "deep_well", "second_breath", "blessed_hands"};

	//one of each for every talent, by its number
	public static String[] key = new String[0];
	//empty for all but the small ones
	public static String[] stat = new String[0];
	public static float[] x, y;
	public static int[] kind, region;
	//the Tide which opens it
	public static int[] opens;
	//two talents for each road
	public static int[] links = new int[0];

	private static final HashMap<String, Integer> ids = new HashMap<>();
	private static final HashMap<String, Float> values = new HashMap<>();
	private static final ArrayList<ArrayList<Integer>> near = new ArrayList<>();
	private static boolean loaded;

	public static void load(){
		if (loaded) return;
		loaded = true;
		try {
			Bundle bundle = Bundle.read(Gdx.files.internal(WEB_FILE).read());
			x = bundle.getFloatArray("x");
			y = bundle.getFloatArray("y");
			kind = bundle.getIntArray("kind");
			region = bundle.getIntArray("region");
			stat = bundle.getStringArray("stat");
			opens = bundle.getIntArray("opens");
			links = bundle.getIntArray("links");
			String[] stats = bundle.getStringArray("stats");
			float[] worth = bundle.getFloatArray("values");
			for (int i = 0; i < stats.length; i++) values.put(stats[i], worth[i]);
			//last, so a broken file leaves no talents at all
			key = bundle.getStringArray("key");
			for (int i = 0; i < key.length; i++){
				ids.put(key[i], i);
				near.add(new ArrayList<Integer>());
			}
			for (int i = 0; i < links.length; i += 2){
				near.get(links[i]).add(links[i+1]);
				near.get(links[i+1]).add(links[i]);
			}
		} catch (Exception e){
			ShatteredPixelDungeon.reportException(e);
			unload();
			loaded = true;
		}
	}

	public static void unload(){
		loaded = false;
		key = stat = new String[0];
		links = new int[0];
		ids.clear();
		values.clear();
		near.clear();
	}

	//-1 if there is no such talent
	public static int id( String name ){
		load();
		Integer id = ids.get(name);
		return id == null ? -1 : id;
	}

	public static int start( HeroClass cls ){
		//the web has no start of his own yet, he grows from the warrior's
		if (cls == HeroClass.MAGESEEKER) cls = HeroClass.WARRIOR;
		return id(cls.name().toLowerCase(Locale.ENGLISH));
	}

	//named ones and keystones which do nothing yet
	public static boolean asleep( int id ){
		return kind[id] >= NAMED && !Arrays.asList(AWAKE).contains(key[id]);
	}

	//tides will open more of it
	private static boolean open( int id ){
		return kind[id] != START && opens[id] == 0 && !asleep(id);
	}

	public static String name( int id ){
		if (kind[id] == START) return Messages.titleCase(Messages.get(HeroClass.class, key[id]));
		return Messages.get(Web.class, (kind[id] == SMALL ? stat[id] : key[id]) + ".name");
	}

	public static String desc( int id ){
		if (kind[id] == START) return Messages.get(Web.class, "start_desc");
		if (kind[id] == SMALL) return Messages.get(Web.class, stat[id] + ".desc", Messages.decimalFormat("#.##", values.get(stat[id])));
		return Messages.get(Web.class, key[id] + ".desc");
	}

	//what the hero owns. Anything gone or hanging in the air is given back here
	public static HashSet<Integer> owned( HeroClass cls ){
		load();
		Bank.load();
		HashSet<Integer> owned = new HashSet<>();
		//a web which cant be read mustnt cost anyone his talents
		if (key.length == 0) return owned;

		HashSet<String> saved = Bank.web.get(cls);
		ArrayList<Integer> found = new ArrayList<>();
		found.add(start(cls));
		for (int i = 0; i < found.size(); i++){
			for (int next : near.get(found.get(i))){
				if (open(next) && saved.contains(key[next]) && owned.add(next)) found.add(next);
			}
		}

		//more than was ever bought, say from an edited file
		int total = 0;
		int[] spent = new int[7];
		for (int id : owned){
			total += kind[id];
			spent[region[id]] += kind[id];
		}
		for (int points : spent){
			if (points > LIMIT) total = Integer.MAX_VALUE;
		}
		if (total > Bank.points) owned.clear();

		saved.clear();
		for (int id : owned) saved.add(key[id]);
		return owned;
	}

	public static int spent( HeroClass cls ){
		int total = 0;
		for (int id : owned(cls)) total += kind[id];
		return total;
	}

	public static int spent( HeroClass cls, int part ){
		int total = 0;
		for (int id : owned(cls)){
			if (region[id] == part) total += kind[id];
		}
		return total;
	}

	public static int left( HeroClass cls ){
		Bank.load();
		return Bank.points - spent(cls);
	}

	//the cheapest road from what is owned, in the order it would be bought. Empty if there is none
	public static ArrayList<Integer> path( HeroClass cls, int to ){
		HashSet<Integer> owned = owned(cls);
		ArrayList<Integer> road = new ArrayList<>();
		if (to < 0 || to >= key.length || owned.contains(to) || !open(to)) return road;

		int[] full = new int[7];
		for (int id : owned) full[region[id]] += kind[id];

		int[] cost = new int[key.length];
		int[] from = new int[key.length];
		boolean[] done = new boolean[key.length];
		Arrays.fill(cost, Integer.MAX_VALUE);
		cost[start(cls)] = 0;
		for (int id : owned) cost[id] = 0;
		while (true){
			int at = -1;
			for (int i = 0; i < key.length; i++){
				if (!done[i] && cost[i] != Integer.MAX_VALUE && (at == -1 || cost[i] < cost[at])) at = i;
			}
			if (at == -1) return road;
			if (at == to) break;
			done[at] = true;
			for (int next : near.get(at)){
				//no road runs through a keystone
				if (!open(next) || (kind[next] == KEYSTONE && next != to)
						|| full[region[next]] + kind[next] > LIMIT) continue;
				if (cost[at] + kind[next] < cost[next]){
					cost[next] = cost[at] + kind[next];
					from[next] = at;
				}
			}
		}
		for (int at = to; at != start(cls) && !owned.contains(at); at = from[at]) road.add(0, at);
		return road;
	}

	//one step from what is owned, and it can be paid
	public static boolean canBuy( HeroClass cls, int id ){
		HashSet<Integer> owned = owned(cls);
		if (id < 0 || id >= key.length || owned.contains(id) || !open(id)) return false;
		for (int next : near.get(id)){
			if (owned.contains(next) || next == start(cls)){
				return fits(cls, new ArrayList<>(Arrays.asList(id)));
			}
		}
		return false;
	}

	private static boolean fits( HeroClass cls, ArrayList<Integer> road ){
		int total = 0;
		int[] spent = new int[7];
		for (int id : owned(cls)) spent[region[id]] += kind[id];
		for (int id : road){
			total += kind[id];
			spent[region[id]] += kind[id];
			if (spent[region[id]] > LIMIT) return false;
		}
		return total <= left(cls);
	}

	//the whole road to it, or nothing
	public static boolean buy( HeroClass cls, int id ){
		ArrayList<Integer> road = path(cls, id);
		if (road.isEmpty() || !fits(cls, road)) return false;
		for (int step : road) Bank.web.get(cls).add(key[step]);
		Bank.save();
		return true;
	}

	//not while others only hang on through it
	public static boolean canRefund( HeroClass cls, int id ){
		HashSet<Integer> owned = owned(cls);
		if (!owned.contains(id)) return false;
		ArrayList<Integer> found = new ArrayList<>();
		found.add(start(cls));
		for (int i = 0; i < found.size(); i++){
			for (int next : near.get(found.get(i))){
				if (next != id && owned.contains(next) && !found.contains(next)) found.add(next);
			}
		}
		//all but this one, and the start
		return found.size() == owned.size();
	}

	public static boolean refund( HeroClass cls, int id ){
		if (!canRefund(cls, id)) return false;
		Bank.web.get(cls).remove(key[id]);
		Bank.save();
		return true;
	}

	public static void refundAll( HeroClass cls ){
		Bank.load();
		Bank.web.get(cls).clear();
		Bank.save();
	}

	public static boolean has( HeroClass cls, String name ){
		return owned(cls).contains(id(name));
	}

	public static float sum( HeroClass cls, String what ){
		owned(cls);
		return sum(Bank.web.get(cls), what);
	}

	//in the numbers of its text, health in points and all else in percent
	public static float sum( Collection<String> keys, String what ){
		load();
		float total = 0;
		for (String name : keys){
			Integer id = ids.get(name);
			if (id != null && stat[id].equals(what)) total += values.get(what);
		}
		return total;
	}

	//obols for the next point, 0 once all 30 are bought
	public static int price(){
		Bank.load();
		if (Bank.points < 5)    return 6;
		if (Bank.points < 12)   return 7;
		if (Bank.points < 23)   return 8;
		if (Bank.points < 30)   return 9;
		return 0;
	}

	public static boolean buyPoint(){
		int price = price();
		if (price == 0 || Bank.obols < price) return false;
		Bank.obols -= price;
		Bank.points++;
		Bank.save();
		return true;
	}

}
