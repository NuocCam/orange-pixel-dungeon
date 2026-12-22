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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Gloom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SupplyRation;
import com.shatteredpixel.shatteredpixeldungeon.items.food.PhantomMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MeatPie;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MagicOrange;
import com.shatteredpixel.shatteredpixeldungeon.items.food.JungleBerryPieSlice;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.OathBroken;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Chilling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonBone;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonFeed;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonGear;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonScale;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Blandfruit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AdultDragonSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BabyDragonSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class BabyDragon extends DirectableAlly {

	{
		spriteClass = BabyDragonSprite.class;

		baseSpeed = 1.25f;

		//half damage from magic
		resistances.addAll( AntiMagic.RESISTS );

		//and none at all from its own element, fire until it is told otherwise. not the fiery trait, that makes water traps hurt
		immunities.addAll( Arrays.asList( FIRE_PROOF ) );
	}

	private static final Class[] FIRE_PROOF = { Fire.class, Burning.class, Blazing.class, WandOfFireblast.class,
			Elemental.FireElemental.class };
	private static final Class[] FROST_PROOF = { Chill.class, Frost.class, Freezing.class, Chilling.class,
			WandOfFrost.class, Elemental.FrostElemental.class };
	private static final Class[] STORM_PROOF = { Electricity.class, Shocking.class, WandOfLightning.class,
			Elemental.ShockElemental.class };

	//fire, frost or storm. set once when the egg hatches, and it grows up the same
	private static final Class[] SHADOW_PROOF = { Blindness.class, Gloom.DarkMagic.class, AdultDragon.DarkBolt.class };

	public static final int FIRE = 0, FROST = 1, STORM = 2, SHADOW = 3;
	public int kind = FIRE;

	//upgrade items it has eaten, these carry over when it grows up
	public int strengthFeeds = 0;
	public int upgradeFeeds = 0;

	//one pool for both kinds. older saves may hold more, they just cant eat any more
	public static final int MAX_FEEDS = 9;

	//what it wears, -1 for nothing. it sheds a scale at 14 and another at 21
	public int gear = -1;
	public int scalesShed = 0;

	public int fed() {
		return strengthFeeds + upgradeFeeds;
	}

	//each feed gives the flat gain or 8% of the base, whichever is more
	protected int boost( int base, int flat, int feeds ) {
		return base + Math.max( flat * feeds, Math.round(base * 0.08f * feeds) );
	}

	//tier 1 talents, three for each colour in the same order as the colours.
	//their ranks sit in the first three slots, the subclass ones in the other three
	public static final int SMOULDER = 0, SPARK_BITE = 1, ASH_FEAST = 2,
			COLD_BITE = 3, BITTER_COLD = 4, SHATTER = 5,
			QUICK_JAWS = 6, STATIC_BITE = 7, LIGHTNING_REFLEX = 8;
	//tier 2, three for each subclass in order
	public static final int THICK_HIDE = 9, IRON_SCALES = 10, RALLY_ROAR = 11,
			HOT_BLOOD = 12, WIDE_BREATH = 13, DREAD = 14,
			MARKED_PREY = 15, BANE = 16, KEEN_EYES = 17,
			HOARD_MIGHT = 18, GLEAMING_EYE = 19, DEEP_HOARD = 20;
	//the shadow dragon came last, so its class talents are after the rest
	public static final int HEX_BITE = 21, SIPHON = 22, AMBUSH = 23;
	public static final int MAX_RANK = 2;

	//picked once its grown, -1 until then
	public static final int WARDEN = 0, TYRANT = 1, STALKER = 2, HOARDER = 3;
	public int subclass = -1;
	//kills since it grew up, the subclass points come from these
	public int adultExp = 0;
	public int[] talentRanks = new int[6];

	//0 for a talent of another colour or subclass
	public int rank( int talent ) {
		if (talent >= 21) return kind == SHADOW ? talentRanks[talent - 21] : 0;
		if (talent < 9) return talent / 3 == kind ? talentRanks[talent % 3] : 0;
		return (talent - 9) / 3 == subclass ? talentRanks[3 + talent % 3] : 0;
	}

	//one point at ages 8, 11, 14, 17 and 20. never saved, so older dragons are owed theirs
	public int points() {
		return earnedPoints() - talentRanks[0] - talentRanks[1] - talentRanks[2];
	}

	private int earnedPoints() {
		return Math.min( 5, (age - 5) / 3 );
	}

	//how many points a tier can ever give, for the stars in its profile
	public static int maxPoints( int tier ) {
		return tier == 0 ? 5 : SUB_POINTS_AT.length;
	}

	//subclass points come at 20, 50, 80, 110 and 140 adult xp, which is ages 23, 26, 29, 32 and 35
	protected static final int[] SUB_POINTS_AT = { 20, 50, 80, 110, 140 };

	protected int earnedSubPoints() {
		int earned = 0;
		for (int at : SUB_POINTS_AT) {
			if (adultExp >= at) earned++;
		}
		return earned;
	}

	public int subPoints() {
		if (subclass < 0) return 0;
		return earnedSubPoints() - talentRanks[3] - talentRanks[4] - talentRanks[5];
	}

	//slots 0 to 2 are the class talents, 3 to 5 the subclass ones
	public boolean learn( int slot ) {
		if ((slot < 3 ? points() : subPoints()) <= 0 || talentRanks[slot] >= MAX_RANK) return false;
		talentRanks[slot]++;
		updateStats();
		Item.updateQuickslot();
		return true;
	}

	//bitter cold, chilled enemies hit softer while the dragon that knows it is on the floor
	public static float coldFactor( Char attacker ) {
		if (attacker.alignment != Char.Alignment.ENEMY || attacker.buff( Chill.class ) == null) return 1f;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof BabyDragon) return 1f - 0.1f * ((BabyDragon) mob).rank( BITTER_COLD );
		}
		return 1f;
	}

	//marked prey, for whatever it was sent after
	protected float preyMark( Char target ) {
		return target.id() == quarry ? 1f + 0.15f * rank( MARKED_PREY ) : 1f;
	}

	//marked prey, bane and hoard might, on the bite and the breath alike
	public float preyBonus( Char target ) {
		float bonus = preyMark( target );
		if (Char.hasProp( target, Property.MINIBOSS ) || !target.buffs( ChampionEnemy.class ).isEmpty()) {
			bonus *= 1f + 0.15f * rank( BANE );
		}
		//the two together never pass x1.3
		bonus = Math.min( bonus, 1.3f );
		//1% for every 300 gold up to 10%, or every 200 up to 15%
		if (rank( HOARD_MIGHT ) == 1)      bonus *= 1f + Math.min( 10, Dungeon.gold / 300 ) / 100f;
		else if (rank( HOARD_MIGHT ) == 2) bonus *= 1f + Math.min( 15, Dungeon.gold / 200 ) / 100f;
		return bonus;
	}

	//gleaming eye, while the dragon is out on the floor
	public static float gleam() {
		if (Dungeon.level == null) return 0f;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof BabyDragon) return 0.15f * ((BabyDragon) mob).rank( GLEAMING_EYE );
		}
		return 0f;
	}

	//smoulder, more against whats already burning
	protected float smoulder() {
		return new float[]{ 1f, 1.08f, 1.15f }[rank( SMOULDER )];
	}

	//ash feast
	protected void ashFeast() {
		if (rank( ASH_FEAST ) > 0 && isAlive()) {
			heal( Math.max( 1, Math.round(HT * 0.03f * rank( ASH_FEAST )) ) );
		}
	}

	//lightning reflex
	protected int dodgeBonus() {
		return 3 * rank( LIGHTNING_REFLEX );
	}

	//7 to 20 as a teen
	public int age = 7;
	public int ageExp = 0;

	//0 is full, same scale as the hero's
	public float hunger = 0;

	//switched with the whistle
	public boolean flyMode = false;

	private float resting = 0;
	private int starved = 0;

	//id of what you sent it after, -1 if nothing
	private int quarry = -1;

	//it grows up at 21, and a grown one keeps learning until 35
	public static final int MAX_AGE = 35;
	public static final int ADULT_XP = 10;

	//xp to get from this age to the next. 12 to hatch, then 112 more to reach 21,
	//so a teen grows up early enough to have some good years left
	public static int maxExp( int age ) {
		if (age >= 21) return ADULT_XP;
		if (age < 7) return 1 + age/3;
		else         return 5 + age/4;
	}

	//a shadow dragon is found late, so it grows up in less
	public static int maxExp( int age, int kind ) {
		if (kind == SHADOW && age < 21) return Math.max( 1, Math.round( maxExp(age) * 0.6f ) );
		return maxExp(age);
	}

	public int minDamage() {
		return boost( 3 + (age - 7)/2, 1, strengthFeeds ); //3 at 7, 9 at 20
	}

	public int maxDamage() {
		return boost( 5 + (age - 7), 1, strengthFeeds ); //5 at 7, 18 at 20
	}

	public int maxBlock() {
		return 1 + (age - 7)/3 + upgradeFeeds;
	}

	//a tile less than you see as a teen, a tile more as an adult
	public int sightChange() {
		if (readyToGrow()) return 1 + rank( KEEN_EYES );
		else               return -1;
	}

	@Override
	public CharSprite sprite() {
		CharSprite sprite = super.sprite();
		if (sprite instanceof BabyDragonSprite) ((BabyDragonSprite) sprite).paint( kind );
		if (sprite instanceof AdultDragonSprite) ((AdultDragonSprite) sprite).paint( kind, subclass );
		return sprite;
	}

	public void setKind( int kind ) {
		this.kind = kind;
		//each one shrugs off its own element and no other
		immunities.removeAll( Arrays.asList( FIRE_PROOF ) );
		immunities.removeAll( Arrays.asList( FROST_PROOF ) );
		immunities.removeAll( Arrays.asList( STORM_PROOF ) );
		immunities.removeAll( Arrays.asList( SHADOW_PROOF ) );
		if (kind == FROST)       immunities.addAll( Arrays.asList( FROST_PROOF ) );
		else if (kind == STORM)  immunities.addAll( Arrays.asList( STORM_PROOF ) );
		else if (kind == SHADOW) immunities.addAll( Arrays.asList( SHADOW_PROOF ) );
		else                     immunities.addAll( Arrays.asList( FIRE_PROOF ) );
	}

	//the sprite sheet for a colour
	public static String sheet( int kind, boolean adult ) {
		if (kind == FROST) return adult ? Assets.Sprites.ADULT_DRAGON_FROST : Assets.Sprites.BABY_DRAGON_FROST;
		if (kind == STORM) return adult ? Assets.Sprites.ADULT_DRAGON_STORM : Assets.Sprites.BABY_DRAGON_STORM;
		if (kind == SHADOW) return adult ? Assets.Sprites.ADULT_DRAGON_SHADOW : Assets.Sprites.BABY_DRAGON_SHADOW;
		return adult ? Assets.Sprites.ADULT_DRAGON : Assets.Sprites.BABY_DRAGON;
	}

	//the grown one wears something for its subclass
	public static String sheetFor( int kind, int subclass ) {
		if (subclass < 0) return sheet( kind, true );
		return sheet( kind, true ).replace( ".png", "_" + new String[]{ "warden", "tyrant", "stalker", "hoarder" }[subclass] + ".png" );
	}

	@Override
	public String name() {
		if (kind == FIRE) return super.name();
		return Messages.get(this, "name_" + kind);
	}

	@Override
	public String description() {
		String text = super.description();
		if (kind != FIRE) text = Messages.get(this, "desc_" + kind);
		//the journal describes one that was never on a floor, so it has no age or health to show
		if (Dungeon.level == null || Dungeon.hero == null || !Dungeon.level.mobs.contains( this )) return text;
		if (gear >= 0) text += "\n\n" + Messages.get(this, "gear", DragonGear.of( gear, kind ).name());
		return text
				+ "\n\n" + Messages.get(this, "stats", age, HP, HT, minDamage(), maxDamage(),
						maxBlock() + Barkskin.currentLevel(this))
				+ "\n\n" + Messages.get(this, "fed", Math.min(fed(), MAX_FEEDS), MAX_FEEDS, strengthFeeds, upgradeFeeds);
	}


	//3, 6 and 9 items are where it gets something new
	private void milestone() {
		if (fed() % 3 == 0) GLog.p( Messages.get(this, "milestone") );
	}

	//hatches a little tougher than the egg it came from: 23 with a level 3 hero, about 88 by age 21
	public int maxHp() {
		//18, so it never hatches weaker than its egg
		return boost( 18 + Math.round(heroBaseHP() * 0.2f) + 3*(age - 7), 5, upgradeFeeds );
	}

	//the hero's health from levels alone, so rings, elixirs and talents don't feed it
	protected static int heroBaseHP() {
		return 20 + 5*(Dungeon.hero.lvl - 1);
	}

	//health share of a dragon saved before the stat cut, until its new max is known
	private float hpRatio = -1;

	//its stats grow with its age, some health and its aim follow the hero
	public void updateStats() {
		//same dodge as the hero
		defenseSkill = Dungeon.hero.lvl + 4 + dodgeBonus();
		//from the floor's own sight, so dark floors dim it too
		viewDistance = Math.max( 1, Dungeon.level.viewDistance + sightChange() );

		int max = maxHp();
		if (hpRatio >= 0) {
			HT = max;
			HP = Math.max(1, Math.round(max * hpRatio));
			hpRatio = -1;
			return;
		}
		//missing hp stays the same both ways, so swapping a ring of might cant heal it
		HP = Math.max(1, Math.min(max, HP + max - HT));
		HT = max;
	}

	public void earnExp( int exp ) {
		if (readyToGrow()) return;

		ageExp += exp;
		boolean grew = false;
		while (age < 21 && ageExp >= maxExp(age, kind)) {
			ageExp -= maxExp(age, kind);
			int before = earnedPoints();
			age++;
			grew = true;
			updateStats();
			GLog.p( Messages.get(this, "grown", age) );
			if (earnedPoints() > before) {
				GLog.p( Messages.get(this, "talent_point") );
				Item.updateQuickslot();
			}
		}
		if (grew) levelUpFX();

		//the adult itself isnt in the game yet
		if (readyToGrow()) {
			ageExp = 0;
			GLog.p( Messages.get(this, "ready") );
		}
	}

	protected void levelUp() {
		earnExp( maxExp(age, kind) );
	}

	//the same flourish the hero gets, so a level for the dragon doesn't slip by unnoticed
	protected void levelUpFX() {
		if (sprite != null && sprite.visible) {
			sprite.showStatus( CharSprite.POSITIVE, Messages.get(Hero.class, "level_up") );
			Sample.INSTANCE.play( Assets.Sounds.LEVELUP );
		}
	}

	public boolean readyToGrow() {
		return age >= 21;
	}

	//the only places it cant set down, traps are fine
	protected boolean noFooting() {
		return Dungeon.level.pit[pos] || Dungeon.level.map[pos] == Terrain.DEEP_WATER;
	}

	//false if theres nowhere to put its feet down
	public boolean fly( boolean on ) {
		//with levitation it keeps floating, so it can stop flapping anywhere
		if (!on && buff(Levitation.class) == null && noFooting()) {
			GLog.w( Messages.get(this, "no_ground") );
			return false;
		}
		flyMode = on;
		flying = on || buff(Levitation.class) != null;
		if (on) GLog.i( Messages.get(this, "takeoff") );
		else    GLog.i( Messages.get(this, "landed") );
		Sample.INSTANCE.play( Assets.Sounds.MISS );
		//grass, webs and the like once it touches down
		if (!flying) Dungeon.level.occupyCell( this );
		return true;
	}

	@Override
	public boolean remove( Buff buff ) {
		boolean removed = super.remove( buff );
		//levitation turns flying off when it ends, right before anything underneath gets it.
		//stays up if its in fly mode, or opens its wings if theres nothing to land on
		if (removed && buff instanceof Levitation && isAlive()
				&& (flyMode || noFooting())) {
			flyMode = flying = true;
		}
		return removed;
	}

	//into your pack, or at your feet if its full
	private void give( Item item, Hero hero ) {
		if (item.collect()) return;
		Heap heap = Dungeon.level.drop( item, hero.pos );
		if (heap.sprite != null) heap.sprite.drop();
	}

	//puts a piece on and gives back the one it had, null if there was none. takes a turn
	public DragonGear wear( DragonGear piece, Hero hero ) {
		piece.detach( hero.belongings.backpack );
		DragonGear old = gear >= 0 ? DragonGear.of( gear, kind ) : null;
		gear = piece.kind;
		if (old != null) give( old, hero );
		hero.spendAndNext( 1f );
		return old;
	}

	//gives the piece back, null if it wore nothing. takes a turn
	public DragonGear takeOff( Hero hero ) {
		if (gear < 0) return null;
		DragonGear old = DragonGear.of( gear, kind );
		gear = -1;
		give( old, hero );
		hero.spendAndNext( 1f );
		return old;
	}

	//anything the hero can eat, raw blandfruit isnt
	public static boolean canEat( Item item ) {
		return item instanceof DragonFeed || item instanceof Food
				&& !(item instanceof Blandfruit && ((Blandfruit) item).potionAttrib == null);
	}

	public static boolean canFeedUpgrade( Item item ) {
		return item.isIdentified() && (givesStrength(item) || item instanceof ScrollOfUpgrade
				|| item instanceof ScrollOfEnchantment || item instanceof MagicalInfusion
				|| item instanceof PotionOfExperience || item instanceof DragonBone);
	}

	//strength and experience fruits count like the potions, the rest is just food
	public static boolean isUpgradeFruit( Item item ) {
		return upgradeKind( item ) != item;
	}

	//the potion a fruit stands in for, the item itself for anything else
	public static Item upgradeKind( Item item ) {
		if (item instanceof Blandfruit) {
			Potion cooked = ((Blandfruit) item).potionAttrib;
			if (cooked instanceof PotionOfStrength || cooked instanceof PotionOfExperience) return cooked;
		}
		return item;
	}

	private static boolean givesStrength( Item item ) {
		return item instanceof PotionOfStrength || item instanceof PotionOfMastery
				|| item instanceof ElixirOfMight;
	}

	//it takes 9 of the other kinds in all, experience it takes until its grown
	public int feedsLeft( Item item ) {
		if (item instanceof DragonBone) return 1; //only one a run, so it goes past the limit
		if (item instanceof PotionOfExperience) {
			//a grown one still has years left, a teen ready to grow has to do that first
			if (this instanceof AdultDragon) return age < MAX_AGE ? 1 : 0;
			else                             return readyToGrow() ? 0 : 1;
		}
		return MAX_FEEDS - fed();
	}

	public void eat( Item food, Hero hero ) {
		food.detach( hero.belongings.backpack );

		//dragon feed isnt food to you, it fills the dragon right up
		float filling = food instanceof Food ? ((Food) food).energy : 2*Hunger.STARVING;
		//the new year fish fills less, but leaves a bit for later
		if (food instanceof Pasty && Holiday.getCurrentHoliday() == Holiday.LUNAR_NEW_YEAR) {
			filling = Hunger.HUNGRY;
		}
		//half the value it'd have for you
		hunger = Math.max( 0, hunger - filling/2f );
		GLog.i( Messages.get(this, "ate") );
		Sample.INSTANCE.play( Assets.Sounds.EAT );
		SpellSprite.show( this, SpellSprite.FOOD );

		//then whatever the food would do for you. raw meat and the nasty cooked fruits do nothing
		if (food instanceof FrozenCarpaccio) {
			FrozenCarpaccio.effect( this );

		} else if (food instanceof PhantomMeat) {
			PhantomMeat.effect( this );

		} else if (food instanceof MagicOrange) {
			PotionOfHealing.cure( this );
			heal( Math.round(HT / 6f) );

		} else if (food instanceof SupplyRation) {
			heal( 5 );

		} else if (food instanceof MeatPie) {
			Buff.affect( this, WellFed.class ).reset();

		} else if (food instanceof JungleBerryPieSlice) {
			heal( Math.max(1, Math.round(HT * 0.05f)) );
			JungleBerryPieSlice.effect( this, Random.Int(3) );

		} else if (food instanceof Berry) {
			Berry.findSeed( hero, pos );

		} else if (food instanceof Blandfruit) {
			Potion cooked = ((Blandfruit) food).potionAttrib;
			if (cooked instanceof PotionOfHealing) {
				PotionOfHealing.cure( this );
				PotionOfHealing.heal( this );
			} else if (cooked instanceof PotionOfStrength) {
				if (fed() < MAX_FEEDS) {
					strengthFeeds++;
					GLog.p( Messages.get(this, "stronger") );
					milestone();
				}
			} else if (cooked instanceof PotionOfExperience) {
				earnExp( maxExp(age, kind) );
			} else if (cooked instanceof PotionOfInvisibility) {
				Buff.prolong( this, Invisibility.class, Invisibility.DURATION );
			} else if (cooked instanceof PotionOfLevitation) {
				Buff.prolong( this, Levitation.class, Levitation.DURATION );
			} else if (cooked instanceof PotionOfPurity) {
				Buff.prolong( this, BlobImmunity.class, BlobImmunity.DURATION );
			} else if (cooked instanceof PotionOfHaste) {
				Buff.prolong( this, Haste.class, Haste.DURATION );
			}

		} else if (food instanceof Pasty) {
			//holiday pasties, the ones that charge your gear do nothing for a dragon
			switch (Holiday.getCurrentHoliday()) {
				default:
					break;
				case LUNAR_NEW_YEAR:
					Pasty.FishLeftover left = new Pasty.FishLeftover();
					if (!left.collect()) {
						Dungeon.level.drop( left, hero.pos ).sprite.drop();
					}
					break;
				case PRIDE:
					for (Char ch : Actor.chars()) {
						if (ch.alignment == Alignment.ENEMY && Dungeon.level.adjacent(pos, ch.pos)
								&& !Char.hasProp(ch, Property.BOSS) && !Char.hasProp(ch, Property.MINIBOSS)) {
							Buff.affect( ch, Charm.class, 5f ).object = id();
							break;
						}
					}
					break;
				case SHATTEREDPD_BIRTHDAY:
				case PD_BIRTHDAY:
					earnExp( Math.max(2, maxExp(age, kind)/10) );
					break;
				case HALLOWEEN:
					heal( Math.max(3, HT/20) );
					break;
				case NEW_YEARS:
					Buff.affect( this, Barrier.class ).setShield( Math.max(5, HT/10) );
					break;
			}
		}

		hero.spendAndNext( 1f );
	}

	public void feedUpgrade( Item item, Hero hero ) {
		if (feedsLeft(item) <= 0) return;

		item.detach( hero.belongings.backpack );
		if (item instanceof PotionOfExperience) {
			//a whole year, the way it gives you a whole level
			earnExp( maxExp(age, kind) );
		} else if (item instanceof DragonBone) {
			//a level and a strength potion in one, but no food in it
			levelUp();
			strengthFeeds++;
			GLog.p( Messages.get(this, "stronger") );
		} else if (givesStrength(item)) {
			strengthFeeds++;
			GLog.p( Messages.get(this, "stronger") );
		} else {
			upgradeFeeds++;
			updateStats();
			GLog.p( Messages.get(this, "tougher") );
		}
		if (!(item instanceof PotionOfExperience)) milestone();
		if (item instanceof Potion)          Sample.INSTANCE.play( Assets.Sounds.DRINK );
		else if (item instanceof DragonBone) Sample.INSTANCE.play( Assets.Sounds.EAT );
		else                                 Sample.INSTANCE.play( Assets.Sounds.READ );
		SpellSprite.show( this, SpellSprite.FOOD );
		hero.spendAndNext( 1f );
	}

	//lights up where its been sent, in orange. a new order puts the old lights out
	private ArrayList<Integer> marked = new ArrayList<>();

	protected void mark( int cell ) {
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.targetedCell( cell, 1f ).hardlight( 0xFF8800 );
			marked.add( cell );
		}
	}

	protected void unmark() {
		synchronized (TargetedCell.cells) {
			for (int cell : marked) {
				TargetedCell old = TargetedCell.cells.get( cell );
				if (old != null) {
					old.killAndErase();
					TargetedCell.cells.remove( cell );
				}
			}
		}
		marked.clear();
	}

	@Override
	public void targetChar( Char ch ) {
		unmark();
		super.targetChar( ch );
		quarry = ch.id();
		mark( ch.pos );
	}

	//any other order calls the last one off
	@Override
	public void defendPos( int cell ) {
		quarry = -1;
		unmark();
		super.defendPos( cell );
		mark( cell );
	}

	@Override
	public void followHero() {
		quarry = -1;
		unmark();
		super.followHero();
	}

	@Override
	public void clearDefensingPos() {
		quarry = -1;
		unmark();
		super.clearDefensingPos();
	}

	//stays on what you sent it after until its dead or neither of you can see it. without this
	//one turn of being stuck loses it, and it wont pick a sleeping one back up
	@Override
	protected Char chooseEnemy() {
		Char sent = (Char) Actor.findById( quarry );
		if (sent == null || !sent.isAlive() || sent.alignment != Alignment.ENEMY || sent.invisible > 0
				|| (!fieldOfView[sent.pos] && !Dungeon.level.heroFOV[sent.pos])) {
			quarry = -1;
			return super.chooseEnemy();
		}
		if (buff( Amok.class ) != null || buff( Terror.class ) != null || buff( Dread.class ) != null
				|| isCharmedBy( sent ) || sent.isInvulnerable( getClass() )) {
			return super.chooseEnemy();
		}
		state = HUNTING;
		target = sent.pos;
		return sent;
	}

	@Override
	protected boolean act() {
		Buff.affect( this, DragonAppetite.class );
		updateStats();
		//dealt here and not in spend, so it never dies halfway through a move
		if (starved > 0) {
			damage( starved, new Hunger() );
			starved = 0;
			if (!isAlive()) return true;
		}
		int due = age >= 21 ? 2 : age >= 14 ? 1 : 0;
		while (scalesShed < due) {
			scalesShed++;
			DragonScale scale = new DragonScale();
			scale.colour = kind;
			give( scale, Dungeon.hero );
			GLog.p( Messages.get(this, "shed") );
		}
		if (seenFrom == -1) seenFrom = pos;
		boolean done = super.act();
		//you see through its eyes, so look again once it has moved
		if (pos != seenFrom) {
			Dungeon.observe();
			unsee( seenFrom );
			seenFrom = pos;
		}
		return done;
	}

	//where it last looked from, this also catches it being moved between its turns
	private int seenFrom = -1;

	//observe only redraws the fog around whoever is still looking, so what it left stays lit
	public void unsee( int from ) {
		GameScene.updateFog( from, viewDistance + 1 );
	}

	@Override
	protected void spend( float time ) {
		float before = cooldown();
		super.spend( time );
		//counted by time and not by how often it acts
		float passed = cooldown() - before;

		float was = hunger;
		//same pauses as your hunger, boss fights and meat pie
		boolean paused = Dungeon.level.locked || buff(WellFed.class) != null;
		//4/3 as fast with the heartstone
		if (!paused) hunger = Math.min( Hunger.STARVING, hunger + (gear == DragonGear.HEARTSTONE ? passed * 4 / 3f : passed) );
		if (was < Hunger.STARVING && hunger >= Hunger.STARVING) {
			GLog.n( Messages.get(this, "starving") );
		} else if (was < Hunger.HUNGRY && hunger >= Hunger.HUNGRY) {
			GLog.w( Messages.get(this, "hungry") );
		}

		//every 10 turns it heals 1, or loses some if its starving
		resting += passed;
		while (resting >= 10) {
			resting -= 10;
			//it wastes away far faster than you do, 3% of its health and never less than 2
			if (hunger < Hunger.STARVING) {
				if (HP < HT) HP++;
			} else if (!paused) {
				starved += Math.max(2, Math.round(HT * 0.03f));
			}
		}

		if (owed > 0) {
			postpone( cooldown() + owed );
			owed = 0;
		}
	}

	//time it still owes for answering an order early
	protected float owed = 0;

	//an order is answered before anything else goes off, or it never gets out of the way of a charge.
	//never more than one turn ahead, orders are free
	@Override
	public void directTocell( int cell ) {
		super.directTocell( cell );
		if (cooldown() > 0 && cooldown() <= TICK) {
			owed += cooldown();
			timeToNow();
		}
	}

	//the storm dragon bites faster, faster still with quick jaws
	@Override
	public float attackDelay() {
		return kind == STORM ? super.attackDelay() * 0.85f * (1f - 0.05f * rank( QUICK_JAWS )) : super.attackDelay();
	}

	@Override
	public int attackSkill( Char target ) {
		return Dungeon.hero.lvl + 9;
	}

	@Override
	public int damageRoll() {
		return Math.round( Random.NormalIntRange( minDamage(), maxDamage() ) * DragonGear.dealt( gear ) );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		//checked before the gear or a talent puts anything new on the enemy
		if (enemy.buff( Burning.class ) != null) damage = Math.round( damage * smoulder() );
		if (rank( SHATTER ) > 0) {
			if (enemy.buff( Frost.class ) != null)      damage = Math.round( damage * 1.25f );
			else if (enemy.buff( Chill.class ) != null) damage = Math.round( damage * (1f + 0.1f * rank( SHATTER )) );
		}
		damage = Math.round( damage * preyBonus( enemy ) );
		if (enemy.HP == enemy.HT) damage = Math.round( damage * (1f + 0.25f * rank( AMBUSH )) );
		damage = DragonGear.proc( this, enemy, damage );
		if (rank( HEX_BITE ) > 0) Buff.prolong( enemy, Hex.class, 2f * rank( HEX_BITE ) );
		if (rank( SIPHON ) > 0) HP = Math.min( HT, HP + Math.max( 1, Math.round( Math.min( damage, enemy.HP ) * 0.1f * rank( SIPHON ) ) ) );

		if (rank( SPARK_BITE ) > 0 && Random.Float() < 0.1f * rank( SPARK_BITE )) Buff.affect( enemy, Burning.class ).reignite( enemy );
		if (rank( COLD_BITE ) > 0) Buff.prolong( enemy, Chill.class, 2f * rank( COLD_BITE ) );
		if (rank( STATIC_BITE ) > 0) DragonGear.arc( enemy, Math.round( damage * new float[]{ 0f, 0.2f, 0.35f }[rank( STATIC_BITE )] ) );
		return damage;
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		boolean burning = enemy.buff( Burning.class ) != null;
		boolean hit = super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		if (burning && !enemy.isAlive()) ashFeast();
		return hit;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, maxBlock() );
	}

	private boolean fell = false;

	@Override
	public void die( Object cause ) {
		if (cause == Chasm.class) fell = true;
		super.die( cause );
	}

	@Override
	public void destroy() {
		super.destroy();
		Dungeon.observe();
		unsee( pos );

		int[] under = new int[]{ pos };
		if (this instanceof AdultDragon) under = ((AdultDragon) this).tiles( pos );
		for (int cell : under) {
			if (Dungeon.level.pit[cell]) fell = true;
		}
		if (fell) lost( this, pos );
		else      DragonCorpse.leave( this );
	}

	//gone for good, so the whistle is too
	public static void lost( BabyDragon dragon, int pos ) {
		DragonWhistle whistle = Dungeon.hero.belongings.getItem(DragonWhistle.class);
		if (whistle != null) whistle.detachAll( Dungeon.hero.belongings.backpack );
		GLog.n( Messages.get(dragon, "gone") );
		OathBroken.breakOath( "dragon_died" );

		//only ever one of these a run
		if (!Statistics.dragonBone) {
			Statistics.dragonBone = true;
			DragonBone bone = new DragonBone();
			bone.cursed = bone.cursedKnown = true;
			//straight to you, the floor it fell on may be one you never see again
			if (!bone.collect()) Dungeon.level.drop( bone, Dungeon.hero.pos );
		}
	}

	private static final String STRENGTH_FEEDS	= "strength_feeds";
	private static final String UPGRADE_FEEDS	= "upgrade_feeds";
	private static final String AGE				= "age";
	private static final String AGE_EXP			= "age_exp";
	private static final String HUNGER			= "hunger";
	private static final String RESTING			= "resting";
	private static final String STARVED			= "starved";
	private static final String FLY_MODE		= "fly_mode";
	private static final String QUARRY			= "quarry";
	private static final String OWED			= "owed";
	private static final String KIND			= "kind";
	private static final String GEAR			= "gear";
	private static final String SCALES_SHED		= "scales_shed";
	private static final String TALENTS			= "talents";
	private static final String HP_RATIO		= "hp_ratio";
	private static final String SUBCLASS		= "subclass";
	private static final String ADULT_EXP		= "adult_exp";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STRENGTH_FEEDS, strengthFeeds );
		bundle.put( UPGRADE_FEEDS, upgradeFeeds );
		bundle.put( AGE, age );
		bundle.put( AGE_EXP, ageExp );
		bundle.put( HUNGER, hunger );
		bundle.put( RESTING, resting );
		bundle.put( STARVED, starved );
		bundle.put( OWED, owed );
		bundle.put( FLY_MODE, flyMode );
		bundle.put( QUARRY, quarry );
		bundle.put( KIND, kind );
		bundle.put( GEAR, gear );
		bundle.put( SCALES_SHED, scalesShed );
		bundle.put( TALENTS, talentRanks );
		bundle.put( SUBCLASS, subclass );
		bundle.put( ADULT_EXP, adultExp );
		if (hpRatio >= 0) bundle.put( HP_RATIO, hpRatio );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		//its colour first, or a burn it was saved with bounces off the default fire immunity
		setKind( bundle.getInt( KIND ) );
		super.restoreFromBundle( bundle );
		strengthFeeds = bundle.getInt( STRENGTH_FEEDS );
		upgradeFeeds = bundle.getInt( UPGRADE_FEEDS );
		age = bundle.getInt( AGE );
		ageExp = bundle.getInt( AGE_EXP );
		hunger = bundle.getFloat( HUNGER );
		resting = bundle.getFloat( RESTING );
		starved = bundle.getInt( STARVED );
		owed = bundle.getFloat( OWED );
		flyMode = bundle.getBoolean( FLY_MODE );
		if (bundle.contains( QUARRY )) quarry = bundle.getInt( QUARRY );
		//old saves wear nothing and have shed nothing yet
		gear = bundle.contains( GEAR ) ? bundle.getInt( GEAR ) : -1;
		scalesShed = bundle.getInt( SCALES_SHED );
		if (bundle.contains( TALENTS )) talentRanks = bundle.getIntArray( TALENTS );
		subclass = bundle.contains( SUBCLASS ) ? bundle.getInt( SUBCLASS ) : -1;
		//grown ones from before subclasses start with two points, the stat cut hit them at once
		adultExp = bundle.contains( SUBCLASS ) ? bundle.getInt( ADULT_EXP ) : age >= 21 && bundle.contains( "breath_wait" ) ? 50 : 0;
		if (bundle.contains( HP_RATIO ))      hpRatio = bundle.getFloat( HP_RATIO );
		else if (!bundle.contains( TALENTS )) hpRatio = HP / (float) HT;
		//dragons from before the colours are fire
		setKind( bundle.getInt( KIND ) );
		if (flyMode) flying = true;
	}

	//shows its hunger with the same icons as yours
	public static class DragonAppetite extends Buff {

		@Override
		public int icon() {
			float hunger = ((BabyDragon) target).hunger;
			if (hunger < Hunger.HUNGRY)        return BuffIndicator.NONE;
			else if (hunger < Hunger.STARVING) return BuffIndicator.HUNGER;
			else                               return BuffIndicator.STARVATION;
		}

		@Override
		public String name() {
			if (((BabyDragon) target).hunger < Hunger.STARVING) return Messages.get(this, "hungry");
			else                                                return Messages.get(this, "starving");
		}

		@Override
		public String desc() {
			if (((BabyDragon) target).hunger < Hunger.STARVING) return Messages.get(this, "hungry_desc");
			else                                                return Messages.get(this, "starving_desc");
		}
	}

}
