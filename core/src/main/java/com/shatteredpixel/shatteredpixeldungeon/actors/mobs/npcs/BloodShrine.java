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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.BloodShrineRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BloodShrineSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

//a bleeding statue that sells an uncursed wand or ring for a quarter of your max health
public class BloodShrine extends NPC {

	{
		spriteClass = BloodShrineSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	public Item offer;
	public boolean used;

	//the max health the debt takes away
	public static final float CUT = 0.25f;
	//levels of xp that pay it back
	public static final float PRICE = 3f;

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//nothing touches it
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (sprite != null) sprite.turnTo( pos, c.pos );
		if (c != Dungeon.hero){
			return super.interact(c);
		}

		if (used || offer == null){
			GLog.i( Messages.get(this, "spent") );
		} else if (c.buff(Debt.class) != null){
			GLog.w( Messages.get(this, "refuse") );
		} else {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndOptions(
							sprite(),
							Messages.titleCase(name()),
							Messages.get(BloodShrine.this, "offer", offer.name()),
							Messages.get(BloodShrine.this, "accept"),
							Messages.get(BloodShrine.this, "decline")
					){
						@Override
						protected void onSelect( int index ) {
							if (index == 0) accept(Dungeon.hero);
						}
					});
				}
			});
		}
		return true;
	}

	public void accept( Hero hero ){
		if (used || hero.buff(Debt.class) != null) return;

		Buff.affect(hero, Debt.class);
		hero.updateHT(false);

		if (!offer.collect()){
			Dungeon.level.drop(offer, hero.pos);
		}
		used = true;

		if (hero.sprite != null){
			hero.sprite.emitter().burst(BloodParticle.BURST, 20);
		}
		Sample.INSTANCE.play(Assets.Sounds.HIT);
	}

	private static final String OFFER = "offer";
	private static final String USED  = "used";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(OFFER, offer);
		bundle.put(USED, used);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		offer = (Item) bundle.get(OFFER);
		used = bundle.getBoolean(USED);
	}

	//one floor per chapter at most, from the seed so it doesnt disturb level generation.
	//Gives 0 for no shrine in that chapter, base is 0, 5, 10 or 15
	//no Math.floorMod, the ios runtime doesnt have it
	public static int floor( int base ){
		long seed = Dungeon.seed;
		if ((seed / (29 + base) % 2 + 2) % 2 != 0) return 0;
		return base + 2 + (int)((seed / (13 + base) % 3 + 3) % 3);
	}

	public static boolean here(){
		int depth = Dungeon.depth;
		if (Dungeon.branch != 0 || depth > 19 || depth % 5 == 0) return false;
		return depth == floor((depth - 1) / 5 * 5);
	}

	public static void spawnRoom( ArrayList<Room> initRooms ){
		if (here()){
			initRooms.add(new BloodShrineRoom());
		}
	}

	public static class Debt extends Buff {

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		//in levels of xp, it ends at PRICE
		public float paid;

		public static void pay( Hero hero, float percent ){
			Debt d = hero.buff(Debt.class);
			if (d == null) return;
			d.paid += percent;
			if (d.paid >= PRICE) d.detach();
		}

		@Override
		public void detach() {
			Char t = target;
			super.detach();
			//max health comes back, health doesnt
			if (t instanceof Hero) ((Hero) t).updateHT(false);
		}

		@Override
		public int icon() {
			return BuffIndicator.BLEEDING;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight(0.6f, 0.05f, 0.05f);
		}

		@Override
		public float iconFadePercent() {
			return Math.min(1, paid / PRICE);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", Math.min(100, Math.round(paid / PRICE * 100)));
		}

		private static final String PAID = "paid";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(PAID, paid);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			paid = bundle.getFloat(PAID);
		}
	}
}
