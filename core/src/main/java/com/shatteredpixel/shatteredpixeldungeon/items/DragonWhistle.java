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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.IceWall;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AdultDragonSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.FoodPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDragon;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.LinkedHashSet;

//what's left of the egg, the baby comes to its sound
public class DragonWhistle extends Item {

	public static final String AC_COMMAND = "COMMAND";
	public static final String AC_FEED = "FEED";
	public static final String AC_FLY = "FLY";
	public static final String AC_LAND = "LAND";
	public static final String AC_EVOLVE = "EVOLVE";
	public static final String AC_CALL = "CALL";
	public static final String AC_SEND_AWAY = "SEND_AWAY";
	public static final String AC_TALENTS = "TALENTS";
	public static final String AC_MOVE = "MOVE";

	{
		image = ItemSpriteSheet.DRAGON_WHISTLE;
		defaultAction = AC_COMMAND;
		unique = true;
	}

	//the grown dragon while it isnt out, null the rest of the time
	public AdultDragon away = null;
	private float partialHeal = 0;
	//the colour's own move, once for every new floor
	public boolean moveReady = true;

	//the dragon on this floor, or null
	public BabyDragon dragon() {
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof BabyDragon) return (BabyDragon) mob;
		}
		return null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>(); //no dropping or throwing it
		if (away != null) {
			actions.add( AC_CALL );
			actions.add( AC_FEED );
			actions.add( AC_TALENTS );
			return actions;
		}
		BabyDragon dragon = dragon();
		actions.add( AC_COMMAND );
		actions.add( AC_FEED );
		if (dragon != null && dragon.flyMode) actions.add( AC_LAND );
		else                                  actions.add( AC_FLY );
		if (dragon != null && Statistics.whistleUnlocked) actions.add( AC_MOVE );
		if (dragon instanceof AdultDragon) {
			actions.add( AC_SEND_AWAY );
		} else if (dragon != null && dragon.readyToGrow()) {
			actions.add( AC_EVOLVE );
		}
		if (dragon != null) actions.add( AC_TALENTS );
		return actions;
	}

	//talent points still to spend. a copy of the chars, this is read while drawing
	@Override
	public String status() {
		BabyDragon dragon = away;
		if (dragon == null) {
			for (Char ch : Actor.chars()) {
				if (ch instanceof BabyDragon) dragon = (BabyDragon) ch;
			}
		}
		if (dragon == null) return null;
		//a grown one still waiting to pick its subclass
		if (dragon instanceof AdultDragon && dragon.subclass < 0) return "!";
		int points = dragon.points() + dragon.subPoints();
		return points > 0 ? Integer.toString( points ) : null;
	}

	//by hand, so its either next to you or resting in the whistle
	@Override
	public boolean actionEnabled( String action, Hero hero ) {
		if (!action.equals( AC_FEED ) || away != null) return true;
		BabyDragon dragon = dragon();
		if (dragon instanceof AdultDragon) return ((AdultDragon) dragon).gap( dragon.pos, hero.pos ) <= 1;
		return dragon != null && Dungeon.level.adjacent( dragon.pos, hero.pos );
	}

	@Override
	public String actionName( String action, Hero hero ) {
		BabyDragon dragon = dragon();
		if (action.equals( AC_MOVE ) && dragon != null) {
			return Messages.upperCase( moveName( dragon.kind ) );
		}
		return super.actionName( action, hero );
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (Statistics.whistleUnlocked) {
			BabyDragon dragon = away != null ? away : dragon();
			if (dragon != null) {
				desc += "\n\n" + Messages.get( this, "move_desc", moveName( dragon.kind ), moveDesc( dragon.kind ) );
				desc += " " + Messages.get( this, moveReady ? "move_ready" : "move_spent" );
			}
		}
		return desc;
	}

	@Override
	public String defaultAction() {
		if (away != null) return AC_CALL;
		else              return super.defaultAction();
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_CALL )) {
			if (away != null) call( hero );

		} else if (action.equals( AC_MOVE )) {
			useMove( hero );

		} else if (action.equals( AC_TALENTS )) {
			//its talents can be picked while it rests too
			BabyDragon dragon = away != null ? away : dragon();
			if (dragon == null) GLog.i( Messages.get(this, "cant_hear") );
			else                GameScene.show( new WndDragon( dragon, WndDragon.TALENTS ) );

		} else if (action.equals( AC_COMMAND ) || action.equals( AC_FEED )
				|| action.equals( AC_FLY ) || action.equals( AC_LAND )
				|| action.equals( AC_EVOLVE ) || action.equals( AC_SEND_AWAY )) {
			final BabyDragon dragon = action.equals( AC_FEED ) && away != null ? away : dragon();
			if (dragon == null) {
				GLog.i( Messages.get(this, "cant_hear") );
			} else if (action.equals( AC_COMMAND )) {
				GameScene.selectCell( director );
			} else if (action.equals( AC_FEED )) {
				if (actionEnabled( action, hero )) GameScene.selectItem( feeder );
			} else if (action.equals( AC_FLY ) || action.equals( AC_LAND )) {
				//free, like any other order
				dragon.fly( action.equals( AC_FLY ) );
			} else if (action.equals( AC_SEND_AWAY ) && dragon instanceof AdultDragon) {
				sendAway( (AdultDragon) dragon );
				Sample.INSTANCE.play( Assets.Sounds.MISS );
				GLog.i( Messages.get(this, "sent") );
				Dungeon.observe();
				dragon.unsee( dragon.pos );
				hero.spendAndNext( 2f );
			} else if (action.equals( AC_EVOLVE ) && dragon.readyToGrow()
					&& !(dragon instanceof AdultDragon)) {
				if (growSpot( dragon ) == -1) {
					GLog.w( Messages.get(this, "no_space") );
				} else {
					Game.runOnRenderThread(new Callback() {
						@Override
						public void call() {
							GameScene.show(new WndOptions( new ItemSprite(DragonWhistle.this),
									Messages.titleCase(dragon.name()),
									Messages.get(DragonWhistle.class, "evolve_ask"),
									Messages.get(DragonWhistle.class, "evolve_yes"),
									Messages.get(DragonWhistle.class, "evolve_no") ) {
								@Override
								protected void onSelect( int index ) {
									if (index == 0) evolve( dragon );
								}
							});
						}
					});
				}
			}
		}
	}

	private static final String[] MOVES = { "fire_line", "ice_wall", "tailwind", "shroud" };

	public static String moveName( int kind ) {
		return Messages.get( DragonWhistle.class, MOVES[kind] );
	}

	public static String moveDesc( int kind ) {
		return Messages.get( DragonWhistle.class, MOVES[kind] + "_desc" );
	}

	//the floor 10 boss is down, with or without a dragon
	public static void learnMove() {
		if (Statistics.whistleUnlocked) return;
		Statistics.whistleUnlocked = true;
		if (Dungeon.hero != null && Dungeon.hero.belongings.getItem( DragonWhistle.class ) != null) {
			GLog.p( Messages.get( DragonWhistle.class, "move_learned" ) );
		}
	}

	//only a floor you reach for the first time charges it, so stairs cant refill it
	public static void newFloor() {
		if (Dungeon.hero == null) return;
		DragonWhistle whistle = Dungeon.hero.belongings.getItem( DragonWhistle.class );
		if (whistle != null && !whistle.moveReady) {
			whistle.moveReady = true;
			whistle.updateQuickslot();
		}
	}

	public void useMove( Hero hero ) {
		BabyDragon dragon = dragon();
		if (dragon == null) {
			GLog.i( Messages.get( this, "cant_hear" ) );
		} else if (!Statistics.whistleUnlocked) {
			return;
		} else if (!moveReady) {
			GLog.w( Messages.get( this, "move_used" ) );
		} else if (dragon.kind == BabyDragon.STORM || dragon.kind == BabyDragon.SHADOW) {
			//no aiming, it carries you both
			Class<? extends FlavourBuff> buff = dragon.kind == BabyDragon.STORM ? Haste.class : Invisibility.class;
			float time = dragon.kind == BabyDragon.STORM ? 4f : 3f;
			for (Char ch : new Char[]{ hero, dragon }) {
				Buff.prolong( ch, buff, time );
				if (ch.sprite != null) {
					if (dragon.kind == BabyDragon.STORM) ch.sprite.emitter().burst( Speck.factory( Speck.JET ), 6 );
					else                                 ch.sprite.emitter().burst( ShadowParticle.UP, 8 );
				}
			}
			if (dragon.kind == BabyDragon.SHADOW) Sample.INSTANCE.play( Assets.Sounds.MELD );
			else                                  Sample.INSTANCE.play( Assets.Sounds.PUFF );
			GLog.i( Messages.get( this, MOVES[dragon.kind] + "_used" ) );
			moveDone( hero );
		} else {
			GameScene.selectCell( aimer );
		}
	}

	private void moveDone( Hero hero ) {
		moveReady = false;
		updateQuickslot();
		hero.sprite.operate( hero.pos );
		hero.spendAndNext( 1f );
	}

	private CellSelector.Listener aimer = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			BabyDragon dragon = dragon();
			if (cell == null || dragon == null || !moveReady) return;
			if (dragon.fieldOfView == null || !Dungeon.level.insideMap( cell ) || !dragon.fieldOfView[cell]) {
				GLog.w( Messages.get( DragonWhistle.class, "move_unseen" ) );
				return;
			}
			boolean done = dragon.kind == BabyDragon.FIRE ? fireLine( dragon, cell ) : iceWall( dragon, cell );
			if (done) {
				GLog.i( Messages.get( DragonWhistle.class, MOVES[dragon.kind] + "_used" ) );
				moveDone( Dungeon.hero );
			} else {
				//nothing happened, the charge stays
				GLog.w( Messages.get( DragonWhistle.class, "move_blocked" ) );
			}
		}

		@Override
		public String prompt() {
			BabyDragon dragon = dragon();
			return Messages.get( DragonWhistle.class, dragon != null && dragon.kind == BabyDragon.FROST
					? "ice_wall_prompt" : "fire_line_prompt" );
		}
	};

	//up to 5 tiles of ordinary fire toward the tile, starting beside the dragon
	private boolean fireLine( BabyDragon dragon, int target ) {
		if (target == dragon.pos) return false;
		Ballistica path = new Ballistica( dragon.pos, target, Ballistica.STOP_SOLID );
		ArrayList<Integer> line = new ArrayList<>();
		for (int cell : path.path) {
			Char ch = Actor.findChar( cell );
			if (ch == dragon || (ch instanceof DragonPart && ((DragonPart) ch).dragon == dragon)) continue;
			if (Dungeon.level.solid[cell] || !Dungeon.level.insideMap( cell )) break;
			line.add( cell );
			if (line.size() == 5) break;
		}
		if (line.isEmpty()) return false;

		for (int cell : line) {
			GameScene.add( Blob.seed( cell, 4, Fire.class ) );
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( FlameParticle.FACTORY, 6 );
		}
		dragon.sprite.turnTo( dragon.pos, target );
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
		return true;
	}

	//3 tiles of ice across the way from the dragon to the tile, for 10 turns
	private boolean iceWall( BabyDragon dragon, int target ) {
		if (target == dragon.pos || !iceFits( target )) return false;
		int w = Dungeon.level.width();
		int dx = Integer.signum( target % w - dragon.pos % w );
		int dy = Integer.signum( target / w - dragon.pos / w );
		//the line runs side to side, as seen from the dragon
		int side = -dy + dx * w;
		for (int cell : new int[]{ target, target + side, target - side }) {
			if (cell == target || iceFits( cell )) {
				GameScene.add( Blob.seed( cell, 10, IceWall.class ) );
				if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( SnowParticle.FACTORY, 6 );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.SHATTER, 0.6f, 1.4f );
		return true;
	}

	//never on stairs, doors, walls, pits or anyone standing there
	private static boolean iceFits( int cell ) {
		Level level = Dungeon.level;
		if (!level.insideMap( cell ) || level.solid[cell] || level.pit[cell] || !level.passable[cell]) return false;
		if (Actor.findChar( cell ) != null || level.getTransition( cell ) != null) return false;
		int terrain = level.map[cell];
		return terrain != Terrain.DOOR && terrain != Terrain.OPEN_DOOR && terrain != Terrain.LOCKED_DOOR
				&& terrain != Terrain.CRYSTAL_DOOR;
	}

	//where it could grow to four tiles around where its standing, -1 if theres no room
	private int growSpot( BabyDragon teen ) {
		int w = Dungeon.level.width();
		AdultDragon size = new AdultDragon();
		for (int anchor : new int[]{ teen.pos, teen.pos - 1, teen.pos + w, teen.pos + w - 1 }) {
			boolean open = true;
			for (int tile : size.tiles( anchor )) {
				Char ch = Actor.findChar( tile );
				if (!Dungeon.level.passable[tile] || (ch != null && ch != teen)) open = false;
			}
			if (open) return anchor;
		}
		return -1;
	}

	//the teen grows up where it stands, then flies off until its called
	public void evolve( BabyDragon teen ) {
		AdultDragon grown = new AdultDragon();
		grown.pos = teen.pos;
		grown.strengthFeeds = teen.strengthFeeds;
		grown.upgradeFeeds = teen.upgradeFeeds;
		grown.hunger = teen.hunger;
		grown.gear = teen.gear;
		grown.scalesShed = teen.scalesShed;
		grown.talentRanks = teen.talentRanks.clone();
		grown.setKind( teen.kind );
		grown.updateStats();
		grown.HP = grown.HT;

		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			CellEmitter.get( teen.pos ).burst( Speck.factory(Speck.LIGHT), 12 );
			GameScene.flash( 0x80FFFFFF );
			PixelScene.shake( 3, 0.7f );
		}
		//not destroy(), that takes the whistle with it
		Actor.remove( teen );
		if (teen.sprite != null) teen.sprite.killAndErase();
		Dungeon.level.mobs.remove( teen );
		away = grown;

		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		GLog.p( Messages.get(this, "evolved") );
		Dungeon.observe();
		teen.unsee( teen.pos );
		updateQuickslot();
		Dungeon.hero.spendAndNext( 1f );
		//asks for its subclass right away
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.show( new WndDragon( grown, WndDragon.TALENTS ) );
		}
	}

	//out of the level and into the whistle, kept the way the stasis spell keeps an ally.
	//floor changes use this too, so no sounds or looking around in here
	public void sendAway( AdultDragon dragon ) {
		dragon.removeParts();
		LinkedHashSet<Buff> buffs = dragon.buffs();
		Actor.remove( dragon );
		if (dragon.sprite != null) {
			if (dragon.sprite instanceof AdultDragonSprite && dragon.sprite.visible
					&& ShatteredPixelDungeon.scene() instanceof GameScene) {
				((AdultDragonSprite) dragon.sprite).sinkAway();
			} else {
				dragon.sprite.killAndErase();
			}
			dragon.sprite = null;
		}
		Dungeon.level.mobs.remove( dragon );
		//leaving the level drops everything, the good ones go back on
		for (Buff b : buffs) {
			if (b.type == Buff.buffType.POSITIVE || b.revivePersists) {
				dragon.add( b );
			}
		}
		dragon.clearDefensingPos();
		dragon.clearTime();
		away = dragon;
		updateQuickslot();
	}

	//once every turn your healing runs, the resting dragon heals along with you
	public void tick( boolean canHeal ) {
		if (away == null) return;
		away.updateStats();
		//it gets hungry in there the same as out on the floor, but never starves to death
		//its buffs dont run out in there, so a meat pie cant pause it here
		if (!Dungeon.level.locked) away.hunger = Math.min( Hunger.STARVING, away.hunger + (away.gear == DragonGear.HEARTSTONE ? 4 / 3f : 1f) );
		if (canHeal && away.HP < away.HT && away.hunger < Hunger.HUNGRY) {
			partialHeal += away.HT / 200f; //empty to full in 200 turns
			int whole = (int) partialHeal;
			partialHeal -= whole;
			away.HP = Math.min( away.HT, away.HP + whole );
			updateQuickslot();
		}
	}

	//next to you, if theres room for something that big
	public boolean call( Hero hero ) {
		ArrayList<Integer> spots = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Dungeon.level.distance( cell, hero.pos ) <= 3 && away.fits( cell )
					&& away.gap( cell, hero.pos ) == 1) {
				spots.add( cell );
			}
		}
		if (spots.isEmpty()) {
			GLog.w( Messages.get(this, "no_room") );
			return false;
		}

		AdultDragon dragon = away;
		away = null;
		dragon.pos = Random.element( spots );
		dragon.followHero();
		dragon.updateStats();
		GameScene.add( dragon, 1f );
		dragon.fillOut( Dungeon.level );
		Dungeon.level.occupyCell( dragon );
		if (dragon.sprite instanceof AdultDragonSprite) {
			((AdultDragonSprite) dragon.sprite).riseUp();
		}

		Sample.INSTANCE.play( Assets.Sounds.MISS );
		GLog.i( Messages.get(this, "called") );
		Dungeon.observe();
		updateQuickslot();
		hero.spendAndNext( 2f );
		return true;
	}

	//same orders as the dried rose's ghost
	private CellSelector.Listener director = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			BabyDragon baby = dragon();
			if (cell != null && baby != null) {
				baby.directTocell(cell);
			}
		}

		@Override
		public String prompt() {
			return Messages.get(DragonWhistle.class, "prompt");
		}
	};

	private WndBag.ItemSelector feeder = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(DragonWhistle.class, "feed_prompt");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return FoodPouch.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return BabyDragon.canEat(item) || BabyDragon.canFeedUpgrade(item);
		}

		@Override
		public void onSelect( final Item item ) {
			final BabyDragon baby = away != null ? away : dragon();
			if (item == null || baby == null) return;
			//it isnt anywhere in there, some food does things where its eaten
			if (away != null) {
				away.pos = Dungeon.hero.pos;
				//its buffs count from 0 in there, so the clock has to as well
				Actor.fixTime();
			}

			if (!BabyDragon.canEat(item) && !BabyDragon.canFeedUpgrade(item)) {
				return;
			} else if (BabyDragon.canEat(item) && !BabyDragon.isUpgradeFruit(item)) {
				baby.eat( item, Dungeon.hero );
			} else if (baby.feedsLeft(BabyDragon.upgradeKind(item)) <= 0) {
				GLog.w( Messages.get(DragonWhistle.class, BabyDragon.upgradeKind(item) instanceof PotionOfExperience ? "enough_exp" : "enough") );
			} else {
				//these dont come back, so ask first
				final Item kind = BabyDragon.upgradeKind(item);
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						String ask;
						if (kind instanceof PotionOfExperience) ask = Messages.get(DragonWhistle.class, "feed_ask_exp");
						else if (kind instanceof DragonBone) ask = Messages.get(DragonWhistle.class, "feed_ask_bone");
						else ask = Messages.get(DragonWhistle.class, "feed_ask", baby.feedsLeft(kind));
						GameScene.show(new WndOptions( new ItemSprite(item),
								Messages.titleCase(item.name()),
								ask,
								Messages.get(DragonWhistle.class, "feed_yes"),
								Messages.get(DragonWhistle.class, "feed_no") ) {
							@Override
							protected void onSelect( int index ) {
								if (index == 0) {
									if (BabyDragon.isUpgradeFruit(item)) baby.eat( item, Dungeon.hero );
									else baby.feedUpgrade( item, Dungeon.hero );
								}
							}
						});
					}
				});
			}
		}
	};

	private static final String AWAY = "away";
	private static final String PARTIAL = "partial_heal";
	private static final String MOVE_READY = "move_ready";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (away != null) bundle.put( AWAY, away );
		bundle.put( PARTIAL, partialHeal );
		bundle.put( MOVE_READY, moveReady );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( AWAY )) away = (AdultDragon) bundle.get( AWAY );
		partialHeal = bundle.getFloat( PARTIAL );
		moveReady = !bundle.contains( MOVE_READY ) || bundle.getBoolean( MOVE_READY );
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
