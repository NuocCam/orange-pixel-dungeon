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
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PathFinder;

//the runes of an elemental lock. Each wakes to its own element on it or right beside it,
// and the vault's gate opens once every one is awake
public class LockRunes extends Blob {

	//the value on a cell says which rune it is, woken ones sit 10 higher
	public static final int EMBER = 1, RIME = 2, BLOOM = 3, TIDE = 4;
	private static final int WOKEN = 10;

	{
		alwaysVisible = true;
	}

	@Override
	protected void evolve() {
		Level l = Dungeon.level;
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				int cell = i + j*l.width();
				off[cell] = cur[cell];
				volume += off[cell];
				//a plant or water that turned up some other way still counts
				if (cur[cell] == BLOOM && near( l, cell, true )) wake( l, cell );
				if (cur[cell] == TIDE && near( l, cell, false )) wake( l, cell );
			}
		}
	}

	private static boolean near( Level l, int cell, boolean plant ){
		for (int n : PathFinder.NEIGHBOURS9){
			int c = cell + n;
			if (plant && l.plants.get( c ) != null) return true;
			if (!plant && l.map[c] == Terrain.WATER) return true;
		}
		return false;
	}

	public static void heat( int pos )  { touched( pos, EMBER ); }
	public static void chill( int pos ) { touched( pos, RIME ); }
	public static void wet( int pos )   { touched( pos, TIDE ); }
	public static void grow( int pos )  { touched( pos, BLOOM ); }

	private static void touched( int pos, int element ){
		Level l = Dungeon.level;
		if (l == null) return;
		LockRunes runes = (LockRunes) l.blobs.get( LockRunes.class );
		if (runes == null || runes.volume <= 0) return;
		for (int n : PathFinder.NEIGHBOURS9){
			int c = pos + n;
			if (c >= 0 && c < l.length() && runes.cur[c] == element){
				runes.wake( l, c );
			}
		}
	}

	private void wake( Level l, int cell ){
		cur[cell] += WOKEN;
		if (off != null) off[cell] = cur[cell];
		RoomDecor rune = RoomDecor.at( l, cell );
		if (rune != null) rune.set( RoomDecor.RUNE_LIT + cur[cell] - WOKEN - 1 );
		if (l.heroFOV[cell]){
			CellEmitter.get( cell ).burst( Speck.factory( Speck.LIGHT ), 6 );
			Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.6f );
		}
		for (int c = 0; c < l.length(); c++){
			if (cur[c] > 0 && cur[c] < WOKEN) return;
		}
		VaultGate.open( l );
		GLog.p( Messages.get( this, "open" ) );
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( GLOW, RoomDecor.has( Dungeon.level, RoomDecor.RUNE, RoomDecor.RUNE_LIT+3 ) ? 0.25f : 0.1f );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}

	private static final int[] COLOURS = { 0, 0xFF7A2E, 0x9EE6FF, 0x7CE05A, 0x3A8CFF };

	private final Emitter.Factory GLOW = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			int cell = (int)(x / DungeonTilemap.SIZE) + (int)(y / DungeonTilemap.SIZE) * Dungeon.level.width();
			int v = cur == null || cell < 0 || cell >= cur.length ? 0 : cur[cell];
			if (v <= 0) return;
			boolean woken = v > WOKEN;
			int c = COLOURS[woken ? v - WOKEN : v];
			MagicMissile.WhiteParticle p = (MagicMissile.WhiteParticle)emitter.recycle( MagicMissile.WhiteParticle.class );
			p.resetWall( x, y );
			p.hardlight( ((c >> 16) & 255)/255f, ((c >> 8) & 255)/255f, (c & 255)/255f );
			if (!woken) p.am = 0.5f;
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};
}
