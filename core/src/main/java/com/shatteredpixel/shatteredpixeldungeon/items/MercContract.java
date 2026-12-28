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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Mercenary;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MercContract extends Item {

	public static final String AC_HIRE   = "HIRE";
	public static final String AC_DIRECT = "DIRECT";

	private int mercID = 0;
	//the floor it was sold on, or you could buy cheap and sign deep
	private int floor = Dungeon.depth;

	{
		image = ItemSpriteSheet.MERC_CONTRACT;
		defaultAction = AC_HIRE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( mercID == 0 ? AC_HIRE : AC_DIRECT );
		return actions;
	}

	@Override
	public String defaultAction() {
		return mercID == 0 ? AC_HIRE : AC_DIRECT;
	}

	public static Mercenary hired(){
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof Mercenary) return (Mercenary) mob;
		}
		return null;
	}

	//the signed one is worth nothing now
	public static void tearUp(){
		for (MercContract paper : Dungeon.hero.belongings.getAllItems( MercContract.class )){
			if (paper.mercID != 0) paper.detachAll( Dungeon.hero.belongings.backpack );
		}
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_HIRE ) && mercID == 0){
			//they leave after two new floors, and down here there arent two left
			if (Statistics.deepestFloor >= 25 || hero.buff( AscensionChallenge.class ) != null){
				GLog.w( Messages.get(this, "too_deep") );
				return;
			}
			if (hired() != null){
				GLog.w( Messages.get(this, "one") );
				return;
			}
			//a sellsword left behind on another floor isnt coming back
			tearUp();
			ArrayList<Integer> spots = new ArrayList<>();
			for (int ofs : PathFinder.NEIGHBOURS8){
				int cell = hero.pos + ofs;
				if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null) spots.add( cell );
			}
			if (spots.isEmpty()){
				GLog.w( Messages.get(this, "no_space") );
				return;
			}

			Mercenary merc = new Mercenary();
			//in rooms they are as tough as you are when you sign
			merc.setLevel( Dungeon.rooms ? hero.lvl : floor );
			merc.pos = Random.element( spots );
			GameScene.add( merc );
			if (merc.sprite != null) ScrollOfTeleportation.appear( merc, merc.pos );
			mercID = merc.id();

			Sample.INSTANCE.play( Assets.Sounds.GOLD );
			hero.spendAndNext( 1f );
			updateQuickslot();

		} else if (action.equals( AC_DIRECT ) && hired() != null){
			GameScene.selectCell( director );
		}
	}

	private CellSelector.Listener director = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (cell == null) return;
			Mercenary merc = hired();
			if (merc != null) merc.directTocell( cell );
		}

		@Override
		public String prompt() {
			return Messages.get(MercContract.class, "prompt");
		}
	};

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && mercID == ((MercContract) item).mercID
				&& floor == ((MercContract) item).floor && given == item.given;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public String desc() {
		if (mercID != 0) return Messages.get(this, "signed");
		return Messages.get(this, Dungeon.rooms ? "desc_rooms" : "desc");
	}

	@Override
	public int value() {
		return mercID == 0 && !given ? 40 : 0;
	}

	private static final String MERC_ID = "merc_id";
	private static final String FLOOR = "floor";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( MERC_ID, mercID );
		bundle.put( FLOOR, floor );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		mercID = bundle.getInt( MERC_ID );
		floor = bundle.getInt( FLOOR );
	}
}
