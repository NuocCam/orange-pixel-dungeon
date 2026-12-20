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
package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Mercenary;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import java.util.Comparator;
import java.util.Collections;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SoulJar;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonCorpse;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonPart;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndAllies;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDragon;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//a row of small portraits, for when you have more than one ally
public class AllyBar extends Component {

	private static final int SIZE = 22;
	private static final int HEIGHT = 26;
	private static final int MAX = 4;

	//the egg you carry, then the dragon, then everyone else worth a portrait
	public static ArrayList<Object> find() {
		ArrayList<Object> found = new ArrayList<>();
		//copies, since the game thread changes these while we draw
		for (Item item : Dungeon.hero.belongings.backpack.items.toArray( new Item[0] )) {
			if (item instanceof DragonEgg) {
				found.add( item );
			} else if (item instanceof DragonWhistle && ((DragonWhistle) item).away != null) {
				found.add( ((DragonWhistle) item).away );
			}
		}
		ArrayList<Object> rest = new ArrayList<>();
		boolean souls = false;
		ArrayList<Mob> mobs = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch instanceof Mob) mobs.add( (Mob) ch );
		}
		//oldest first, or the portraits would swap places
		Collections.sort( mobs, new Comparator<Mob>() {
			@Override
			public int compare( Mob a, Mob b ) {
				return a.id() - b.id();
			}
		} );
		for (Mob mob : mobs) {
			if (mob instanceof BabyDragon) found.add( mob );
			else if (real( mob ))          rest.add( mob );
			//everyone from the jar shares one portrait
			else if (!souls && mob.buff( SoulJar.SoulBound.class ) != null) {
				rest.add( mob );
				souls = true;
			}
		}
		found.addAll( rest );
		return found;
	}

	//images, wards and the like come and go too often for a portrait of their own
	private static boolean real( Mob mob ) {
		return mob instanceof DriedRose.GhostHero
				|| mob instanceof Mercenary
				|| mob instanceof SpiritHawk.HawkAlly
				|| mob instanceof ShadowClone.ShadowAlly
				|| mob instanceof WandOfLivingEarth.EarthGuardian
				|| mob instanceof PowerOfMany.LightAlly;
	}

	public static int extras() {
		int n = 0;
		for (Char ch : Actor.chars()) {
			if (!(ch instanceof Mob)) continue;
			Mob mob = (Mob) ch;
			if (mob.alignment == Char.Alignment.ALLY && !real( mob ) && mob.buff( SoulJar.SoulBound.class ) == null
					&& !(mob instanceof BabyDragon) && !(mob instanceof DragonPart)
					&& !(mob instanceof DragonCorpse) && !(mob instanceof DragonCorpse.Part)) {
				n++;
			}
		}
		return n;
	}

	private ArrayList<Object> shown = new ArrayList<>();
	private ArrayList<Slot> slots = new ArrayList<>();

	public AllyBar() {
		super();
		visible = active = false;
	}

	//null hides it. true if it appeared, went away or changed width
	public boolean show( ArrayList<Object> allies ) {
		if (allies == null) {
			if (!visible) return false;
			visible = active = false;
			shown.clear();
			return true;
		}
		int more = extras() + Math.max( 0, allies.size() - MAX );
		int count = Math.min( MAX, allies.size() ) + (more > 0 ? 1 : 0);
		boolean changed = !visible || count != slots.size();
		visible = active = true;
		if (changed || !allies.equals( shown )) {
			for (Slot slot : slots) {
				remove( slot );
				slot.destroy();
			}
			slots.clear();
			shown = allies;
			for (int i = 0; i < count; i++) {
				Slot slot = new Slot( i < Math.min( MAX, allies.size() ) ? allies.get( i ) : null );
				slots.add( slot );
				add( slot );
			}
			layout();
		}
		if (more > 0) slots.get( count-1 ).more( more );
		return changed;
	}

	@Override
	protected void layout() {
		float left = x;
		for (Slot slot : slots) {
			slot.setRect( left, y, SIZE, HEIGHT );
			left += SIZE + 1;
		}
		width = Math.max( 0, left - x - 1 );
		height = HEIGHT;
	}

	private static class Slot extends Button {

		private Object ally;
		private NinePatch frame;
		private Image face;
		private ColorBlock empty;
		private ColorBlock health;
		private BitmapText text;
		private int lastHp = -1;
		private float flash = 0;

		Slot( Object ally ) {
			super();
			this.ally = ally;

			if (ally instanceof DragonEgg) {
				face = new ItemSprite( ((DragonEgg) ally).image() );
			} else if (ally instanceof AdultDragon) {
				//the grown one is too big, so just its head
				AdultDragon dragon = (AdultDragon) ally;
				face = new Image( BabyDragon.sheetFor( dragon.kind, dragon.subclass ), 19, 0, 15, 16 );
			} else if (ally instanceof Mob) {
				face = ((Mob) ally).sprite();
			}
			if (face != null) {
				face.scale.set( Math.min( 1f, 16f / Math.max( face.width, face.height ) ) );
				add( face );
			}
			empty.visible = health.visible = ally != null;
			text.visible = ally == null;
		}

		@Override
		protected void createChildren() {
			super.createChildren();
			frame = Chrome.get( Chrome.Type.TOAST_TR );
			add( frame );
			empty = new ColorBlock( 1, 1, 0xFF4A1414 );
			add( empty );
			health = new ColorBlock( 1, 1, 0xFFCC2222 );
			add( health );
			text = new BitmapText( PixelScene.pixelFont );
			add( text );
		}

		void more( int n ) {
			text.text( "+" + n );
			text.measure();
			layout();
		}

		@Override
		protected void layout() {
			super.layout();
			frame.x = x;
			frame.y = y;
			frame.size( width, height );
			if (face != null) {
				face.x = x + (width - face.width()) / 2f;
				face.y = y + 2 + (18 - face.height()) / 2f;
				PixelScene.align( face );
			}
			empty.x = health.x = x + 2;
			empty.y = health.y = y + height - 5;
			empty.size( width - 4, 3 );
			text.x = x + (width - text.width()) / 2f;
			text.y = y + (height - text.baseLine()) / 2f;
			PixelScene.align( text );
		}

		@Override
		public void update() {
			super.update();
			if (ally == null) return;
			int hp, max;
			if (ally instanceof DragonEgg) {
				hp = ((DragonEgg) ally).hp();
				max = ((DragonEgg) ally).maxHp();
			} else {
				hp = ((Mob) ally).HP;
				max = ((Mob) ally).HT;
			}
			health.size( (width - 4) * Math.max( 0, hp ) / Math.max( 1f, max ), 3 );

			//red for a moment whenever it gets hurt
			if (hp < lastHp) flash = 0.6f;
			lastHp = hp;
			if (flash > 0) {
				flash -= Game.elapsed;
				frame.hardlight( 1f, 0.35f, 0.35f );
			} else {
				frame.resetColor();
			}
			if (face != null) face.alpha( resting() ? 0.5f : 1f );

			if (ally instanceof Mob && ((Mob) ally).buff( SoulJar.SoulBound.class ) != null) {
				int souls = 0;
				for (Char ch : Actor.chars()) {
					if (ch.buff( SoulJar.SoulBound.class ) != null) souls++;
				}
				text.visible = souls > 1;
				text.text( "x" + souls );
				text.measure();
				text.x = x + width - text.width() - 2;
				text.y = y + 2;
			}
		}

		private boolean resting() {
			return ally instanceof AdultDragon && !Dungeon.level.mobs.contains( ally );
		}

		@Override
		protected void onPointerDown() {
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onClick() {
			if (ally instanceof DragonEgg) {
				GameScene.show( new WndUseItem( null, (DragonEgg) ally ) );
			} else if (resting()) {
				GameScene.show( new WndUseItem( null, Dungeon.hero.belongings.getItem( DragonWhistle.class ) ) );
			} else if (ally instanceof BabyDragon && Dungeon.hero.belongings.getItem( DragonWhistle.class ) != null) {
				GameScene.show( new WndDragon( (BabyDragon) ally, WndDragon.INFO ) );
			} else if (ally instanceof Mob) {
				GameScene.show( new WndInfoMob( (Mob) ally ) );
			} else if (ally == null) {
				GameScene.show( new WndAllies() );
			}
		}

		@Override
		protected boolean onLongClick() {
			if (ally instanceof Mob && !resting() && ((Mob) ally).sprite != null) {
				Camera.main.panTo( ((Mob) ally).sprite.center(), 5f );
				return true;
			}
			return false;
		}

		@Override
		protected String hoverText() {
			if (ally instanceof DragonEgg) return Messages.titleCase( ((DragonEgg) ally).name() );
			if (ally instanceof Mob)       return Messages.titleCase( ((Mob) ally).name() );
			return Messages.get( AllyBar.class, "all_allies" );
		}
	}
}
