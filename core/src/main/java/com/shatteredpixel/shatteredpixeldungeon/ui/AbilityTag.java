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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.RoomRun;
import com.shatteredpixel.shatteredpixeldungeon.mayhem.ShieldCharge;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;

//the warrior's shield charge in a room run. A second tap goes for the nearest one
public class AbilityTag extends Tag {

	private static final int COLOR = 0x8A6D3B;
	private static final int USED = 0x3A3A3A;

	private Image icon;
	private BitmapText turns;
	//marks who a second tap would go for
	private Image cross;

	private boolean ready;
	private int left;

	public AbilityTag() {
		super( COLOR );

		ready = ShieldCharge.ready( Dungeon.hero );
		setColor( ready ? COLOR : USED );

		setSize( SIZE, SIZE );
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.TAG_ABILITY;
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		icon = new BuffIcon( BuffIndicator.ARMOR, true );
		add( icon );

		turns = new BitmapText( PixelScene.pixelFont );
		add( turns );

		cross = Icons.TARGET.get();
		cross.hardlight( 0xFFD400 );
		cross.visible = false;
	}

	@Override
	protected void layout() {
		super.layout();

		if (!flipped)   icon.x = x + (SIZE - icon.width()) / 2f + 1;
		else            icon.x = x + width - (SIZE + icon.width()) / 2f - 1;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align( icon );

		turns.x = icon.x + icon.width() - turns.width();
		turns.y = icon.y + icon.height() - turns.baseLine();
		PixelScene.align( turns );
	}

	@Override
	public void update() {
		super.update();

		Hero hero = Dungeon.hero;
		if (ready != ShieldCharge.ready( hero )){
			ready = !ready;
			setColor( ready ? COLOR : USED );
			if (ready) flash();
		}
		icon.alpha( ready && hero.ready ? 1f : 0.4f );

		//only a boss room counts them
		if (left != ShieldCharge.turns( hero )){
			left = ShieldCharge.turns( hero );
			turns.text( left > 0 ? Integer.toString( left ) : "" );
			turns.measure();
			layout();
		}

		if (cross.visible && !GameScene.selecting( charge )){
			cross.visible = false;
		}
	}

	private Mob nearest(){
		Mob best = null;
		for (Mob mob : Dungeon.level.mobs){
			if (ShieldCharge.refusal( Dungeon.hero, mob ) == null && (best == null
					|| Dungeon.level.trueDistance( Dungeon.hero.pos, mob.pos ) < Dungeon.level.trueDistance( Dungeon.hero.pos, best.pos ))){
				best = mob;
			}
		}
		return best;
	}

	@Override
	protected void onClick() {
		super.onClick();
		Hero hero = Dungeon.hero;
		if (!hero.ready) return;

		if (GameScene.selecting( charge )){
			Mob near = nearest();
			if (near != null){
				GameScene.handleCell( near.pos );
			} else {
				GameScene.cancel();
				GLog.w( Messages.get( ShieldCharge.class, "no_enemy" ) );
			}

		} else if (!ready){
			GLog.w( Messages.get( ShieldCharge.class, "used" ) );

		} else {
			GameScene.selectCell( charge );
			Mob near = nearest();
			if (near != null){
				near.sprite.parent.addToFront( cross );
				cross.point( near.sprite.center( cross ) );
				cross.visible = true;
			}
		}
	}

	@Override
	protected void onRightClick() {
		//what it does, a long press shows it too
		GameScene.show( new WndTitledMessage( new BuffIcon( BuffIndicator.ARMOR, true ),
				Messages.titleCase( Messages.get( ShieldCharge.class, "name" ) ), ShieldCharge.desc( RoomRun.ability ) ) );
	}

	@Override
	protected boolean onLongClick() {
		onRightClick();
		return true;
	}

	@Override
	protected void onPointerDown() {
		if (ready && Dungeon.hero.ready) brightnessWithColor( 1.5f );
	}

	@Override
	protected void onPointerUp() {
		if (ready) brightnessWithColor( 1f );
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase( Messages.get( ShieldCharge.class, "name" ) );
	}

	private final CellSelector.Listener charge = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (cell == null) return;
			Char enemy = Actor.findChar( cell );
			if (ShieldCharge.use( Dungeon.hero, enemy )) AttackIndicator.target( enemy );
		}

		@Override
		public String prompt() {
			return Messages.get( ShieldCharge.class, "prompt" );
		}
	};

}
