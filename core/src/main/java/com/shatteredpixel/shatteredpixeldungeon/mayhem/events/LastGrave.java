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
package com.shatteredpixel.shatteredpixeldungeon.mayhem.events;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomEvent;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

//the grave of your last run, one thing of it is yours again
public class LastGrave extends RoomEvent {

	private static final String[] MAP = {
			"#############",
			"##b#######b##",
			"#\"\".......\"\"#",
			"#\",,.....,,\"#",
			"#,.........,#",
			"#....n1n....#",
			"#,.........,#",
			"#\",,.....,,\"#",
			"#\"\".......\"\"#",
			"#.....<.....#",
			"#############"
	};

	//what it shows of the grave
	public Class[] shown;

	//what can still be given, never an artifact this run already had
	private static ArrayList<Class> left() {
		ArrayList<Class> result = new ArrayList<>();
		Generator.Category deck = Generator.Category.ARTIFACT;
		for (Class c : RoomRun.grave) {
			if (Artifact.class.isAssignableFrom( c )) {
				int i = Arrays.asList( deck.classes ).indexOf( c );
				if (i != -1 && deck.probs[i] <= 0) continue;
				if (Dungeon.hero.belongings.getItem( (Class<? extends Item>) c ) != null) continue;
			}
			result.add( c );
		}
		return result;
	}

	@Override
	public boolean fits() {
		return left().size() >= 2;
	}

	@Override
	public String[] map() {
		return MAP;
	}

	@Override
	public void build( char c, int cell ) {
		if (shown == null) {
			ArrayList<Class> all = left();
			shown = new Class[Math.min( 3, all.size() )];
			seeded( 1 );
			for (int i = 0; i < shown.length; i++) shown[i] = all.remove( Random.Int( all.size() ) );
			Random.popGenerator();
			//once a run, the rest stays in there
			RoomRun.grave.clear();
		}
		if (c == '1') {
			spot = cell;
			prop( cell, Terrain.CUSTOM_DECO, Assets.Sprites.ITEMS, ItemSpriteSheet.TOMB );
		}
	}

	//one of them as it comes out of there
	public Item thing( int place ) {
		Item item = (Item) Reflection.newInstance( shown[place] );
		if (!(item instanceof Artifact) && Dungeon.room >= 6) item.upgrade();
		return item.identify( false );
	}

	@Override
	public void use( int cell ) {
		if (done) {
			say( "done" );
			return;
		}
		final Item[] things = new Item[shown.length];
		String[] names = new String[shown.length];
		for (int i = 0; i < things.length; i++) {
			things[i] = thing( i );
			names[i] = Messages.titleCase( things[i].name() );
		}
		GameScene.show( new WndOptions( new ItemSprite( ItemSpriteSheet.TOMB ), Messages.titleCase( name() ),
				Messages.get( this, "ask" ), names ) {
			@Override
			protected void onSelect( int index ) {
				choose( index );
			}

			@Override
			protected boolean hasIcon( int index ) {
				return true;
			}

			@Override
			protected Image getIcon( int index ) {
				return new ItemSprite( things[index] );
			}

			@Override
			protected boolean hasInfo( int index ) {
				return true;
			}

			@Override
			protected void onInfo( int index ) {
				GameScene.show( new WndInfoItem( things[index] ) );
			}
		} );
	}

	@Override
	public void choose( int option ) {
		if (!can( option )) return;
		done = true;
		Item item = thing( option );
		if (item instanceof Artifact) Generator.removeArtifact( ((Artifact) item).getClass() );
		if (item.collect()) {
			GLog.p( Messages.capitalize( Messages.get( Hero.class, "you_now_have", item.name() ) ) );
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
		} else {
			dropBy( item, spot );
		}
		Item.updateQuickslot();
		save();
	}

	private static final String SHOWN = "shown";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SHOWN, shown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		shown = bundle.getClassArray( SHOWN );
	}
}
