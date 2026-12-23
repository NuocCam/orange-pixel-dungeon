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

package com.shatteredpixel.shatteredpixeldungeon.items.potions.brews;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.RimeGust;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.RimeChitin;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

//blown out of the flask rather than thrown, though it's aimed like a throw
public class RimebreathBrew extends Brew {

	{
		image = ItemSpriteSheet.BREW_RIMEBREATH;

		talentChance = 1/(float)Recipe.OUT_QUANTITY;
	}

	@Override
	public void cast( Hero user, int dst ) {
		if (dst == user.pos) {
			GLog.i( Messages.get(Wand.class, "self_target") );
			return;
		}

		curUser = user;
		user.sprite.zap( dst );
		user.busy();
		detach( user.belongings.backpack );

		Ballistica bolt = new Ballistica(user.pos, dst, Ballistica.WONT_STOP);
		ConeAOE cone = new ConeAOE(bolt, 6, 60, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET | Ballistica.IGNORE_SOFT_SOLID);
		ArrayList<Integer> cells = new ArrayList<>(cone.cells);
		cells.remove((Integer) user.pos);

		for (int cell : cells){
			//knock doors open
			if (Dungeon.level.map[cell] == Terrain.DOOR){
				Level.set(cell, Terrain.OPEN_DOOR);
				GameScene.updateMap(cell);
			}
		}

		RimeGust gust = new RimeGust((float)Math.toRadians(30)){
			@Override
			public void update() {
				super.update();
				if (!blowing()){
					killAndErase();
					destroy();
				}
			}
		};
		gust.blow(user.sprite.center(), dst, cells, new int[]{ user.pos });
		user.sprite.parent.add(gust);

		breathe(cells, user.pos);

		Catalog.countUse(getClass());
		//the turn goes first, liquid agility lasts as long as it
		user.spendAndNext(1f);
		if (Random.Float() < talentChance) {
			Talent.onPotionUsed(user, user.pos, talentFactor);
		}
	}

	//broken some other way, the rime bursts out all round
	@Override
	public void shatter( int cell ) {
		splash( cell );
		if (Dungeon.level.heroFOV[cell]) {
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}

		ArrayList<Integer> cells = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS9){
			if (!Dungeon.level.solid[cell + ofs]) cells.add(cell + ofs);
		}
		breathe(cells, cell);
	}

	private void breathe( ArrayList<Integer> cells, int from ){
		Sample.INSTANCE.play( Assets.Sounds.GAS );

		int depth = Dungeon.scalingDepth();
		Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
		ArrayList<Char> caught = new ArrayList<>();
		HashSet<Char> bodies = new HashSet<>();
		for (int cell : cells){
			if (fire != null) fire.clear(cell);
			Heap heap = Dungeon.level.heaps.get(cell);
			if (heap != null) heap.freeze();

			Char ch = MobPart.body(Actor.findChar(cell));
			if (ch != null && ch.alignment != Char.Alignment.ALLY && bodies.add(ch)) caught.add(ch);
		}

		int w = Dungeon.level.width();
		for (Char ch : caught){
			Bifrost.add(ch, 8 + depth);
			Buff.prolong(ch, Chill.class, 4f);

			//thrown on away from where it came out
			if (ch.pos != from){
				int x = ch.pos % w;
				int y = ch.pos / w;
				int aimX = (int)GameMath.gate(0, x + 4*(x - from % w), w-1);
				int aimY = (int)GameMath.gate(0, y + 4*(y - from / w), Dungeon.level.height()-1);
				Ballistica away = new Ballistica(ch.pos, aimX + aimY*w, Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(ch, away, 4, false, true, this, false);
			}
		}

		for (Char ch : Dungeon.level.spreadFrost(cells)){
			if (ch.alignment != Char.Alignment.ALLY) Buff.prolong(ch, Chill.class, 4f);
		}
	}

	@Override
	public int value() {
		return (int)(60 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	@Override
	public int energyVal() {
		return (int)(12 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		private static final int OUT_QUANTITY = 3;

		{
			inputs =  new Class[]{PotionOfFrost.class, RimeChitin.class};
			inQuantity = new int[]{1, 1};

			cost = 8;

			output = RimebreathBrew.class;
			outQuantity = OUT_QUANTITY;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			Catalog.countUse(RimeChitin.class);
			return super.brew(ingredients);
		}

	}

}
