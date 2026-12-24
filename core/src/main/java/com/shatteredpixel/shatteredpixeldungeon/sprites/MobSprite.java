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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Hailcaller;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Remains;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.noosa.tweeners.ScaleTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class MobSprite extends CharSprite {

	private static final float FADE_TIME	= 3f;
	private static final float FALL_TIME	= 1f;
	
	private boolean wasHidden = false;

	@Override
	public void update() {
		sleeping = ch != null && ch.isAlive() && ((Mob)ch).state == ((Mob)ch).SLEEPING;
		if (ch != null){
			boolean hidden = ch.isAlive() && ((Mob)ch).hidden();
			if (hidden){
				visible = false;
			} else if (wasHidden){
				visible = Dungeon.level.heroFOV[ch.pos];
			}
			wasHidden = hidden;
		}
		super.update();
	}
	
	@Override
	public void onComplete( Animation anim ) {
		
		super.onComplete( anim );
		
		if (anim == die && parent != null) {
			parent.add( new AlphaTweener( this, 0, FADE_TIME ) {
				@Override
				protected void onComplete() {
					MobSprite.this.killAndErase();
				}
			} );
		}
	}
	
	//swaps the sprite for a death that fits what killed it, the usual animation still plays out of sight
	public void dieFrom( Char ch, Object cause ) {
		if (!visible || cause == null
				|| Char.hasProp( ch, Char.Property.BOSS ) || Char.hasProp( ch, Char.Property.MINIBOSS ) || Char.hasProp( ch, Char.Property.IMMOVABLE )
				|| ch instanceof BabyDragon //its body is already lying there
				|| (!ch.flying && Dungeon.level.map[ch.pos] == Terrain.CHASM)) {
			return;
		}

		int type = -1;
		if (ch.iced || cause instanceof Frost || cause instanceof Chill || cause instanceof WandOfFrost
				|| cause instanceof Hailcaller.Hail)                                    type = Remains.ICE;
		else if (cause instanceof Burning || cause instanceof WandOfFireblast
				|| cause instanceof Blazing)                                            type = Remains.ASH;
		else if (cause instanceof Poison || cause instanceof ToxicGas
				|| cause instanceof Corrosion)                                          type = Remains.POISON;
		else if (cause instanceof Ooze)                                                 type = Remains.OOZE;
		else if (cause instanceof Electricity || cause instanceof WandOfLightning
				|| cause instanceof Shocking || cause instanceof DM100.LightningBolt)   type = Remains.SHOCK;

		if (type != -1) {
			Remains remains = new Remains( this, type );
			visible = false;
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					if (parent != null) parent.add( remains );
				}
			} );
		} else if (cause != ch && cause instanceof Char && ((Char) cause).sprite != null && motion == null) {
			//knocked back a little by the blow
			PointF push = new PointF().polar( PointF.angle( ((Char) cause).sprite.center(), center() ), 5 );
			PointF to = new PointF( Math.round( x + push.x ), Math.round( y + push.y ) );
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					if (parent != null) parent.add( new PosTweener( MobSprite.this, to, 0.12f ) );
				}
			} );
		}
	}

	public void fall() {
		
		origin.set( width / 2, height - DungeonTilemap.SIZE / 2 );
		angularSpeed = Random.Int( 2 ) == 0 ? -720 : 720;
		am = 1;

		hideEmo();

		if (health != null){
			health.killAndErase();
		}
		
		if (parent != null) parent.add( new ScaleTweener( this, new PointF( 0, 0 ), FALL_TIME ) {
			@Override
			protected void onComplete() {
				MobSprite.this.killAndErase();
				parent.erase( this );
			}
			@Override
			protected void updateValues( float progress ) {
				super.updateValues( progress );
				y += 12 * Game.elapsed;
				am = 1 - progress;
			}
		} );
	}
}
