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

package com.shatteredpixel.shatteredpixeldungeon.items.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.Candlelight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//never used up, but needs a rest after burning
public class GravelightMatch extends Item {

	public static final String AC_STRIKE = "STRIKE";

	{
		image = ItemSpriteSheet.GRAVE_MATCH;

		defaultAction = AC_STRIKE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_STRIKE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_STRIKE )) {
			if (Dungeon.level.candles() == null) {
				GLog.w( Messages.get(this, "no_candles") );
			} else if (!Dungeon.level.candles().matchGlows()) {
				GLog.i( Messages.get(this, "boss_room") );
			} else if (hero.buff(MatchFlame.class) != null) {
				GLog.w( Messages.get(this, "burning") );
			} else if (hero.buff(MatchCooldown.class) != null) {
				GLog.w( Messages.get(this, "cooling") );
			} else {
				hero.spend( 1f );
				hero.busy();
				hero.sprite.operate( hero.pos );

				Buff.affect(hero, MatchFlame.class).start();
				Catalog.countUse(getClass());

				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				hero.sprite.centerEmitter().start( FlameParticle.FACTORY, 0.2f, 3 );

				Dungeon.observe();
			}
		}
	}

	public static boolean canLight( Hero hero ){
		Candlelight candles = Dungeon.level.candles();
		//where it can't glow, it needn't be burning either
		return candles != null && (hero.buff(MatchFlame.class) != null
				|| (!candles.matchGlows() && hero.belongings.getItem(GravelightMatch.class) != null));
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (hero.belongings.getItem(GravelightMatch.class) != null) {
			//a spare left upstairs, it just vanishes
			GameScene.pickUp( this, pos );
			hero.spendAndNext( pickupDelay() );
			return true;
		}
		return super.doPickUp( hero, pos );
	}

	//it can be dropped or sold, just don't expect another before the boss
	@Override
	public int value() {
		return 100 * quantity;
	}

	@Override
	public boolean keptThroughLostInventory() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public static class MatchFlame extends Buff {

		public static final float DURATION = 10;

		{
			type = buffType.POSITIVE;
		}

		private float left = DURATION;

		public void start(){
			left = DURATION;
			spend(TICK);
		}

		@Override
		public boolean act() {
			//not a FlavourBuff, it goes out on floors with no candles
			left -= TICK;
			if (left <= 0 || Dungeon.level.candles() == null){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public void detach() {
			Char ch = target;
			super.detach();
			if (ch.isAlive()){
				Buff.affect(ch, MatchCooldown.class, MatchCooldown.DURATION);
				//after super, dark floors check for the buff
				Dungeon.observe();
			}
		}

		@Override
		public int icon() {
			return BuffIndicator.LIGHT;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.6f, 1f, 0.7f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - left) / DURATION);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString((int)left);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns(left));
		}

		@Override
		public void fx(boolean on) {
			if (on) target.sprite.add(CharSprite.State.ILLUMINATED);
			//a torch may still be going
			else if (target.buff(Light.class) == null) target.sprite.remove(CharSprite.State.ILLUMINATED);
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LEFT, left);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			left = bundle.getFloat(LEFT);
		}
	}

	public static class MatchCooldown extends FlavourBuff {

		public static final float DURATION = 30;

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.3f, 0.5f, 0.35f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}
}
