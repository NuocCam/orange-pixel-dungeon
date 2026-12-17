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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.journal.GraveyardRecords;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TwinGravediggerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.ArrayList;

public class TwinGravedigger extends Slasher {

	private static final float FURY = 1.5f;

	private boolean arrived = false;
	private int twin = 0;
	private boolean furious = false;

	{
		spriteClass = TwinGravediggerSprite.class;

		HP = HT = 22;

		EXP = 4;
	}

	public boolean furious(){
		return furious;
	}

	@Override
	public float speed() {
		return furious ? super.speed()*FURY : super.speed();
	}

	@Override
	public float attackDelay() {
		return furious ? super.attackDelay()/FURY : super.attackDelay();
	}

	@Override
	protected boolean act() {
		//done on the first turn, however it was spawned
		if (!arrived){
			arrived = true;
			ArrayList<Integer> spots = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				int cell = pos + i;
				if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null
						&& Dungeon.level.traps.get(cell) == null){
					spots.add(cell);
				}
			}
			if (alignment == Alignment.ENEMY && !spots.isEmpty()){
				TwinGravedigger other = new TwinGravedigger();
				other.arrived = true;
				other.twin = id();
				twin = other.id();
				other.pos = Random.element(spots);
				other.HP = other.HT = HT;
				other.maxLvl = maxLvl;
				if (state != SLEEPING) other.state = other.WANDERING;
				GameScene.add(other, TICK);
				Dungeon.level.occupyCell(other);
			}
		}
		return super.act();
	}

	//the pair takes one slot on the floor
	@Override
	public float spawningWeight() {
		return 0.5f;
	}

	private TwinGravedigger other(){
		if (twin == 0) return null;
		for (Mob m : Dungeon.level.mobs){
			//a copy remembers the twin, but the twin doesn't know it
			if (m != this && m.isAlive() && m.id() == twin && ((TwinGravedigger)m).twin == id()){
				return (TwinGravedigger)m;
			}
		}
		return null;
	}

	@Override
	public void destroy() {
		super.destroy();
		TwinGravedigger other = other();
		if (other != null){
			other.furious = true;
			if (Dungeon.level.heroFOV[other.pos]){
				GLog.w(Messages.get(this, "fury"));
			}
			if (other.sprite != null) other.updateSpriteState();
		}
	}

	@Override
	public void die( Object cause ) {
		TwinGravedigger other = other();
		if (alignment == Alignment.ENEMY && (other == null || other.alignment != Alignment.ENEMY)){
			GraveyardRecords.rareSlain(TwinGravedigger.class);
			Badges.validateRareRemains();
		}
		super.die(cause);
	}

	@Override
	public float lootChance() {
		//one weapon per pair, from the last hostile one
		TwinGravedigger other = other();
		return other != null && other.alignment == Alignment.ENEMY ? 0 : 1f;
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (furious && sprite instanceof TwinGravediggerSprite){
			((TwinGravediggerSprite)sprite).rage();
		}
	}

	private static final String ARRIVED = "arrived";
	private static final String TWIN    = "twin";
	private static final String FURIOUS = "furious";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ARRIVED, arrived);
		bundle.put(TWIN, twin);
		bundle.put(FURIOUS, furious);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		arrived = bundle.getBoolean(ARRIVED);
		twin = bundle.getInt(TWIN);
		furious = bundle.getBoolean(FURIOUS);
	}
}
