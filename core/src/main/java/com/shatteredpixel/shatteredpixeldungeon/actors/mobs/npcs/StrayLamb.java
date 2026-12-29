/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.EventLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.WoolgateLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SheepSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class StrayLamb extends NPC {

	{
		spriteClass = SheepSprite.class;
	}

	//which pen it lives in, and the tile the bell puts it back on
	public int pen;
	public int home;

	@Override
	public int defenseSkill(Char enemy) {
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
	public boolean interact(Char c) {
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;
		int step = pos - c.pos;
		int to = pos + step;

		//only straight on, onto plain floor, and never onto the bell
		boolean straight = step == 1 || step == -1 || step == level.width() || step == -level.width();
		int tile = level.map[to];
		if (!straight || Actor.findChar(to) != null || !level.passable[to]
				|| (tile != Terrain.EMPTY && tile != Terrain.PEDESTAL && tile != Terrain.ENTRANCE)) {
			sprite.showStatus( CharSprite.NEUTRAL, Messages.get(this, Random.Int(30) == 0 ? "stuck_rare" : "stuck") );
			hero.spendAndNext(1f);
			return true;
		}

		int from = pos;
		int heroFrom = hero.pos;
		move(to);
		sprite.move(from, to);
		hero.move(from);
		hero.sprite.move(heroFrom, from);
		Sample.INSTANCE.play(Assets.Sounds.SHEEP, 0.7f, Random.Float(1.1f, 1.3f));
		hero.spendAndNext(1f);

		if (level instanceof WoolgateLevel) ((WoolgateLevel) level).check();
		else if (level instanceof EventLevel) ((EventLevel) level).event.pushed();
		return true;
	}

	private static final String PEN		= "pen";
	private static final String HOME	= "home";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PEN, pen);
		bundle.put(HOME, home);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		pen = bundle.getInt(PEN);
		home = bundle.getInt(HOME);
	}
}
