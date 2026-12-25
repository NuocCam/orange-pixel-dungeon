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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.frozen.IceSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnowLurkerSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class SnowLurker extends Mob {

	{
		spriteClass = SnowLurkerSprite.class;

		HP = HT = 60;
		defenseSkill = 17;

		EXP = 9;
		maxLvl = 17;

		loot = MysteryMeat.class;
		lootChance = 0.125f;

		properties.add(Property.ICY);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 13, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	@Override
	protected boolean act() {
		//stepping next to it is enough, no detection roll
		if (state != HUNTING && state != FLEEING && alignment == Alignment.ENEMY && paralysed <= 0
				&& Dungeon.hero.invisible <= 0 && Dungeon.level.adjacent(pos, Dungeon.hero.pos)){
			aggro(Dungeon.hero);
			target = Dungeon.hero.pos;
			alerted = true;
		}
		hide();
		boolean result = super.act();
		hide();
		return result;
	}

	private void hide(){
		//only snow covers it, not ice, water or grass
		int terrain = Dungeon.level.map[pos];
		boolean hidden = isAlive() && state != HUNTING && state != FLEEING
				&& (terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO)
				&& !Dungeon.level.frosty(pos);
		Buried under = buff( Buried.class );
		if (hidden && under == null){
			Buff.affect( this, Buried.class );
		} else if (!hidden && under != null){
			under.detach();
		}
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		IceSheet.spread( enemy.pos, PathFinder.NEIGHBOURS8, 3 );
		return damage;
	}

	public static class Buried extends Buff {

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )){
				target.invisible++;
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			target.invisible--;
			super.detach();
		}

		@Override
		public void fx( boolean on ) {
			if (on) target.sprite.alpha( 0.25f );
			else    target.sprite.alpha( 1f );
		}
	}
}
