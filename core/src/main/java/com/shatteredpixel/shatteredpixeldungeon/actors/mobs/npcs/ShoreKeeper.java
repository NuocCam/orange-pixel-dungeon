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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.AugmentSet;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Bank;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.Web;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FerrymanSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WardenGhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndClassLevel;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeeper;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndWeb;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

import java.util.Locale;

//the ones who wait on the shore between runs. They stand still and cant be harmed
public abstract class ShoreKeeper extends NPC {

	{
		properties.add(Property.IMMOVABLE);
	}

	@Override
	protected boolean act() {
		if (sprite != null) sprite.turnTo(pos, Dungeon.hero.pos);
		return super.act();
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	private String metKey() {
		return "met_" + getClass().getSimpleName().toLowerCase(Locale.ENGLISH);
	}

	public boolean met() {
		Bank.load();
		return Bank.owned.contains(metKey());
	}

	//the first line is only said once
	public String greet() {
		if (met()) return Messages.get(this, "later");
		Bank.owned.add(metKey());
		welcome();
		Bank.save();
		return Messages.get(this, "first");
	}

	//what comes with the first greeting
	protected void welcome() {
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo(pos, c.pos);
		if (c == Dungeon.hero) open();
		return true;
	}

	public void open() {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (ShatteredPixelDungeon.scene() instanceof GameScene) {
					GameScene.show(new WndKeeper(ShoreKeeper.this));
				}
			}
		});
	}

	public static class Ferryman extends ShoreKeeper {

		public static final int GIFT = 10;

		{
			spriteClass = FerrymanSprite.class;
		}

		@Override
		protected void welcome() {
			Bank.obols += GIFT;
		}
	}

	public static class Thomas extends ShoreKeeper {

		{
			spriteClass = ThomasSprite.class;
		}

		//each set costs more than the one before, whichever you take first
		public static int price() {
			Bank.load();
			int price = 30;
			for (String set : RoomRun.SET_NAMES) {
				if (Bank.owned.contains("set_" + set)) price += 15;
			}
			return price;
		}

		public static boolean buy( int set ) {
			return Bank.buy("set_" + RoomRun.SET_NAMES[set], price());
		}
	}

	//for the ones with a screen. The first time they say who they are, and show it when you close that
	protected void greetAndShow( final Callback show ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (!(ShatteredPixelDungeon.scene() instanceof GameScene)) return;
				if (met()){
					yell(greet());
					show.call();
					return;
				}
				GameScene.show(new WndKeeper(ShoreKeeper.this){
					@Override
					public void hide() {
						super.hide();
						show.call();
					}
				});
			}
		});
	}

	public static class Ivar extends ShoreKeeper {

		{
			spriteClass = IvarSprite.class;
		}

		@Override
		public void open() {
			Web.load();
			//a web which cant be read, he only talks
			if (Web.key.length == 0){
				super.open();
				return;
			}
			greetAndShow(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndWeb());
				}
			});
		}
	}

	public static class Kiana extends ShoreKeeper {

		{
			spriteClass = WardenGhostSprite.class;
		}

		@Override
		public void open() {
			greetAndShow(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndClassLevel());
				}
			});
		}
	}

	public static class Sigrun extends ShoreKeeper {

		{
			spriteClass = SigrunSprite.class;
		}

		//the two books which are dry
		public static final AugmentSet[] BOOKS = { AugmentSet.ANVIL, AugmentSet.UNSEEN };

		public static boolean owns( AugmentSet set ) {
			Bank.load();
			return Bank.owned.contains(set.key());
		}

		public static boolean soldOut() {
			return owns(BOOKS[0]) && owns(BOOKS[1]);
		}

		public static boolean buy( AugmentSet set ) {
			return Bank.buy(set.key(), set.price);
		}

		@Override
		public String greet() {
			if (met() && soldOut()) return Messages.get(this, "later_all");
			return super.greet();
		}
	}

	public static class Archibald extends ShoreKeeper {

		{
			spriteClass = ArchibaldSprite.class;
		}
	}

	public static class Dagna extends ShoreKeeper {

		{
			spriteClass = DagnaSprite.class;
		}
	}

	//not one of them, the journal lies open on its stand
	public static class Book extends ShoreKeeper {

		{
			spriteClass = BookSprite.class;
		}

		@Override
		public void open() {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (ShatteredPixelDungeon.scene() instanceof GameScene) {
						WndJournal.last_index = WndJournal.MAYHEM_TAB;
						GameScene.show(new WndJournal());
					}
				}
			});
		}
	}

	public static class BookSprite extends MobSprite {

		public BookSprite() {
			super();
			texture(Assets.Sprites.ITEMS);
			idle = new Animation(1, true);
			idle.frames(ItemSpriteSheet.film, ItemSpriteSheet.ARTIFACT_SPELLBOOK);
			run = idle;
			//its own one, a looped die would fade them out
			attack = die = new Animation(1, false);
			die.frames(ItemSpriteSheet.film, ItemSpriteSheet.ARTIFACT_SPELLBOOK);
			play(idle);
		}

		//a book doesnt face anyone
		@Override
		public void turnTo(int from, int to) {
		}
	}

	//a row each on one sheet: standing, a blink and one small move
	public abstract static class KeeperSprite extends MobSprite {

		public KeeperSprite( int row ) {
			super();
			texture(Assets.Sprites.SHORE_KEEPERS);
			TextureFilm frames = new TextureFilm(texture, 14, 16);
			int c = row * 3;
			idle = new Animation(2, true);
			idle.frames(frames, c, c, c, c+1, c, c, c+2, c+2);
			run = idle;
			//its own one, a looped die would fade them out
			attack = die = new Animation(1, false);
			die.frames(frames, c);
			play(idle);
		}
	}

	public static class ThomasSprite extends KeeperSprite {
		public ThomasSprite() {
			super(0);
		}
	}

	public static class SigrunSprite extends KeeperSprite {
		public SigrunSprite() {
			super(1);
		}
	}

	public static class ArchibaldSprite extends KeeperSprite {
		public ArchibaldSprite() {
			super(2);
		}
	}

	public static class IvarSprite extends KeeperSprite {
		public IvarSprite() {
			super(3);
		}
	}

	public static class DagnaSprite extends KeeperSprite {
		public DagnaSprite() {
			super(4);
		}
	}
}
