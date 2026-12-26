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
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//the two plates of a counterweight vault. Anything with weight holds one down: someone standing
// on it, or something dropped there. With both down at once the gate opens for good
public class Counterweight extends Blob {

	{
		alwaysVisible = true;
	}

	@Override
	protected void evolve() {
		Level l = Dungeon.level;
		int plates = 0, pressed = 0;
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				int cell = i + j*l.width();
				off[cell] = cur[cell];
				volume += off[cell];
				if (cur[cell] > 0){
					plates++;
					boolean down = Actor.findChar( cell ) != null || l.heaps.get( cell ) != null;
					if (down) pressed++;
					RoomDecor plate = RoomDecor.at( l, cell );
					if (plate != null) plate.set( down ? RoomDecor.PLATE_DOWN : RoomDecor.PLATE );
				}
			}
		}
		if (plates > 0 && pressed == plates){
			VaultGate.open( l );
			if (l.heroFOV[Dungeon.hero.pos]) GLog.p( Messages.get( this, "open" ) );
			//both plates sink and stay down
			for (int cell = 0; cell < l.length(); cell++){
				if (off[cell] > 0) off[cell] = 0;
			}
			volume = 0;
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		//the plate's picture says enough, old floors have none
		if (!RoomDecor.has( Dungeon.level, RoomDecor.PLATE, RoomDecor.PLATE_DOWN )){
			emitter.pour( Speck.factory( Speck.DUST ), 0.6f );
		}
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}
}
