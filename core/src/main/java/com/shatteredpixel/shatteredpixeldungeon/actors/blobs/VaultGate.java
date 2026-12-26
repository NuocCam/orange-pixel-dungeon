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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

//a golden gate over the mouth of an orange vault. It holds until its room's puzzle opens it,
// and like the cleric's wall you can see straight through it
public class VaultGate extends Blob {

	{
		alwaysVisible = true;
	}

	@Override
	protected void evolve() {
		//it doesn't fade, it waits
		Level l = Dungeon.level;
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				int cell = i + j*l.width();
				off[cell] = cur[cell];
				volume += off[cell];
			}
		}
	}

	public static void open( Level level ){
		VaultGate gate = (VaultGate) level.blobs.get( VaultGate.class );
		if (gate == null || gate.volume <= 0) return;
		for (int cell = 0; cell < level.length(); cell++){
			if (gate.cur[cell] > 0){
				RoomDecor decor = RoomDecor.at( level, cell );
				if (decor != null) decor.open();
				if (level.heroFOV[cell]) CellEmitter.get( cell ).burst( Speck.factory( Speck.LIGHT ), 4 );
			}
		}
		gate.fullyClear();
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
	}

	@Override
	public void seed( Level level, int cell, int amount ) {
		super.seed( level, cell, amount );
		level.updateCellFlags( cell );
	}

	@Override
	public void fullyClear() {
		super.fullyClear();
		Dungeon.level.buildFlagMaps();
	}

	@Override
	public void onBuildFlagMaps( Level l ) {
		if (volume > 0){
			for (int i = 0; i < l.length(); i++) onUpdateCellFlags( l, i );
		}
	}

	@Override
	public void onUpdateCellFlags( Level l, int cell ) {
		if (volume > 0 && cur[cell] > 0) {
			l.solid[cell] = true;
			l.passable[cell] = false;
			l.avoid[cell] = false;
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		//fewer sparkles over the gate's picture, so it can be seen
		emitter.pour( GLOW, RoomDecor.has( Dungeon.level, RoomDecor.GATE, RoomDecor.GATE+3 ) ? 0.25f : 0.03f );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}

	private static final Emitter.Factory GLOW = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			MagicMissile.WhiteParticle p = (MagicMissile.WhiteParticle)emitter.recycle( MagicMissile.WhiteParticle.class );
			p.resetWall( x, y );
			p.hardlight( 1f, 0.8f, 0.35f );
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};
}
