package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HoardChestSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//the golden chest in a hoarder's vault, only the dragon can break its seal
public class HoardChest extends NPC {

	{
		spriteClass = HoardChestSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//nothing touches it
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;

		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof AdultDragon && ((AdultDragon) mob).gap( mob.pos, pos ) <= 1) {
				open( (AdultDragon) mob );
				Dungeon.hero.spendAndNext( 1f );
				return true;
			}
		}
		GLog.w( Messages.get(this, "sealed") );
		return true;
	}

	//35% gold, 25% two consumables, 25% a ring or wand, 15% a weapon or armor. from the seed,
	//so reloading gives the same chest, and nothing comes out of the item decks
	public ArrayList<Item> contents( boolean twice ) {
		ArrayList<Item> items = new ArrayList<>();
		Random.pushGenerator( Dungeon.seedCurDepth() + 5718 );
		int roll = Random.Int( 100 );
		if (twice) roll = Math.max( roll, Random.Int( 100 ) );

		if (roll < 35) {
			Gold gold = new Gold();
			gold.random();
			gold.quantity( gold.quantity() * 3 );
			items.add( gold );
		} else if (roll < 60) {
			items.add( RingOfWealth.genConsumableDrop( 1 ) );
			items.add( RingOfWealth.genConsumableDrop( 1 ) );
		} else if (roll < 85) {
			Item item = Generator.randomUsingDefaults( Random.Int(2) == 0 ? Generator.Category.RING : Generator.Category.WAND );
			item.cursed = false;
			item.level( 1 );
			items.add( item );
		} else if (Random.Int(2) == 0) {
			MeleeWeapon weapon = Generator.randomWeapon( true );
			weapon.cursed = false;
			if (weapon.hasCurseEnchant()) weapon.enchant( null );
			weapon.level( 1 );
			items.add( weapon );
		} else {
			Armor armor = Generator.randomArmor();
			armor.cursed = false;
			if (armor.hasCurseGlyph()) armor.inscribe( null );
			armor.level( 1 );
			items.add( armor );
		}
		Random.popGenerator();
		return items;
	}

	public void open( AdultDragon dragon ) {
		ArrayList<Item> items = contents( dragon.rank( BabyDragon.DEEP_HOARD ) >= 2 );
		destroy();
		sprite.die();
		for (Item item : items) {
			Heap heap = Dungeon.level.drop( item, pos );
			if (heap.sprite != null) heap.sprite.drop( pos );
		}
		GLog.p( Messages.get(this, "opened") );

		//everything on the floor hears it
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.alignment == Alignment.ENEMY) mob.beckon( pos );
		}
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			CellEmitter.center( pos ).start( Speck.factory( Speck.SCREAM ), 0.3f, 3 );
		}
		Sample.INSTANCE.play( Assets.Sounds.ALERT );
	}

}
