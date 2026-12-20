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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PactShadeSprite;
import com.watabou.utils.Random;

//bought at a shadow slab. It has the numbers of the floor's own enemies, and stays behind when you leave
public class PactShade extends DirectableAlly {

	{
		spriteClass = PactShadeSprite.class;
		flying = true;

		int d = Dungeon.depth;
		HP = HT = 10 + 5*d;
		defenseSkill = 4 + d;
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + Dungeon.depth;
	}

	@Override
	public int damageRoll() {
		int d = Dungeon.depth;
		return Random.NormalIntRange( 1 + d/2, 4 + d );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, Dungeon.depth/2 );
	}

	//called as the hero takes the stairs, the pact was for this floor only
	public void fade(){
		if (sprite != null){
			CellEmitter.get( pos ).burst( ShadowParticle.UP, 6 );
		}
		destroy();
		if (sprite != null) sprite.killAndErase();
	}
}
