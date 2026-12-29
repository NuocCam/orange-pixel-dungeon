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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.MercContract;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MercenarySprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Mercenary extends DirectableAlly {

	{
		spriteClass = MercenarySprite.class;
	}

	private int level = 6;
	private int hiredAt = 6;
	private float partialHeal = 0;
	//rooms they stay, fewer for one who only pays a debt
	public int term = 5;

	public void setLevel( int depth ){
		level = depth;
		hiredAt = Dungeon.rooms ? Dungeon.room : Statistics.deepestFloor;
		HP = HT = 15 + 6*level;
		defenseSkill = 4 + level;
	}

	@Override
	public int attackSkill( Char target ) {
		return 12 + level;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2 + level/2, 5 + level );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, level/2 );
	}

	//paid for two new floors, or five rooms
	public boolean done(){
		if (Dungeon.rooms) return Dungeon.room >= hiredAt + term;
		return Statistics.deepestFloor >= hiredAt + 2;
	}

	public void rest(){
		if (Dungeon.rooms || HP >= HT) return;
		partialHeal += HT * 0.002f; //2% every 10 turns
		if (partialHeal >= 1){
			HP = Math.min( HT, HP + (int)partialHeal );
			partialHeal -= (int)partialHeal;
		}
	}

	public void leave(){
		GLog.i( Messages.get(this, term == 5 ? "leave" : "leave_freed") );
		destroy();
		if (sprite != null) sprite.die();
	}

	@Override
	protected boolean act() {
		if (done()){
			leave();
			return true;
		}
		if (state != HUNTING) rest();
		return super.act();
	}

	@Override
	public void die( Object cause ) {
		GLog.n( Messages.get(this, "died") );
		super.die( cause );
	}

	@Override
	public void destroy() {
		MercContract.tearUp();
		super.destroy();
	}

	@Override
	public String description() {
		if (term != 5) return Messages.get(this, "desc_freed");
		return Messages.get(this, Dungeon.rooms ? "desc_rooms" : "desc");
	}

	private static final String LEVEL = "merc_level";
	private static final String HIRED_AT = "hired_at";
	private static final String PARTIAL_HEAL = "partial_heal";
	private static final String TERM = "term";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVEL, level );
		bundle.put( HIRED_AT, hiredAt );
		bundle.put( PARTIAL_HEAL, partialHeal );
		bundle.put( TERM, term );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		level = bundle.getInt( LEVEL );
		hiredAt = bundle.getInt( HIRED_AT );
		partialHeal = bundle.getFloat( PARTIAL_HEAL );
		if (bundle.contains( TERM )) term = bundle.getInt( TERM );
		HT = 15 + 6*level;
		defenseSkill = 4 + level;
		super.restoreFromBundle( bundle );
	}
}
