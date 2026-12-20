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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CollectorSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//sent after the black market's fourth sale. Quick, takes gold with every hit, and gives
// it all back with a quarter of what you spent if you put it down
public class Collector extends Mob {

	{
		spriteClass = CollectorSprite.class;

		int d = Dungeon.depth;
		HP = HT = 20 + 4*d;
		defenseSkill = 6 + d;
		baseSpeed = 2f;

		EXP = d/2 + 2;
		maxLvl = d + 4;

		state = HUNTING;
	}

	private int taken = 0;
	private int cut = 0;

	public void setCut( int cut ){
		this.cut = cut;
	}

	@Override
	public int damageRoll() {
		int d = Dungeon.depth;
		return Random.NormalIntRange( 1 + d/3, 4 + d/2 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + Dungeon.depth;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy instanceof Hero && Dungeon.gold > 0){
			int grab = Math.min( Dungeon.gold, Random.NormalIntRange( 5*Dungeon.depth, 10*Dungeon.depth ) );
			Dungeon.gold -= grab;
			Item.updateQuickslot();
			taken += grab;
			enemy.sprite.showStatusWithIcon( CharSprite.NEGATIVE, Integer.toString( grab ), FloatingText.GOLD );
		}
		return damage;
	}

	@Override
	public void rollToDropLoot() {
		int owed = taken + cut;
		if (owed > 0){
			//picking it back up counts it again
			Statistics.goldCollected -= taken;
			Dungeon.level.drop( new Gold( owed ), pos ).sprite.drop();
			GLog.p( Messages.get( this, "drops", owed ) );
		}
		super.rollToDropLoot();
	}

	@Override
	public String description() {
		String desc = super.description();
		if (taken > 0) desc += "\n\n" + Messages.get( this, "carries", taken );
		return desc;
	}

	private static final String TAKEN = "taken";
	private static final String CUT = "cut";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TAKEN, taken );
		bundle.put( CUT, cut );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		taken = bundle.getInt( TAKEN );
		cut = bundle.getInt( CUT );
	}
}
