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

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.RevivePotion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DragonCorpseSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

public class DragonCorpse extends Mob {

	{
		alignment = Alignment.ALLY;
		state = PASSIVE;
		EXP = 0;
		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );
	}

	//the dragon as it was, the whistle and the bone wait for this to be gone
	public BabyDragon dead;
	private int left = 10;
	private boolean over = false;

	public static void leave( BabyDragon dragon ) {
		DragonCorpse corpse = new DragonCorpse();
		corpse.dead = dragon;
		corpse.pos = dragon.pos;
		//enough to take a few hits
		corpse.HP = corpse.HT = Math.max( 10, dragon.HT * 3 / 10 );
		GameScene.add( corpse, 1f );
		//already done by the line above, unless no scene is up
		Actor.add( corpse );
		for (int cell : corpse.cells()) {
			if (cell == corpse.pos) continue;
			Part part = new Part();
			part.pos = cell;
			part.owner = corpse.id();
			GameScene.add( part, 1f );
			Actor.add( part );
		}
		GLog.n( Messages.get(DragonCorpse.class, "fell") );
	}

	public int[] cells() {
		if (dead instanceof AdultDragon) return ((AdultDragon) dead).tiles( pos );
		return new int[]{ pos };
	}

	public int left() {
		return left;
	}

	@Override
	protected boolean act() {
		if (--left <= 0) {
			GLog.w( Messages.get(this, "faded") );
			meat();
		} else {
			spend( TICK );
		}
		return true;
	}

	private void meat() {
		for (int cell : cells()) {
			Dungeon.level.drop( new MysteryMeat(), cell );
		}
		end();
	}

	private void end() {
		destroy();
		if (sprite != null) {
			//leaving the floor ends it too, with no scene to play it in
			if (ShatteredPixelDungeon.scene() instanceof GameScene) sprite.die();
			else                                                    sprite.killAndErase();
		}
	}

	//leaving the floor, or anything else that wont wait for it
	public void fade() {
		if (!over) meat();
	}

	//one attack covering a few of its tiles only hurts it once
	private Actor hitBy;
	private float hitAt = -1;
	private int hitTile;

	@Override
	public void damage( int dmg, Object src ) {
		hurt( pos, dmg, src );
	}

	public void hurt( int tile, int dmg, Object src ) {
		if (hitAt == Actor.now() && hitBy == Actor.acting() && hitTile != tile) return;
		hitBy = Actor.acting();
		hitAt = Actor.now();
		hitTile = tile;
		super.damage( dmg, src );
	}

	@Override
	public void destroy() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Part && ((Part) mob).owner == id()) {
				Actor.remove( mob );
				if (mob.sprite != null) mob.sprite.killAndErase();
				Dungeon.level.mobs.remove( mob );
			}
		}
		super.destroy();
		if (!over) {
			over = true;
			BabyDragon.lost( dead, pos );
		}
	}

	@Override
	public boolean reset() {
		return true;
	}

	public void butcher( Hero hero ) {
		meat();
		hero.spendAndNext( 2f );
	}

	public void pour( Hero hero ) {
		RevivePotion potion = hero.belongings.getItem( RevivePotion.class );
		if (potion == null || over) return;
		potion.detach( hero.belongings.backpack );

		//a fresh copy, the old one is done with
		Bundle bundle = new Bundle();
		bundle.put( DEAD, dead );
		BabyDragon dragon = (BabyDragon) bundle.get( DEAD );

		over = true;
		end();

		dragon.pos = pos;
		dragon.hunger = Math.min( dragon.hunger, Hunger.HUNGRY );
		dragon.followHero();
		dragon.updateStats();
		GameScene.add( dragon, 1f );
		Actor.add( dragon );
		if (dragon instanceof AdultDragon) ((AdultDragon) dragon).fillOut( Dungeon.level );
		Dungeon.level.occupyCell( dragon );
		Ankh.revive( dragon );
		GLog.p( Messages.get(this, "revived") );
		hero.spendAndNext( 1f );
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ), description(),
						Messages.get(DragonCorpse.class, "butcher"),
						Messages.get(DragonCorpse.class, "pour") ) {
					@Override
					protected boolean enabled( int index ) {
						return index == 0 || Dungeon.hero.belongings.getItem( RevivePotion.class ) != null;
					}

					@Override
					protected void onSelect( int index ) {
						if (over) return;
						if (index == 1) {
							pour( Dungeon.hero );
						} else {
							GameScene.show( new WndOptions( Messages.get(DragonCorpse.class, "butcher"),
									Messages.get(DragonCorpse.class, Dungeon.isChallenged(Challenges.DRAGON_OATH)
											? "butcher_ask_oath" : "butcher_ask"),
									Messages.get(DragonCorpse.class, "yes"),
									Messages.get(DragonCorpse.class, "no") ) {
								@Override
								protected void onSelect( int index ) {
									if (index == 0 && !over) butcher( Dungeon.hero );
								}
							} );
						}
					}
				} );
			}
		});
		return true;
	}

	@Override
	public String name() {
		return Messages.get(this, "name");
	}

	@Override
	public String description() {
		return Messages.get(this, "desc", left);
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return 0;
	}

	@Override
	public void beckon( int cell ) {
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public CharSprite sprite() {
		if (dead instanceof AdultDragon) spriteClass = DragonCorpseSprite.Grown.class;
		else                             spriteClass = DragonCorpseSprite.Young.class;
		return super.sprite();
	}

	private static final String DEAD = "dead";
	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DEAD, dead );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		dead = (BabyDragon) bundle.get( DEAD );
		left = bundle.getInt( LEFT );
	}

	//the other three tiles of a grown one
	public static class Part extends Mob {

		{
			alignment = Alignment.ALLY;
			state = PASSIVE;
			EXP = 0;
			HP = HT = 1;
			properties.add( Property.IMMOVABLE );
			properties.add( Property.INORGANIC );
		}

		public int owner;

		private DragonCorpse corpse() {
			return (DragonCorpse) Actor.findById( owner );
		}

		@Override
		protected boolean act() {
			if (corpse() == null) {
				Actor.remove( this );
				if (sprite != null) sprite.killAndErase();
				Dungeon.level.mobs.remove( this );
			} else {
				spend( TICK );
			}
			return true;
		}

		@Override
		public void damage( int dmg, Object src ) {
			if (corpse() != null) corpse().hurt( pos, dmg, src );
		}

		@Override
		public boolean interact( Char c ) {
			if (corpse() != null) corpse().interact( c );
			return true;
		}

		@Override
		public boolean reset() {
			return true;
		}

		@Override
		public String name() {
			return Messages.get(DragonCorpse.class, "name");
		}

		@Override
		public String description() {
			if (corpse() == null) return "";
			return corpse().description();
		}

		@Override
		public int defenseSkill( Char enemy ) {
			return 0;
		}

		@Override
		public void beckon( int cell ) {
		}

		@Override
		protected boolean canAttack( Char enemy ) {
			return false;
		}

		@Override
		protected boolean getCloser( int target ) {
			return false;
		}

		@Override
		protected boolean getFurther( int target ) {
			return false;
		}

		@Override
		public float spawningWeight() {
			return 0;
		}

		private static final String OWNER = "owner";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( OWNER, owner );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			owner = bundle.getInt( OWNER );
		}

		@Override
		public CharSprite sprite() {
			//never seen, the corpse's own sprite covers this tile
			return new MobSprite() {
				{
					texture( Assets.Sprites.ADULT_DRAGON );
					idle = new Animation( 1, true );
					idle.frames( new TextureFilm( texture, 16, 16 ), 0 );
					run = attack = die = idle;
					play( idle );
				}

				@Override
				public void link( Char ch ) {
					super.link( ch );
					if (health != null) {
						health.killAndErase();
						health = null;
					}
				}

				@Override
				public void update() {
					super.update();
					visible = false;
				}
			};
		}
	}

}
