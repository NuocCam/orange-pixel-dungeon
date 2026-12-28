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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Anvil;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.BloodDebt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.LongHunt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Unseen;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Wildfire;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//what augments, sets and talents add to the hero's numbers, each sum with its limit
public class Bonus {

	public static float damage( Hero hero, Char enemy ){
		//a share of extra damage, enemy is null for zaps
		float share = always( hero );

		if (enemy == null){
			share += web( "wand" );
		} else {
			share += web( hero.belongings.attackingWeapon() instanceof MissileWeapon ? "ranged" : "melee" );
			if (enemy instanceof Mob && ((Mob) enemy).surprisedBy( hero )){
				share += web( "surprise" );
				Unseen.LongShadow shadow = hero.buff( Unseen.LongShadow.class );
				if (shadow != null) share += shadow.value( shadow.rank ) / 100f;
			}
			if (RoomRun.web.contains( "long_shot" )){
				int between = Dungeon.level.distance( hero.pos, enemy.pos ) - 1;
				share += Math.min( 0.15f, 0.03f * Math.max( 0, between ) );
			}

			//the next hit after a kill, zaps dont use it up so they dont get it
			RoomTracker tracker = hero.buff( RoomTracker.class );
			if (tracker != null && tracker.riposte) share += 0.25f;
			if (tracker != null && tracker.primed && AugmentSet.LONG_HUNT.has( hero, 2 )){
				share += AugmentSet.LONG_HUNT.has( hero, 3 ) ? 0.35f : 0.2f;
			}
			if (MobPart.body( enemy ).buff( Burning.class ) != null && AugmentSet.WILDFIRE.has( hero, 3 )){
				share += 0.15f;
			}
		}

		//faster hits have less room left, damage a turn stops at 60% more too
		if (enemy != null){
			KindOfWeapon weapon = hero.belongings.attackingWeapon();
			float base = weapon == null ? 1 : (weapon.min() + weapon.max()) / 2f;
			float room = 1.6f * base;
			//the blade's fire and the crown's strength count toward it too
			if (hero.buff( Wildfire.KindledBlade.class ) != null && MobPart.body( enemy ).buff( Burning.class ) != null){
				room -= (2 + Dungeon.scalingDepth()/8f) * (1 + web( "element" ));
			}
			//and a wall, 3-6 on every fourth hit
			Anvil.EmptyHands hands = hero.buff( Anvil.EmptyHands.class );
			if (hands != null && hands.canThrow( enemy )) room -= 4.5f/4;
			//what armor throws back, about half of it is ever used
			Armor worn = hero.belongings.armor();
			if (worn != null && AugmentSet.ANVIL.has( hero, 2 ) && Dungeon.level.adjacent( hero.pos, enemy.pos )){
				room -= (AugmentSet.ANVIL.has( hero, 3 ) ? 0.35f : 0.2f) * ((worn.DRMin() + worn.DRMax())/2f + 2) / 2;
			}
			//3 strikes at half damage, a room is about 20 hits
			if (hero.buff( Unseen.EchoStep.class ) != null) room -= 0.12f * base;
			if (hero.buff( LongHunt.CrownOfThorns.class ) != null) base += 0.5f;
			share = Math.min( Math.max( 0, room / (base * (1 + speed( hero, weapon ))) - 1 ), share );
		}
		share = Math.min( 0.6f, share );
		//the class level is on top of the limit
		if (enemy != null && !(hero.belongings.attackingWeapon() instanceof MissileWeapon)){
			share += ClassLevel.melee( RoomRun.classLevel );
		}
		return share;
	}

	//what is there whatever you hit
	private static float always( Hero hero ){
		float share = 0;

		BloodDebt.GlassFang fang = hero.buff( BloodDebt.GlassFang.class );
		if (fang != null) share += fang.value( fang.rank ) / 100f;

		LongHunt.TrophyBelt belt = hero.buff( LongHunt.TrophyBelt.class );
		if (belt != null){
			share += Math.min( 2*(RoomRun.elites + RoomRun.bosses), belt.value( belt.rank ) ) / 100f;
		}

		return share;
	}

	//a talent stat as a share. Health is in points, so it goes to Web.sum itself
	public static float web( String stat ){
		return Web.sum( RoomRun.web, stat ) / 100f;
	}

	public static float zap( Hero hero, Wand wand ){
		float share = damage( hero, null );
		if (wand instanceof WandOfFireblast || wand instanceof WandOfFrost || wand instanceof WandOfLightning){
			share += web( "element" );
		}
		return Math.min( 0.6f, share );
	}

	//weapon is null for bare hands
	public static float speed( Hero hero, KindOfWeapon weapon ){
		float damage = Math.min( 0.6f, always( hero ) + web( weapon instanceof MissileWeapon ? "ranged" : "melee" ) );
		//speed gets what damage leaves. Both multiply, so it is worth less the harder you hit
		return Math.min( web( "speed" ), 0.6f - damage ) / (1 + damage);
	}

	public static int armor( Hero hero, int dr ){
		float armor = dr * web( "armor" );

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

		if (hero.buff( ShieldCharge.StandFast.class ) != null) armor += dr * 0.2f;

		Anvil.StoneSkin stone = hero.buff( Anvil.StoneSkin.class );
		if (stone != null && stone.holds()) armor += stone.value( stone.rank );

		//at most 30% of what you rolled or 4, the class level on top
		armor = Math.min( armor, Math.max( 4, Math.round( dr*0.3f ) ) ) + dr * ClassLevel.armor( RoomRun.classLevel );
		int more = round( armor );
		//a price comes off after the limit
		if (hero.buff( Anvil.GlassArmor.class ) != null) more -= round( (dr + armor) * 0.25f );
		return more;
	}

	public static int health( Hero hero, int HT ){
		//never rolled, it has to come out the same every time
		float more = Web.sum( RoomRun.web, "health" );
		LongHunt.Gladiator gladiator = hero.buff( LongHunt.Gladiator.class );
		if (gladiator != null) more += gladiator.health;
		//at most 10% or 10, the class level on top
		HT += Math.round( Math.min( more, Math.max( 10, Math.round( HT*0.1f ) ) ) + HT * ClassLevel.health( RoomRun.classLevel ) );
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
