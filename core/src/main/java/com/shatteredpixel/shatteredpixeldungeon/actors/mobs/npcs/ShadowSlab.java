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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShadowSlabSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

//leave gold on it and a shade fights for you until you leave the floor
public class ShadowSlab extends NPC {

	{
		spriteClass = ShadowSlabSprite.class;
		properties.add( Property.IMMOVABLE );
	}

	private boolean spent = false;

	public boolean spent(){
		return spent;
	}

	public static int price(){
		return 100 + 20*Dungeon.depth;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		if (spent){
			GLog.i( Messages.get( this, "spent" ) );
			return true;
		}
		final int price = price();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
						Messages.get( ShadowSlab.class, "intro", price ),
						Messages.get( ShadowSlab.class, "pay", price ),
						Messages.get( ShadowSlab.class, "leave" ) ){
					@Override
					protected boolean enabled( int index ) {
						return index != 0 || Dungeon.gold >= price;
					}

					@Override
					protected void onSelect( int index ) {
						if (index == 0) summon( price );
					}
				} );
			}
		} );
		return true;
	}

	private void summon( int price ){
		int spot = -1;
		for (int n : PathFinder.NEIGHBOURS8){
			int cell = pos + n;
			if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null){
				spot = cell;
				break;
			}
		}
		if (spot == -1){
			GLog.w( Messages.get( this, "no_room" ) );
			return;
		}
		Dungeon.gold -= price;
		Item.updateQuickslot();
		spent = true;
		((ShadowSlabSprite) sprite).spend();

		PactShade shade = new PactShade();
		shade.pos = spot;
		GameScene.add( shade );
		CellEmitter.get( spot ).burst( ShadowParticle.UP, 10 );
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		GLog.p( Messages.get( this, "summoned" ) );
	}

	private static final String SPENT = "spent";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SPENT, spent );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		spent = bundle.getBoolean( SPENT );
	}
}
