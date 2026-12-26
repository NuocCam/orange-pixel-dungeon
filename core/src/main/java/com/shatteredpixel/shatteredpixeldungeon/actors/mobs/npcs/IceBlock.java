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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IceBlockSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

//a frozen cache's block, with something inside. Fire frees it whole over a few turns,
// breaking it is quick but a potion shatters and a scroll is ruined
public class IceBlock extends NPC {

	public static final int MELT_TURNS = 3;

	{
		spriteClass = IceBlockSprite.class;
		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );
	}

	private Item item;
	private int melt = 0;

	public IceBlock hold( Item item ){
		this.item = item;
		return this;
	}

	public Item item(){
		return item;
	}

	@Override
	protected boolean act() {
		Blob fire = Dungeon.level.blobs.get( Fire.class );
		boolean hot = buff( Burning.class ) != null || (fire != null && fire.volume > 0 && fire.cur[pos] > 0);
		if (hot){
			melt++;
			if (Dungeon.level.heroFOV[pos]) CellEmitter.get( pos ).burst( SnowParticle.FACTORY, 3 );
			if (melt >= MELT_TURNS){
				release( false );
				return true;
			}
		}
		return super.act();
	}

	//nothing but fire or a firm hand gets through
	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
						Messages.get( IceBlock.class, "ask", item == null ? "" : item.title() ),
						Messages.get( IceBlock.class, "break" ),
						Messages.get( IceBlock.class, "leave" ) ){
					@Override
					protected void onSelect( int index ) {
						if (index == 0){
							Dungeon.hero.sprite.attack( pos );
							Dungeon.hero.spendAndNext( 1f );
							release( true );
						}
					}
				} );
			}
		} );
		return true;
	}

	private void release( boolean forced ){
		if (Dungeon.level.heroFOV[pos]){
			CellEmitter.get( pos ).burst( SnowParticle.FACTORY, 10 );
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}
		if (item != null){
			if (forced && (item instanceof Potion || item instanceof Scroll)){
				GLog.w( Messages.get( this, item instanceof Potion ? "potion_lost" : "scroll_lost", item.title() ) );
			} else {
				Dungeon.level.drop( item, pos ).sprite.drop();
			}
			item = null;
		}
		destroy();
		if (sprite != null) sprite.die();
	}

	@Override
	public String description() {
		return Messages.get( this, "desc", item == null ? "" : item.title() );
	}

	private static final String ITEM = "item";
	private static final String MELT = "melt";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (item != null) bundle.put( ITEM, item );
		bundle.put( MELT, melt );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( ITEM )) item = (Item) bundle.get( ITEM );
		melt = bundle.getInt( MELT );
	}
}
