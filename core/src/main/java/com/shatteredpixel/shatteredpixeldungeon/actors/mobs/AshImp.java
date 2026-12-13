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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EnhancedRings;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AshImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class AshImp extends Mob {

	//only plain boons burn, never levitation, food or buffs that hold something like a stored ally
	private static final Class<?>[] BOONS = {
			Haste.class, Bless.class, Adrenaline.class, Stamina.class, Invisibility.class, MindVision.class,
			Awareness.class, MagicalSight.class, Foresight.class, Light.class, Recharging.class,
			ArtifactRecharge.class, Barkskin.class, BlobImmunity.class, FrostImbue.class, EnhancedRings.class };

	{
		spriteClass = AshImpSprite.class;

		HP = HT = 60;
		defenseSkill = 30;

		EXP = 12;
		maxLvl = 26;

		loot = Generator.Category.SCROLL;
		lootChance = 0.33f;

		properties.add( Property.DEMONIC );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 16, 24 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 40;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );

		//burns the boon with the most time left, or the barrier if there is none
		Buff best = null;
		for (Buff b : enemy.buffs()) {
			for (Class<?> c : BOONS) {
				if (c.isInstance( b ) && (best == null || b.cooldown() > best.cooldown())) best = b;
			}
		}
		Barrier barrier = enemy.buff( Barrier.class );

		if (best != null) {
			best.detach();
			if (enemy == Dungeon.hero) GLog.w( Messages.get( this, "strip", best.name() ) );
			else if (enemy.alignment == Alignment.ALLY) GLog.w( Messages.get( this, "strip_ally", enemy.name(), best.name() ) );
		} else if (barrier != null && barrier.shielding() > 1) {
			barrier.decShield( barrier.shielding() - barrier.shielding() / 2 );
			if (enemy == Dungeon.hero) GLog.w( Messages.get( this, "strip_barrier" ) );
		}

		return damage;
	}

}
