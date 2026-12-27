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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Kamikaze;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.jungle.Squirrel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM201;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalCore;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalSentry;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollSapper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotHeart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotLasher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wardsmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSoulJar;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class SoulJar extends Artifact {

	public static final String AC_OPEN = "OPEN";
	public static final String AC_CALL = "CALL";
	public static final String AC_ABSORB = "ABSORB";

	{
		image = ItemSpriteSheet.ARTIFACT_SOUL_JAR;

		levelCap = 10;
		charge = 100;
		chargeCap = 100;

		defaultAction = AC_OPEN;
	}

	public ArrayList<Soul> souls = new ArrayList<>();

	//1, 2 at +3, 3 at +5, 4 at +8, 5 at +10
	public int capacity() {
		if (level() < 3)  return 1;
		if (level() < 5)  return 2;
		if (level() < 8)  return 3;
		if (level() < 10) return 4;
		return 5;
	}

	public int cost( Soul soul ) {
		int cost = 40 - 2*level();
		if (soul.champion >= 0) cost *= 2;
		return cost;
	}

	public int callCost() {
		int total = 0;
		for (Soul soul : souls) {
			if (soul.call) total += cost( soul );
		}
		return total;
	}

	public int chargeNow() {
		return charge;
	}

	private SoulDrop near( Hero hero ) {
		for (int ofs : PathFinder.NEIGHBOURS9) {
			Heap heap = Dungeon.level.heaps.get( hero.pos + ofs );
			if (heap == null) continue;
			for (Item item : heap.items) {
				if (item instanceof SoulDrop) return (SoulDrop) item;
			}
		}
		return null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_OPEN );
		if (isEquipped( hero ) && !cursed && hero.buff( MagicImmune.class ) == null) {
			actions.add( AC_CALL );
			if (near( hero ) != null) actions.add( AC_ABSORB );
		}
		return actions;
	}

	@Override
	public String defaultAction() {
		if (Dungeon.hero != null && isEquipped( Dungeon.hero ) && !cursed && near( Dungeon.hero ) != null) {
			return AC_ABSORB;
		}
		return AC_OPEN;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_OPEN )) {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show( new WndSoulJar( SoulJar.this ) );
				}
			});
		} else if (action.equals( AC_CALL )) {
			call( hero );
		} else if (action.equals( AC_ABSORB )) {
			absorb( hero );
		}
	}

	public void absorb( Hero hero ) {
		SoulDrop drop = near( hero );
		if (drop == null) return;
		if (souls.size() >= capacity()) {
			GLog.w( Messages.get(this, "full") );
			return;
		}

		souls.add( new Soul( drop.kind, drop.champion ) );
		drop.gone();
		Sample.INSTANCE.play( Assets.Sounds.DRINK );
		GLog.p( Messages.get(this, "absorbed", Messages.get(drop.kind, "name")) );
		if (hero.sprite != null) hero.sprite.emitter().burst( Speck.factory(Speck.LIGHT), 6 );
		hero.spendAndNext( 1f );
	}

	public void call( Hero hero ) {
		if (!isEquipped( hero ) || cursed || hero.buff( MagicImmune.class ) != null) {
			GLog.w( Messages.get(this, "need_equip") );
			return;
		}
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.buff( SoulBound.class ) != null) {
				GLog.w( Messages.get(this, "already") );
				return;
			}
		}
		int total = callCost();
		if (total == 0) {
			GLog.w( Messages.get(this, "nobody") );
			return;
		} else if (total > 100) {
			GLog.w( Messages.get(this, "over", total) );
			return;
		} else if (total > charge) {
			GLog.w( Messages.get(this, "low", total, charge) );
			return;
		}

		//only as far as they could walk, so none appear behind a wall
		PathFinder.buildDistanceMap( hero.pos, BArray.not( Dungeon.level.solid, null ), 2 );
		int[] reach = PathFinder.distance.clone();

		int came = 0;
		for (Soul soul : souls) {
			if (!soul.call) continue;
			Mob mob = soul.body();
			boolean large = Char.hasProp( mob, Char.Property.LARGE );
			int spot = -1;
			for (int cell = 0; cell < Dungeon.level.length(); cell++) {
				if (reach[cell] <= 2 && Dungeon.level.passable[cell] && Actor.findChar( cell ) == null
						&& (!large || Dungeon.level.openSpace[cell])
						&& (spot == -1 || Dungeon.level.trueDistance( cell, hero.pos ) < Dungeon.level.trueDistance( spot, hero.pos ))) {
					spot = cell;
				}
			}
			//no room for this one, so its not paid for either
			if (spot == -1) continue;

			mob.pos = spot;
			mob.state = mob.WANDERING;
			Buff.affect( mob, SoulBound.class );
			GameScene.add( mob, 1f );
			//already done by the line above, unless no scene is up
			Actor.add( mob );
			Dungeon.level.occupyCell( mob );
			mob.HP = mob.HT;
			charge -= cost( soul );
			came++;
		}

		if (came == 0) {
			GLog.w( Messages.get(this, "no_room") );
			return;
		}
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		GLog.p( Messages.get(this, "called", came) );
		Talent.onArtifactUsed( hero );
		updateQuickslot();
		hero.spendAndNext( 1f );
	}

	//back into the jar, not a death
	public static void recall( Mob mob ) {
		Actor.remove( mob );
		Dungeon.level.mobs.remove( mob );
		if (mob.sprite != null) {
			//no scene between floors, and no emitters without one
			if (mob.sprite.emitter() != null) mob.sprite.emitter().burst( Speck.factory(Speck.LIGHT), 6 );
			mob.sprite.killAndErase();
		}
	}

	public static void recallAll() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob.buff( SoulBound.class ) != null) recall( mob );
		}
		clearSouls( Dungeon.level );
	}

	public static void clearSouls( Level level ) {
		for (Heap heap : new ArrayList<>( level.heaps.valueList() )) {
			for (Item item : new ArrayList<>( heap.items )) {
				if (item instanceof SoulDrop) ((SoulDrop) item).gone();
			}
		}
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (!super.doUnequip( hero, collect, single )) return false;
		//nothing fades them without the jar on
		clearSouls( Dungeon.level );
		return true;
	}

	private static boolean swapping = false;

	//true if the hero is being asked what to do with a called soul
	public static boolean ask( final Char ch, Char c ) {
		if (swapping || c != Dungeon.hero || ch.buff( SoulBound.class ) == null) return false;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( ((Mob) ch).sprite(), Messages.titleCase( ch.name() ),
						Messages.get(SoulJar.class, "ask"),
						Messages.get(SoulJar.class, "recall"),
						Messages.get(SoulJar.class, "swap") ) {
					@Override
					protected void onSelect( int index ) {
						if (ch.buff( SoulBound.class ) == null || !ch.isAlive()) return;
						if (index == 0) {
							recall( (Mob) ch );
							Dungeon.hero.spendAndNext( 1f );
						} else if (ch.canInteract( Dungeon.hero )) {
							swapping = true;
							ch.interact( Dungeon.hero );
							swapping = false;
						}
					}
				} );
			}
		});
		return true;
	}

	//called souls hit bosses for half, five golems would delete one otherwise
	public static int dealt( Char target, int dmg, Object src ) {
		Object by = src;
		if (!(by instanceof Char)) by = Actor.acting();
		if (dmg > 0 && by instanceof Char && ((Char) by).buff( SoulBound.class ) != null
				&& Char.hasProp( target, Char.Property.BOSS )) {
			return (dmg + 1) / 2;
		}
		return dmg;
	}

	//things that cant walk, need something set up for them, or make more enemies
	private static final Class<?>[] NO_SOUL = { DemonSpawner.class, Pylon.class, RotHeart.class, RotLasher.class,
			FungalSentry.class, FungalCore.class, CrystalSpire.class, DM201.class, GnollGeomancer.class, GnollSapper.class,
			Necromancer.class, Wardsmith.class, Mimic.class, Statue.class, Piranha.class, Wraith.class, Bee.class,
			Squirrel.class, Kamikaze.class };

	public static boolean catchable( Mob mob ) {
		if (Char.hasProp( mob, Char.Property.BOSS ) || Char.hasProp( mob, Char.Property.BOSS_MINION )) return false;
		//some quest enemies finish the quest when they die
		if (Bestiary.QUEST.entities().contains( mob.getClass() )) return false;
		if (mob.getClass().getName().contains( ".vault." )) return false;
		for (Class<?> cls : NO_SOUL) {
			if (cls.isInstance( mob )) return false;
		}
		String name = mob.getClass().getSimpleName();
		//the jungle and graveyard ones with rules of their own
		return !name.equals( "Snitch" ) && !name.equals( "Leech" ) && !name.equals( "Ijiraq" )
				&& !name.equals( "FakePasty" ) && !name.equals( "TwinGravedigger" ) && !name.equals( "Gravekeeper" ) && !name.equals( "Amalgam" );
	}

	public static void onKill( Mob mob, Object cause ) {
		jarRecharge jar = Dungeon.hero.buff( jarRecharge.class );
		if (jar == null || jar.isCursed() || Dungeon.hero.buff( MagicImmune.class ) != null) return;
		//nothing for kills that dont give xp, or it could be farmed forever
		if (mob.EXP <= 0 || Dungeon.hero.lvl > mob.maxLvl || !catchable( mob )) return;
		Object by = cause;
		if (!(by instanceof Char)) by = Actor.acting();
		if (by instanceof Char && ((Char) by).buff( SoulBound.class ) != null) return;

		jar.kill();

		int champion = -1;
		for (ChampionEnemy buff : mob.buffs( ChampionEnemy.class )) {
			champion = ChampionForm.kindOf( buff );
		}
		boolean rare = Bestiary.RARE.entities().contains( mob.getClass() );
		if (Random.Float() >= (champion >= 0 || rare ? 0.35f : 0.12f)) return;

		//a tile of its own, so it doesnt sit on top of the loot
		int cell = -1;
		for (int ofs : PathFinder.NEIGHBOURS9) {
			int at = mob.pos + ofs;
			if (Dungeon.level.passable[at] && !Dungeon.level.pit[at] && Dungeon.level.heaps.get( at ) == null
					&& (cell == -1 || Dungeon.level.trueDistance( at, mob.pos ) < Dungeon.level.trueDistance( cell, mob.pos ))) {
				cell = at;
			}
		}
		if (cell == -1) return;

		//only five lie around at once, the oldest goes
		ArrayList<SoulDrop> lying = new ArrayList<>();
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			for (Item item : heap.items) {
				if (item instanceof SoulDrop) lying.add( (SoulDrop) item );
			}
		}
		while (lying.size() >= 5) {
			SoulDrop oldest = lying.get( 0 );
			for (SoulDrop soul : lying) {
				if (soul.left < oldest.left) oldest = soul;
			}
			oldest.gone();
			lying.remove( oldest );
		}

		SoulDrop drop = new SoulDrop();
		drop.kind = mob.getClass();
		drop.champion = champion;
		Heap heap = Dungeon.level.drop( drop, cell );
		if (heap.sprite != null) heap.sprite.drop( mob.pos );
	}

	public void fadeSouls() {
		for (Heap heap : new ArrayList<>( Dungeon.level.heaps.valueList() )) {
			for (Item item : new ArrayList<>( heap.items )) {
				if (item instanceof SoulDrop && --((SoulDrop) item).left <= 0) ((SoulDrop) item).gone();
			}
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new jarRecharge();
	}

	@Override
	public void charge( Hero target, float amount ) {
		if (cursed || target.buff( MagicImmune.class ) != null || charge >= chargeCap) return;
		partialCharge += 2*amount;
		while (partialCharge >= 1 && charge < chargeCap) {
			partialCharge--;
			charge++;
		}
		updateQuickslot();
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (Dungeon.hero != null && isEquipped( Dungeon.hero )) {
			if (cursed) desc += "\n\n" + Messages.get(this, "desc_cursed");
			else        desc += "\n\n" + Messages.get(this, "desc_holds", capacity(), 40 - 2*level());
		}
		return desc;
	}

	public class jarRecharge extends ArtifactBuff {

		@Override
		public boolean act() {
			if (charge < chargeCap && !cursed && target.buff( MagicImmune.class ) == null && Regeneration.chargesOn()) {
				int before = charge;
				//full in 500 turns, levels dont speed this up
				partialCharge += 0.2f * rechargeSpeedMultiplier( target );
				while (partialCharge >= 1 && charge < chargeCap) {
					partialCharge--;
					charge++;
				}
				int need = callCost();
				if (need > 0 && need <= 100 && before < need && charge >= need) {
					GLog.p( Messages.get(SoulJar.class, "ready") );
				}
			}
			//souls on the floor only fade on real turns
			if (!Regeneration.charging) fadeSouls();
			updateQuickslot();
			spend( TICK );
			return true;
		}

		public void kill() {
			if (level() >= levelCap || exp < 0) return;
			exp++;
			//5 kills for +1, 2 more for each level after
			if (exp >= 5 + 2*level()) {
				exp = 0;
				upgrade();
				GLog.p( Messages.get(SoulJar.class, "levelup") );
			}
		}
	}

	//not an AllyBuff, champions are immune to those
	public static class SoulBound extends Buff {

		{
			revivePersists = true;
		}

		private int left = 40;
		private float partialDamage = 0f;

		@Override
		public boolean attachTo( Char target ) {
			if (!super.attachTo( target )) return false;
			target.alignment = Char.Alignment.ALLY;
			return true;
		}

		@Override
		public boolean act() {
			Mob mob = (Mob) target;
			if (--left <= 0) {
				recall( mob );
				return true;
			}

			//same rate as corruption
			partialDamage += mob.HT/100f;
			int damage = (int)partialDamage;
			partialDamage -= damage;
			if (damage > 0) mob.damage( damage, this );

			//fight what it can see, otherwise stick with the hero
			if (mob.isAlive() && mob.state != mob.HUNTING) {
				Mob prey = null;
				if (mob.fieldOfView != null && mob.fieldOfView.length == Dungeon.level.length()) {
					for (Mob other : Dungeon.level.mobs) {
						if (other.alignment == Char.Alignment.ENEMY && other.state != other.PASSIVE && other.state != other.SLEEPING
								&& other.invisible <= 0 && mob.fieldOfView[other.pos] && !other.isInvulnerable( mob.getClass() )
								&& (prey == null || Dungeon.level.distance( mob.pos, other.pos ) < Dungeon.level.distance( mob.pos, prey.pos ))) {
							prey = other;
						}
					}
				}
				if (prey != null) mob.aggro( prey );
				else              mob.follow( Dungeon.hero.pos );
			}
			spend( TICK );
			return true;
		}

		@Override
		public void fx( boolean on ) {
			if (on) target.sprite.add( CharSprite.State.DARKENED );
			else if (target.invisible == 0) target.sprite.remove( CharSprite.State.DARKENED );
		}

		@Override
		public int icon() {
			return BuffIndicator.CORRUPT;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", left);
		}

		private static final String LEFT = "left";
		private static final String PARTIAL_DAMAGE = "partial_damage";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
			bundle.put( PARTIAL_DAMAGE, partialDamage );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			left = bundle.getInt( LEFT );
			partialDamage = bundle.getFloat( PARTIAL_DAMAGE );
		}
	}

	public static class Soul implements Bundlable {

		public Class<? extends Mob> kind;
		public int champion = -1;
		public boolean call = true;

		public Soul() {
		}

		public Soul( Class<? extends Mob> kind, int champion ) {
			this.kind = kind;
			this.champion = champion;
		}

		public Mob body() {
			Mob mob = Reflection.newInstance( kind );
			if (champion >= 0) Buff.affect( mob, ChampionForm.KINDS[champion] );
			return mob;
		}

		private static final String KIND = "kind";
		private static final String CHAMPION = "champion";
		private static final String CALL = "call";

		@Override
		public void storeInBundle( Bundle bundle ) {
			bundle.put( KIND, kind );
			bundle.put( CHAMPION, champion );
			bundle.put( CALL, call );
		}

		@SuppressWarnings("unchecked")
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			kind = bundle.getClass( KIND );
			champion = bundle.getInt( CHAMPION );
			call = bundle.getBoolean( CALL );
		}
	}

	private static final String SOULS = "souls";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SOULS, souls );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		souls.clear();
		for (Bundlable soul : bundle.getCollection( SOULS )) {
			souls.add( (Soul) soul );
		}
	}
}
