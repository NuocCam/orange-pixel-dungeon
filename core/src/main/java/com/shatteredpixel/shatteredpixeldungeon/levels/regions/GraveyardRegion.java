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

package com.shatteredpixel.shatteredpixeldungeon.levels.regions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.BellRinger;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.CarrionRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.DeadArcher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.DeadKeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Gloom;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Kamikaze;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Mourner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Mummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Pallbearer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Slasher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Snuffer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.StoneAngel;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.TwinGravedigger;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.WaxEater;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.BlessedTaper;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.GraveyardBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.GraveyardLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.graveyard.BoneHallRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.graveyard.ChapelRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.graveyard.CryptCollapseRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.graveyard.GraveRowsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.graveyard.MausoleumRoom;

import java.util.ArrayList;
import java.util.Collections;

public class GraveyardRegion extends Region {

	@Override
	public Class<? extends Mob> captiveKind() {
		return Slasher.class;
	}

	@Override
	public String loadingSplash() {
		return Assets.Splashes.GRAVEYARD;
	}

	@Override
	public int loadingCenter() {
		return 415; //the house
	}

	@Override
	public String introPage() {
		return Document.INTRO_GRAVEYARD;
	}

	@Override
	public Document loreDoc() {
		return Document.GRAVEKEEPER_LEDGER;
	}

	@Override
	public Level newLevel() {
		return new GraveyardLevel();
	}

	@Override
	public Level newBossLevel() {
		return new GraveyardBossLevel();
	}

	//floor 10 doesn't use this, but distortion traps still ask
	@Override
	public ArrayList<Class<? extends Mob>> mobRotation( int depth ) {
		ArrayList<Class<? extends Mob>> mobs = new ArrayList<>();
		switch (depth){
			case 6:
				add(mobs, 3, Slasher.class);
				add(mobs, 1, Snuffer.class);
				add(mobs, 1, CarrionRat.class);
				break;
			case 7:
				add(mobs, 2, Slasher.class);
				add(mobs, 1, DeadKeeper.class);
				add(mobs, 1, Snuffer.class);
				add(mobs, 1, DeadArcher.class);
				add(mobs, 1, Kamikaze.class);
				add(mobs, 1, BellRinger.class);
				break;
			case 8:
				add(mobs, 1, Slasher.class);
				add(mobs, 1, DeadKeeper.class);
				add(mobs, 1, Snuffer.class);
				add(mobs, 2, DeadArcher.class);
				add(mobs, 1, Kamikaze.class);
				add(mobs, 1, Pallbearer.class);
				add(mobs, 1, Mourner.class);
				add(mobs, 1, BellRinger.class);
				add(mobs, 1, Mummy.class);
				break;
			default:
				add(mobs, 1, Slasher.class);
				add(mobs, 1, DeadKeeper.class);
				add(mobs, 1, Snuffer.class);
				add(mobs, 1, DeadArcher.class);
				add(mobs, 1, Kamikaze.class);
				add(mobs, 1, Pallbearer.class);
				add(mobs, 2, Mourner.class);
				add(mobs, 1, BellRinger.class);
				add(mobs, 2, Mummy.class);
				break;
		}
		return mobs;
	}

	private static void add( ArrayList<Class<? extends Mob>> mobs, int times, Class<? extends Mob> cls ){
		mobs.addAll(Collections.nCopies(times, cls));
	}

	@Override
	public Class<? extends Mob> rareAlt( int depth, Class<? extends Mob> cls ) {
		if (cls == Slasher.class)    return TwinGravedigger.class;
		if (cls == Snuffer.class)    return WaxEater.class;
		if (cls == DeadArcher.class) return Gloom.class;
		if (cls == Pallbearer.class) return StoneAngel.class;
		return null;
	}

	//5-9 in StandardRoom's list are the prison rooms
	@Override
	public StandardRoom newStandardRoom( int index ) {
		switch (index){
			case 5: return new GraveRowsRoom();
			case 6: return new MausoleumRoom();
			case 7: return new BoneHallRoom();
			case 8: return new ChapelRoom();
			case 9: return new CryptCollapseRoom();
			default: return null;
		}
	}

	//every floor here is dark already
	@Override
	public Level.Feeling feeling( Level.Feeling rolled ) {
		return rolled == Level.Feeling.DARK ? Level.Feeling.NONE : rolled;
	}

	@Override
	public void shopExtras( ArrayList<Item> stock ) {
		stock.add(new BlessedTaper().quantity(3));
	}
}
