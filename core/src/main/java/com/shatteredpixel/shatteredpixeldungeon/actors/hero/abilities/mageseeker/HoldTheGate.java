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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mageseeker;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class HoldTheGate extends ArmorAbility {

	{
		baseChargeUse = 35f;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int targetedPos(Char user, int dst) {
		return dst;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		if (target == null){
			return;
		}
		if (target == hero.pos){
			GLog.w(Messages.get(this, "prompt"));
			return;
		}

		int dir = 0;
		for (int i = 1; i < 8; i++){
			if (Dungeon.level.trueDistance(target, hero.pos + PathFinder.CIRCLE8[i])
					< Dungeon.level.trueDistance(target, hero.pos + PathFinder.CIRCLE8[dir])){
				dir = i;
			}
		}

		//an old gate comes down first, the new one may want its tiles
		Blob old = Dungeon.level.blobs.get(Gate.class);
		if (old != null) old.fullyClear();

		//3, 4 from +2, 5 at +4
		int width = 3 + hero.pointsInTalent(Talent.STRONGHOLD)/2;
		int center = hero.pos + PathFinder.CIRCLE8[dir];
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add(center);
		//out to both sides until a wall. straight ahead is a line, a diagonal wraps around him
		for (int side = -1; side <= 1; side += 2){
			for (int i = 1; i <= (side < 0 ? width/2 : (width-1)/2); i++){
				int cell = dir % 2 == 1 ? center + i*PathFinder.CIRCLE8[(dir + 2*side + 8) % 8]
						: hero.pos + PathFinder.CIRCLE8[(dir + i*side + 8) % 8];
				if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell]) break;
				cells.add(cell);
			}
		}

		//only empty floor, never a door, stairs, a trap or an item
		for (int i = cells.size()-1; i >= 0; i--){
			int cell = cells.get(i);
			if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell] || Dungeon.level.solid[cell]
					|| Actor.findChar(cell) != null || Dungeon.level.heaps.get(cell) != null
					|| Dungeon.level.traps.get(cell) != null || Dungeon.level.plants.get(cell) != null
					|| Dungeon.level.map[cell] == Terrain.DOOR || Dungeon.level.map[cell] == Terrain.OPEN_DOOR
					|| Dungeon.level.getTransition(cell) != null){
				cells.remove(i);
			}
		}

		if (cells.isEmpty()){
			GLog.w(Messages.get(this, "no_room"));
			return;
		}

		armor.charge -= chargeUse(hero);
		Item.updateQuickslot();

		//6 turns, 7 from +1, 8 from +3. one more as it counts down the moment it rises
		int turns = 6 + (hero.pointsInTalent(Talent.STRONGHOLD)+1)/2;
		for (int cell : cells){
			GameScene.add(Blob.seed(cell, turns+1, Gate.class));

			GateTile tile = new GateTile();
			tile.pos(cell);
			tile.rise();
			Dungeon.level.customTiles.add(tile);
			GameScene.add(tile, false);
			CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 3);
		}

		hero.sprite.zap(center);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		PixelScene.shake(2, 0.4f);

		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	//the gate on this tile starts sinking
	private static void fall( int cell ){
		for (CustomTilemap t : new ArrayList<>(Dungeon.level.customTiles)){
			if (t instanceof GateTile && t.tileX == cell % Dungeon.level.width() && t.tileY == cell / Dungeon.level.width()){
				((GateTile) t).sink();
				Dungeon.level.customTiles.remove(t);
			}
		}
	}

	//blocks like the frost dragon's wall, the level's own flags come back once it is gone
	public static class Gate extends Blob {

		{
			alwaysVisible = true;
		}

		//turns a boss has stood next to it
		private int siege = 0;

		@Override
		protected void evolve() {
			Level l = Dungeon.level;
			boolean held = false;
			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					int cell = i + j*l.width();
					off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;

					if (off[cell] > 0){
						for (int ofs : PathFinder.NEIGHBOURS8){
							Char ch = Actor.findChar(cell + ofs);
							if (ch != null && ch.alignment == Char.Alignment.ENEMY && Char.hasProp(ch, Char.Property.BOSS)){
								//it breaks through on its second turn there
								if (siege > 0) off[cell] = 0;
								else held = true;
								break;
							}
						}
					}

					volume += off[cell];

					if (off[cell] == 0 && cur[cell] > 0){
						cellsToFlagUpdate.add(cell);
						fall(cell);
					}
				}
			}
			siege = held ? siege+1 : 0;

			if (Dungeon.hero.hasTalent(Talent.IRON_SPIKES)){
				ArrayList<Char> spiked = new ArrayList<>();
				for (Char ch : Actor.chars()){
					if (ch.alignment != Char.Alignment.ENEMY || spiked.contains(MobPart.body(ch))) continue;
					for (int ofs : PathFinder.NEIGHBOURS8){
						if (off[ch.pos + ofs] > 0){
							spiked.add(MobPart.body(ch));
							break;
						}
					}
				}
				//2/4/6/8 a turn
				for (Char ch : spiked){
					ch.damage(2*Dungeon.hero.pointsInTalent(Talent.IRON_SPIKES), this);
				}
			}
		}

		//his glaive reaches through
		public static void open( boolean[] passable ){
			Blob gate = Dungeon.level.blobs.get(Gate.class);
			if (gate == null || gate.volume <= 0) return;
			for (int i = 0; i < passable.length; i++){
				if (gate.cur[i] > 0) passable[i] = true;
			}
		}

		@Override
		public void seed( Level level, int cell, int amount ) {
			super.seed(level, cell, amount);
			//the turn it rises doesn't count for a boss
			siege = -1;
			level.updateCellFlags(cell);
		}

		@Override
		public void clear( int cell ) {
			if (volume == 0 || cur[cell] == 0) return;
			super.clear(cell);
			fall(cell);
			Dungeon.level.updateCellFlags(cell);
		}

		@Override
		public void fullyClear() {
			for (int i = 0; volume > 0 && i < cur.length; i++){
				clear(i);
			}
			super.fullyClear();
		}

		@Override
		public void onBuildFlagMaps( Level l ) {
			if (volume > 0){
				for (int i = 0; i < l.length(); i++) onUpdateCellFlags(l, i);
			}
		}

		@Override
		public void onUpdateCellFlags( Level l, int cell ) {
			if (volume > 0 && cur[cell] > 0){
				l.solid[cell] = true;
				l.passable[cell] = false;
				l.avoid[cell] = false;
			}
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}

		private static final String SIEGE = "siege";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(SIEGE, siege);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			siege = bundle.getInt(SIEGE);
		}
	}

	//the gate's picture, 4 frames from standing to sunk
	public static class GateTile extends CustomTilemap {

		{
			texture = Assets.Custom.GATE;
		}

		//seconds into rising or sinking, -1 while it stands
		private float time = -1;
		private boolean sinking;

		public void rise(){
			time = 0;
			sinking = false;
		}

		public void sink(){
			time = 0;
			sinking = true;
		}

		@Override
		public Tilemap create() {
			if (vis != null && vis.alive) vis.killAndErase();
			vis = new Tilemap( texture, new TextureFilm( texture, SIZE, SIZE ) ){

				private int shown = -1;

				@Override
				public synchronized void updateMapCell( int pos ) {
					//nothing on the level changes it
				}

				@Override
				public void update() {
					super.update();
					int frame = 0;
					if (time >= 0){
						time += Game.elapsed;
						int step = Math.min( 3, (int)(time*12) );
						frame = sinking ? step : 3 - step;
						if (step == 3){
							time = -1;
							if (sinking) killAndErase();
						}
					}
					if (frame != shown){
						shown = frame;
						data = mapSimpleImage( frame, 0, 64 );
						updateMap();
					}
				}
			};
			vis.x = tileX*SIZE;
			vis.y = tileY*SIZE;
			vis.map( mapSimpleImage( time >= 0 && !sinking ? 3 : 0, 0, 64 ), tileW );
			return vis;
		}

		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return true;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get(RoomDecor.class, "gate");
		}
	}

	@Override
	public int icon() {
		return HeroIcon.HOLD_THE_GATE;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.STRONGHOLD, Talent.IRON_SPIKES, Talent.HOLD_THE_LINE, Talent.HEROIC_ENERGY};
	}
}
