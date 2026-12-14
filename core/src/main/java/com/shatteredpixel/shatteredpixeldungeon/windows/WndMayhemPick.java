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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MayhemAugment;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MayhemTracker;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;

//pick one of three augments. There is no way to close it without picking
public class WndMayhemPick extends WndOptions {

	private MayhemTracker tracker;
	private int[] offers;

	public WndMayhemPick( MayhemTracker tracker ) {
		this( tracker, tracker.offers() );
	}

	private WndMayhemPick( MayhemTracker tracker, int[] offers ) {
		super( icon(), Messages.get( WndMayhemPick.class, "title" ), body( offers ), names( offers ) );
		this.tracker = tracker;
		this.offers = offers;

		//the option buttons are in the same order as the offers
		int i = 0;
		for (Gizmo g : members){
			if (g instanceof RedButton){
				if (MayhemAugment.isRare( offers[i] )) ((RedButton) g).textColor( 0xFF9933 );
				i++;
			}
		}
	}

	private static Image icon(){
		Image icon = Icons.get( Icons.CHALLENGE_COLOR );
		icon.hardlight( 2f, 1.1f, 0.4f );
		return icon;
	}

	private static MayhemAugment sample( int index ){
		return (MayhemAugment) Reflection.newInstance( MayhemAugment.ALL[index] );
	}

	private static String body( int[] offers ){
		String text = Messages.get( WndMayhemPick.class, "body" );
		for (int i : offers){
			MayhemAugment a = sample( i );
			text += "\n\n_" + a.name() + "_: " + Messages.get( a, "short" );
		}
		return text;
	}

	private static String[] names( int[] offers ){
		String[] result = new String[offers.length];
		for (int i = 0; i < offers.length; i++){
			result[i] = sample( offers[i] ).name();
		}
		return result;
	}

	//the full text is behind the info buttons, so the window stays small on a narrow screen
	@Override
	protected boolean hasInfo( int index ) {
		return true;
	}

	@Override
	protected void onInfo( int index ) {
		MayhemAugment a = sample( offers[index] );
		ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage( icon(), a.name(), a.desc() ) );
	}

	@Override
	protected void onSelect( int index ) {
		tracker.pick( offers[index] );
	}

	@Override
	public void onBackPressed() {
		//not allowed to skip it
	}

}
