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
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Shadows;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Frostwing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Hailcaller;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeWarden;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Rimebrute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.SnowLurker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Halvard;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.HearthLantern;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.ColdForgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.FurnaceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineEntrance;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CaveRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HalvardSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class DeadFoundryLevel extends FrozenLevel {

	{
		//dark, the lantern and the furnaces are what you see by
		viewDistance = 2;
	}

	private int[] furnaces = new int[5];
	private boolean[] lit = new boolean[5];
	//turns until a quenched furnace catches again, the ladder's is last
	private int[] cold = new int[6];
	//the one by the ladder, always burning and not counted
	private int wayIn = -1;
	private boolean greeted;

	private ArrayList<Class<? extends Mob>> nextMobs = new ArrayList<>();

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.CAVES_TENSE, true);
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();
		initRooms.add( roomEntrance = new Entrance() );

		for (int i = 0; i < 5; i++){
			initRooms.add( new FurnaceRoom() );
		}
		for (int i = 0; i < 6; i++){
			initRooms.add( new CaveRoom() );
		}

		return initRooms;
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;

		furnaces = new int[5];
		lit = new boolean[5];
		int found = 0;
		for (Room r : rooms){
			if (r instanceof FurnaceRoom) furnaces[found++] = ((FurnaceRoom) r).furnace(this);
			if (r instanceof Entrance)    wayIn = ((Entrance) r).furnace(this);
		}

		//not bunched up, one shouldn't light the way to the next
		for (int i = 0; i < furnaces.length; i++){
			if (distance(furnaces[i], wayIn) < 8) return false;
			for (int j = 0; j < i; j++){
				if (distance(furnaces[i], furnaces[j]) < 8) return false;
			}
		}
		return true;
	}

	@Override
	protected Painter painter() {
		return new FoundryPainter()
				.setWater(0.30f, 6)
				.setGrass(0.10f, 3);
	}

	@Override
	public int mobLimit() {
		//1 fewer than usual
		return super.mobLimit()-1;
	}

	@Override
	public Mob createMob() {
		if (nextMobs.isEmpty()){
			nextMobs.add(Frostwing.class);
			nextMobs.add(Rimebrute.class);
			nextMobs.add(SnowLurker.class);
			nextMobs.add(Hailcaller.class);
			Random.shuffle(nextMobs);
		}
		return Reflection.newInstance(nextMobs.remove(0));
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		//the usual check only counts what can be seen or walked from the ladder
		for (Mob m : mobs){
			while (distance(m.pos, entrance()) <= 8){
				int cell = randomRespawnCell(m);
				if (cell != -1 && findMob(cell) == null) m.pos = cell;
			}
		}

		//the warden waits as far from the ladder as it gets
		PathFinder.buildDistanceMap(entrance(), BArray.or(passable, avoid, null));
		int far = -1;
		for (int i = 0; i < length(); i++){
			if (passable[i] && !solid[i] && findMob(i) == null
					&& PathFinder.distance[i] != Integer.MAX_VALUE
					&& (far == -1 || PathFinder.distance[i] > PathFinder.distance[far])){
				far = i;
			}
		}
		RimeWarden warden = new RimeWarden();
		warden.pos = far;
		mobs.add(warden);
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		int cell = super.randomRespawnCell(ch);
		if (ch instanceof Mob && cell != -1 && distance(cell, entrance()) <= 8) return -1;
		return cell;
	}

	@Override
	public void rollForChampion(Mob m) {
		//no champions on this level
	}

	@Override
	public float respawnCooldown() {
		return 3*TIME_TO_RESPAWN;
	}

	@Override
	public Actor addRespawner() {
		//called whenever the hero comes onto the floor, loading included
		HearthLantern.kindle(Dungeon.hero);
		return super.addRespawner();
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int cell = clearDropCell();
				for (Item i : bonesItems) {
					drop(i, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();

		drop( Generator.randomUsingDefaults(Generator.Category.FOOD), clearDropCell() );

		if (Dungeon.isChallenged(Challenges.DARKNESS)){
			drop( new Torch(), clearDropCell() );
		}
	}

	private int clearDropCell(){
		int cell = randomDropCell();
		if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
			map[cell] = Terrain.GRASS;
			losBlocking[cell] = false;
		}
		return cell;
	}

	public int lit(){
		int count = 0;
		for (boolean b : lit){
			if (b) count++;
		}
		return count;
	}

	public int[] furnaces(){
		return furnaces;
	}

	public int wayIn(){
		return wayIn;
	}

	@Override
	public boolean burningAt( int cell ) {
		if (cell == wayIn) return cold[5] == 0;
		for (int i = 0; i < furnaces.length; i++){
			if (furnaces[i] == cell) return lit[i] && cold[i] == 0;
		}
		return false;
	}

	private ArrayList<Integer> burning(){
		ArrayList<Integer> cells = new ArrayList<>();
		if (cold[5] == 0) cells.add(wayIn);
		for (int i = 0; i < furnaces.length; i++){
			if (lit[i] && cold[i] == 0) cells.add(furnaces[i]);
		}
		return cells;
	}

	public boolean besideFurnace( int cell ){
		for (int furnace : burning()){
			if (distance(cell, furnace) <= 1) return true;
		}
		return false;
	}

	//within 3 of a lit furnace, and no wall in the way
	public boolean warm( int cell ){
		for (int furnace : burning()){
			if (heats(furnace, cell)) return true;
		}
		return false;
	}

	private boolean heats( int furnace, int cell ){
		return distance(cell, furnace) <= 3
				&& new Ballistica(furnace, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == cell;
	}

	//the warden puts out whatever was warming him. it still counts as lit
	public void quench( int from ){
		//9 for 8 turns, the first is counted off on the blast's own turn
		for (int furnace : burning()){
			if (!heats(furnace, from)) continue;
			if (furnace == wayIn) cold[5] = 9;
			for (int i = 0; i < furnaces.length; i++){
				if (furnaces[i] == furnace) cold[i] = 9;
			}
			flicker(furnace);
		}
	}

	public boolean quenched( int cell ){
		for (int i = 0; i < cold.length; i++){
			if (cold[i] > 0 && (i < 5 ? furnaces[i] : wayIn) == cell) return true;
		}
		return false;
	}

	//a turn gone by for the quenched ones
	public void warmUp(){
		for (int i = 0; i < cold.length; i++){
			if (cold[i] > 0 && --cold[i] == 0) flicker(i < 5 ? furnaces[i] : wayIn);
		}
	}

	public void relight(){
		for (int i = 0; i < cold.length; i++){
			if (cold[i] > 0){
				cold[i] = 0;
				flicker(i < 5 ? furnaces[i] : wayIn);
			}
		}
	}

	//one went out or came back
	private void flicker( int furnace ){
		GameScene.updateMap(furnace);
		Dungeon.observe();
		GameScene.updateFog(furnace, 4);
	}

	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		if (c != Dungeon.hero){
			super.updateFieldOfView(c, fieldOfView);
			return;
		}

		Hero hero = (Hero) c;
		int sight = viewDistance;
		if (hero.buff(Light.class) != null) sight = Math.max(sight, Light.DISTANCE);
		HearthLantern lantern = hero.belongings.getItem(HearthLantern.class);
		if (lantern != null && lantern.heat() > 0) sight = Math.max(sight, lantern.heat() < 34 ? 5 : 6);
		hero.viewDistance = sight;

		super.updateFieldOfView(c, fieldOfView);

		if (!hero.isAlive() || hero.buff(Blindness.class) != null || hero.buff(Shadows.class) != null) return;

		//lit furnaces show what's around them from much further off
		boolean[] far = new boolean[length()];
		ShadowCaster.castShadow(hero.pos % width(), hero.pos / width(), width(), far, losBlocking, 12);
		for (int furnace : burning()){
			Point f = cellToPoint(furnace);
			for (int y = Math.max(0, f.y-3); y <= Math.min(height()-1, f.y+3); y++){
				for (int x = Math.max(0, f.x-3); x <= Math.min(width()-1, f.x+3); x++){
					int cell = x + y*width();
					if (far[cell]){
						fieldOfView[cell] = true;
						visited[cell] = true;
					}
				}
			}
			GameScene.updateFog(furnace, 4);
		}

		//super has already marked what's seen, so go over the items again
		for (Heap heap : heaps.valueList()){
			if (fieldOfView[heap.pos]) heap.seen = true;
		}
	}

	@Override
	public boolean canUseSpot( Hero hero, int cell ) {
		for (int i = 0; i < furnaces.length; i++){
			if (furnaces[i] == cell) return !lit[i];
		}
		return false;
	}

	@Override
	public void useSpot( Hero hero, int cell ) {
		if (!HearthLantern.burning()){
			hero.curAction = null;
			GLog.w(Messages.get(this, "no_flame"));
			return;
		}

		hero.spend(2f);
		hero.busy();
		hero.sprite.operate(cell);

		for (int i = 0; i < furnaces.length; i++){
			if (furnaces[i] == cell) lit[i] = true;
		}
		hero.belongings.getItem(HearthLantern.class).refill();

		//the ice around it doesn't last
		for (int i = 0; i < length(); i++){
			if (ice().at(i) && distance(i, cell) <= 4){
				ice().thaw(i);
				GameScene.updateMap(i);
			}
		}

		GLog.p(Messages.get(this, "furnace_lit", lit()));
		if (lit() == furnaces.length) GLog.p(Messages.get(this, "all_lit"));
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		Emitter flames = GameScene.emitter();
		if (flames != null){
			flames.pos(DungeonTilemap.tileCenterToWorld(cell));
			flames.burst(FlameParticle.FACTORY, 10);
		}
		Dungeon.observe();
	}

	public void greet(){
		if (!greeted){
			greeted = true;
			GLog.w(Messages.get(this, "warden"));
		}
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.BRANCH_ENTRANCE || Blacksmith.Quest.completed()) {
			return super.activateTransition(hero, transition);
		}
		if (holdsBackpack()) {
			GLog.w( Messages.get(HiddenLevel.class, "backpack") );
			return false;
		}

		String warn = Messages.get(Halvard.class, "exit_warn", lit());
		if (!Blacksmith.Quest.bossBeaten()){
			warn += "\n\n" + Messages.get(Halvard.class, "exit_warn_warden");
		}

		final String text = warn;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions( new HalvardSprite(),
						Messages.titleCase(Messages.get(Halvard.class, "name")),
						text,
						Messages.get(Halvard.class, "exit_yes"),
						Messages.get(Halvard.class, "exit_no")){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							Blacksmith.Quest.complete();
							DeadFoundryLevel.super.activateTransition(hero, transition);
						}
					}
				} );
			}
		});
		return false;
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.ENTRANCE_SP) return Messages.get(DeadFoundryLevel.class, "exit_desc");
		return super.tileDesc( tile );
	}

	private static final String FURNACES = "furnaces";
	private static final String LIT      = "lit";
	private static final String COLD     = "cold";
	private static final String WAY_IN   = "way_in";
	private static final String GREETED  = "greeted";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(FURNACES, furnaces);
		bundle.put(LIT, lit);
		bundle.put(COLD, cold);
		bundle.put(WAY_IN, wayIn);
		bundle.put(GREETED, greeted);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		furnaces = bundle.getIntArray(FURNACES);
		lit = bundle.getBooleanArray(LIT);
		if (bundle.contains(COLD)) cold = bundle.getIntArray(COLD);
		wayIn = bundle.getInt(WAY_IN);
		greeted = bundle.getBoolean(GREETED);
	}

	public static class Entrance extends CaveRoom {

		@Override
		public float[] sizeCatProbs() {
			return new float[]{1, 0, 0};
		}

		@Override
		public int minWidth() {
			return Math.max(super.minWidth(), 7);
		}

		@Override
		public int minHeight() {
			return Math.max(super.minHeight(), 7);
		}

		@Override
		public boolean isEntrance() {
			return true;
		}

		//not (left+right)/2, the builder works with negative coords
		private int mid(){
			return left + (right - left)/2;
		}

		public int furnace( Level level ){
			return mid() + level.width()*(top+1);
		}

		@Override
		public void paint( Level level ) {
			super.paint(level);

			int mid = mid();

			//the cave may have walled the middle off, so dig to it from each door
			for (Door door : connected.values()){
				int x = door.x == left ? left+1 : door.x == right ? right-1 : door.x;
				int y = door.y == top ? top+1 : door.y == bottom ? bottom-1 : door.y;
				Painter.drawLine(level, new Point(x, y), new Point(x, top+4), Terrain.EMPTY);
				Painter.drawLine(level, new Point(x, top+4), new Point(mid, top+4), Terrain.EMPTY);
			}

			//after the digging, so it cant pave over any of this
			Painter.fill(level, mid-1, top+1, 3, 2, Terrain.EMPTY_SP);
			int furnace = furnace(level);
			Painter.set(level, furnace, Terrain.CUSTOM_DECO);
			FrozenLevel.FurnaceTile fire = new FrozenLevel.FurnaceTile();
			fire.pos(furnace, level);
			level.customTiles.add(fire);

			int ladder = mid + level.width()*(top+4);
			Painter.fill(level, mid-1, top+3, 3, 3, Terrain.EMPTY_SP);
			Painter.set(level, ladder, Terrain.ENTRANCE_SP);

			Ladder vis = new Ladder();
			vis.pos(mid - 1, top+3);
			level.customTiles.add(vis);

			level.transitions.add(new LevelTransition(level,
					ladder,
					LevelTransition.Type.BRANCH_ENTRANCE,
					Dungeon.depth,
					0,
					LevelTransition.Type.BRANCH_EXIT));
		}

		@Override
		public boolean canConnect( Point p ) {
			if (p.y == top && Math.abs(p.x - mid()) <= 1){
				return false;
			}
			return super.canConnect(p);
		}

		@Override
		public boolean canMerge( Level l, Room other, Point p, int mergeTerrain ) {
			return false;
		}
	}

	public static class Ladder extends MineEntrance.QuestExit {

		@Override
		public String name( int tileX, int tileY ) {
			if (tileX == 1 && tileY == 1){
				return Messages.get(ColdForgeRoom.ForgeEntrance.class, "name");
			}
			return super.name(tileX, tileY);
		}

		@Override
		public String desc( int tileX, int tileY ) {
			if (tileX == 1 && tileY == 1){
				return Messages.get(DeadFoundryLevel.class, "exit_desc");
			}
			return super.desc(tileX, tileY);
		}
	}

	private static class FoundryPainter extends CavesPainter {

		@Override
		public float hiddenDoorChance( Level l ) {
			return 0;
		}

		@Override
		protected void decorate( Level level, ArrayList<Room> rooms ) {
			super.decorate(level, rooms);
			//a fall from here would lose the quest
			for (int i = 0; i < level.length(); i++){
				if (level.map[i] == Terrain.CHASM) level.map[i] = Terrain.EMPTY;
			}
		}

		@Override
		protected void generateGold( Level level, ArrayList<Room> rooms ) {
			//no gold in these walls
		}
	}

}
