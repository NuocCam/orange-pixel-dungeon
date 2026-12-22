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

package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

//a last step sideways out of a killing blow. it needs time to gather itself again
public class Phasing extends Armor.Glyph {

	private static ItemSprite.Glowing VIOLET = new ItemSprite.Glowing( 0x9966FF );

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		if (!(defender instanceof Hero) || damage <= 0 || Dungeon.bossLevel()
				|| defender.buff( Recharging.class ) != null) {
			return damage;
		}
		//we use a tracker so that this only answers what gets through armor
		Buff.affect( defender, PhasingTracker.class ).level = armor.buffedLvl();
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return VIOLET;
	}

	public static class PhasingTracker extends Buff {

		{
			actPriority = Actor.VFX_PRIO;
		}

		private int level = 0;

		public int phase( int damage ){
			//only a hit that would leave you under a quarter of your health
			if (damage <= 0 || target.HP + target.shielding() - damage >= target.HT / 4f) {
				return damage;
			}
			if (!ScrollOfTeleportation.teleportChar( target, Phasing.class )) {
				return damage;
			}
			Buff.prolong( target, Invisibility.class, 2f );
			Buff.affect( target, Recharging.class, Math.max( 50, 100 - 5*Math.max( 0, level ) ) );
			GLog.p( Messages.get( Phasing.class, "phased" ) );
			return 0;
		}

		@Override
		public boolean act() {
			detach();
			return true;
		}
	}

	public static class Recharging extends FlavourBuff {

		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight( 0.6f, 0.4f, 1f );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, visualcooldown() / 100f );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
	}
}
