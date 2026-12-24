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

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonCorpse;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//only ever made in the pot, so its written plainly instead of in runes
public class ScrollOfFrost extends Scroll {

	@Override
	public void reset() {
		super.reset();
		image = ItemSpriteSheet.SCROLL_FROST;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void doRead() {
		detach(curUser.belongings.backpack);
		GameScene.flash( 0x80C4E4F2 );
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );

		//copied first as the damage removes some, and the reader goes last
		ArrayList<Char> targets = new ArrayList<>(Actor.chars());
		if (targets.remove(curUser)) targets.add(curUser);

		int depth = Dungeon.scalingDepth();
		for (Char ch : targets) {
			if (!ch.isAlive() || !affects(ch)) continue;

			//damage first, as it breaks ice
			ch.damage(Random.NormalIntRange(5 + depth/2, 10 + depth), this);
			if (!ch.isAlive()) {
				if (ch == curUser) {
					Badges.validateDeathFromFriendlyMagic();
					Dungeon.fail( this );
					GLog.n( Messages.get(this, "ondeath") );
				}
				continue;
			}

			//a boss which never thawed would let you rest in front of it
			if (ch.alignment == Char.Alignment.ALLY
					|| Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS)) {
				Frost.freeze(ch, 5f);
			} else {
				Frost.freezeForever(ch);
			}
			if (ch.sprite != null && Dungeon.level.heroFOV[ch.pos]) {
				ch.sprite.emitter().burst(SnowParticle.FACTORY, 8);
			}
		}

		if (curUser.isAlive()) {
			Dungeon.observe();
			readAnimation();
		}
	}

	private static boolean affects( Char ch ){
		//big things are hit once, as a whole. A dead dragon isn't living
		if (ch instanceof MobPart || ch instanceof DragonCorpse || ch instanceof DragonCorpse.Part) return false;
		//shopkeepers and the like, hidden mimics, and statues which haven't woken
		if (ch.alignment == Char.Alignment.NEUTRAL) return false;
		if (ch instanceof Statue && ((Statue) ch).state == ((Statue) ch).PASSIVE) return false;
		//a boss still asleep would lock the floor from far away
		if (ch instanceof Mob && Char.hasProp(ch, Char.Property.BOSS)
				&& ((Mob) ch).state == ((Mob) ch).SLEEPING) return false;
		//ice brings a chill immunity of its own
		return !ch.isImmune(Frost.class) && (ch.buff(Frost.class) != null || !ch.isImmune(Chill.class));
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (30 + 30);
	}

	@Override
	public int energyVal() {
		return quantity * 12;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{ScrollOfLullaby.class, PotionOfFrost.class};
			inQuantity = new int[]{1, 1};

			cost = 8;

			output = ScrollOfFrost.class;
			outQuantity = 1;
		}

	}

}
