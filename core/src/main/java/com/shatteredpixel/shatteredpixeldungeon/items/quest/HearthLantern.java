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

package com.shatteredpixel.shatteredpixeldungeon.items.quest;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadFoundryLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class HearthLantern extends Item {

	{
		image = ItemSpriteSheet.HEARTH_LANTERN;
		unique = true;
	}

	private int heat = 100;

	public int heat(){
		return heat;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (Dungeon.level instanceof DeadFoundryLevel) actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		return actions;
	}

	@Override
	public boolean collect( Bag container ) {
		if (!super.collect( container )) return false;
		//picked up down in the foundry, after being made room for
		if (Dungeon.level instanceof DeadFoundryLevel && container.owner == Dungeon.hero) {
			light(Dungeon.hero);
		}
		return true;
	}

	public static void kindle( Hero hero ){
		if (hero.belongings.getItem(HearthLantern.class) != null) light(hero);
	}

	private static void light( Hero hero ){
		if (hero.buff(Flame.class) == null) Buff.affect(hero, Flame.class).start();
	}

	public static boolean burning(){
		if (!(Dungeon.level instanceof DeadFoundryLevel)) return false;
		HearthLantern lantern = Dungeon.hero.belongings.getItem(HearthLantern.class);
		return lantern != null && lantern.heat > 0;
	}

	//it only cools down there
	public static void drain( int amount ){
		if (!(Dungeon.level instanceof DeadFoundryLevel)) return;
		HearthLantern lantern = Dungeon.hero.belongings.getItem(HearthLantern.class);
		if (lantern != null) lantern.cool(amount);
	}

	private void cool( int amount ){
		if (heat == 0) return;
		int before = heat;
		heat = Math.max(0, heat - amount);
		updateQuickslot();

		if (heat == 0) {
			GLog.n(Messages.get(this, "out"));
			Dungeon.observe();
		} else {
			//early enough to still walk back to a fire
			if (before > 50 && heat <= 50) GLog.w(Messages.get(this, "low"));
			if (before > 33 && heat <= 33) Dungeon.observe();
		}
	}

	public void refill(){
		if (heat < 67) GLog.p(Messages.get(this, "warmed"));
		boolean dim = heat < 34;
		heat = 100;
		updateQuickslot();
		if (dim) Dungeon.observe();
	}

	@Override
	public int image() {
		if (heat > 66)      return image;
		else if (heat > 33) return image+1;
		else if (heat > 0)  return image+2;
		else                return image+3;
	}

	@Override
	public String status() {
		return heat + "%";
	}

	@Override
	public String desc() {
		String desc = super.desc() + "\n\n";
		if (heat > 0)   return desc + Messages.get(this, "desc_heat", heat);
		else            return desc + Messages.get(this, "desc_out");
	}

	@Override
	public boolean keptThroughLostInventory() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String HEAT = "heat";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(HEAT, heat);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		heat = bundle.getInt(HEAT);
	}

	public static class Flame extends Buff {

		{
			revivePersists = true;
		}

		private int turns;

		void start(){
			spend(TICK);
		}

		@Override
		public boolean act() {
			HearthLantern lantern = Dungeon.hero.belongings.getItem(HearthLantern.class);
			if (lantern == null || !(Dungeon.level instanceof DeadFoundryLevel)){
				detach();
				return true;
			}

			DeadFoundryLevel foundry = (DeadFoundryLevel) Dungeon.level;
			foundry.greet();

			if (foundry.besideFurnace(target.pos)){
				lantern.refill();
			} else if (!target.flying && (foundry.water[target.pos] || foundry.frosty(target.pos))){
				lantern.cool(3);
			} else if (++turns % 4 != 0){
				//75 heat per 100 turns
				lantern.cool(1);
			}

			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.LIGHT;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.6f, 0.2f);
		}

		@Override
		public float iconFadePercent() {
			HearthLantern lantern = Dungeon.hero.belongings.getItem(HearthLantern.class);
			return lantern == null ? 1 : (100 - lantern.heat)/100f;
		}

		@Override
		public String desc() {
			HearthLantern lantern = Dungeon.hero.belongings.getItem(HearthLantern.class);
			return Messages.get(this, "desc", lantern == null ? 0 : lantern.heat);
		}
	}

}
