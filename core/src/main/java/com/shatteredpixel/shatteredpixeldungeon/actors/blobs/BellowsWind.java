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
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//a bellows gallery's draught. Gas drifts with it and piles up at the far wall,
// and thrown weapons fly harder with it than against it
public class BellowsWind extends Blob {

	public static final float WITH = 1.25f, AGAINST = 0.75f;

	{
		alwaysVisible = true;
	}

	private int dx, dy;

	public void blowing( int dx, int dy ){
		this.dx = dx;
		this.dy = dy;
	}

	@SuppressWarnings("unchecked")
	private static final Class<? extends Blob>[] GASES = new Class[]{ ToxicGas.class, ConfusionGas.class,
			ParalyticGas.class, CorrosiveGas.class, StenchGas.class, SmokeScreen.class };

	@Override
	protected void evolve() {
		Level l = Dungeon.level;
		int w = l.width();
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				int cell = i + j*w;
				off[cell] = cur[cell];
				volume += off[cell];
			}
		}

		//half of the gas on each tile moves one tile downwind, working back from the far end
		// so nothing moves twice in a turn
		for (Class<? extends Blob> type : GASES){
			Blob gas = l.blobs.get( type );
			if (gas == null || gas.volume <= 0) continue;
			int fromI = dx > 0 ? area.right - 1 : area.left, toI = dx > 0 ? area.left - 1 : area.right, stepI = dx > 0 ? -1 : 1;
			int fromJ = dy > 0 ? area.bottom - 1 : area.top, toJ = dy > 0 ? area.top - 1 : area.bottom, stepJ = dy > 0 ? -1 : 1;
			for (int i = fromI; i != toI; i += stepI){
				for (int j = fromJ; j != toJ; j += stepJ){
					int cell = i + j*w;
					int next = cell + dx + dy*w;
					if (cur[cell] <= 0 || gas.cur[cell] <= 1) continue;
					if (next < 0 || next >= l.length() || cur[next] <= 0 || l.solid[next]) continue;
					int moved = gas.cur[cell] / 2;
					gas.cur[cell] -= moved;
					gas.cur[next] += moved;
					gas.area.union( next % w, next / w );
				}
			}
		}
	}

	//how a thrown weapon from one tile to another fares in the draught
	public static float thrownFactor( int from, int to ){
		Level l = Dungeon.level;
		if (l == null) return 1f;
		BellowsWind wind = (BellowsWind) l.blobs.get( BellowsWind.class );
		if (wind == null || wind.volume <= 0 || wind.cur[from] <= 0 || wind.cur[to] <= 0) return 1f;
		int w = l.width();
		int along = (to % w - from % w) * wind.dx + (to / w - from / w) * wind.dy;
		return along > 0 ? WITH : along < 0 ? AGAINST : 1f;
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		//emits for every tile at once, so most are skipped to spread them out
		emitter.pour( streaks, 0.15f );
	}

	private final Emitter.Factory streaks = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			if (Random.Int( 10 ) == 0){
				((Streak) emitter.recycle( Streak.class )).reset( x, y, dx, dy );
			}
		}
	};

	public static class Streak extends PixelParticle {

		public Streak() {
			super();
			color( 0xE4EEF6 );
			lifespan = 0.6f;
		}

		public void reset( float x, float y, int dx, int dy ){
			revive();
			this.x = x;
			this.y = y;
			speed.set( dx, dy ).scale( Random.Float( 30, 45 ) );
			scale.set( dx != 0 ? 4 : 1, dx != 0 ? 1 : 4 );
			left = lifespan;
			am = 0;
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = 0.7f * Math.min( p, 1 - p );
		}
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}

	private static final String DX = "dx", DY = "dy";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DX, dx );
		bundle.put( DY, dy );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		dx = bundle.getInt( DX );
		dy = bundle.getInt( DY );
	}
}
