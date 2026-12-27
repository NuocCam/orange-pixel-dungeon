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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EmberCenser;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MedicKit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SoulJar;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Bundle;

import java.util.Arrays;

//keeps the rules of a room: what walking in and each kill give, and the healing limit
public class RoomTracker extends Buff {

	{
		revivePersists = true;
	}

	//only these get turns from a new room or a kill, nothing else of yours runs
	private static final Class[] BY_TURNS = {
			Wand.Charger.class, MeleeWeapon.Charger.class, ClassArmor.Charger.class, Crystal.CrystalRepair.class,
			CloakOfShadows.cloakRecharge.class, DriedRose.roseRecharge.class, EmberCenser.Smouldering.class,
			EtherealChains.chainsRecharge.class, HolyTome.TomeRecharge.class, LloydsBeacon.beaconRecharge.class,
			SkeletonKey.keyRecharge.class, SoulJar.jarRecharge.class, TalismanOfForesight.Foresight.class,
			TimekeepersHourglass.hourglassRecharge.class, UnstableSpellbook.bookRecharge.class,
			MedicKit.MedicKitRecharge.class, AlchemistsToolkit.kitEnergy.class
	};

	//healing and shields this room, and the parts of a point not paid yet
	private float given;
	private float healPart;
	private float shieldPart;
	//the limit is lower while you walk in
	public boolean entering;

	public static void enter( Hero hero ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		tracker.given = tracker.healPart = tracker.shieldPart = 0;
		tracker.entering = true;

		Hunger hunger = Buff.affect( hero, Hunger.class );
		hunger.affectHunger( -hungerCost() );
		if (hunger.isStarving()) {
			//never takes the last point
			hero.HP = Math.max( 1, hero.HP - Math.round( hero.HT * 0.1f ) );
		} else {
			//more in the first rooms, a new hero has little else
			float share = Dungeon.room <= 3 ? 0.4f : 0.2f;
			hero.HP = Math.min( hero.HT, hero.HP + Math.round( hero.HT * share ) );
		}
		chargeTurns( hero, 200 );

		tracker.entering = false;
	}

	private static int hungerCost(){
		return RoomRun.omen == RoomRun.HUNGRY ? 200 : 150;
	}

	//rooms you can still walk into before one finds you starving
	public static int fedRooms( Hero hero ){
		Hunger hunger = hero.buff( Hunger.class );
		int level = hunger == null ? 0 : hunger.hunger();
		//a meat pie isnt counted, it also runs out by turns
		return (int)(Hunger.STARVING - 1 - level) / hungerCost();
	}

	public static void chargeTurns( Hero hero, int turns ){
		//gives what that many turns of waiting would in a normal run
		Regeneration.charging = true;
		for (Buff buff : hero.buffs()) {
			if (!fills( hero, buff )) continue;

			float before = buff.cooldown();
			for (int i = 0; i < turns; i++) buff.act();
			//these turns never passed, so its clock goes back
			buff.fixTime( buff.cooldown() - before );
		}
		Regeneration.charging = false;

		//its own act would drop a live shield
		BrokenSeal.WarriorShield seal = hero.buff( BrokenSeal.WarriorShield.class );
		if (seal != null) seal.passTurns( turns );
	}

	private static boolean fills( Hero hero, Buff buff ){
		if (!Arrays.asList( BY_TURNS ).contains( buff.getClass() )) return false;
		//curses do their harm on normal turns only. The medic kit fills even when cursed
		return !(buff instanceof Artifact.ArtifactBuff
				&& ((((Artifact.ArtifactBuff) buff).isCursed() && !(buff instanceof MedicKit.MedicKitRecharge))
				|| hero.buff( MagicImmune.class ) != null));
	}

	//if none of those turns would give you anything
	public static boolean charged( Hero hero ){
		for (Buff buff : hero.buffs()) {
			if (!fills( hero, buff )) continue;
			if (buff instanceof Wand.Charger && !((Wand.Charger) buff).full()) return false;
			if (buff instanceof Artifact.ArtifactBuff && !((Artifact.ArtifactBuff) buff).full()) return false;
			if (buff instanceof Crystal.CrystalRepair && !((Crystal.CrystalRepair) buff).full()) return false;
		}
		Item armor = hero.belongings.armor();
		if (armor instanceof ClassArmor && ((ClassArmor) armor).charge < 100) return false;
		MeleeWeapon.Charger ability = hero.buff( MeleeWeapon.Charger.class );
		if (hero.heroClass == HeroClass.DUELIST && ability != null && ability.charges < ability.chargeCap()) return false;
		BrokenSeal.WarriorShield seal = hero.buff( BrokenSeal.WarriorShield.class );
		return seal == null || !seal.coolingDown();
	}

	public static void onKill( Mob mob, Object cause ){
		//summoned ones dont count
		if (mob.EXP > 0 && mob.maxLvl >= 0) chargeTurns( Dungeon.hero, 10 );
	}

	public static int grantHeal( Hero hero, float amount ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		//a full hero doesnt use up the limit
		tracker.healPart += tracker.take( hero, Math.min( amount, hero.HT - hero.HP ) );
		int heal = (int)(tracker.healPart + 0.001f);
		tracker.healPart -= heal;

		if (tracker.entering) hero.HP += heal; //theres no scene to show it yet
		else                  hero.heal( heal );
		return heal;
	}

	public static int grantShield( Hero hero, float amount ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		tracker.shieldPart += tracker.take( hero, amount );
		int shield = (int)(tracker.shieldPart + 0.001f);
		tracker.shieldPart -= shield;

		if (shield > 0) Buff.affect( hero, Barrier.class ).incShield( shield );
		return shield;
	}

	private float take( Hero hero, float amount ){
		//8% of max health a room or 4, and only 5% or 3 of it on entering
		float limit = entering ? Math.max( 3, hero.HT * 0.05f ) : Math.max( 4, hero.HT * 0.08f );
		amount = Math.max( 0, Math.min( amount, limit - given ) );
		given += amount;
		return amount;
	}

	private static final String GIVEN		= "given";
	private static final String HEAL_PART	= "heal_part";
	private static final String SHIELD_PART	= "shield_part";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GIVEN, given );
		bundle.put( HEAL_PART, healPart );
		bundle.put( SHIELD_PART, shieldPart );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		given = bundle.getFloat( GIVEN );
		healPart = bundle.getFloat( HEAL_PART );
		shieldPart = bundle.getFloat( SHIELD_PART );
	}
}
