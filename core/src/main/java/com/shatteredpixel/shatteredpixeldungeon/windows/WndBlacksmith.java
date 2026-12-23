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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.items.Masterwork;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.RelicShard;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WndBlacksmith extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 180;

	private static final int GAP  = 2;

	public WndBlacksmith( Blacksmith troll, Hero hero ) {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle titlebar = new IconTitle();
		titlebar.icon( troll.sprite() );
		titlebar.label( Messages.titleCase( troll.name() ) );
		titlebar.setRect( 0, 0, width, 0 );
		add( titlebar );

		RenderedTextBlock message = PixelScene.renderTextBlock( Messages.get(this, voice("prompt"), Blacksmith.Quest.favor), 6 );
		message.maxWidth( width );
		message.setPos(0, titlebar.bottom() + GAP);
		add( message );

		ArrayList<ListButton> buttons = new ArrayList<>();

		int pickaxeCost = Blacksmith.Quest.freePickaxe ? 0 : 250;
		ListButton pickaxe = new ListButton(Messages.get(this, "pickaxe", pickaxeCost), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.class, "pickaxe_verify") + (pickaxeCost == 0 ? "\n\n" + Messages.get(WndBlacksmith.class, "pickaxe_free") : ""),
						Messages.get(WndBlacksmith.class, "pickaxe_yes"),
						Messages.get(WndBlacksmith.class, "pickaxe_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							if (Blacksmith.Quest.pickaxe.doPickUp( Dungeon.hero )) {
								GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", Blacksmith.Quest.pickaxe.name()) ));
							} else {
								Dungeon.level.drop( Blacksmith.Quest.pickaxe, Dungeon.hero.pos ).sprite.drop();
							}
							Blacksmith.Quest.favor -= pickaxeCost;
							Blacksmith.Quest.pickaxe = null;
							WndBlacksmith.this.hide();

							if (!Blacksmith.Quest.rewardsAvailable()){
								Notes.remove( Blacksmith.Quest.landmark() );
							}
						}
					}
				});
			}
		};
		pickaxe.enable(Blacksmith.Quest.pickaxe != null && Blacksmith.Quest.favor >= pickaxeCost);
		if (Blacksmith.Quest.Type() != Blacksmith.Quest.FORGE) buttons.add(pickaxe);

		int reforgecost = 500 + 1000*Blacksmith.Quest.reforges;
		ListButton reforge = new ListButton(Messages.get(this, "reforge", reforgecost), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndReforge(troll, WndBlacksmith.this));
			}
		};
		reforge.enable(Blacksmith.Quest.favor >= reforgecost);
		buttons.add(reforge);

		int hardenCost = 500 + 1000*Blacksmith.Quest.hardens;
		ListButton harden = new ListButton(Messages.get(this, "harden", hardenCost), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new HardenSelector());
			}
		};
		harden.enable(Blacksmith.Quest.favor >= hardenCost);
		buttons.add(harden);

		int upgradeCost = 1000 + 1000*Blacksmith.Quest.upgrades;
		ListButton upgrade = new ListButton(Messages.get(this, "upgrade", upgradeCost), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new UpgradeSelector());
			}
		};
		upgrade.enable(Blacksmith.Quest.favor >= upgradeCost);
		if (Blacksmith.Quest.Type() != Blacksmith.Quest.FORGE) buttons.add(upgrade);

		int enchantCost = 1000 + 1000*Blacksmith.Quest.enchants;
		ListButton enchant = new ListButton(Messages.get(this, "enchant", enchantCost), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new EnchantSelector(troll));
			}
		};
		enchant.enable(Blacksmith.Quest.favor >= enchantCost);
		if (Blacksmith.Quest.Type() == Blacksmith.Quest.FORGE) buttons.add(enchant);

		ListButton artifact = new ListButton(Messages.get(this, "artifact", 2000), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new ArtifactSelector(troll));
			}
		};
		artifact.enable(Blacksmith.Quest.favor >= 2000 && Blacksmith.Quest.artifacts == 0);
		if (Blacksmith.Quest.Type() == Blacksmith.Quest.FORGE) buttons.add(artifact);

		ListButton smith = new ListButton(Messages.get(this, voice("smith"), 2000), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.class, voice("smith_verify")),
						Messages.get(WndBlacksmith.class, "smith_yes"),
						Messages.get(WndBlacksmith.class, "smith_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							Blacksmith.Quest.favor -= 2000;
							Blacksmith.Quest.smiths++;
							WndBlacksmith.this.hide();
							GameScene.show(new WndSmith(troll, hero));
						}
					}
				});
			}
		};
		smith.enable(Blacksmith.Quest.favor >= 2000);
		buttons.add(smith);

		ListButton relic = new ListButton(Messages.get(this, voice("relic"), WndRelic.COST), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndRelic(troll, WndBlacksmith.this));
			}
		};
		relic.enable(Blacksmith.Quest.favor >= WndRelic.COST);
		buttons.add(relic);

		ListButton masterwork = new ListButton(Messages.get(this, "masterwork", Masterwork.COST), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new MasterworkSelector(troll));
			}
		};
		masterwork.enable(Masterwork.affordable());
		if (Blacksmith.Quest.Type() != Blacksmith.Quest.FORGE) buttons.add(masterwork);

		ListButton cashOut = new ListButton(Messages.get(this, voice("cashout")), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.class, voice("cashout_verify"), Blacksmith.Quest.favor),
						Messages.get(WndBlacksmith.class, "cashout_yes"),
						Messages.get(WndBlacksmith.class, "cashout_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							new Gold(Blacksmith.Quest.favor).doPickUp(Dungeon.hero, Dungeon.hero.pos);
							Blacksmith.Quest.favor = 0;
							WndBlacksmith.this.hide();
						}
					}
				});
			}
		};
		cashOut.enable(Blacksmith.Quest.favor > 0);
		buttons.add(cashOut);

		Component content = new Component();
		float pos = 0;
		for (ListButton b : buttons){
			b.leftJustify = true;
			b.multiline = true;
			b.setSize(width, b.reqHeight());
			b.setRect(0, pos, width, b.reqHeight());
			b.enable(b.active); //so that it's visually reflected
			content.add(b);
			pos = b.bottom() + GAP;
		}
		content.setSize(width, pos);

		//the list scrolls when the screen is too short for every button
		float top = message.bottom() + 3*GAP;
		float height = Math.min(pos, PixelScene.uiCamera.height - top - 20);
		resize(width, (int)(top + height));

		//the pane takes the taps itself, so it has to pass them on to the buttons
		ScrollPane list = new ScrollPane(content){
			@Override
			public void onClick(float x, float y) {
				for (ListButton b : buttons){
					if (b.active && b.inside(x, y)){
						Sample.INSTANCE.play(Assets.Sounds.CLICK);
						b.click();
						break;
					}
				}
			}
		};
		add(list);
		list.setRect(0, top, width, height);

	}

	//halvard says some of it his own way
	private static String voice( String key ){
		if (Blacksmith.Quest.Type() == Blacksmith.Quest.FORGE) return key + "_halvard";
		return key;
	}

	//seeded, so closing the window and trying again shows the same three.
	// They can be looked at for free, but not rerolled
	private static Object[] offers( Item item ){
		Object[] offers = new Object[3];
		Random.pushGenerator(Dungeon.seedCurDepth() + Blacksmith.Quest.enchants + 1);
		//common, uncommon, rare. The scroll has 50/40/10
		int rarity = Random.chances(new float[]{ 40, 45, 15 });

		if (item instanceof Weapon){
			Class<? extends Weapon.Enchantment> existing = ((Weapon) item).enchantment != null ? ((Weapon) item).enchantment.getClass() : null;
			Weapon.Enchantment first = Weapon.Enchantment.randomCommon( existing );
			Weapon.Enchantment second = Weapon.Enchantment.randomUncommon( existing );
			offers[0] = first;
			offers[1] = second;
			if (rarity == 0)        offers[2] = Weapon.Enchantment.randomCommon( existing, first.getClass() );
			else if (rarity == 1)   offers[2] = Weapon.Enchantment.randomUncommon( existing, second.getClass() );
			else                    offers[2] = Weapon.Enchantment.randomRare( existing );
		} else {
			Class<? extends Armor.Glyph> existing = ((Armor) item).glyph != null ? ((Armor) item).glyph.getClass() : null;
			Armor.Glyph first = Armor.Glyph.randomCommon( existing );
			Armor.Glyph second = Armor.Glyph.randomUncommon( existing );
			offers[0] = first;
			offers[1] = second;
			if (rarity == 0)        offers[2] = Armor.Glyph.randomCommon( existing, first.getClass() );
			else if (rarity == 1)   offers[2] = Armor.Glyph.randomUncommon( existing, second.getClass() );
			else                    offers[2] = Armor.Glyph.randomRare( existing );
		}

		Random.popGenerator();
		return offers;
	}

	private static class ListButton extends RedButton {

		ListButton( String label, int size ){
			super(label, size);
		}

		void click(){
			onClick();
		}
	}

	protected static class WndReforge extends Window {

		private static final int WIDTH		= 120;

		private static final int BTN_SIZE	= 32;
		private static final float GAP		= 2;
		private static final float BTN_GAP	= 5;

		private ItemButton btnPressed;

		private ItemButton btnItem1;
		private ItemButton btnItem2;
		private RedButton btnReforge;

		public WndReforge( Blacksmith troll, Window wndParent ) {
			super();

			IconTitle titlebar = new IconTitle();
			titlebar.icon( troll.sprite() );
			titlebar.label( Messages.titleCase( troll.name() ) );
			titlebar.setRect( 0, 0, WIDTH, 0 );
			add( titlebar );

			RenderedTextBlock message = PixelScene.renderTextBlock( Messages.get(this, "message"), 6 );
			message.maxWidth( WIDTH);
			message.setPos(0, titlebar.bottom() + GAP);
			add( message );

			btnItem1 = new ItemButton() {
				@Override
				protected void onClick() {
					btnPressed = btnItem1;
					GameScene.selectItem( itemSelector );
				}
			};
			btnItem1.setRect( (WIDTH - BTN_GAP) / 2 - BTN_SIZE, message.top() + message.height() + BTN_GAP, BTN_SIZE, BTN_SIZE );
			add( btnItem1 );

			btnItem2 = new ItemButton() {
				@Override
				protected void onClick() {
					btnPressed = btnItem2;
					GameScene.selectItem( itemSelector );
				}
			};
			btnItem2.setRect( btnItem1.right() + BTN_GAP, btnItem1.top(), BTN_SIZE, BTN_SIZE );
			add( btnItem2 );

			btnReforge = new RedButton( Messages.get(this, "reforge") ) {
				@Override
				protected void onClick() {

					Item first, second;
					if (btnItem1.item().trueLevel() >= btnItem2.item().trueLevel()) {
						first = btnItem1.item();
						second = btnItem2.item();
					} else {
						first = btnItem2.item();
						second = btnItem1.item();
					}

					Sample.INSTANCE.play( Assets.Sounds.EVOKE );
					ScrollOfUpgrade.upgrade( Dungeon.hero );
					Item.evoke( Dungeon.hero );

					if (second.isEquipped( Dungeon.hero )) {
						((EquipableItem)second).doUnequip( Dungeon.hero, false );
					}
					second.detachAll( Dungeon.hero.belongings.backpack );

					if (second instanceof Armor){
						BrokenSeal seal = ((Armor) second).checkSeal();
						if (seal != null){
							Dungeon.level.drop( seal, Dungeon.hero.pos );
						}
					} else if (second instanceof MissileWeapon){
						Buff.affect(Dungeon.hero, MissileWeapon.UpgradedSetTracker.class)
								.levelThresholds.put(((MissileWeapon) second).setID, Integer.MAX_VALUE);
					}

					//preserves enchant/glyphs if present
					if (first instanceof Weapon && ((Weapon) first).hasGoodEnchant()){
						((Weapon) first).upgrade(true);
					} else if (first instanceof Armor && ((Armor) first).hasGoodGlyph()){
						((Armor) first).upgrade(true);
					} else {
						first.upgrade();
					}
					Badges.validateItemLevelAquired( first );
					Item.updateQuickslot();

					Blacksmith.Quest.favor -= 500 + 1000*Blacksmith.Quest.reforges;
					Blacksmith.Quest.reforges++;

					if (!Blacksmith.Quest.rewardsAvailable()){
						Notes.remove( Blacksmith.Quest.landmark() );
					}

					hide();
					if (wndParent != null){
						wndParent.hide();
					}
				}
			};
			btnReforge.enable( false );
			btnReforge.setRect( 0, btnItem1.bottom() + BTN_GAP, WIDTH, 20 );
			add( btnReforge );


			resize( WIDTH, (int)btnReforge.bottom() );
		}

		protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

			@Override
			public String textPrompt() {
				return Messages.get(WndReforge.class, "prompt");
			}

			@Override
			public Class<?extends Bag> preferredBag(){
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable(Item item) {
				return item.isIdentified() && !item.cursed && item.isUpgradable();
			}

			@Override
			public void onSelect( Item item ) {
				if (item != null && btnPressed.parent != null) {
					btnPressed.item(item);

					Item item1 = btnItem1.item();
					Item item2 = btnItem2.item();

					//need 2 items
					if (item1 == null || item2 == null) {
						btnReforge.enable(false);

					//both of the same type
					} else if (item1.getClass() != item2.getClass()) {
						btnReforge.enable(false);

					//and not the literal same item
					} else if (item1 == item2) {
						btnReforge.enable(false);

					} else {
						btnReforge.enable(true);
					}
				}
			}
		};

	}

	public static class WndRelic extends Window {

		public static final int COST = 2000;

		private static final int WIDTH		= 120;

		private static final int BTN_SIZE	= 32;
		private static final int GAP		= 2;
		private static final int BTN_GAP	= 5;

		private final Blacksmith troll;
		private final Window wndParent;

		private final ItemButton[] btnShards = new ItemButton[3];
		private final ItemButton[] btnResults = new ItemButton[3];
		private ItemButton btnPressed;

		public WndRelic( Blacksmith troll, Window wndParent ) {
			super();

			this.troll = troll;
			this.wndParent = wndParent;

			IconTitle titlebar = new IconTitle();
			titlebar.icon( troll.sprite() );
			titlebar.label( Messages.titleCase( troll.name() ) );
			titlebar.setRect( 0, 0, WIDTH, 0 );
			add( titlebar );

			RenderedTextBlock message = PixelScene.renderTextBlock( Messages.get(this, voice("message")), 6 );
			message.maxWidth( WIDTH );
			message.setPos(0, titlebar.bottom() + GAP);
			add( message );

			float top = message.top() + message.height() + BTN_GAP;
			for (int i = 0; i < btnShards.length; i++) {
				final int index = i;
				btnShards[i] = new ItemButton() {
					@Override
					protected void onClick() {
						btnPressed = btnShards[index];
						GameScene.selectItem( itemSelector );
					}
				};
				btnShards[i].setRect( rowLeft(3) + i*(BTN_SIZE + BTN_GAP), top, BTN_SIZE, BTN_SIZE );
				add( btnShards[i] );
			}

			top += BTN_SIZE + BTN_GAP;
			for (int i = 0; i < btnResults.length; i++) {
				btnResults[i] = new ItemButton() {
					@Override
					protected void onClick() {
						GameScene.show( new RewardWindow( item() ) );
					}
				};
				btnResults[i].setRect( 0, top, BTN_SIZE, BTN_SIZE );
				btnResults[i].visible = false;
				add( btnResults[i] );
			}

			resize( WIDTH, (int)top + BTN_SIZE );
		}

		private static float rowLeft( int buttons ) {
			return (WIDTH - buttons*BTN_SIZE - (buttons - 1)*BTN_GAP) / 2f;
		}

		private final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

			@Override
			public String textPrompt() {
				return Messages.get(WndRelic.class, "prompt");
			}

			@Override
			public Class<?extends Bag> preferredBag(){
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable(Item item) {
				if (!(item instanceof RelicShard) || !item.isIdentified()) return false;
				for (ItemButton btn : btnShards) {
					if (btn != btnPressed && btn.item() == item) return false;
				}
				return true;
			}

			@Override
			public void onSelect( Item item ) {
				if (item != null && btnPressed.parent != null) {
					btnPressed.item(item);

					int[] count = new int[RelicShard.TYPES];
					int filled = 0, kinds = 0;
					for (ItemButton btn : btnShards) {
						if (btn.item() == null) continue;
						filled++;
						if (count[((RelicShard) btn.item()).type]++ == 0) kinds++;
					}

					int shown = 0;
					for (int type = 0; filled == 3 && type < count.length; type++) {
						if (count[type] == 0) continue;
						ItemButton btn = btnResults[shown];
						btn.item( RelicShard.make( type, count[type] ) );
						btn.setPos( rowLeft(kinds) + shown*(BTN_SIZE + BTN_GAP), btn.top() );
						btn.visible = true;
						shown++;
					}
					for (int i = shown; i < btnResults.length; i++) btnResults[i].visible = false;
				}
			}
		};

		private class RewardWindow extends WndInfoItem {

			public RewardWindow( Item item ) {
				super(item);

				RedButton btnConfirm = new RedButton(Messages.get(WndSadGhost.class, "confirm")){
					@Override
					protected void onClick() {
						RewardWindow.this.hide();

						Blacksmith.Quest.favor -= COST;
						for (ItemButton btn : btnShards) {
							btn.item().detachAll( Dungeon.hero.belongings.backpack );
						}
						RelicShard.findTale( "smith" );

						Sample.INSTANCE.play(Assets.Sounds.EVOKE);
						Item.evoke( Dungeon.hero );
						if (item.doPickUp( Dungeon.hero )) {
							GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", item.name())) );
						} else {
							Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
						}

						WndRelic.this.hide();
						if (wndParent != null) wndParent.hide();

						if (!Blacksmith.Quest.rewardsAvailable()){
							Notes.remove( Blacksmith.Quest.landmark() );
						}
					}
				};
				btnConfirm.setRect(0, height+2, width/2-1, 16);
				add(btnConfirm);

				RedButton btnCancel = new RedButton(Messages.get(WndSadGhost.class, "cancel")){
					@Override
					protected void onClick() {
						RewardWindow.this.hide();
					}
				};
				btnCancel.setRect(btnConfirm.right()+2, height+2, btnConfirm.width(), 16);
				add(btnCancel);

				resize(width, (int)btnCancel.bottom());
			}
		}

	}

	private class HardenSelector extends WndBag.ItemSelector {

		@Override
		public String textPrompt() {
			return Messages.get(this, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.isUpgradable()
					&& item.isIdentified() && !item.cursed
					&& ((item instanceof Weapon && !((Weapon) item).enchantHardened)
					|| (item instanceof Armor && !((Armor) item).glyphHardened));
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				if (item instanceof Weapon){
					((Weapon) item).enchantHardened = true;
				} else if (item instanceof Armor){
					((Armor) item).glyphHardened = true;
				}

				Blacksmith.Quest.favor -= 500 + 1000*Blacksmith.Quest.hardens;
				Blacksmith.Quest.hardens++;

				WndBlacksmith.this.hide();

				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				Item.evoke( Dungeon.hero );

				if (!Blacksmith.Quest.rewardsAvailable()){
					Notes.remove( Blacksmith.Quest.landmark() );
				}
			}
		}
	}

	private class UpgradeSelector extends WndBag.ItemSelector {

		@Override
		public String textPrompt() {
			return Messages.get(this, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.isUpgradable()
					&& item.isIdentified()
					&& !item.cursed
					&& item.level() < 2;
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				item.upgrade();
				int upgradeCost = 1000 + 1000*Blacksmith.Quest.upgrades;
				Blacksmith.Quest.favor -= upgradeCost;
				Blacksmith.Quest.upgrades++;

				WndBlacksmith.this.hide();

				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				ScrollOfUpgrade.upgrade( Dungeon.hero );
				Item.evoke( Dungeon.hero );

				Badges.validateItemLevelAquired( item );

				if (!Blacksmith.Quest.rewardsAvailable()){
					Notes.remove( Blacksmith.Quest.landmark() );
				}

				Catalog.countUse(item.getClass());
			}
		}
	}

	private class MasterworkSelector extends WndBag.ItemSelector {

		private final Blacksmith troll;

		private MasterworkSelector( Blacksmith troll ){
			this.troll = troll;
		}

		@Override
		public String textPrompt() {
			return Messages.get(this, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return Masterwork.allowed(item);
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.class, "masterwork_verify", item.name()),
						Messages.get(WndBlacksmith.class, "masterwork_yes"),
						Messages.get(WndBlacksmith.class, "masterwork_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							Masterwork.forge(item);

							WndBlacksmith.this.hide();

							Sample.INSTANCE.play(Assets.Sounds.EVOKE);
							Item.evoke( Dungeon.hero );
							Item.updateQuickslot();

							if (!Blacksmith.Quest.rewardsAvailable()){
								Notes.remove( Blacksmith.Quest.landmark() );
							}
						}
					}
				});
			}
		}
	}

	private class EnchantSelector extends WndBag.ItemSelector {

		private final Blacksmith troll;

		private EnchantSelector( Blacksmith troll ){
			this.troll = troll;
		}

		@Override
		public String textPrompt() {
			return Messages.get(this, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return ScrollOfEnchantment.enchantable(item) && item.isIdentified() && !item.cursed;
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				Object[] offers = offers(item);
				String[] names = new String[3];
				String[] descs = new String[3];
				for (int i = 0; i < offers.length; i++){
					if (item instanceof Weapon){
						names[i] = Messages.titleCase(((Weapon.Enchantment) offers[i]).name());
						descs[i] = ((Weapon.Enchantment) offers[i]).desc();
					} else {
						names[i] = Messages.titleCase(((Armor.Glyph) offers[i]).name());
						descs[i] = ((Armor.Glyph) offers[i]).desc();
					}
				}

				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.class, "enchant_pick", item.name()),
						names[0],
						names[1],
						names[2],
						Messages.get(WndBlacksmith.class, "enchant_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index < 3){
							if (item instanceof Weapon){
								((Weapon) item).enchant((Weapon.Enchantment) offers[index]);
							} else {
								((Armor) item).inscribe((Armor.Glyph) offers[index]);
							}
							Blacksmith.Quest.favor -= 1000 + 1000*Blacksmith.Quest.enchants;
							Blacksmith.Quest.enchants++;

							WndBlacksmith.this.hide();

							Sample.INSTANCE.play(Assets.Sounds.EVOKE);
							Item.evoke( Dungeon.hero );
							Item.updateQuickslot();
							Enchanting.show(Dungeon.hero, item);

							if (!Blacksmith.Quest.rewardsAvailable()){
								Notes.remove( Blacksmith.Quest.landmark() );
							}
						}
					}

					@Override
					protected boolean hasInfo(int index) {
						return index < 3;
					}

					@Override
					protected void onInfo(int index) {
						GameScene.show(new WndTitledMessage(
								Icons.get(Icons.INFO),
								names[index],
								descs[index]));
					}
				});
			}
		}
	}

	private class ArtifactSelector extends WndBag.ItemSelector {

		private final Blacksmith troll;

		private ArtifactSelector( Blacksmith troll ){
			this.troll = troll;
		}

		@Override
		public String textPrompt() {
			return Messages.get(this, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Artifact && item.isIdentified() && !item.cursed && !((Artifact) item).maxed();
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.class, "artifact_verify", item.name()),
						Messages.get(WndBlacksmith.class, "artifact_yes"),
						Messages.get(WndBlacksmith.class, "artifact_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							((Artifact) item).raise();
							Blacksmith.Quest.favor -= 2000;
							Blacksmith.Quest.artifacts++;
							//an ascendant citrine can be holding a ring of might
							Dungeon.hero.updateHT(false);

							WndBlacksmith.this.hide();

							Sample.INSTANCE.play(Assets.Sounds.EVOKE);
							Item.evoke( Dungeon.hero );
							Item.updateQuickslot();

							if (!Blacksmith.Quest.rewardsAvailable()){
								Notes.remove( Blacksmith.Quest.landmark() );
							}
						}
					}
				});
			}
		}
	}

	public static class WndSmith extends Window {

		private static final int WIDTH      = 128;
		private static final int BTN_SIZE	= 28;
		private static final int BTN_GAP	= 4;
		private static final int GAP		= 2;

		public WndSmith( Blacksmith troll, Hero hero ){
			super();

			IconTitle titlebar = new IconTitle();
			titlebar.icon(troll.sprite());
			titlebar.label(Messages.titleCase(troll.name()));

			RenderedTextBlock message = PixelScene.renderTextBlock( Messages.get(this, "prompt"), 6 );

			titlebar.setRect( 0, 0, WIDTH, 0 );
			add( titlebar );

			message.maxWidth(WIDTH);
			message.setPos(0, titlebar.bottom() + GAP);
			add( message );

			if (Blacksmith.Quest.smithRewards == null || Blacksmith.Quest.smithRewards.isEmpty()){
				Blacksmith.Quest.generateRewards(false);
			}

			int count = 0;
			for (Item i : Blacksmith.Quest.smithRewards){
				count++;
				ItemButton btnReward = new ItemButton(){
					@Override
					protected void onClick() {
						GameScene.show(new RewardWindow(troll, hero, item()));
					}
				};
				btnReward.item( i );
				btnReward.setRect( count*(WIDTH - BTN_GAP) / Blacksmith.Quest.smithRewards.size() - BTN_SIZE,
						message.top() + message.height() + BTN_GAP,
						BTN_SIZE, BTN_SIZE );
				add( btnReward );

			}

			resize(WIDTH, (int)message.bottom() + 2*BTN_GAP + BTN_SIZE);

		}

		@Override
		public void onBackPressed() {
			//do nothing
		}

		private class RewardWindow extends WndInfoItem {

			public RewardWindow( Blacksmith troll, Hero hero, Item item ) {
				super(item);

				RedButton btnConfirm = new RedButton(Messages.get(WndSadGhost.class, "confirm")){
					@Override
					protected void onClick() {
						RewardWindow.this.hide();

						if (item instanceof Weapon && Blacksmith.Quest.smithEnchant != null){
							((Weapon) item).enchant(Blacksmith.Quest.smithEnchant);
						} else if (item instanceof Armor && Blacksmith.Quest.smithGlyph != null){
							((Armor) item).inscribe(Blacksmith.Quest.smithGlyph);
						}

						item.identify(false);
						Sample.INSTANCE.play(Assets.Sounds.EVOKE);
						Item.evoke( Dungeon.hero );
						if (item.doPickUp( Dungeon.hero )) {
							GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", item.name())) );
						} else {
							Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
						}
						WndSmith.this.hide();
						Blacksmith.Quest.smithRewards = null;

						if (!Blacksmith.Quest.rewardsAvailable()){
							Notes.remove( Blacksmith.Quest.landmark() );
						}
					}
				};
				btnConfirm.setRect(0, height+2, width/2-1, 16);
				add(btnConfirm);

				RedButton btnCancel = new RedButton(Messages.get(WndSadGhost.class, "cancel")){
					@Override
					protected void onClick() {
						RewardWindow.this.hide();
					}
				};
				btnCancel.setRect(btnConfirm.right()+2, height+2, btnConfirm.width(), 16);
				add(btnCancel);

				resize(width, (int)btnCancel.bottom());
			}
		}

	}

}
