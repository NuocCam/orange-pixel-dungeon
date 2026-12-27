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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a brass burner that slowly fills with embers. let it go and it blinds and burns whatever stands close
public class EmberCenser extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_CENSER;

		exp = 0;
		levelCap = 10;

		charge = 0;
		partialCharge = 0;
		chargeCap = 100;

		defaultAction = AC_RELEASE;
	}

	public static final String AC_RELEASE = "RELEASE";

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && !cursed && hero.buff(MagicImmune.class) == null) {
			actions.add(AC_RELEASE);
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (hero.buff(MagicImmune.class) != null) return;

		if (action.equals(AC_RELEASE)){
			if (!isEquipped(hero))          GLog.i( Messages.get(Artifact.class, "need_to_equip") );
			else if (cursed)                GLog.i( Messages.get(this, "cursed") );
			else if (charge < chargeCap)    GLog.i( Messages.get(this, "low_charge") );
			else                            release( hero );
		}
	}

	//5 by 5 up to +4, 7 by 7 from +5, 9 by 9 at +10
	public int radius(){
		return level() >= 10 ? 4 : (level() >= 5 ? 3 : 2);
	}

	public int min(){
		return 4 + level();
	}

	public int max(){
		return 8 + 2*level();
	}

	private void release( Hero hero ){
		ArrayList<Char> blinded = new ArrayList<>();
		PathFinder.buildDistanceMap(hero.pos, BArray.not(Dungeon.level.solid, null), radius());
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (PathFinder.distance[cell] == Integer.MAX_VALUE) continue;

			if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.SMOKE), 4);
			Char ch = MobPart.body(Actor.findChar(cell));
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && !blinded.contains(ch)) blinded.add(ch);
		}

		for (Char ch : blinded){
			//embers go straight through armor
			ch.damage(Random.NormalIntRange(min(), max()), this);
			//4 turns, up to 9 at +10
			if (ch.isAlive()) Buff.prolong(ch, Blindness.class, Char.hasProp(ch, Char.Property.BOSS) ? 2f : 4 + level()/2);
		}

		charge = 0;
		partialCharge = 0;
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		hero.sprite.operate(hero.pos);
		Talent.onArtifactUsed(hero);

		//grows with use, like the cloak grows from time spent unseen
		exp += blinded.size();
		while (exp >= level() + 2 && level() < levelCap){
			exp -= level() + 2;
			upgrade();
			GLog.p( Messages.get(this, "levelup") );
		}

		updateQuickslot();
		hero.spendAndNext(1f);
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Smouldering();
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed || target.buff(MagicImmune.class) != null) return;
		if (charge < chargeCap){
			partialCharge += 0.5f * amount;
			while (partialCharge >= 1f){
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap) {
				charge = chargeCap;
				partialCharge = 0;
				GLog.p( Messages.get(EmberCenser.class, "full_charge") );
			}
			updateQuickslot();
		}
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (isEquipped( Dungeon.hero )){
			if (cursed) desc += "\n\n" + Messages.get(this, "desc_cursed");
			else        desc += "\n\n" + Messages.get(this, "desc_worn", 2*radius()+1, min(), max());
		}
		return desc;
	}

	public class Smouldering extends ArtifactBuff {

		@Override
		public boolean act() {
			spend( TICK );

			//no filling while cursed or in a boss fight
			if (charge < chargeCap
					&& !cursed
					&& target.buff(MagicImmune.class) == null
					&& Regeneration.chargesOn()) {
				//fills in 100 turns at +0, down to 50 at +10
				float chargeGain = 1f + 0.1f * level();
				chargeGain *= rechargeSpeedMultiplier(target);
				partialCharge += chargeGain;

				while (partialCharge >= 1){
					partialCharge--;
					charge++;
					if (charge >= chargeCap) {
						partialCharge = 0;
						GLog.p(Messages.get(EmberCenser.class, "full_charge"));
					}
					updateQuickslot();
				}
			}
			return true;
		}
	}
}
