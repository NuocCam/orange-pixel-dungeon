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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

//what a broken dragon oath costs for the rest of the run, see Hero.updateHT
public class OathBroken extends Buff implements Hero.Doom {

	{
		type = buffType.NEGATIVE;
		revivePersists = true;
	}

	//only the first break counts. why is the key of the message, egg_broke, dragon_died, egg_stone or left_without
	public static void breakOath( String why ) {
		Hero hero = Dungeon.hero;
		if (!Dungeon.dragonOath || hero == null || hero.buff(OathBroken.class) != null) return;
		OathBroken broken = Buff.affect( hero, OathBroken.class );
		hero.updateHT( false );
		GLog.n( Messages.get(OathBroken.class, why) );

		//sworn as a challenge, the hero goes with their dragon. An ankh can still bring them back
		boolean dragonGone = why.equals( "egg_broke" ) || why.equals( "dragon_died" );
		if (dragonGone && Dungeon.isChallenged( Challenges.DRAGON_OATH ) && hero.isAlive()) {
			hero.die( broken );
		}
	}

	@Override
	public void onDeath() {
		Dungeon.fail( this );
		GLog.n( Messages.get(this, "ondeath") );
	}

	@Override
	public int icon() {
		return BuffIndicator.HEART;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight(0.6f, 0.1f, 0.1f);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc");
	}

}
