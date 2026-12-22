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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PathFinder;

//the frost dragon's wall, built like the cleric's wall of light: it blocks the way, not the view
public class IceWall extends Blob {

	{
		alwaysVisible = true;
	}

	@Override
	protected void evolve() {

		int cell;

		Level l = Dungeon.level;
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				cell = i + j*l.width();
				off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;

				//a boss smashes through it in one blow
				if (off[cell] > 0 && bossNextTo( cell )){
					off[cell] = 0;
					shatter( cell );
				}

				volume += off[cell];

				if (off[cell] == 0 && cur[cell] > 0){
					cellsToFlagUpdate.add(cell);
				}
			}
		}
	}

	private static boolean bossNextTo( int cell ){
		for (int ofs : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar( cell + ofs );
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && Char.hasProp( ch, Char.Property.BOSS )){
				return true;
			}
		}
		return false;
	}

	private static void shatter( int cell ){
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.get( cell ).burst( SnowParticle.FACTORY, 8 );
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}
	}

	@Override
	public void seed(Level level, int cell, int amount) {
		super.seed(level, cell, amount);
		LockRunes.chill(cell);
		level.chill(cell);
		level.updateCellFlags(cell);
	}

	@Override
	public void clear(int cell) {
		super.clear(cell);
		if (cur == null) return;
		Dungeon.level.updateCellFlags(cell);
	}

	@Override
	public void fullyClear() {
		super.fullyClear();
		Dungeon.level.buildFlagMaps();
	}

	@Override
	public void onBuildFlagMaps(Level l) {
		if (volume > 0){
			for (int i=0; i < l.length(); i++) {
				onUpdateCellFlags(l, i);
			}
		}
	}

	@Override
	public void onUpdateCellFlags(Level l, int cell) {
		if (volume > 0 && cur[cell] > 0) {
			l.solid[cell] = true;
			l.passable[cell] = false;
			l.avoid[cell] = false;
		}
	}

	@Override
	public void use(BlobEmitter emitter) {
		super.use( emitter );
		emitter.pour( ICE, 0.02f );
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	//the wall of light's sparkles, in pale blue
	private static final Emitter.Factory ICE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			MagicMissile.WhiteParticle p = (MagicMissile.WhiteParticle)emitter.recycle( MagicMissile.WhiteParticle.class );
			p.resetWall( x, y );
			p.hardlight( 0.55f, 0.85f, 1f );
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};
}
