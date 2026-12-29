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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.FreedCaptive;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Mercenary;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShoreKeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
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
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SaltCube;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Anvil;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.BloodDebt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Lone;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.LongHunt;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Unseen;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.augments.Wildfire;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

//keeps the rules of a room: what walking in and each kill give, the healing limit and the picks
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
	private float healed;
	private float shielded;
	private float healPart;
	private float shieldPart;
	//the limit is lower while you walk in
	public boolean entering;

	//your next hit is stronger, from the long hunt set
	public boolean primed;
	//the blood debt shield was used in this room
	private boolean rescued;
	//the last region the second seal was used in
	public int sealRegion;

	//unseen set: surprise hits used and won back in this room, and if this attack is one
	private int ambushes;
	private int ambushBack;
	private boolean ambushing;
	//a hit is landing on you with 4 of anvil, nothing from it can shift or stun you
	public static boolean braced;

	//talents. Your next hit after a dodge
	public boolean riposte;
	//the one you just took by surprise
	private int struck;
	private boolean bled;
	//iron stomach let a starving room pass
	private boolean stomach;

	public int pending;
	//how many of those are extra ones, which only bring new cards. Used up first
	public int extra;
	public int picks;
	public int rerolls = 1;
	public int rerolled;
	//the pick window was put away
	public boolean hidden;
	public int[] offer;
	//every card which was on offer this run, a bit for each
	public long seen;

	public static void enter( Hero hero, Level level ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		tracker.healed = tracker.shielded = tracker.healPart = tracker.shieldPart = 0;
		tracker.rescued = tracker.bled = false;
		tracker.ambushes = tracker.ambushBack = 0;
		tracker.ambushing = braced = false;
		tracker.entering = true;
		Buff.detach( hero, ShieldCharge.Used.class );

		Hunger hunger = Buff.affect( hero, Hunger.class );
		hunger.affectHunger( -hungerCost() );
		boolean starving = hunger.isStarving();
		//iron stomach lets the first starving room pass
		if (!starving) {
			tracker.stomach = false;
		} else if (RoomRun.web.contains( "iron_stomach" ) && !tracker.stomach) {
			tracker.stomach = true;
			starving = false;
		}
		//more in the first rooms, a new hero has little else
		float share = (Dungeon.room <= 3 ? 0.4f : 0.2f) * SaltCube.healthRegenMultiplier();
		if (starving) {
			//never takes the last point
			hero.HP = Math.max( 1, hero.HP - Math.round( hero.HT * 0.1f ) );
		} else {
			hero.HP = Math.min( hero.HT, hero.HP + Math.round( hero.HT * share ) );
		}
		healAllies( hero, share );
		webEnter( hero );
		chargeTurns( hero, 200 );

		//level is the new room, it may not be switched to yet
		//backwards, so a champion is there before the bounty looks for someone plain
		ArrayList<Augment> augments = augments( hero );
		for (int i = augments.size()-1; i >= 0; i--){
			augments.get( i ).onEnter( hero, level );
		}

		tracker.entering = false;

		//talent healing is its own part of walking in, only the 8% of the room holds it
		if (!starving){
			float mend = Math.min( hero.HT * Bonus.web( "healing" ), tracker.limit( hero ) - tracker.healed );
			mend = Math.max( 0, Math.min( mend, hero.HT - hero.HP ) );
			tracker.healed += mend;
			hero.HP += Bonus.round( mend );
		}
	}

	//theirs doesnt come back by waiting either. Going hungry is only your problem
	private static void healAllies( Hero hero, float share ){
		DragonEgg egg = hero.belongings.getItem( DragonEgg.class );
		if (egg != null) egg.heal( share );
		//on their way to the new room with you
		for (Mob mob : Mob.held()){
			if (mob instanceof BabyDragon || mob instanceof Mercenary || mob instanceof FreedCaptive){
				mob.HP = Math.min( mob.HT, mob.HP + Math.round( mob.HT * share ) );
			}
		}
	}

	//what talents give for walking into a room, the first one too
	public static void webEnter( Hero hero ){
		if (RoomRun.web.contains( "bulwark" ) && (RoomRun.type == RoomRun.BATTLE
				|| RoomRun.type == RoomRun.ELITE || RoomRun.type == RoomRun.BOSS)){
			grantShield( hero, Math.max( 1, Math.round( hero.HT * 0.04f ) ) );
		}
		if (RoomRun.web.contains( "hunters_eye" )) Buff.prolong( hero, MindVision.class, 5f );
		if (RoomRun.web.contains( "deep_well" )) deepen( hero );
	}

	//one more charge for the best wand, picked again in every room
	private static void deepen( Hero hero ){
		ArrayList<Wand> wands = hero.belongings.getAllItems( Wand.class );
		for (MagesStaff staff : hero.belongings.getAllItems( MagesStaff.class )){
			if (staff.wand() != null) wands.add( staff.wand() );
		}
		Wand best = null;
		for (Wand wand : wands){
			if (best == null || wand.level() > best.level()) best = wand;
		}
		for (Wand wand : wands){
			if (wand.deep != (wand == best)){
				wand.deep = wand == best;
				wand.maxCharges += wand.deep ? 1 : -1;
				wand.curCharges = Math.min( wand.curCharges, wand.maxCharges );
			}
		}
	}

	private static int hungerCost(){
		return Math.round( (RoomRun.omen == RoomRun.HUNGRY ? 200 : 150) * SaltCube.hungerGainMultiplier() );
	}

	//rooms you can still walk into before one finds you starving
	public static int fedRooms( Hero hero ){
		Hunger hunger = hero.buff( Hunger.class );
		int level = hunger == null ? 0 : hunger.hunger();
		//a meat pie isnt counted, it also runs out by turns
		int rooms = (int)(Hunger.STARVING - 1 - level) / hungerCost();
		if (level < Hunger.STARVING && RoomRun.web.contains( "iron_stomach" )) rooms++;
		return rooms;
	}

	public static void chargeTurns( Hero hero, int turns ){
		//gives what that many turns of waiting would in a normal run
		turns = Bonus.round( turns * (1 + Bonus.web( "charge" )) );
		//a blast can kill while this runs, so its put back as it was
		boolean wasCharging = Regeneration.charging;
		Regeneration.charging = true;
		for (Buff buff : hero.buffs()) {
			if (!fills( hero, buff )) continue;

			float before = buff.cooldown();
			for (int i = 0; i < turns; i++) buff.act();
			//these turns never passed, so its clock goes back
			buff.fixTime( buff.cooldown() - before );
		}
		Regeneration.charging = wasCharging;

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
		Hero hero = Dungeon.hero;
		//a blast can take you with it, nothing more for you then
		if (!hero.isAlive()) return;

		//summoned ones dont count
		boolean real = mob.EXP > 0 && mob.maxLvl >= 0;
		if (real) chargeTurns( hero, 10 );

		LongHunt.Bounty.Mark.claim( mob );

		RoomTracker tracker = hero.buff( RoomTracker.class );
		if (real && cause == hero && tracker != null && tracker.struck == mob.id() && RoomRun.web.contains( "cutpurse" )){
			Heap heap = Dungeon.level.drop( new Gold( 8 ), mob.pos );
			if (heap.sprite != null) heap.sprite.drop();
		}

		if (real && !mob.buffs( ChampionEnemy.class ).isEmpty()){
			LongHunt.Gladiator gladiator = hero.buff( LongHunt.Gladiator.class );
			if (gladiator != null){
				gladiator.health += gladiator.value( gladiator.rank );
				hero.updateHT( true );
			}
			LongHunt.CrownOfThorns crown = hero.buff( LongHunt.CrownOfThorns.class );
			//a bounty that got away pays nothing
			if (crown != null && mob.buff( LongHunt.Bounty.Mark.class ) == null
					&& Random.Int( 100 ) < crown.value( crown.rank )){
				Item item = Generator.random();
				if (item.isUpgradable() && item.level() > 1) item.level( 1 );
				Heap heap = Dungeon.level.drop( item, mob.pos );
				if (heap.sprite != null) heap.sprite.drop();
			}
		}

		if (!real) return;

		if (cause == hero && tracker != null && tracker.struck == mob.id() && tracker.ambushBack < 3
				&& AugmentSet.UNSEEN.has( hero, 4 )){
			tracker.ambushBack++;
		}
		Unseen.CutAndRun cut = hero.buff( Unseen.CutAndRun.class );
		if (cut != null) cut.kill();

		if (AugmentSet.LONG_HUNT.has( hero, 2 )) Buff.affect( hero, RoomTracker.class ).primed = true;
		if (AugmentSet.LONG_HUNT.has( hero, 4 )) Buff.prolong( hero, Haste.class, 3f );
		if (mob.buff( Burning.class ) != null && AugmentSet.WILDFIRE.has( hero, 4 )){
			Wildfire.Flame.leave( mob.pos );
		}

		//last, it can kill the next one
		Wildfire.ChainReaction chain = hero.buff( Wildfire.ChainReaction.class );
		if (chain != null && !Char.hasProp( mob, Char.Property.BOSS )) chain.blast( mob );
	}

	//before the hit lands and wakes the enemy up
	public static void onAttack( Hero hero, Char enemy ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		//the first hits of a room, whether they needed it or not
		tracker.ambushing = enemy.alignment == Char.Alignment.ENEMY && hero.canSurpriseAttack()
				&& tracker.ambushLeft( hero ) > 0;
		if (tracker.ambushing) tracker.ambushes++;
		tracker.struck = enemy instanceof Mob && ((Mob) enemy).surprisedBy( hero ) ? enemy.id() : 0;
		tracker.riposte = false;
	}

	//your attack is through, the surprise it brought goes with it
	public static void attacked( Hero hero ){
		RoomTracker tracker = hero.buff( RoomTracker.class );
		if (tracker != null) tracker.ambushing = false;
	}

	private int ambushLeft( Hero hero ){
		int owned = AugmentSet.UNSEEN.owned( hero );
		return owned < 2 ? 0 : (owned < 3 ? 1 : 2) + ambushBack - ambushes;
	}

	//if a hit now takes the enemy by surprise whatever it saw
	public static boolean ambush( Hero hero ){
		RoomTracker tracker = hero.buff( RoomTracker.class );
		return tracker != null && (tracker.ambushing || tracker.ambushLeft( hero ) > 0);
	}

	public static void onDodge( Hero hero ){
		if (RoomRun.web.contains( "riposte" )) Buff.affect( hero, RoomTracker.class ).riposte = true;
	}

	public static void onHit( Hero hero, Char enemy, int damage ){
		if (enemy.alignment != Char.Alignment.ENEMY) return;
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		tracker.primed = false;

		if (!tracker.bled && tracker.struck == enemy.id() && RoomRun.web.contains( "first_blood" )){
			tracker.bled = true;
			Buff.affect( enemy, Bleeding.class ).set( Math.max( 2, damage / 4f ) );
		}

		if (hero.HP < hero.HT/2f){
			if (AugmentSet.BLOOD_DEBT.has( hero, 3 ))       grantHeal( hero, 2 );
			else if (AugmentSet.BLOOD_DEBT.has( hero, 2 ))  grantHeal( hero, 1 );
		}

		Char body = MobPart.body( enemy );
		Wildfire.KindledBlade blade = hero.buff( Wildfire.KindledBlade.class );
		if (blade != null && !Dungeon.level.water[body.pos] && Random.Int( 100 ) < blade.value( blade.rank )){
			Buff.affect( body, Burning.class ).reignite( body );
		}

		spread( hero, enemy );

		Anvil.EmptyHands hands = hero.buff( Anvil.EmptyHands.class );
		if (hands != null) hands.hit( hero, enemy );

		Lone.Frostbite frost = hero.buff( Lone.Frostbite.class );
		if (frost != null && Random.Int( 100 ) < frost.value( frost.rank )){
			Buff.prolong( body, Chill.class, 3f );
		}

		Lone.WideSwing wide = hero.buff( Lone.WideSwing.class );
		if (wide != null) wide.swing( enemy, damage );

		Unseen.Ricochet ricochet = hero.buff( Unseen.Ricochet.class );
		if (ricochet != null && hero.belongings.attackingWeapon() instanceof MissileWeapon){
			ricochet.jump( enemy, damage, (MissileWeapon) hero.belongings.attackingWeapon() );
		}
	}

	public static void spread( Hero hero, Char enemy ){
		Char body = MobPart.body( enemy );
		if (enemy.alignment != Char.Alignment.ENEMY || body.buff( Burning.class ) == null
				|| !AugmentSet.WILDFIRE.has( hero, 2 )) return;

		//to the closest other one
		Mob next = null;
		for (Mob mob : Dungeon.level.mobs){
			if (mob != body && !(mob instanceof MobPart) && mob.alignment == Char.Alignment.ENEMY
					&& !Dungeon.level.water[mob.pos] && Dungeon.level.distance( body.pos, mob.pos ) <= 2
					&& (next == null || Dungeon.level.trueDistance( body.pos, mob.pos )
							< Dungeon.level.trueDistance( body.pos, next.pos ))){
				next = mob;
			}
		}
		if (next != null) Buff.affect( next, Burning.class ).reignite( next );
	}

	//a fight is won, once a room
	public static void won( Hero hero ){
		Lone.PowderBag bag = hero.buff( Lone.PowderBag.class );
		if (bag != null) bag.won( hero );
		Lone.Flawless flawless = hero.buff( Lone.Flawless.class );
		if (flawless != null) flawless.won( hero );
	}

	//a hit of yours went past what the enemy had left
	public static void onOverkill( Mob mob, int damage, Object src ){
		Hero hero = Dungeon.hero;
		if (mob.alignment != Char.Alignment.ENEMY || (src != hero && !(src instanceof Wand))) return;
		Lone.Overkill over = hero.buff( Lone.Overkill.class );
		if (over != null) over.spill( mob, damage );
	}

	public static void onHurt( Hero hero ){
		if (!hero.isAlive()) return;

		BloodDebt.LastStand stand = hero.buff( BloodDebt.LastStand.class );
		if (stand != null && !stand.used && hero.HP*10 < hero.HT*3){
			stand.used = true;
			//reset adds a turn and the one which runs out is free too, so 2 less
			Buff.affect( hero, Swiftthistle.TimeBubble.class ).reset( stand.value( stand.rank ) - 2 );
		}

		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		if (!tracker.rescued && hero.HP*4 < hero.HT && AugmentSet.BLOOD_DEBT.has( hero, 4 )){
			tracker.rescued = true;
			//past the shield limit, its once a room anyway
			Buff.affect( hero, Barrier.class ).incShield( Math.max( 1, Math.round( hero.HT*0.08f ) ) );
		}
	}

	public static void onDamage( Mob mob, int lost, Object src ){
		Hero hero = Dungeon.hero;
		//not your flame or a corrupted one
		if (mob.alignment != Char.Alignment.ENEMY || (src != hero && !(src instanceof Wand))) return;

		BloodDebt.Bloodthirst thirst = hero.buff( BloodDebt.Bloodthirst.class );
		if (thirst != null && mob.EXP > 0 && mob.maxLvl >= 0){
			grantHeal( hero, lost * thirst.value( thirst.rank ) / 100f );
		}

		//after the damage, or the same hit would wake it
		LongHunt.OpenDoor door = hero.buff( LongHunt.OpenDoor.class );
		if (door != null && !door.used){
			door.used = true;
			if (mob.isAlive()){
				int turns = Char.hasProp( mob, Char.Property.BOSS ) ? 1 : door.value( door.rank );
				Buff.prolong( mob, Paralysis.class, turns );
			}
		}
	}

	public static ArrayList<Augment> augments( Hero hero ){
		ArrayList<Augment> result = new ArrayList<>();
		for (Class c : Augment.ALL){
			Augment augment = (Augment) hero.buff( c );
			if (augment != null) result.add( augment );
		}
		return result;
	}

	public static int[] roll( boolean[] can, int[] tiers, boolean[] started, long seed ){
		//mixed up, or close seeds would all start on the same card
		java.util.Random random = new java.util.Random( seed * 0x9E3779B97F4A7C15L );
		boolean[] left = can.clone();
		int[] cards = new int[3];
		int count = 0;
		while (count < cards.length){
			//a tier first, then a card of it
			float[] odds = new float[3];
			for (int i = 0; i < left.length; i++){
				if (left[i]) odds[tiers[i]] = tiers[i] == Augment.IRON ? 60 : tiers[i] == Augment.GOLD ? 35 : 5;
			}
			float at = random.nextFloat() * (odds[0] + odds[1] + odds[2]);
			if (odds[0] + odds[1] + odds[2] == 0) break;
			int tier = 0;
			while (at >= odds[tier]) at -= odds[tier++];

			//a set you started comes up more often
			float total = 0;
			for (int i = 0; i < left.length; i++){
				if (left[i] && tiers[i] == tier) total += started[i] ? 2 : 1;
			}
			at = random.nextFloat() * total;
			int card = 0;
			for (int i = 0; i < left.length && at >= 0; i++){
				if (left[i] && tiers[i] == tier){
					card = i;
					at -= started[i] ? 2 : 1;
				}
			}
			left[card] = false;
			cards[count++] = card;
		}
		return Arrays.copyOf( cards, count );
	}

	public static void levelUp( Hero hero ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		//every level up to 12, then every second one
		if (hero.lvl <= 12 || hero.lvl % 2 == 0) tracker.pending++;
		//and one more at 5, 10, 15 and 20
		if (hero.lvl % 5 == 0 && hero.lvl <= 20){
			tracker.pending++;
			tracker.extra++;
			//an offer already rolled is a normal one
			tracker.offer = null;
		}
	}

	//if one you dont have yet can come now
	private static boolean open( Hero hero, Augment augment ){
		boolean open = augments( hero ).size() < 10 && augment.usable( hero )
				&& (augment.set() == null || augment.set().price == 0 || RoomRun.sets.contains( augment.set().name() ))
				//and sigrun's pages have to be bought
				&& (!Arrays.asList( ShoreKeeper.Sigrun.PAGES ).contains( augment.getClass() )
						|| RoomRun.sets.contains( ShoreKeeper.Sigrun.key( augment.getClass() ) ));
		if (augment.halves() != null){
			for (Class half : augment.halves()) open &= hero.buff( half ) != null;
		}
		return open;
	}

	//three cards, or fewer if there arent that many
	private int[] cards( boolean owned, boolean onlyNew, long seed ){
		Hero hero = (Hero) target;
		boolean[] can = new boolean[Augment.ALL.length];
		boolean[] fresh = new boolean[can.length];
		int[] tiers = new int[can.length];
		boolean[] started = new boolean[can.length];
		boolean anyFresh = false;
		for (int i = 0; i < can.length; i++){
			Augment augment = (Augment) hero.buff( Augment.ALL[i] );
			if (augment != null){
				can[i] = owned && augment.rank < augment.most();
			} else {
				augment = (Augment) Reflection.newInstance( Augment.ALL[i] );
				can[i] = fresh[i] = open( hero, augment );
				anyFresh |= fresh[i];
			}
			tiers[i] = augment.tier();
			started[i] = augment.set() != null && augment.set().has( hero, 1 );
		}
		//with nothing new to show its a normal offer
		return roll( onlyNew && anyFresh ? fresh : can, tiers, started, seed );
	}

	public int[] offer(){
		//kept until a pick or a reroll, and seeded, so loading cant change it
		if (offer == null){
			offer = cards( true, extra > 0, RoomRun.id + 7919L*picks + 104729L*rerolled );
			for (int card : offer) seen |= 1L << card;
		}
		if (offer.length == 0){
			//nothing left to take, not kept so later picks end the same way
			pending = extra = 0;
			offer = null;
			return new int[0];
		}
		return offer;
	}

	//if the offer which is up is an extra one with only new cards
	public boolean extraOffer(){
		if (extra <= 0 || offer == null) return false;
		for (int card : offer){
			if (target.buff( Augment.ALL[card] ) != null) return false;
		}
		return true;
	}

	//one more of this, the same way for a pick and the grab bag
	private Augment take( int index ){
		Hero hero = (Hero) target;
		Class c = Augment.ALL[index];
		Augment augment = (Augment) hero.buff( c );
		if (augment == null) augment = (Augment) Buff.affect( hero, c );
		else                 augment.rank++;
		augment.onPick( hero );
		hero.updateHT( true );
		seen |= 1L << index;
		return augment;
	}

	//random new ones, as far as there are places
	public void grab( int count ){
		//never another bag, it is on you already
		int[] cards = cards( false, true, RoomRun.id + 7919L*picks + 15485863L );
		count = Math.min( count, Math.min( cards.length, 10 - augments( (Hero) target ).size() ) );
		String names = "";
		for (int i = 0; i < count; i++){
			if (i > 0) names += ", ";
			names += take( cards[i] ).name();
		}
		if (count > 0) GLog.p( Messages.get( Lone.GrabBag.class, "got", names ) );
	}

	public void reroll(){
		if (rerolls <= 0 || offer == null) return;
		rerolls--;
		rerolled++;
		offer = null;
	}

	public boolean pick( int[] shown, int slot ){
		//the window passes the offer it shows, so a second tap cant take another
		return shown == offer && pick( slot );
	}

	public boolean pick( int slot ){
		if (pending <= 0 || offer == null || slot < 0 || slot >= offer.length) return false;

		take( offer[slot] );
		if (extra > 0) extra--;
		pending--;
		picks++;
		offer = null;
		hidden = false;
		return true;
	}

	public void lose( Augment augment ){
		Hero hero = (Hero) target;
		augment.detach();
		augment.onLose( hero );
		hero.updateHT( false );
		pending += augment.rank;
		offer = null;
	}

	public static void give( int picks ){
		//for the debug scroll: use RoomTracker give 3
		if (DeviceCompat.isDebug()) Buff.affect( Dungeon.hero, RoomTracker.class ).pending += picks;
	}

	public static int grantHeal( Hero hero, float amount ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		//a full hero doesnt use up the limit
		amount = Math.max( 0, Math.min( Math.min( amount, hero.HT - hero.HP ), tracker.limit( hero ) - tracker.healed ) );
		tracker.healed += amount;
		tracker.healPart += amount;
		int heal = (int)(tracker.healPart + 0.001f);
		tracker.healPart -= heal;

		if (tracker.entering) hero.HP += heal; //theres no scene to show it yet
		else                  hero.heal( heal );
		return heal;
	}

	public static int grantShield( Hero hero, float amount ){
		RoomTracker tracker = Buff.affect( hero, RoomTracker.class );
		amount = Math.max( 0, Math.min( amount, tracker.limit( hero ) - tracker.shielded ) );
		tracker.shielded += amount;
		tracker.shieldPart += amount;
		int shield = (int)(tracker.shieldPart + 0.001f);
		tracker.shieldPart -= shield;

		if (shield > 0) Buff.affect( hero, Barrier.class ).incShield( shield );
		return shield;
	}

	//the healing and shield limits of a room start over
	public void refill(){
		healed = shielded = 0;
	}

	private float limit( Hero hero ){
		//8% of max health or 4, and only 5% or 3 on entering
		return entering ? Math.max( 3, hero.HT * 0.05f ) : Math.max( 4, hero.HT * 0.08f );
	}

	private static final String HEALED		= "healed";
	private static final String SHIELDED	= "shielded";
	private static final String HEAL_PART	= "heal_part";
	private static final String SHIELD_PART	= "shield_part";
	private static final String PRIMED		= "primed";
	private static final String AMBUSHES	= "ambushes";
	private static final String AMBUSH_BACK	= "ambush_back";
	private static final String RESCUED		= "rescued";
	private static final String PENDING		= "pending";
	private static final String EXTRA		= "extra";
	private static final String PICKS		= "picks";
	private static final String REROLLS		= "rerolls";
	private static final String REROLLED	= "rerolled";
	private static final String HIDDEN		= "hidden";
	private static final String OFFER		= "offer";
	private static final String SEEN		= "seen";
	private static final String RIPOSTE		= "riposte";
	private static final String BLED		= "bled";
	private static final String STOMACH		= "stomach";
	private static final String SEAL_REGION	= "seal_region";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HEALED, healed );
		bundle.put( SHIELDED, shielded );
		bundle.put( HEAL_PART, healPart );
		bundle.put( SHIELD_PART, shieldPart );
		bundle.put( PRIMED, primed );
		bundle.put( AMBUSHES, ambushes );
		bundle.put( AMBUSH_BACK, ambushBack );
		bundle.put( RESCUED, rescued );
		bundle.put( PENDING, pending );
		bundle.put( EXTRA, extra );
		bundle.put( PICKS, picks );
		bundle.put( REROLLS, rerolls );
		bundle.put( REROLLED, rerolled );
		bundle.put( HIDDEN, hidden );
		if (offer != null) bundle.put( OFFER, offer );
		bundle.put( SEEN, seen );
		bundle.put( RIPOSTE, riposte );
		bundle.put( BLED, bled );
		bundle.put( STOMACH, stomach );
		bundle.put( SEAL_REGION, sealRegion );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		healed = bundle.getFloat( HEALED );
		shielded = bundle.getFloat( SHIELDED );
		healPart = bundle.getFloat( HEAL_PART );
		shieldPart = bundle.getFloat( SHIELD_PART );
		primed = bundle.getBoolean( PRIMED );
		ambushes = bundle.getInt( AMBUSHES );
		ambushBack = bundle.getInt( AMBUSH_BACK );
		rescued = bundle.getBoolean( RESCUED );
		pending = bundle.getInt( PENDING );
		extra = bundle.getInt( EXTRA );
		picks = bundle.getInt( PICKS );
		rerolls = bundle.getInt( REROLLS );
		rerolled = bundle.getInt( REROLLED );
		hidden = bundle.getBoolean( HIDDEN );
		if (bundle.contains( OFFER )) offer = bundle.getIntArray( OFFER );
		seen = bundle.getLong( SEEN );
		riposte = bundle.getBoolean( RIPOSTE );
		bled = bundle.getBoolean( BLED );
		stomach = bundle.getBoolean( STOMACH );
		sealRegion = bundle.getInt( SEAL_REGION );
	}
}
