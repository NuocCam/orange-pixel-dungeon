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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonFeed;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import java.util.ArrayList;
import com.watabou.utils.Random;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Bundle;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.levels.HiddenLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

//the things you pick in mayhem descent. Each one is a buff on the hero, with an upside and a cost.
//The tracker adds up the numbers, so these only say what theirs are
public abstract class MayhemAugment extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	//new ones go on the end
	public static final Class[] ALL = {BattleTrance.class, IronHide.class, GildedGreed.class, WyrmBlood.class,
			CrownOfThorns.class, BloodPrice.class, SecondWind.class, Warband.class,
			GlassFang.class, DragonsTithe.class, Unbowed.class, SeersEye.class,
			WanderersToll.class, Gladiator.class, Scavenger.class, WyrmPact.class,
			Dragonheart.class, DoomPact.class,
			EmberTrail.class, ChainReaction.class, LastStand.class, Bloodthirst.class,
			ShadowTwin.class, Bounty.class, AllIn.class, GravityWell.class,
			Firestorm.class, GoldenBounty.class, WyrmTithe.class};

	//duo augments, each needs both of its halves before it is offered
	public static Class[] halvesOf( int index ){
		Class c = ALL[index];
		if (c == Firestorm.class)    return new Class[]{EmberTrail.class, ChainReaction.class};
		if (c == GoldenBounty.class) return new Class[]{Bounty.class, GildedGreed.class};
		if (c == WyrmTithe.class)    return new Class[]{DragonsTithe.class, WyrmPact.class};
		return null;
	}

	public static boolean isDuo( int index ){
		return halvesOf( index ) != null;
	}

	public static boolean isRare( int index ){
		Class c = ALL[index];
		return c == Dragonheart.class || c == DoomPact.class || c == AllIn.class || c == GravityWell.class;
	}

	//plain stat ones, not offered any more. old runs keep theirs
	public static boolean retired( int index ){
		Class c = ALL[index];
		return c == BattleTrance.class || c == IronHide.class || c == WyrmBlood.class
				|| c == BloodPrice.class || c == SecondWind.class || c == Warband.class;
	}

	//how much of your natural regen you keep
	public static float regenFactor( Char ch ){
		if (!Dungeon.mayhem) return 1f;
		if (ch.buff( Bloodthirst.class ) != null) return 0f;
		if (ch.buff( ShadowTwin.class ) != null) return 0.5f;
		return 1f;
	}

	//how much stronger every enemy gets, on top of the floor
	public float enemyCost(){
		return 0f;
	}

	//multiplies the hero's accuracy, evasion, damage and armour
	public float heroFactor(){
		return 1f;
	}

	//the same for allies. The best one counts
	public float allyFactor(){
		return 1f;
	}

	//max health it costs, it isnt offered if that would leave under 10
	public int hpCost(){
		return 0;
	}

	//the moment it is picked
	public void onPick( Hero hero ){
	}

	//every time the hero comes to a new floor of the main dungeon
	public void onArrive( Hero hero ){
	}

	//nothing to do each turn, unless a subclass says so
	@Override
	public boolean act() {
		diactivate();
		return true;
	}

	//max health can go down, but never under 10
	protected static void changeHT( Hero hero, int amount ){
		hero.HTBoost += amount;
		hero.updateHT( true );
		if (hero.HT < 10){
			hero.HTBoost += 10 - hero.HT;
			hero.updateHT( true );
		}
	}

	//extra hunger every turn, on top of the usual one
	protected void starve( float extra ){
		Hunger hunger = target.buff( Hunger.class );
		if (hunger != null && !hunger.isStarving() && !Dungeon.level.locked){
			hunger.affectHunger( -extra );
		}
		spend( TICK );
	}

	protected static void give( Hero hero, Item item ){
		if (!item.collect()){
			Heap heap = Dungeon.level.drop( item, hero.pos );
			if (heap.sprite != null) heap.sprite.drop();
		}
	}

	public static class BattleTrance extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 1.15f;
		}

		@Override
		public int hpCost() {
			return 10;
		}

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, -hpCost() );
		}
	}

	public static class IronHide extends MayhemAugment {

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, +20 );
		}

		//a bit of hunger on top of the usual one every turn, 1.6 times as fast in all
		@Override
		public boolean act() {
			starve( 0.6f );
			return true;
		}
	}

	public static class GildedGreed extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.06f;
		}

		@Override
		public void onPick( Hero hero ) {
			give( hero, new ScrollOfUpgrade().identify() );
			Dungeon.gold += 250;
			Statistics.goldCollected += 250;
		}
	}

	public static class WyrmBlood extends MayhemAugment {

		{
			immunities.add( Burning.class );
			resistances.add( ToxicGas.class );
			resistances.add( Corrosion.class );
		}

		@Override
		public float heroFactor() {
			return 0.96f;
		}
	}

	public static class CrownOfThorns extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.04f;
		}

		@Override
		public void onPick( Hero hero ) {
			hero.STR++;
			if (hero.sprite != null) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, "1", FloatingText.STRENGTH );
			Dungeon.mobsToChampion = 0;
		}

		//the next enemy to be made is a champion, once on each floor
		@Override
		public void onArrive( Hero hero ) {
			Dungeon.mobsToChampion = 0;
		}
	}

	public static class BloodPrice extends MayhemAugment {

		@Override
		public void onPick( Hero hero ) {
			ScrollOfUpgrade scrolls = new ScrollOfUpgrade();
			scrolls.quantity( 2 );
			give( hero, scrolls.identify() );
			changeHT( hero, -hpCost() );
		}

		@Override
		public int hpCost() {
			return 15;
		}
	}

	public static class SecondWind extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.08f;
		}

		//also right away, so the floor you pick it on counts
		@Override
		public void onPick( Hero hero ) {
			onArrive( hero );
		}

		@Override
		public void onArrive( Hero hero ) {
			Buff.affect( hero, Barrier.class ).setShield( Math.round( hero.HT * 0.3f ) );
		}
	}

	public static class Warband extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 0.96f;
		}

		@Override
		public float allyFactor() {
			return 1.25f;
		}
	}

	public static class GlassFang extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 1.30f;
		}

		@Override
		public int hpCost() {
			return 25;
		}

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, -hpCost() );
		}
	}

	public static class DragonsTithe extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.08f;
		}

		@Override
		public void onPick( Hero hero ) {
			give( hero, new PotionOfStrength().identify() );
			Dungeon.gold = 0;
		}
	}

	public static class Unbowed extends MayhemAugment {

		{
			immunities.add( Paralysis.class );
			immunities.add( Vertigo.class );
		}

		@Override
		public boolean act() {
			starve( 0.3f );
			return true;
		}
	}

	public static class SeersEye extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.06f;
		}

		@Override
		public void onPick( Hero hero ) {
			onArrive( hero );
		}

		@Override
		public void onArrive( Hero hero ) {
			Buff.prolong( hero, MindVision.class, 30f );
			Dungeon.observe();
		}
	}

	//the extra picks are handed out by the tracker
	public static class WanderersToll extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.07f;
		}
	}

	public static class Gladiator extends MayhemAugment {

		//one champion a floor, even with the crown as well
		@Override
		public void onArrive( Hero hero ) {
			changeHT( hero, +3 );
			Dungeon.mobsToChampion = 0;
		}
	}

	public static class Scavenger extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.05f;
		}

		@Override
		public void onArrive( Hero hero ) {
			give( hero, Generator.random( Generator.Category.POTION ) );
		}
	}

	public static class WyrmPact extends MayhemAugment {

		@Override
		public float heroFactor() {
			return 0.90f;
		}

		@Override
		public float allyFactor() {
			return 1.40f;
		}
	}

	public static class Dragonheart extends MayhemAugment {

		{
			immunities.add( Burning.class );
			immunities.add( Frost.class );
			immunities.add( Chill.class );
			immunities.add( Bifrost.class );
		}

		@Override
		public float enemyCost() {
			return 0.15f;
		}

		@Override
		public float heroFactor() {
			return 1.10f;
		}

		@Override
		public void onPick( Hero hero ) {
			changeHT( hero, +30 );
		}
	}

	public static class DoomPact extends MayhemAugment {

		@Override
		public float enemyCost() {
			return 0.08f;
		}

		@Override
		public void onPick( Hero hero ) {
			ScrollOfUpgrade scrolls = new ScrollOfUpgrade();
			scrolls.quantity( 3 );
			give( hero, scrolls.identify() );
			changeHT( hero, -hpCost() );
		}

		@Override
		public int hpCost() {
			return 30;
		}
	}

	public static class EmberTrail extends MayhemAugment {

		{
			immunities.add( Burning.class );
		}

		public static void step( Hero hero, int from ){
			if (hero.buff( EmberTrail.class ) == null || Dungeon.branch == HiddenLevel.BRANCH
					|| Dungeon.level.water[from] || Dungeon.level.solid[from]) return;
			if (nearShop( from )) return;
			GameScene.add( Blob.seed( from, 4, Fire.class ) );
		}

		//a shopkeeper would run off with the stock
		static boolean nearShop( int cell ){
			for (Mob mob : Dungeon.level.mobs){
				if (mob instanceof Shopkeeper && Dungeon.level.distance( mob.pos, cell ) <= 4) return true;
			}
			return false;
		}
	}

	public static class ChainReaction extends MayhemAugment {

		private float last = -1;
		private int blasts = 0;

		public static void blast( Mob dead ){
			ChainReaction a = Dungeon.hero.buff( ChainReaction.class );
			if (a == null || dead.EXP <= 0 || Char.hasProp( dead, Char.Property.BOSS )) return;
			//a blast that kills explodes again, all at the same moment
			if (a.last != Actor.now()){
				a.last = Actor.now();
				a.blasts = 0;
			}
			if (a.blasts >= 6) return;
			a.blasts++;

			int centre = dead.pos;
			int dmg = Math.round( dead.HT * 0.3f );
			Firestorm.spread( dead );
			if (Dungeon.level.heroFOV[centre]){
				CellEmitter.center( centre ).burst( BlastParticle.FACTORY, 12 );
				Sample.INSTANCE.play( Assets.Sounds.BLAST );
			}
			for (int ofs : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar( centre + ofs );
				if (ch == null || ch == dead || !ch.isAlive()) continue;
				//a shopkeeper would pack up and leave
				if (ch instanceof NPC && ch.alignment == Char.Alignment.NEUTRAL) continue;
				ch.damage( dmg, a );
				if (ch == Dungeon.hero && !ch.isAlive()){
					Dungeon.fail( ChainReaction.class );
					GLog.n( Messages.get(ChainReaction.class, "ondeath") );
				}
			}
		}
	}

	public static class LastStand extends MayhemAugment {

		//one bit for each floor its gone off on
		private int used = 0;
		private boolean slowNext = false;

		public static void check( Hero hero ){
			LastStand a = hero.buff( LastStand.class );
			//a hidden floor gets its own bit, its depth is the floor above
			int bit = 1 << (Dungeon.depth + (Dungeon.branch == HiddenLevel.BRANCH ? 12 : 0));
			if (a == null || !hero.isAlive() || hero.HP >= hero.HT * 0.3f || (a.used & bit) != 0) return;
			a.used |= bit;
			a.slowNext = true;
			Buff.affect( hero, Swiftthistle.TimeBubble.class ).reset( 3 );
		}

		@Override
		public boolean act() {
			if (slowNext && target.buff( Swiftthistle.TimeBubble.class ) == null){
				slowNext = false;
				Buff.prolong( target, Slow.class, 6f );
			}
			spend( TICK );
			return true;
		}

		private static final String USED = "used";
		private static final String SLOW_NEXT = "slow_next";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( USED, used );
			bundle.put( SLOW_NEXT, slowNext );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			used = bundle.getInt( USED );
			slowNext = bundle.getBoolean( SLOW_NEXT );
		}
	}

	public static class Bloodthirst extends MayhemAugment {

		public static void drink( Hero hero, Char enemy, int damage ){
			enemy = MobPart.body( enemy );
			if (hero.buff( Bloodthirst.class ) == null || !(enemy instanceof Mob) || ((Mob) enemy).EXP <= 0
					|| hero.belongings.attackingWeapon() instanceof MissileWeapon) return;
			int heal = Math.round( 0.2f * Math.min( damage, enemy.HP ) );
			if (heal <= 0 || hero.HP >= hero.HT) return;
			hero.HP = Math.min( hero.HT, hero.HP + heal );
			if (hero.sprite != null) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
	}

	public static class ShadowTwin extends MayhemAugment {

		public int counter = 0;

		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (hero.visibleEnemies() > 0 && ++counter >= 20){
				int out = 0;
				for (Mob mob : Dungeon.level.mobs){
					if (mob instanceof MirrorImage) out++;
				}
				if (out < 2) ScrollOfMirrorImage.spawnImages( hero, 1 );
				counter = 0;
			}
			spend( TICK );
			return true;
		}

		private static final String COUNTER = "counter";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( COUNTER, counter );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			counter = bundle.getInt( COUNTER );
		}
	}

	public static class Bounty extends MayhemAugment {

		//also right away, so the floor you pick it on counts
		@Override
		public void onPick( Hero hero ) {
			onArrive( hero );
		}

		@Override
		public void onArrive( Hero hero ) {
			if (Dungeon.level == null) return;
			ArrayList<Mob> pool = new ArrayList<>();
			for (Mob mob : Dungeon.level.mobs){
				if (mob.alignment == Char.Alignment.ENEMY && mob.EXP > 0 && mob.buffs( ChampionEnemy.class ).isEmpty()
						&& !Char.hasProp( mob, Char.Property.BOSS ) && !Char.hasProp( mob, Char.Property.MINIBOSS )){
					pool.add( mob );
				}
			}
			if (pool.isEmpty()) return;
			Buff.affect( Random.element( pool ), BountyMark.class );
			GLog.p( Messages.get(Bounty.class, "marked") );
		}
	}

	public static class BountyMark extends Buff {

		public int left = 150;

		@Override
		public boolean act() {
			if (left <= 0){
				diactivate();
				return true;
			}
			if (--left <= 0){
				Mob mob = (Mob) target;
				diactivate();
				if (mob.isAlive()){
					Buff.affect( mob, ChampionForm.KINDS[Random.Int( ChampionForm.KINDS.length )] );
					mob.beckon( Dungeon.hero.pos );
					GLog.w( Messages.get(BountyMark.class, "escaped") );
					GoldenBounty.missed();
				}
				return true;
			}
			spend( TICK );
			return true;
		}

		public static void claim( Mob mob ){
			BountyMark mark = mob.buff( BountyMark.class );
			if (mark == null || mark.left <= 0) return;
			Item[] pay = { Generator.random( Generator.Category.POTION ), Generator.random( Generator.Category.SCROLL ) };
			for (Item item : pay){
				Heap heap = Dungeon.level.drop( item, mob.pos );
				if (heap.sprite != null) heap.sprite.drop();
			}
			GLog.p( Messages.get(BountyMark.class, "claimed") );
			GoldenBounty.claimed( mob.pos );
		}

		@Override
		public int icon() {
			return left > 0 ? BuffIndicator.CHALLENGE : BuffIndicator.NONE;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 2f, 1.7f, 0.2f );
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( left );
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", left);
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			left = bundle.getInt( LEFT );
		}
	}

	public static class AllIn extends MayhemAugment {

		@Override
		public void onPick( Hero hero ) {
			onArrive( hero );
		}

		@Override
		public void onArrive( Hero hero ) {
			int shield = Math.min( hero.HT, Dungeon.gold / 10 );
			if (shield > 0) Buff.affect( hero, GoldShield.class ).setShield( shield );
		}

		//spent gold is spent shield
		@Override
		public boolean act() {
			GoldShield shield = target.buff( GoldShield.class );
			if (shield != null && shield.shielding() > Dungeon.gold / 10){
				shield.decShield( shield.shielding() - Dungeon.gold / 10 );
			}
			spend( TICK );
			return true;
		}
	}

	public static class GoldShield extends ShieldBuff {

		{
			type = buffType.POSITIVE;
			detachesAtZero = false;
			revivePersists = true;
		}

		@Override
		public int absorbDamage( int dmg ) {
			int before = shielding();
			int left = super.absorbDamage( dmg );
			Dungeon.gold = Math.max( 0, Dungeon.gold - 10 * (before - shielding()) );
			Item.updateQuickslot();
			return left;
		}

		@Override
		public int icon() {
			return shielding() > 0 ? BuffIndicator.ARMOR : BuffIndicator.NONE;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 2f, 1.6f, 0.3f );
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( shielding() );
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", shielding());
		}
	}

	public static class GravityWell extends MayhemAugment {

		private int counter = 0;

		public void pull( Hero hero ){
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
				if (mob.alignment != Char.Alignment.ENEMY || mob.state == mob.PASSIVE || !Dungeon.level.heroFOV[mob.pos]
						|| Char.hasProp( mob, Char.Property.BOSS ) || Char.hasProp( mob, Char.Property.IMMOVABLE )
						|| mob instanceof Piranha) continue;
				int dist = Dungeon.level.distance( hero.pos, mob.pos );
				if (dist < 2 || dist > 4) continue;
				int spot = -1;
				for (int ofs : PathFinder.NEIGHBOURS8){
					int cell = hero.pos + ofs;
					if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null
							&& (!Char.hasProp( mob, Char.Property.LARGE ) || Dungeon.level.openSpace[cell])
							&& (spot == -1 || Dungeon.level.trueDistance( cell, mob.pos ) < Dungeon.level.trueDistance( spot, mob.pos ))){
						spot = cell;
					}
				}
				if (spot == -1) continue;
				if (mob.sprite != null) Actor.add( new Pushing( mob, mob.pos, spot ) );
				mob.pos = spot;
				Dungeon.level.occupyCell( mob );
			}
		}

		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (hero.visibleEnemies() > 0 && ++counter >= 12){
				pull( hero );
				counter = 0;
			}
			spend( TICK );
			return true;
		}

		private static final String COUNTER = "counter";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( COUNTER, counter );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			counter = bundle.getInt( COUNTER );
		}
	}

	// **** duo augments ****

	public static class Firestorm extends MayhemAugment {

		//an enemy that goes off while burning lights the tiles around it
		static void spread( Mob dead ){
			if (Dungeon.hero.buff( Firestorm.class ) == null || Dungeon.branch == HiddenLevel.BRANCH) return;
			Blob fire = Dungeon.level.blobs.get( Fire.class );
			boolean burning = dead.buff( Burning.class ) != null || (fire != null && fire.volume > 0 && fire.cur[dead.pos] > 0);
			if (!burning) return;
			for (int ofs : PathFinder.NEIGHBOURS8){
				int cell = dead.pos + ofs;
				if (Dungeon.level.water[cell] || Dungeon.level.solid[cell] || EmberTrail.nearShop( cell )) continue;
				GameScene.add( Blob.seed( cell, 4, Fire.class ) );
			}
		}
	}

	public static class GoldenBounty extends MayhemAugment {

		public static final int GOLD = 100;

		static void claimed( int pos ){
			if (Dungeon.hero.buff( GoldenBounty.class ) == null) return;
			Heap heap = Dungeon.level.drop( new Gold( GOLD ), pos );
			if (heap.sprite != null) heap.sprite.drop();
		}

		static void missed(){
			if (Dungeon.hero.buff( GoldenBounty.class ) == null || Dungeon.gold <= 0) return;
			int lost = Math.min( GOLD, Dungeon.gold );
			Dungeon.gold -= lost;
			Item.updateQuickslot();
			GLog.w( Messages.get( GoldenBounty.class, "lost", lost ) );
		}
	}

	public static class WyrmTithe extends MayhemAugment {

		public static final int FEED_PRICE = 150;

		//gold set aside that hasn't made a whole feed yet
		private int stored = 0;

		public static boolean dragonAround(){
			if (Dungeon.level == null) return false;
			for (Mob mob : Dungeon.level.mobs){
				if (mob instanceof BabyDragon && mob.alignment == Char.Alignment.ALLY) return true;
			}
			return false;
		}

		//takes the dragon's half of a gold pile, returns what the hero keeps
		public static int tithe( Hero hero, int amount ){
			WyrmTithe a = hero.buff( WyrmTithe.class );
			if (a == null || !dragonAround()) return amount;
			int share = amount / 2;
			a.stored += share;
			while (a.stored >= FEED_PRICE){
				a.stored -= FEED_PRICE;
				give( hero, new DragonFeed() );
				GLog.p( Messages.get( WyrmTithe.class, "feed" ) );
			}
			return amount - share;
		}

		@Override
		public String desc() {
			String desc = Messages.get( this, "desc" );
			if (target != null) desc += "\n\n" + Messages.get( this, "stored", stored, FEED_PRICE );
			return desc;
		}

		private static final String STORED = "stored";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STORED, stored );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stored = bundle.getInt( STORED );
		}
	}

}
