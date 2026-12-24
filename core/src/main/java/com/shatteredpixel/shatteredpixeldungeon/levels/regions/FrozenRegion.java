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

package com.shatteredpixel.shatteredpixeldungeon.levels.regions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RustMite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Frostwing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.GlacierGolem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Hailcaller;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Rimebrute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.SnowLurker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Snowman;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class FrozenRegion extends Region {

	@Override
	public Class<? extends Mob> captiveKind() {
		return Rimebrute.class;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobRotation( int depth ) {
		ArrayList<Class<? extends Mob>> mobs = MobSpawner.standardMobRotation( depth );
		//same jobs as the caves' mobs
		for (int i = 0; i < mobs.size(); i++){
			Class<? extends Mob> cave = mobs.get(i);
			if (cave == Bat.class)           mobs.set(i, Frostwing.class);
			else if (cave == Brute.class)    mobs.set(i, Rimebrute.class);
			else if (cave == Spinner.class)  mobs.set(i, SnowLurker.class);
			else if (cave == DM200.class)    mobs.set(i, GlacierGolem.class);
			else if (cave == RustMite.class) mobs.set(i, Snowman.class);
			else if (Shaman.class.isAssignableFrom(cave)) mobs.set(i, Hailcaller.class);
		}
		return mobs;
	}

	@Override
	public Class<? extends Mob> rareAlt( int depth, Class<? extends Mob> cls ) {
		return null;
	}

	@Override
	public Level newLevel() {
		return new FrozenLevel();
	}

	@Override
	public Level newBossLevel() {
		return new FrozenBossLevel();
	}

	@Override
	public String loadingSplash() {
		return Assets.Splashes.FROZEN;
	}

	@Override
	public int loadingCenter() {
		return Random.Int(2) == 0 ? 160 : 662; //blue door or the ice gate
	}

	@Override
	public String introPage() {
		return Document.INTRO_FROZEN;
	}

	@Override
	public Level.Feeling feeling( Level.Feeling rolled ) {
		//a drought would leave no ice at all
		if (rolled == Level.Feeling.DROUGHT) return Level.Feeling.NONE;
		return rolled;
	}
}
