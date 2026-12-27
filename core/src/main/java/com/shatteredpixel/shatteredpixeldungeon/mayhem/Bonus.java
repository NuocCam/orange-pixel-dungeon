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

package com.shatteredpixel.shatteredpixeldungeon.mayhem;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.BloodDebt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.LongHunt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Wildfire;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//what augments and sets add to the hero's numbers, each sum with its limit
public class Bonus {

	public static float damage( Hero hero, Char enemy ){
		//a share of extra damage, enemy is null for zaps
		float share = 0;

		BloodDebt.GlassFang fang = hero.buff( BloodDebt.GlassFang.class );
		if (fang != null) share += fang.value( fang.rank ) / 100f;

		LongHunt.TrophyBelt belt = hero.buff( LongHunt.TrophyBelt.class );
		if (belt != null){
			share += Math.min( 2*(RoomRun.elites + RoomRun.bosses), belt.value( belt.rank ) ) / 100f;
		}

		if (enemy != null){
			//the next hit after a kill, zaps dont use it up so they dont get it
			RoomTracker tracker = hero.buff( RoomTracker.class );
			if (tracker != null && tracker.primed && AugmentSet.LONG_HUNT.has( hero, 2 )){
				share += AugmentSet.LONG_HUNT.has( hero, 3 ) ? 0.35f : 0.2f;
			}
			if (MobPart.body( enemy ).buff( Burning.class ) != null && AugmentSet.WILDFIRE.has( hero, 3 )){
				share += 0.15f;
			}
		}

		return Math.min( 0.6f, share );
	}

	public static int armor( Hero hero, int dr ){
		int armor = 0;

		Wildfire.AshCloak cloak = hero.buff( Wildfire.AshCloak.class );
		if (cloak != null){
			for (int ofs : PathFinder.NEIGHBOURS9){
				Char ch = Actor.findChar( hero.pos + ofs );
				if (Blob.volumeAt( hero.pos + ofs, Fire.class ) > 0 || (ch != null && ch.buff( Burning.class ) != null)){
					armor += cloak.value( cloak.rank );
					break;
				}
			}
		}

		//at most 30% of what you rolled or 4
		return Math.min( armor, Math.max( 4, Math.round( dr*0.3f ) ) );
	}

	public static int health( Hero hero, int HT ){
		LongHunt.Gladiator gladiator = hero.buff( LongHunt.Gladiator.class );
		if (gladiator != null){
			//at most 10% or 10
			HT += Math.min( gladiator.health, Math.max( 10, Math.round( HT*0.1f ) ) );
		}
		if (hero.buff( BloodDebt.GlassFang.class ) != null) HT = Math.round( HT*0.8f );
		return Math.max( 10, HT );
	}

	public static int round( float x ){
		//the part left over is a chance, small shares would vanish otherwise
		int whole = (int)x;
		if (x > whole && Random.Float() < x - whole) whole++;
		return whole;
	}
}
