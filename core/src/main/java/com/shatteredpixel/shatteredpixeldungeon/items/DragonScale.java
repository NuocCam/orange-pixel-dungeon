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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//shed by your dragon, twice in a run. worth energy, or shaped into a piece of gear for it
public class DragonScale extends Item {

	public static final String AC_SHAPE = "SHAPE";

	{
		image = ItemSpriteSheet.DRAGON_SCALE;

		stackable = true;
		defaultAction = AC_SHAPE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_SHAPE );
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_SHAPE )) {
			final DragonGear[] pieces = { DragonGear.of( DragonGear.BULWARK, colour ),
					DragonGear.of( DragonGear.COLLAR, colour ), DragonGear.of( DragonGear.HEARTSTONE, colour ) };
			GameScene.show( new WndOptions( new ItemSprite( this ),
					Messages.titleCase( name() ),
					Messages.get( this, "shape_ask" ),
					Messages.titleCase( pieces[0].name() ),
					Messages.titleCase( pieces[1].name() ),
					Messages.titleCase( pieces[2].name() ) ){
				@Override
				protected void onSelect( int index ) {
					if (index < 0 || index >= pieces.length || !hero.belongings.backpack.contains( DragonScale.this )) return;
					detach( hero.belongings.backpack );
					DragonGear piece = pieces[index];
					if (!piece.collect()) {
						Dungeon.level.drop( piece, hero.pos ).sprite.drop();
					}
					hero.sprite.operate( hero.pos );
					Sample.INSTANCE.play( Assets.Sounds.EVOKE );
					GLog.p( Messages.get( DragonScale.class, "shaped", piece.name() ) );
					hero.spendAndNext( 1f );
				}

				@Override
				protected boolean hasInfo( int index ) {
					return true;
				}

				@Override
				protected void onInfo( int index ) {
					GameScene.show( new WndInfoItem( pieces[index] ) );
				}
			} );
		}
	}

	//the colour of the dragon that shed it, only for looks
	public int colour = BabyDragon.FIRE;

	@Override
	public int image() {
		return ItemSpriteSheet.dragonGear( ItemSpriteSheet.DRAGON_SCALE, colour );
	}

	@Override
	public String name() {
		if (colour == BabyDragon.FIRE) return super.name();
		return Messages.get(this, "name_" + colour);
	}

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((DragonScale) item).colour == colour;
	}

	private static final String COLOUR = "colour";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( COLOUR, colour );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//older ones are fire
		if (bundle.contains( COLOUR )) colour = bundle.getInt( COLOUR );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	//not for sale
	@Override
	public int value() {
		return 0;
	}

	@Override
	public int energyVal() {
		return 5 * quantity;
	}

}
