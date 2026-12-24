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

package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Rimesteel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class WandOfBifrost extends DamageWand {

	{
		image = ItemSpriteSheet.WAND_BIFROST;
	}

	public int min(int lvl){
		return 2+lvl;
	}

	public int max(int lvl){
		return 4+3*lvl;
	}

	public static int frost( int lvl ){
		return 6+3*lvl;
	}

	@Override
	public void onZap(Ballistica bolt) {

		WandOfFrost.coldOnCell(bolt);

		ArrayList<Integer> ground = new ArrayList<>();
		ground.add(bolt.collisionPos);

		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch != null){

			int damage = damageRoll();

			//nothing gets through to a frozen target
			if (ch.buff(Frost.class) == null){
				boolean chilled = ch.buff(Chill.class) != null;

				wandProc(ch, chargesPerCast());
				ch.damage(damage, this);
				Sample.INSTANCE.play( Assets.Sounds.HIT_MAGIC, 1, 1.1f * Random.Float(0.87f, 1.15f) );

				if (ch.isAlive()){
					Bifrost.add(ch, frost(buffedLvl()));
					if (chilled){
						Buff.affect(ch, Frost.class, 2f);
					} else if (Dungeon.level.water[ch.pos]){
						Buff.affect(ch, Chill.class, 3+buffedLvl());
					}
				}
			}
		} else {
			Dungeon.level.pressCell(bolt.collisionPos);
		}

		WandOfFrost.freezeGround(ground, 3+buffedLvl());
	}

	@Override
	public String statsDesc() {
		if (levelKnown)
			return Messages.get(this, "stats_desc", min(), max(), frost(buffedLvl()));
		else
			return Messages.get(this, "stats_desc", min(0), max(0), frost(0));
	}

	@Override
	public String upgradeStat2(int level) {
		return Integer.toString(frost(level));
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent,
				MagicMissile.BIFROST,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		int level = Math.max( 0, staff.buffedLvl() );

		//same odds as chilling
		if (Random.Float() < (level+1f)/(level+4f) * procChanceMultiplier(attacker)) {
			//half of what a bolt leaves
			Bifrost.add(defender, (frost(level) + 1)/2);
		}
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(Random.Int(2) == 0 ? 0x9BE4FB : 0xB48CFF);
		particle.am = 0.6f;
		particle.setLifespan(2f);
		float angle = Random.Float(PointF.PI2);
		particle.speed.polar( angle, 2f);
		particle.acc.set( 0f, 1f);
		particle.setSize( 0f, 1.5f);
		particle.radiateXY(Random.Float(1f));
	}

	//a wand of frost, or a staff holding one, and everything it had stays with it
	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{WandOfFrost.class, Rimesteel.class};
			inQuantity = new int[]{1, 1};

			cost = 24;

			output = WandOfBifrost.class;
			outQuantity = 1;
		}

		private static boolean frostStaff( Item item ){
			return item instanceof MagesStaff && ((MagesStaff)item).wandClass() == WandOfFrost.class;
		}

		@Override
		public boolean testIngredients( ArrayList<Item> ingredients ) {
			boolean frost = false;
			boolean steel = false;
			for (Item i : ingredients){
				if (!i.isIdentified()) return false;
				if (i.getClass() == Rimesteel.class) {
					steel |= i.quantity() > 0;
				//an equipped staff can't leave the bag, so the pot would double it
				} else if (i.getClass() == WandOfFrost.class || (frostStaff(i) && !i.isEquipped(Dungeon.hero))){
					frost |= i.quantity() > 0;
				}
			}
			return frost && steel;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			if (!testIngredients(ingredients)) return null;

			Item result = sampleOutput(ingredients);
			for (Item i : ingredients){
				i.quantity(i.quantity() - 1);
			}
			Catalog.countUse(Rimesteel.class);
			return result;
		}

		//shown in the pot too, so the ingredient is only ever read
		@Override
		public Item sampleOutput( ArrayList<Item> ingredients ) {
			//the guide asks without any
			if (ingredients != null) for (Item i : ingredients){
				if (frostStaff(i)){
					return ((MagesStaff)i).withWand(WandOfBifrost.class);
				} else if (i instanceof WandOfFrost){
					Bundle held = new Bundle();
					i.storeInBundle(held);
					Wand wand = Reflection.newInstance(WandOfBifrost.class);
					wand.restoreFromBundle(held);
					return wand;
				}
			}
			return new WandOfBifrost();
		}

	}

}
