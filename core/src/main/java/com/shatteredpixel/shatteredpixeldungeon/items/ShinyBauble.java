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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ElderShadowDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class ShinyBauble extends Item {

	{
		image = ItemSpriteSheet.SHINY_BAUBLE;
		stackable = true;
		defaultAction = AC_THROW;
	}

	//the dark covers everything behind its front, so anything thrown in there reaches it
	@Override
	protected void onThrow( int cell ) {
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof ElderShadowDragon && cell % Dungeon.level.width() <= ((ElderShadowDragon) mob).front()) {
				((ElderShadowDragon) mob).stun( 3 );
				hit( (ElderShadowDragon) mob );
				if (Dungeon.level.heroFOV[cell]) {
					CellEmitter.get( cell ).burst( Speck.factory( Speck.LIGHT ), 10 );
					Sample.INSTANCE.play( Assets.Sounds.TRAP );
				}
				GLog.p( Messages.get( this, "hit" ) );
				return;
			}
		}
		GLog.i( Messages.get( this, "lost" ) );
	}

	//what it does on top of the stun
	protected void hit( ElderShadowDragon dragon ) {
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 0;
	}
}
