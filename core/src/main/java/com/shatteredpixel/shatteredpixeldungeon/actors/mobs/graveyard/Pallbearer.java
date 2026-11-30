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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.graveyard.BlessedTaper;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PallbearerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Pallbearer extends GraveMob {

	//stays gone even if healed
	private boolean lid = true;

	{
		spriteClass = PallbearerSprite.class;
		properties.add(Property.INORGANIC);

		HP = HT = 40;
		defenseSkill = 6;
		baseSpeed = 0.75f;

		EXP = 7;
		maxLvl = 14;

		loot = Generator.Category.ARMOR;
		lootChance = 0.2f;
	}

	public boolean hasLid(){
		return lid;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 14 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + (lid ? Random.NormalIntRange(2, 9) : Random.NormalIntRange(0, 4));
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		if (lid && isAlive() && HP*2 <= HT){
			loseLid();
			if (Dungeon.level.heroFOV[pos]){
				GLog.w(Messages.get(this, "lid"));
			}
			if (sprite != null) updateSpriteState();
		}
	}

	private void loseLid(){
		lid = false;
		baseSpeed = 1f;
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (sprite instanceof PallbearerSprite){
			((PallbearerSprite)sprite).showLid(lid);
		}
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.GUARD_ARM.count);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.GUARD_ARM.count++;
		return super.createLoot();
	}

	@Override
	public void rollToDropLoot() {
		super.rollToDropLoot();
		//20% taper, on top of the armor and its limit
		if (canDropLoot() && Random.Float() < 0.2f){
			Dungeon.level.drop(new BlessedTaper(), pos).sprite.drop();
		}
	}

	private static final String LID = "lid";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LID, lid);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		if (!bundle.getBoolean(LID)) loseLid();
	}
}
