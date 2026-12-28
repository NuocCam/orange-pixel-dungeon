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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonCorpse;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.OathBroken;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DelayedRockFall;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Kamikaze;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfVerdantRenewal;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDragonsBreath;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMysticalEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CollapsingVaultRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DragonEgg extends Item {

	{
		image = ItemSpriteSheet.DRAGON_EGG;

		//you keep it until it hatches or breaks
		unique = true;
	}

	public static final String AC_POUR = "POUR";
	public static final String AC_HATCH = "HATCH";

	//fire, frost or storm, whichever has the most points
	public int kind = BabyDragon.FIRE;
	public int[] points = new int[3];
	private int shockDepth = 0;

	//0 to 6 as an egg, its xp is what ages it
	public int age = 0;
	public int ageExp = 0;

	//damage taken. kept this way round so a saved egg doesnt need the hero to know its max
	private int wounds = 0;
	private float partialHeal = 0;
	//from a potion of shielding
	public int shield = 0;

	@Override
	public int image() {
		if (kind == BabyDragon.FROST) return ItemSpriteSheet.DRAGON_EGG_FROST;
		if (kind == BabyDragon.STORM) return ItemSpriteSheet.DRAGON_EGG_STORM;
		if (kind == BabyDragon.SHADOW) return ItemSpriteSheet.DRAGON_EGG_SHADOW;
		return ItemSpriteSheet.DRAGON_EGG;
	}

	//checked every time it gets xp. water within 2 tiles is frost +2, dry floor is fire +1
	private void soak( Hero hero, int exp ) {
		boolean wet = false, dry = false;
		int w = Dungeon.level.width();
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				int cell = hero.pos + dx + dy * w;
				if (!Dungeon.level.insideMap( cell ) || !Dungeon.level.passable[cell]) continue;
				if (Dungeon.level.water[cell] || Dungeon.level.frosty( cell )) wet = true;
				else dry = true;
			}
		}
		if (dry) points[BabyDragon.FIRE] += exp;
		if (wet) points[BabyDragon.FROST] += 2*exp;
		lead();
	}

	//once a floor, or storm eggs would be free around DM-100s
	public void shock() {
		if (kind == BabyDragon.SHADOW || shockDepth == Dungeon.depth) return;
		shockDepth = Dungeon.depth;
		//more than a whole egg of dry floor, so one shock is worth chasing
		points[BabyDragon.STORM] += 15;
		GLog.p( Messages.get(this, "shocked") );
		lead();
	}

	//a tie keeps the colour it already is
	private void lead() {
		if (kind == BabyDragon.SHADOW) return; //it was made, not raised
		int old = kind;
		for (int i = 0; i < points.length; i++) {
			if (points[i] > points[kind]) kind = i;
		}
		if (kind != old) GLog.p( Messages.get(this, "turn_" + kind) );
		updateQuickslot();
	}

	//lightning through you counts as much as lightning next to you
	public static boolean shocks( Object src ) {
		return src instanceof Electricity || src instanceof Shocking || src instanceof DM100.LightningBolt
				|| src instanceof WandOfLightning;
	}

	public int maxHp() {
		//8 to 16 from your level, and 2 more for each year of its own
		return Math.min(16, 8 + (Dungeon.hero.lvl - 1)/2) + 2*age;
	}

	//its own hp is low, so shielding goes by its age
	private int maxShield() {
		return 6 + 2*age;
	}

	public int hp() {
		return maxHp() - wounds;
	}

	//the egg rides in your backpack, so only real blows reach it
	public static boolean jolts( Object src ) {
		return src instanceof Char || src instanceof Bomb || src == Bomb.class || src instanceof Kamikaze.Blast
				|| src instanceof WandOfBlastWave.Knockback || src instanceof CrystalSpire.SpireSpike
				|| src instanceof RockfallTrap || src instanceof DelayedRockFall
				|| src instanceof GnollGeomancer.Boulder || src instanceof CollapsingVaultRoom.Rubble;
	}

	//a fall down a chasm cracks it 9 times in 10, else its left on its last hp
	public void fall( Hero hero ) {
		shield = 0; //no shield saves it from this
		if (Random.Int(10) == 0) {
			wounds = maxHp() - 1;
			GLog.w( Messages.get(this, "fell") );
			updateQuickslot();
		} else {
			hurt( hp(), hero );
		}
	}

	public void hurt( int dmg, Hero hero ) {
		int blocked = Math.min(shield, dmg);
		shield -= blocked;
		wounds += dmg - blocked;
		if (hp() <= 0) {
			detachAll( hero.belongings.backpack );
			GLog.n( Messages.get(this, "broke") );
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
			OathBroken.breakOath( "egg_broke" );
		}
		updateQuickslot();
	}

	public void mend() {
		if (wounds > 0) {
			wounds = 0;
			GLog.p( Messages.get(this, "mended") );
			updateQuickslot();
		}
	}

	//the colour an item gives points to, -1 if none
	private static int element( Item item ) {
		if (item instanceof PotionOfLiquidFlame || item instanceof PotionOfDragonsBreath) return BabyDragon.FIRE;
		if (item instanceof PotionOfFrost || item instanceof PotionOfSnapFreeze) return BabyDragon.FROST;
		if (item instanceof StoneOfShock || item instanceof ScrollOfRecharging
				|| item instanceof ScrollOfMysticalEnergy) return BabyDragon.STORM;
		return -1;
	}

	//element items, healing potions and whats brewed from them
	private boolean pourable( Item item ) {
		if (!item.isIdentified()) return false;
		if (element( item ) >= 0) return kind != BabyDragon.SHADOW;
		if (Dungeon.isChallenged(Challenges.NO_HEALING)) return false;
		if (item instanceof PotionOfShielding) return shield < maxShield();
		return wounds > 0 && (item instanceof PotionOfHealing || item instanceof ElixirOfHoneyedHealing
				|| item instanceof ElixirOfAquaticRejuvenation || item instanceof ElixirOfVerdantRenewal);
	}

	//ready at 7, you pick when it hatches. Until then fights still sway its colour, but no xp is kept
	public void earnExp( int exp, Hero hero ) {
		soak( hero, exp );
		if (age >= 7) return;
		ageExp += exp;
		while (age < 7 && ageExp >= BabyDragon.maxExp(age, kind)) {
			ageExp -= BabyDragon.maxExp(age, kind);
			age++;
			GLog.p( Messages.get(this, "grown", age) );
			if (age == 7) GLog.p( Messages.get(this, "ready") );
		}
		updateQuickslot();
	}

	//false if there's nowhere for the dragon to go yet
	public boolean hatch( Hero hero ) {
		ArrayList<Integer> spots = new ArrayList<>();
		for (int ofs : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + ofs;
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) spots.add(cell);
		}
		if (spots.isEmpty()) return false;

		BabyDragon baby = new BabyDragon();
		baby.setKind( kind );
		baby.pos = Random.element(spots);
		baby.age = age;
		baby.updateStats();
		GameScene.add( baby, 1f );
		Dungeon.level.occupyCell( baby );

		//the whistle takes the egg's slot
		detachAll( hero.belongings.backpack );
		new DragonWhistle().collect( hero.belongings.backpack );
		GLog.p( Messages.get(this, "hatched") );
		baby.earnExp( 0 );
		return true;
	}

	//once every turn the hero's healing runs
	public void tick( Hero hero, boolean canHeal ) {
		int w = Dungeon.level.width();
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				int cell = hero.pos + dx + dy * w;
				if (Dungeon.level.insideMap( cell ) && Blob.volumeAt( cell, Electricity.class ) > 0) shock();
			}
		}
		//for eggs that were hurt before they got frailer
		wounds = Math.min(wounds, maxHp() - 1);
		//in rooms it only heals as you walk into one
		if (canHeal && !Dungeon.rooms && wounds > 0) {
			partialHeal += 0.1f; //1 hp every 10 turns
			if (partialHeal >= 0.999f) {
				partialHeal = 0;
				wounds--;
				updateQuickslot();
			}
		}
	}

	public void heal( float share ) {
		wounds = Math.max( 0, wounds - Math.round( maxHp() * share ) );
		updateQuickslot();
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>(); //no dropping or throwing it
		if (age >= 7) actions.add( AC_HATCH );
		for (Item item : hero.belongings) {
			if (pourable(item)) {
				actions.add( AC_POUR );
				break;
			}
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_HATCH ) && actions(hero).contains( AC_HATCH )) {
			if (hatch( hero )) {
				hero.spendAndNext( 1f );
			} else {
				GLog.w( Messages.get(this, "no_room") );
			}

		} else if (action.equals( AC_POUR ) && actions(hero).contains( AC_POUR )) {
			GameScene.selectItem( itemSelector );
		}
	}

	private final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(DragonEgg.class, "pour_prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return PotionBandolier.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return pourable(item);
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null || !pourable(item)) return;
			item.detach( curUser.belongings.backpack );
			Catalog.countUse( item.getClass() );
			if (element( item ) >= 0) {
				//same as a shock, so one is enough to chase a colour
				points[element( item )] += 15;
				GLog.p( Messages.get(DragonEgg.class, "soaked") );
				lead();
			} else if (item instanceof PotionOfShielding) {
				shield = maxShield();
				GLog.p( Messages.get(DragonEgg.class, "shielded", shield) );
				updateQuickslot();
			} else {
				mend();
			}
			Sample.INSTANCE.play( Assets.Sounds.DRINK );
			curUser.spendAndNext( 1f );
		}
	};

	@Override
	public String desc() {
		String ready = age >= 7 ? "\n\n" + Messages.get(this, "waiting") : "";
		return super.desc() + "\n\n" + Messages.get(this, "kind_" + kind) + ready;
	}

	private static final String AGE		= "age";
	private static final String AGE_EXP	= "age_exp";
	private static final String WOUNDS	= "wounds";
	private static final String PARTIAL	= "partial_heal";
	public static class ShadowRecipe extends Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{DragonBone.class, PotionOfExperience.class, ScrollOfTransmutation.class};
			inQuantity = new int[]{1, 1, 1};

			cost = 36;

			output = DragonEgg.class;
			outQuantity = 1;
		}

		//one dragon at a time
		@Override
		public boolean testIngredients( ArrayList<Item> ingredients ) {
			if (Dungeon.hero.belongings.getItem( DragonEgg.class ) != null
					|| Dungeon.hero.belongings.getItem( DragonWhistle.class ) != null) return false;
			for (Mob mob : Dungeon.level.mobs) {
				if (mob instanceof BabyDragon || mob instanceof DragonCorpse) return false;
			}
			return super.testIngredients( ingredients );
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			return cursedEgg( super.brew( ingredients ) );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> ingredients ) {
			return cursedEgg( super.sampleOutput( ingredients ) );
		}

		private Item cursedEgg( Item item ) {
			if (item != null) {
				((DragonEgg) item).kind = BabyDragon.SHADOW;
				item.cursed = item.cursedKnown = true;
			}
			return item;
		}
	}

	private static final String KIND	= "kind";
	private static final String POINTS	= "points";
	private static final String SHOCK	= "shock_depth";
	private static final String SHIELD	= "shield";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( AGE, age );
		bundle.put( AGE_EXP, ageExp );
		bundle.put( WOUNDS, wounds );
		bundle.put( PARTIAL, partialHeal );
		bundle.put( KIND, kind );
		bundle.put( POINTS, points );
		bundle.put( SHOCK, shockDepth );
		bundle.put( SHIELD, shield );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		age = bundle.getInt( AGE );
		ageExp = bundle.getInt( AGE_EXP );
		wounds = bundle.getInt( WOUNDS );
		partialHeal = bundle.getFloat( PARTIAL );
		//eggs from before the colours keep the one they were given
		if (bundle.contains( KIND )) kind = bundle.getInt( KIND );
		if (bundle.contains( POINTS )) points = bundle.getIntArray( POINTS );
		shockDepth = bundle.getInt( SHOCK );
		shield = bundle.getInt( SHIELD );
	}

	@Override
	public boolean keptThroughLostInventory() {
		return true;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

}
