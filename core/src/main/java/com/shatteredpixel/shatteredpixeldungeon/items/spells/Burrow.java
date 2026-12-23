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

package com.shatteredpixel.shatteredpixeldungeon.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.RimeChitin;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class Burrow extends Spell {

	private static final int RANGE = 8;

	{
		image = ItemSpriteSheet.BURROW;

		talentChance = 1/(float)Recipe.OUT_QUANTITY;
	}

	@Override
	protected void onCast( Hero hero ) {
		if (hero.rooted){
			PixelScene.shake( 1, 1f );
			GLog.w( Messages.get(this, "rooted") );
			return;
		}
		GameScene.selectCell(digger);
	}

	private boolean canReach( int cell ){
		boolean seen = Dungeon.level.visited[cell] || Dungeon.level.mapped[cell] || Dungeon.level.heroFOV[cell];
		if (!seen || Actor.findChar(cell) != null) return false;

		//the walk there, through anyone in the way
		boolean[] ground = new boolean[Dungeon.level.length()];
		for (int i = 0; i < ground.length; i++){
			ground[i] = Dungeon.level.passable[i] && !Dungeon.level.water[i];
		}
		if (!ground[cell]) return false;
		PathFinder.buildDistanceMap( curUser.pos, ground, RANGE );
		return PathFinder.distance[cell] != Integer.MAX_VALUE;
	}

	private void dig( int cell ){
		detach( curUser.belongings.backpack );
		Invisibility.dispel();

		dirt( curUser.pos );
		curUser.sprite.interruptMotion();
		curUser.busy();
		curUser.move( cell, false );
		dirt( cell );

		//up out of the floor, unless a trap down there has already thrown us elsewhere
		final Hero hero = curUser;
		boolean rising = hero.pos == cell;
		if (rising) {
			hero.sprite.place( cell );
			PointF spot = new PointF( hero.sprite.x, hero.sprite.y );
			hero.sprite.y += 8;
			hero.sprite.alpha( 0 );
			PosTweener rise = new PosTweener( hero.sprite, spot, 0.3f );
			//no acting till we're up, or the rise drags the sprite back
			rise.listener = new Tweener.Listener() {
				@Override
				public void onComplete( Tweener tweener ) {
					hero.next();
				}
			};
			hero.sprite.parent.add( rise );
			hero.sprite.parent.add( new AlphaTweener( hero.sprite, 1, 0.3f ) );
		}

		Dungeon.level.occupyCell( curUser );
		Dungeon.observe();
		GameScene.updateFog();

		HashSet<Char> bodies = new HashSet<>();
		for (int ofs : PathFinder.NEIGHBOURS8){
			Char ch = MobPart.body(Actor.findChar(curUser.pos + ofs));
			if (ch != null && ch.alignment != Char.Alignment.ALLY && bodies.add(ch)){
				Frost.freeze( ch, 2f );
			}
		}

		updateQuickslot();
		curUser.spend( 1f );
		if (!rising) curUser.next();

		Catalog.countUse(getClass());
		if (Random.Float() < talentChance) {
			Talent.onScrollUsed(curUser, curUser.pos, talentFactor, getClass());
		}
	}

	private void dirt( int cell ){
		//rock and ice thrown up out of the hole
		Splash.at( cell, 0xFF8A7560, 10 );
		Splash.at( cell, 0xFFD8F3FF, 8 );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.6f );
	}

	private final CellSelector.Listener digger = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (cell == null) return;

			if (canReach(cell)){
				dig(cell);
			} else {
				GLog.w( Messages.get(Burrow.class, "cant_reach") );
			}
		}

		@Override
		public String prompt() {
			return Messages.get(Burrow.class, "prompt");
		}
	};

	@Override
	public int value() {
		return (int)(60 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	@Override
	public int energyVal() {
		return (int)(12 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		private static final int OUT_QUANTITY = 4;

		{
			inputs =  new Class[]{ScrollOfMagicMapping.class, RimeChitin.class};
			inQuantity = new int[]{1, 1};

			cost = 8;

			output = Burrow.class;
			outQuantity = OUT_QUANTITY;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			Catalog.countUse(RimeChitin.class);
			return super.brew(ingredients);
		}

	}

}
