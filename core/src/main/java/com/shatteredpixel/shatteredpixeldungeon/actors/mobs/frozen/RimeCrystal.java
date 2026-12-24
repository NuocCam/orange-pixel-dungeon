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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BigMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimeCrystalSprite;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//grows where the rime knight drives his sword in, and bursts after a while unless broken first
public class RimeCrystal extends BigMob {

	{
		spriteClass = RimeCrystalSprite.class;

		HP = HT = 1;
		EXP = 0;
		defenseSkill = 0;
		state = PASSIVE;

		properties.add(Property.INORGANIC);
		properties.add(Property.BOSS_MINION);
		immunities.add(AllyBuff.class);
	}

	//turns until it goes off
	private int left = 10;

	public int left(){
		return left;
	}

	public static void grow( int anchor ){
		RimeCrystal crystal = new RimeCrystal();
		crystal.pos = anchor;
		Dungeon.level.mobs.add(crystal);
		if (ShatteredPixelDungeon.scene() instanceof GameScene){
			GameScene.addSprite(crystal);
			//not from inside Actor.add, same as GameScene.add
			crystal.fillOut(Dungeon.level);
		}
		Actor.addDelayed(crystal, TICK);
	}

	@Override
	protected boolean act() {
		if (inSight(Dungeon.level.heroFOV)) Bestiary.setSeen(getClass());

		for (int tile : tiles(pos)){
			if (buff(Burning.class) != null || Blob.volumeAt(tile, Fire.class) > 0){
				shatter();
				return true;
			}
		}

		left--;
		if (left <= 0){
			burst();
			return true;
		}
		if (left == 1){
			for (int cell : around()) GameScene.targetedCell(cell, TICK);
		}
		if (sprite instanceof RimeCrystalSprite) ((RimeCrystalSprite) sprite).charge(left);
		spend(TICK);
		return true;
	}

	//the 4x4 it goes off over
	public ArrayList<Integer> around(){
		ArrayList<Integer> found = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (!Dungeon.level.solid[cell] && gap(pos, cell) <= 1) found.add(cell);
		}
		return found;
	}

	private void burst(){
		ArrayList<Char> found = new ArrayList<>();
		for (int cell : around()){
			Char ch = MobPart.body(Actor.findChar(cell));
			if (ch != null && !(ch instanceof RimeKnight) && !(ch instanceof RimeCrystal) && !found.contains(ch)) found.add(ch);
		}
		for (Char ch : found){
			if (!ch.isAlive()) continue;

			int dmg = Math.max(0, Random.NormalIntRange(20, 30) - ch.drRoll());
			ch.damage(dmg + Bifrost.burst(ch, dmg), this);
			caught(ch);
			if (ch.isAlive()){
				Bifrost.add(ch, 15);
			} else if (ch == Dungeon.hero){
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "kill"));
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		if (sprite instanceof RimeCrystalSprite) ((RimeCrystalSprite) sprite).blast();
		shatter();
	}

	//breaks without going off
	public void shatter(){
		die(null);
	}

	//no loot, kills or xp for breaking one
	@Override
	public void die( Object cause ) {
		destroy();
		if (sprite != null) sprite.die();
	}

	@Override
	public void destroy() {
		removeParts();
		HP = 0;
		Actor.remove(this);
		Dungeon.level.mobs.remove(this);
	}

	@Override
	public int drRoll() {
		return 0;
	}

	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		return false;
	}

	@Override
	public void beckon( int cell ) {
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
	}
}
