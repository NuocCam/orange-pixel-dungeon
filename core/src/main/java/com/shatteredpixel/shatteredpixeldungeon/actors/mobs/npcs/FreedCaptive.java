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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

//a freed captive. It fights with the numbers of its own kind but none of its tricks, and stays until it falls
public class FreedCaptive extends DirectableAlly {

	private Class<? extends Mob> kind;
	private Mob template;
	private float partialHeal = 0;

	//so the journal can make one without being told what it is
	{
		setKind( Gnoll.class );
	}

	public FreedCaptive setKind( Class<? extends Mob> kind ){
		this.kind = kind;
		template = Reflection.newInstance( kind );
		spriteClass = template.spriteClass;
		HP = HT = template.HT;
		defenseSkill = template.defenseSkill;
		//not speed(), that asks about the current run, and the journal makes these outside of one
		baseSpeed = template.baseSpeed();
		return this;
	}

	@Override
	public int attackSkill( Char target ) {
		return template.attackSkill( target );
	}

	@Override
	public int damageRoll() {
		return template.damageRoll();
	}

	@Override
	public int drRoll() {
		return template.drRoll();
	}

	@Override
	public float attackDelay() {
		return template.attackDelay();
	}

	@Override
	protected boolean act() {
		//slowly mends between fights, 2% every 10 turns like a hired sword
		if (!Dungeon.rooms && state != HUNTING && HP < HT){
			partialHeal += HT * 0.002f;
			if (partialHeal >= 1){
				HP = Math.min( HT, HP + (int)partialHeal );
				partialHeal -= (int)partialHeal;
			}
		}
		return super.act();
	}

	@Override
	public void die( Object cause ) {
		GLog.n( Messages.get( this, Dungeon.rooms ? "died_rooms" : "died", template.name() ) );
		super.die( cause );
	}

	@Override
	public String name() {
		return template.name();
	}

	@Override
	public String description() {
		return Messages.get( this, Dungeon.rooms ? "desc_rooms" : "desc", template.name() );
	}

	private static final String KIND = "kind";
	private static final String PARTIAL_HEAL = "partial_heal";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( PARTIAL_HEAL, partialHeal );
	}

	@Override
	@SuppressWarnings("unchecked")
	public void restoreFromBundle( Bundle bundle ) {
		setKind( (Class<? extends Mob>) bundle.getClass( KIND ) );
		partialHeal = bundle.getFloat( PARTIAL_HEAL );
		super.restoreFromBundle( bundle );
	}
}
