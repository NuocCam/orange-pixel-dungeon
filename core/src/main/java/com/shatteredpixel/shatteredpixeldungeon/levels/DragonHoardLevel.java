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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.watabou.utils.PointF;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.OathBroken;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.RelicShard;
import com.shatteredpixel.shatteredpixeldungeon.items.SealedTreasure;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class DragonHoardLevel extends HiddenLevel {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	public static final int EGG_CELL = 11*19 + 9;

	//turned to stone once a treasure's curse gets broken
	public static final int EGG_WAITING = 0, EGG_TAKEN = 1, EGG_STONE = 2;
	public int egg = EGG_WAITING;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HOARD;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	protected boolean build() {

		setSize(19, 19);

		for (int y = 2; y <= 16; y++) {
			for (int x = 2; x <= 16; x++) {
				map[y*width() + x] = Terrain.EMPTY;
			}
		}

		//four 2x2 pillars
		for (int y : new int[]{5, 12}) {
			for (int x : new int[]{5, 12}) {
				int corner = y*width() + x;
				map[corner] = map[corner+1] =
				map[corner+width()] = map[corner+width()+1] = Terrain.WALL;
			}
		}

		//the dragon's bones are solid, the egg in front of them isnt. HoardDecor draws both
		for (int y = 8; y <= 9; y++) {
			for (int x = 8; x <= 10; x++) {
				map[y*width() + x] = Terrain.CUSTOM_DECO;
			}
		}
		map[EGG_CELL] = Terrain.CUSTOM_DECO_EMPTY;

		addStairs( 16*width() + 9, 2*width() + 9 );

		customTiles.add( new HoardDecor() );

		return true;
	}

	@Override
	protected void createItems() {
		//enough to free one treasure, plus whatever the third scroll is
		drop( new ScrollOfRemoveCurse().identify(), 15*width() + 7 );
		drop( new ScrollOfRemoveCurse().identify(), 15*width() + 8 );
		Item scroll;
		do {
			scroll = Generator.randomUsingDefaults(Generator.Category.SCROLL);
		} while (scroll instanceof ScrollOfRemoveCurse || scroll instanceof ScrollOfUpgrade);
		drop( scroll, 15*width() + 10 );
		RelicShard shard = takeShard();
		if (shard != null) drop( shard, 15*width() + 11 );

		ArrayList<Item> hoard = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			Artifact artifact = Generator.randomArtifact();
			//null once the whole deck is used up
			if (artifact != null) {
				artifact.cursed = false;
				hoard.add(artifact.identify(false));
			}
		}
		for (int i = 0; i < 8; i++) {
			hoard.add(Reflection.newInstance(Random.element(ExoticPotion.regToExo.values())));
			hoard.add(Reflection.newInstance(Random.element(ExoticScroll.regToExo.values())));
		}

		//the hoard can be on floor 1 for the egg, but its best prizes would decide a run that early
		boolean deep = Dungeon.depth >= 6;

		ArrayList<Item> gear = new ArrayList<>();
		//two weapons of every tier from 2 up, and an armor of each
		for (Generator.Category tier : new Generator.Category[]{Generator.Category.WEP_T2,
				Generator.Category.WEP_T3, Generator.Category.WEP_T4, Generator.Category.WEP_T5}) {
			if (tier == Generator.Category.WEP_T5 && !deep) continue;
			gear.add(Generator.randomUsingDefaults(tier));
			gear.add(Generator.randomUsingDefaults(tier));
		}
		gear.add(new LeatherArmor().random());
		gear.add(new MailArmor().random());
		gear.add(new ScaleArmor().random());
		gear.add(new PlateArmor().random());
		for (int i = 0; i < 2; i++) {
			gear.add(Generator.randomUsingDefaults(Random.oneOf(Generator.Category.MIS_T2,
					Generator.Category.MIS_T3, Generator.Category.MIS_T4, Generator.Category.MIS_T5)));
		}
		for (int i = 0; i < 3; i++) {
			gear.add(Generator.randomUsingDefaults(Generator.Category.WAND));
			gear.add(Generator.randomUsingDefaults(Generator.Category.RING));
		}
		//all of it +1 or +2, and never cursed
		for (Item item : gear) {
			item.level(Random.IntRange(1, 2));
			item.cursed = false;
			if (item instanceof Weapon && ((Weapon) item).hasCurseEnchant()) ((Weapon) item).enchant(null);
			if (item instanceof Armor && ((Armor) item).hasCurseGlyph()) ((Armor) item).inscribe(null);
			//rings stay a mystery like any you find, knowing one would give away its gem
			if (item instanceof Ring) hoard.add(item);
			else                      hoard.add(item.identify(false));
		}

		hoard.add(new Ankh());
		hoard.add(new Stylus());
		hoard.add(new StoneOfEnchantment());
		for (int i = 0; i < 6; i++) {
			hoard.add(new Gold().random());
		}

		//one to a spot
		ArrayList<Integer> spots = freeSpots();
		for (Item item : hoard) {
			drop( new SealedTreasure(item), spots.remove(Random.Int(spots.size())) );
		}
	}

	private ArrayList<Integer> freeSpots() {
		//the open floor between the entrance scrolls and the exit
		ArrayList<Integer> spots = new ArrayList<>();
		for (int i = 3*width(); i < 14*width(); i++) {
			if (map[i] == Terrain.EMPTY && heaps.get(i) == null) spots.add(i);
		}
		return spots;
	}

	//what an unbroken oath is about to lose, nothing once it is broken or the egg is taken
	private String oathNote() {
		if (!Dungeon.dragonOath || Dungeon.hero.buff(OathBroken.class) != null) return "";
		//they already have the one that counts
		if (Dungeon.hero.belongings.getItem(DragonEgg.class) != null
				|| Dungeon.hero.belongings.getItem(DragonWhistle.class) != null) return "";
		return "\n\n" + Messages.get(DragonHoardLevel.class, "oath_warn");
	}

	@Override
	public String leaveWarning() {
		return egg == EGG_TAKEN ? "" : oathNote();
	}

	@Override
	public String cleanseWarning() {
		if (egg != EGG_WAITING) return null;
		return Messages.get(DragonHoardLevel.class, "stone_warn") + oathNote();
	}

	@Override
	public void onCleanse() {
		if (egg == EGG_WAITING) {
			setEgg(EGG_STONE);
			GLog.n( Messages.get(DragonHoardLevel.class, "egg_turned") );
			//only the egg you swore on counts
			if (Dungeon.hero.belongings.getItem(DragonEgg.class) == null
					&& Dungeon.hero.belongings.getItem(DragonWhistle.class) == null) OathBroken.breakOath( "egg_stone" );
		}
	}

	@Override
	public boolean canUseSpot( Hero hero, int cell ) {
		return cell == EGG_CELL && egg == EGG_WAITING;
	}

	@Override
	public void useSpot( Hero hero, int cell ) {
		//only asking for now
		hero.curAction = null;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(
						new ItemSprite(ItemSpriteSheet.DRAGON_EGG),
						Messages.titleCase(Messages.get(DragonEgg.class, "name")),
						Messages.get(DragonHoardLevel.class, "egg_ask"),
						Messages.get(DragonHoardLevel.class, "egg_yes"),
						Messages.get(DragonHoardLevel.class, "egg_no")) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) takeEgg(hero);
					}
				});
			}
		});
	}

	//the egg or the treasure, never both
	public void takeEgg( Hero hero ) {
		//sealed things in a lost backpack couldnt be taken back
		if (hero.belongings.lostInventory()) {
			GLog.w( Messages.get(this, "backpack") );
			return;
		}
		//a shadow egg or dragon from earlier in the run
		if (hero.belongings.getItem(DragonEgg.class) != null || hero.belongings.getItem(DragonWhistle.class) != null) {
			GLog.w( Messages.get(DragonHoardLevel.class, "egg_have_one") );
			return;
		}
		ArrayList<SealedTreasure> gone = hero.belongings.getAllItems(SealedTreasure.class);
		if (gone.isEmpty() && hero.belongings.backpack.items.size() >= hero.belongings.backpack.capacity()) {
			GLog.w( Messages.get(DragonHoardLevel.class, "egg_no_room") );
			return;
		}

		//the bag first, so there's room for the egg
		for (SealedTreasure seal : gone) {
			seal.detachAll(hero.belongings.backpack);
		}
		for (Heap heap : heaps.valueList().toArray(new Heap[0])) {
			SealedTreasure fading = null;
			for (Item item : heap.items.toArray(new Item[0])) {
				if (item instanceof SealedTreasure) {
					fading = (SealedTreasure) item;
					gone.add(fading);
					heap.items.remove(item);
				}
			}
			//a ghost of it floats up in a wisp of the curse, or its easy to miss
			if (fading != null && heap.seen && heap.sprite != null && heap.sprite.parent != null) {
				final ItemSprite ghost = new ItemSprite( fading );
				PointF at = DungeonTilemap.tileCenterToWorld( heap.pos );
				ghost.x = at.x - ghost.width/2f;
				ghost.y = at.y - ghost.height/2f;
				ghost.speed.y = -8;
				GameScene.effect( ghost );
				ghost.parent.add( new AlphaTweener( ghost, 0, 1.5f ) {
					@Override
					protected void onComplete() {
						ghost.killAndErase();
					}
				} );
				CellEmitter.get( heap.pos ).burst( ShadowParticle.UP, 5 );
			}
			if (heap.isEmpty()) {
				heap.destroy();
			} else if (heap.sprite != null) {
				heap.sprite.view(heap).place(heap.pos);
			}
		}
		for (SealedTreasure seal : gone) {
			if (seal.treasure() instanceof Artifact) {
				Generator.returnArtifact(((Artifact) seal.treasure()).getClass());
			}
		}

		new DragonEgg().collect(hero.belongings.backpack);
		setEgg(EGG_TAKEN);
		GLog.p( Messages.get(DragonHoardLevel.class, "egg_taken") );
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		//the treasure vanishing
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		hero.spendAndNext(1f);
	}

	private void setEgg( int state ) {
		egg = state;
		for (CustomTilemap tiles : customTiles) {
			if (tiles instanceof HoardDecor) ((HoardDecor) tiles).redraw(egg);
		}
	}

	private static final String EGG = "egg";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( EGG, egg );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//missing in older hoards, which reads as 0, so the egg is waiting
		egg = bundle.getInt( EGG );
	}

	@Override
	protected boolean readyToLeave( Hero hero ) {
		if (dropSealed(hero)) {
			GLog.w( Messages.get(this, "fell_out") );
			return false;
		}
		return true;
	}

	public boolean dropSealed( Hero hero ) {
		ArrayList<SealedTreasure> sealed = hero.belongings.getAllItems(SealedTreasure.class);
		//flung back around the room. never onto the stairs, itd get picked up instead of using them
		ArrayList<Integer> spots = freeSpots();
		for (SealedTreasure seal : sealed) {
			seal.detachAll(hero.belongings.backpack);
			//only runs out if the whole floor is covered, then just short of the stairs
			int spot = spots.isEmpty() ? hero.pos + width() : spots.remove(Random.Int(spots.size()));
			drop( seal, spot ).sprite.drop( hero.pos );
		}
		return !sealed.isEmpty(); //true if anything fell out
	}

	@Override
	protected void onLeave() {
		if (egg != EGG_TAKEN && Dungeon.hero.belongings.getItem(DragonEgg.class) == null
				&& Dungeon.hero.belongings.getItem(DragonWhistle.class) == null) OathBroken.breakOath( "left_without" );
		leaveTreasure();
	}

	public void leaveTreasure() {
		//artifacts left behind can turn up again later in the run
		for (Heap heap : heaps.valueList()) {
			for (Item item : heap.items) {
				if (item instanceof SealedTreasure) item = ((SealedTreasure) item).treasure();
				if (item instanceof Artifact) {
					Generator.returnArtifact(((Artifact) item).getClass());
				}
			}
		}
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.CUSTOM_DECO:
				return Messages.get(DragonHoardLevel.class, "bones_name");
			case Terrain.CUSTOM_DECO_EMPTY:
				if (egg == EGG_TAKEN) return super.tileName( Terrain.EMPTY );
				return Messages.get(DragonHoardLevel.class, egg == EGG_STONE ? "stone_egg_name" : "egg_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.CUSTOM_DECO:
				return Messages.get(DragonHoardLevel.class, "bones_desc");
			case Terrain.CUSTOM_DECO_EMPTY:
				if (egg == EGG_TAKEN) return super.tileDesc( Terrain.EMPTY );
				return Messages.get(DragonHoardLevel.class, egg == EGG_STONE ? "stone_egg_desc" : "egg_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	public static class HoardDecor extends CustomTilemap {

		{
			texture = Assets.Environment.HOARD_DECOR;

			//all the floor inside the walls
			tileX = tileY = 2;
			tileW = tileH = 15;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(frames(((DragonHoardLevel) Dungeon.level).egg), tileW);
			return v;
		}

		public int[] frames( int egg ) {
			int[] data = mapSimpleImage(0, 0, 256);
			//the spare last column has the egg and its stone twin on thier bit of gold
			int spot = (EGG_CELL/19 - tileY)*tileW + EGG_CELL%19 - tileX;
			if (egg == EGG_WAITING)     data[spot] = 15;
			else if (egg == EGG_STONE)  data[spot] = 16 + 15;
			return data;
		}

		public void redraw( int egg ) {
			if (vis != null) vis.map(frames(egg), tileW);
		}

		@Override
		public Image image( int tileX, int tileY ) {
			//only the bones and egg get thier own picture when tapped, the gold is just floor
			int terrain = Dungeon.level.map[(tileY + this.tileY)*Dungeon.level.width() + tileX + this.tileX];
			if (terrain != Terrain.CUSTOM_DECO && terrain != Terrain.CUSTOM_DECO_EMPTY) return null;
			return super.image(tileX, tileY);
		}

	}

}
