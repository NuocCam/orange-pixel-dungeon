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
import com.shatteredpixel.shatteredpixeldungeon.items.quest.HearthLantern;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HalvardSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

import java.util.Locale;

public class Halvard extends Blacksmith {

	{
		spriteClass = HalvardSprite.class;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero || Quest.completed()) return super.interact(c);

		sprite.turnTo( pos, c.pos );

		if (!Quest.given()) {

			String hello = Dungeon.hero.heroClass.name().toLowerCase(Locale.ENGLISH);
			String msg = Messages.get(this, "intro_quest_" + hello)
					+ "\n\n" + Messages.get(this, "intro_quest_start");

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndQuest(Halvard.this, msg) {
						@Override
						public void hide() {
							super.hide();
							handOver();
							GameScene.show(new WndQuest(Halvard.this,
									Messages.get(Halvard.class, "intro_quest_warden")));
						}
					} );
				}
			});

		} else {
			tell(Messages.get(this, "reminder"));
		}

		return true;
	}

	public void handOver(){
		Quest.give();
		HearthLantern lantern = new HearthLantern();
		if (lantern.doPickUp( Dungeon.hero )) {
			GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", lantern.name()) ));
		} else {
			Dungeon.level.drop( lantern, Dungeon.hero.pos ).sprite.drop();
		}
	}

}
