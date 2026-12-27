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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Snowman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Halvard;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.EmberStone;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.HearthLantern;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.frozen.IceSheet;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HalvardSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class FrozenLevel extends CavesLevel {

	{
		color1 = 0x5b7288;
		color2 = 0xc4e4f2;
	}

	private IceSheet ice = new IceSheet();
	//one crack per moment, however much goes at once
	private float cracked = -1;

	public IceSheet ice(){
		return ice;
	}

	@Override
	public void playLevelMusic() {
		if (Statistics.amuletObtained){
			super.playLevelMusic();
		} else {
			Music.INSTANCE.play(Assets.Music.FROZEN_1, true);
		}
	}

	@Override
	public boolean sheetHasFeatures() {
		return true;
	}

	@Override
	public int raisedGrassRow() {
		return 6;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_FROZEN;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_FROZEN;
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;

		ice = new IceSheet();
		ice.freezeOver(this, rooms);

		IceSheet.Tiles tiles = new IceSheet.Tiles();
		tiles.setRect(0, 0, width(), height());
		customTiles.add(tiles);
		return true;
	}

	@Override
	public void addItemToSpawn( Item item ) {
		//iron keys open nothing here, only ember stones open true ice
		if (item instanceof IronKey) item = new EmberStone(Dungeon.depth);
		super.addItemToSpawn(item);
	}

	@Override
	public void updateCellFlags( int cell ) {
		//fire 'opens' a door, which here means the boulder melted
		if (map[cell] == Terrain.OPEN_DOOR){
			map[cell] = Terrain.WATER;
			crack(cell);
		}
		super.updateCellFlags(cell);
		//anything which changes the floor takes the ice with it
		if (map[cell] != Terrain.EMPTY) ice.thaw(cell);
		frostGrass(cell);
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		for (int i = 0; i < length(); i++) frostGrass(i);
	}

	private void frostGrass( int cell ){
		//frozen grass doesn't burn, only a web on it does
		if (map[cell] == Terrain.GRASS || map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS){
			Web web = (Web) blobs.get(Web.class);
			flamable[cell] = web != null && web.volume > 0 && web.cur[cell] > 0;
		}
	}

	@Override
	public void destroy( int pos ) {
		if (map[pos] == Terrain.DOOR){
			Level.set(pos, Terrain.WATER, this);
			crack(pos);
		} else if (ice.at(pos)){
			heat(pos);
		} else if (map[pos] != Terrain.GRASS && map[pos] != Terrain.HIGH_GRASS && map[pos] != Terrain.FURROWED_GRASS){
			super.destroy(pos);
			return;
		}
		Blob web = blobs.get(Web.class);
		if (web != null) web.clear(pos);
	}

	@Override
	public boolean smashBoulder( int cell ) {
		if (map[cell] != Terrain.DOOR) return false;

		Level.set(cell, Terrain.EMPTY, this);
		GameScene.updateMap(cell);
		if (heroFOV[cell]){
			Splash.at(cell, 0xFFC4E4F2, 12);
			Dungeon.observe();
		}
		crack(cell);
		return true;
	}

	public void crack( int cell ){
		if (heroFOV[cell] && Actor.now() != cracked){
			cracked = Actor.now();
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
	}

	@Override
	public void occupyCell( Char ch ) {
		if (!ch.flying && ch.buff(ChampionEnemy.Blazing.class) != null) heat(ch.pos);
		//a snowman knocked into the wall doesnt trample himself
		if (!ch.flying && ch.isActive()) scorch(ch.pos);
		super.occupyCell(ch);
	}

	@Override
	public void heat( int cell ) {
		Char warm = MobPart.body(Actor.findChar(cell));
		if (warm instanceof RimeCrystal) ((RimeCrystal) warm).shatter();
		if (ice.at(cell)){
			ice.melt(this, cell);
			crack(cell);
		}
		scorch(cell);
	}

	@Override
	public void scorch( int cell ) {
		Snowman.SnowHeap heaps = (Snowman.SnowHeap) blobs.get(Snowman.SnowHeap.class);
		if (heaps != null) heaps.scatter(cell);
	}

	@Override
	public void chill( int cell ) {
		ice.freeze(this, cell);
	}

	@Override
	public ArrayList<Char> spreadFrost( ArrayList<Integer> cells ) {
		return ice.spreadFrost(this, cells);
	}

	public void lightCampfire( int cell ){
		Painter.set(this, cell, Terrain.CUSTOM_DECO);
		Campfire fire = new Campfire();
		fire.pos(cell, this);
		customTiles.add(fire);
	}

	@Override
	public boolean frosty( int cell ) {
		return ice.at(cell);
	}

	@Override
	public int slideCell( Char ch, int from, int target ) {
		return ice.slide(this, ch, from, target);
	}

	@Override
	public int stepEnd( Char ch, int from, int to ) {
		return ice.carry(this, ch, from, to);
	}

	@Override
	public int[] slideOn( Char ch, Ballistica path, int dist ) {
		return ice.slideThrown(this, ch, path, dist);
	}

	private static final String ICE = "ice_sheet";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ICE, ice);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		ice = (IceSheet) bundle.get(ICE);
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.GRASS:
				return Messages.get(FrozenLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(FrozenLevel.class, "high_grass_name");
			case Terrain.WATER:
				return Messages.get(FrozenLevel.class, "water_name");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(FrozenLevel.class, "region_deco_name");
			case Terrain.DOOR:
				return Messages.get(FrozenLevel.class, "door_name");
			case Terrain.LOCKED_DOOR:
				return Messages.get(FrozenLevel.class, "locked_door_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(FrozenLevel.class, "entrance_desc");
			case Terrain.EXIT:
				return Messages.get(FrozenLevel.class, "exit_desc");
			case Terrain.WATER:
				return Messages.get(FrozenLevel.class, "water_desc");
			case Terrain.HIGH_GRASS:
				return Messages.get(FrozenLevel.class, "high_grass_desc");
			case Terrain.WALL_DECO:
				return Messages.get(FrozenLevel.class, "wall_deco_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(FrozenLevel.class, "bookshelf_desc");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(FrozenLevel.class, "region_deco_desc");
			case Terrain.DOOR:
				return Messages.get(FrozenLevel.class, "door_desc");
			case Terrain.LOCKED_DOOR:
				return Messages.get(FrozenLevel.class, "locked_door_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	//the one at halvard's forge never goes out, the foundry has its own say
	public boolean burningAt( int cell ){
		return true;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.BRANCH_EXIT
				|| Blacksmith.Quest.Type() != Blacksmith.Quest.FORGE) {
			return super.activateTransition(hero, transition);
		}

		Halvard smith = null;
		for (Mob m : mobs){
			if (m instanceof Halvard) smith = (Halvard) m;
		}
		if (smith == null || !Blacksmith.Quest.given() || Blacksmith.Quest.completed()) {
			GLog.w(Messages.get(Blacksmith.class, "entrance_blocked"));
			return false;
		}

		//a lantern left lying about is swapped for a new one, so there's only ever one
		if (hero.belongings.getItem(HearthLantern.class) == null) {
			for (Heap heap : heaps.valueList()){
				for (Item item : heap.items.toArray(new Item[0])){
					if (item instanceof HearthLantern) heap.remove(item);
				}
			}
			HearthLantern lantern = new HearthLantern();
			if (!lantern.collect(hero.belongings.backpack)) {
				Heap dropped = drop(lantern, hero.pos);
				if (dropped.sprite != null) dropped.sprite.drop();
				GLog.n(Messages.capitalize(Messages.get(hero, "you_cant_have", lantern.name())));
				return false;
			}
		}

		if (Blacksmith.Quest.started()) {
			return super.activateTransition(hero, transition);
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( new HalvardSprite(),
						Messages.titleCase(Messages.get(Halvard.class, "name")),
						Messages.get(Halvard.class, "quest_start_prompt"),
						Messages.get(Halvard.class, "enter_yes"),
						Messages.get(Halvard.class, "enter_no")){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							Blacksmith.Quest.start();
							FrozenLevel.super.activateTransition(hero, transition);
						}
					}
				} );
			}
		});
		return false;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (CustomTilemap tile : customTiles){
			if (tile instanceof Campfire) visuals.add(new Flames(tile.tileX + tile.tileY*width()));
			if (tile instanceof FurnaceTile) visuals.add(new Furnace(tile.tileX + tile.tileY*width()));
		}
		return visuals;
	}

	//the furnace's cell, for looking at. Furnace draws it
	public static class FurnaceTile extends CustomTilemap {

		{
			texture = Assets.Environment.FURNACE;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{ -1 }, 1); //draws nothing
			return v;
		}

		protected boolean burning(){
			return ((FrozenLevel) Dungeon.level).burningAt(tileX + tileY*Dungeon.level.width());
		}

		@Override
		public Image image( int tileX, int tileY ) {
			Image image = new Image(Assets.Environment.FURNACE);
			image.frame(burning() ? SIZE : 0, 8, SIZE, SIZE);
			return image;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get(DeadFoundryLevel.class, burning() ? "furnace_lit_name" : "furnace_cold_name");
		}

		@Override
		public String desc( int tileX, int tileY ) {
			if (Dungeon.level instanceof DeadFoundryLevel
					&& ((DeadFoundryLevel) Dungeon.level).quenched(this.tileX + this.tileY*Dungeon.level.width())){
				return Messages.get(DeadFoundryLevel.class, "furnace_quenched_desc");
			}
			return Messages.get(DeadFoundryLevel.class, burning() ? "furnace_lit_desc" : "furnace_cold_desc");
		}
	}

	//taller than its cell, the chimney covers the wall behind it
	public static class Furnace extends Group {

		private final int pos;
		private final MovieClip fire;
		private final MovieClip.Animation cold;
		private final MovieClip.Animation lit;
		private final Halo glow;

		public Furnace( int pos ){
			this.pos = pos;
			PointF p = DungeonTilemap.tileToWorld(pos);

			fire = new MovieClip(Assets.Environment.FURNACE);
			TextureFilm frames = new TextureFilm(fire.texture, 16, 24);
			cold = new MovieClip.Animation(1, true);
			cold.frames(frames, 0);
			lit = new MovieClip.Animation(8, true);
			lit.frames(frames, 1, 2, 3, 4);
			fire.play(cold);
			fire.x = p.x;
			fire.y = p.y - 8;
			add(fire);

			glow = new Halo(24, 0xFFAA44, 0.2f){
				@Override
				public void draw() {
					Blending.setLightMode();
					super.draw();
					Blending.setNormalMode();
				}
			};
			glow.point(p.x + 8, p.y + 10);
			add(glow);
		}

		@Override
		public void update() {
			if (visible = Dungeon.level.visited[pos]) {
				//a smith in the room mode never lets his go out
				glow.visible = Dungeon.rooms || ((FrozenLevel) Dungeon.level).burningAt(pos);
				fire.play(glow.visible ? lit : cold);
				super.update();
			}
		}
	}

	public static class Campfire extends CustomTilemap {

		{
			texture = Assets.Sprites.CAMPFIRE;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{ -1 }, 1); //draws nothing, Flames does the fire
			return v;
		}

		@Override
		public Image image( int tileX, int tileY ) {
			Image image = new Image(Assets.Sprites.CAMPFIRE);
			image.frame(0, 0, SIZE, SIZE);
			return image;
		}

		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return false;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get(FrozenLevel.class, "campfire_name");
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get(FrozenLevel.class, "campfire_desc");
		}
	}

	private static class Flames extends Group {

		private final int pos;

		Flames( int pos ){
			this.pos = pos;
			PointF p = DungeonTilemap.tileToWorld(pos);

			MovieClip fire = new MovieClip(Assets.Sprites.CAMPFIRE);
			MovieClip.Animation burn = new MovieClip.Animation(8, true);
			burn.frames(new TextureFilm(fire.texture, 16, 16), 0, 1, 2, 3, 4, 5);
			fire.play(burn);
			fire.x = p.x;
			fire.y = p.y;
			add(fire);

			Halo glow = new Halo(24, 0xFFAA44, 0.2f){
				@Override
				public void draw() {
					Blending.setLightMode();
					super.draw();
					Blending.setNormalMode();
				}
			};
			glow.point(p.x + 8, p.y + 10);
			add(glow);
		}

		@Override
		public void update() {
			if (visible = Dungeon.level.visited[pos]) super.update();
		}
	}
}
