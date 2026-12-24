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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

public class HealthBar extends Component {

	private static final int COLOR_BG	= 0xFFAA0000;
	private static final int COLOR_HP	= 0xFF00EE00;
	private static final int COLOR_SHLD = 0xFFFFFFFF;
	private static final int COLOR_DOT	= 0x66000000;
	private static final int COLOR_BIF	= 0xFFD95FE0;
	private static final int COLOR_LOST	= 0xFFC04D;
	
	private static final int HEIGHT	= 2;
	
	private ColorBlock Bg;
	private ColorBlock Lost;
	private ColorBlock Shld;
	private ColorBlock Hp;
	private ColorBlock Dot;
	private ColorBlock Bif;
	
	private float health;
	private float shield;
	private float incomingDOT;
	private float bifrost;

	private Char last;
	private final Drain drain = new Drain();
	private float lost;
	
	@Override
	protected void createChildren() {
		Bg = new ColorBlock( 1, 1, COLOR_BG );
		add( Bg );

		Lost = new ColorBlock( 1, 1, COLOR_SHLD );
		add( Lost );

		Shld = new ColorBlock( 1, 1, COLOR_SHLD );
		add( Shld );
		
		Hp = new ColorBlock( 1, 1, COLOR_HP );
		add( Hp );

		Bif = new ColorBlock( 1, 1, COLOR_BIF );
		add( Bif );

		Dot = new ColorBlock( 1, 1, COLOR_DOT );
		add( Dot );
		
		height = HEIGHT;
	}
	
	@Override
	protected void layout() {
		
		Bg.x = Lost.x = Shld.x = Hp.x = Dot.x = Bif.x = x;
		Bg.y = Lost.y = Shld.y = Hp.y = Dot.y = Bif.y = y;
		
		Bg.size( width, height );
		
		//logic here rounds up to the nearest pixel
		float pixelWidth = width;
		if (camera() != null) pixelWidth *= camera().zoom;
		Lost.size( width * (float)Math.ceil(Math.min(1, shield + lost) * pixelWidth)/pixelWidth, height );
		Lost.hardlight( drain.white() ? 0xFFFFFF : COLOR_LOST );
		Shld.size( width * (float)Math.ceil(shield * pixelWidth)/pixelWidth, height );
		Hp.size( width * (float)Math.ceil(health * pixelWidth)/pixelWidth, height );

		Bif.size( width * (float)Math.ceil(bifrost * pixelWidth)/pixelWidth, height );
		Bif.x += Hp.width() - Bif.width();

		Dot.size( width * (float)Math.ceil(incomingDOT * pixelWidth)/pixelWidth, height );
		Dot.scale.x = Math.min(Dot.scale.x, Shld.scale.x); //DOT darken can't go outside of HP bar
		Dot.x += Shld.width() - Dot.width();
	}
	
	public void level( float value ) {
		level( value, 0f, 0f, 0f );
	}

	public void level( float health, float shield, float DOT, float bifrost ){
		this.health = health;
		this.shield = shield;
		this.incomingDOT = DOT;
		this.bifrost = bifrost;
		layout();
	}

	public void level(Char c){
		if (c != null) {
			float health = c.HP;
			float shield = c.shielding();
			float incomingDot = c.incomingDOT();
			float max = Math.max(health + shield, c.HT);
			Bifrost buff = c.buff(Bifrost.class);
			float frost = buff == null ? 0 : Math.min(buff.left(), health);

			if (c != last) drain.level = -1;
			last = c;
			drain.update(c.HP, c.HT);
			lost = (drain.level - health) / max;

			level(health / max, (health + shield) / max, incomingDot / max, frost / max);
		}
	}

	//health which was just lost, it flashes white and then runs down to where the bar is now
	public static class Drain {

		public float level = -1;
		private int was;
		private float wait;

		public void update( int hp, int max ) {
			if (level < 0 || hp >= level) {
				level = was = hp;
				return;
			}
			if (hp < was) wait = 0.4f;
			was = hp;

			if (wait > 0) wait -= Game.elapsed;
			else          level = Math.max( hp, level - Game.elapsed * Math.max( max * 0.3f, (level - hp) * 6 ) );
		}

		public boolean white() {
			return wait > 0.25f;
		}
	}
}
