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
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.HiddenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CartographerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

//once a run, on the floor whose stairs lead to a hidden floor. For gold he maps the floor
// and tells you where the stairs really go
public class Cartographer extends NPC {

	public static final int FIRST = 6, LAST = 19;

	{
		spriteClass = CartographerSprite.class;
	}

	private boolean paid = false;

	public static int price( int depth ){
		return 40 + 10*depth;
	}

	//the first floor in his range whose stairs go somewhere hidden, if there's one
	public static boolean spawnsAt( int depth ){
		if (Dungeon.branch != 0 || Dungeon.bossLevel() || depth < FIRST || depth > LAST) return false;
		if (HiddenLevel.kindAt( depth ) == null) return false;
		for (int d = FIRST; d < depth; d++){
			if (HiddenLevel.kindAt( d ) != null) return false;
		}
		return true;
	}

	public static void place( Level level ){
		Cartographer c = new Cartographer();
		for (int tries = 0; tries < 50; tries++){
			int cell = level.randomRespawnCell( c );
			if (cell != -1 && level.findMob(cell) == null && level.distance(cell, level.entrance()) > 4
					&& level.traps.get(cell) == null && level.plants.get(cell) == null && !level.water[cell]){
				c.pos = cell;
				level.mobs.add( c );
				if (level.map[cell] == Terrain.HIGH_GRASS || level.map[cell] == Terrain.FURROWED_GRASS){
					level.map[cell] = Terrain.GRASS;
					level.losBlocking[cell] = false;
				}
				return;
			}
		}
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, Dungeon.hero.pos );
		if (c != Dungeon.hero) return true;

		if (paid){
			GLog.i( Messages.get( this, "again", HiddenLevel.floorName( Dungeon.depth ) ) );
			return true;
		}

		final int price = price( Dungeon.depth );
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
						Messages.get( Cartographer.class, "intro", price ),
						Messages.get( Cartographer.class, "pay", price ),
						Messages.get( Cartographer.class, "leave" ) ){
					@Override
					protected boolean enabled( int index ) {
						return index != 0 || Dungeon.gold >= price;
					}

					@Override
					protected void onSelect( int index ) {
						if (index == 0) sell( price );
					}
				} );
			}
		} );
		return true;
	}

	private void sell( int price ){
		Dungeon.gold -= price;
		Item.updateQuickslot();
		paid = true;

		Level level = Dungeon.level;
		boolean noticed = false;
		for (int i = 0; i < level.length(); i++){
			if (!level.discoverable[i]) continue;
			level.mapped[i] = true;
			int terr = level.map[i];
			if ((Terrain.flags[terr] & Terrain.SECRET) != 0){
				level.discover( i );
				if (level.heroFOV[i]){
					GameScene.discoverTile( i, terr );
					noticed = true;
				}
			}
		}
		GameScene.updateFog();

		SpellSprite.show( Dungeon.hero, SpellSprite.MAP );
		Sample.INSTANCE.play( noticed ? Assets.Sounds.SECRET : Assets.Sounds.READ );
		GLog.p( Messages.get( this, "mapped", HiddenLevel.floorName( Dungeon.depth ) ) );
	}

	private static final String PAID = "paid";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PAID, paid );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		paid = bundle.getBoolean( PAID );
	}
}
