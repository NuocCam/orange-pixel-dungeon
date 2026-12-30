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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mageseeker.HoldTheGate;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobPart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.GlacierGolem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.Hailcaller;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeWarden;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.Kamikaze;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.TaciteGlaive;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//what the kindled mageseeker has swallowed, each echo is one bolt from his eye
public class Echoes extends Buff implements ActionIndicator.Action {

	{
		type = buffType.POSITIVE;
	}

	//the element of the last spell which hit him, for borrowed fire
	private static final int NONE = 0, FIRE = 1, FROST = 2, LIGHTNING = 3;

	//the damage of his bolts, magic like any other
	public static class Bolt {}

	public int count = 0;
	private int attacks = 0;
	private int element = NONE;
	//the wand which was paid for with an echo and is zapping now
	public Wand overcharged;

	public static int max( Hero hero ){
		return hero.lvl >= 20 ? 4 : 3;
	}

	public static void gain( Hero hero ){
		Echoes echoes = Buff.affect(hero, Echoes.class);
		if (echoes.count < max(hero)){
			echoes.count++;
			echoes.update();
		} else if (hero.hasTalent(Talent.OVERFLOW)){
			//2/4/6 shielding, which doesn't pile up
			int shield = 2*hero.pointsInTalent(Talent.OVERFLOW);
			Buff.affect(hero, Barrier.class).setShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
		}
	}

	//a melee attack on a real enemy, asked once for each
	public static void onAttack( Hero hero, boolean hit ){
		if (hero.belongings.abilityWeapon instanceof TaciteGlaive){
			//tacite rush gives one for the whole swing
			if (hit && !((TaciteGlaive) hero.belongings.abilityWeapon).spent) gain(hero);
		} else if (hero.belongings.attackingWeapon() instanceof TaciteGlaive){
			Echoes echoes = Buff.affect(hero, Echoes.class);
			//after as many attacks as the strike needs, the next hit gives one
			if (hit && echoes.attacks >= (hero.lvl >= 20 ? 1 : hero.lvl >= 10 ? 2 : 3)){
				echoes.attacks = 0;
				gain(hero);
			} else {
				echoes.attacks++;
			}
		}
	}

	//enemy magic hit him
	public static void swallow( Hero hero, Object src ){
		Echoes echoes = Buff.affect(hero, Echoes.class);
		if (src instanceof Kamikaze.Blast){
			echoes.element = FIRE;
		} else if (src instanceof Hailcaller.Hail || src instanceof GlacierGolem.Gust || src instanceof RimeWarden.Quench){
			echoes.element = FROST;
		} else if (src instanceof DM100.LightningBolt){
			echoes.element = LIGHTNING;
		} else {
			echoes.element = NONE;
		}
		gain(hero);
	}

	public static void overcharge( Hero hero, Wand wand ){
		Echoes echoes = hero.buff(Echoes.class);
		if (echoes != null && echoes.count > 0 && hero.hasTalent(Talent.OVERCHARGE)){
			echoes.count--;
			echoes.overcharged = wand;
			echoes.update();
		}
	}

	private void update(){
		if (count > 0){
			ActionIndicator.setAction(this);
		} else {
			ActionIndicator.clearAction(this);
		}
		BuffIndicator.refreshHero();
	}

	public void look( Hero hero, int cell ){
		Char enemy = Actor.findChar(cell);
		if (count <= 0 || enemy == null || enemy.alignment != Char.Alignment.ENEMY
				|| hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[cell]){
			GLog.w(Messages.get(TaciteGlaive.class, "ability_no_target"));
			return;
		}
		Ballistica aim = new Ballistica(hero.pos, cell, Ballistica.STOP_TARGET);
		for (int c : aim.subPath(1, aim.dist)){
			if (Blob.volumeAt(c, HoldTheGate.Gate.class) > 0){
				GLog.w(Messages.get(this, "gate"));
				return;
			}
		}

		hero.busy();
		hero.sprite.zap(cell);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
		QuickSlotButton.target(enemy);
		MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.MAGIC_MISSILE, hero.sprite, cell, new Callback() {
			@Override
			public void call() {
				bolt(hero, enemy);
				Invisibility.dispel();
				hero.spendAndNext(Actor.TICK);
			}
		});
	}

	//never misses and armor doesn't lower it
	private void bolt( Hero hero, Char enemy ){
		count--;
		update();

		ArrayList<Char> hit = new ArrayList<>();
		hit.add(MobPart.body(enemy));
		if (hero.hasTalent(Talent.PIERCING_GAZE)){
			Ballistica line = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_SOLID);
			for (int cell : line.subPath(1, line.dist)){
				Char ch = Actor.findChar(cell);
				if (hit.size() <= hero.pointsInTalent(Talent.PIERCING_GAZE) && ch != null
						&& ch.alignment == Char.Alignment.ENEMY && !hit.contains(MobPart.body(ch))){
					hit.add(MobPart.body(ch));
				}
			}
		}

		int burns = NONE;
		if (element != NONE && hero.hasTalent(Talent.BORROWED_FIRE)
				&& Random.Float() < hero.pointsInTalent(Talent.BORROWED_FIRE)/3f){
			burns = element;
		}

		boolean killed = false;
		for (Char ch : hit){
			//2+lvl/2 to 8+lvl, and 5/10/15% more for every echo left
			int dmg = Random.NormalIntRange(2 + hero.lvl/2, 8 + hero.lvl);
			dmg = Math.round(dmg * (1f + 0.05f*hero.pointsInTalent(Talent.RISING_FLAME)*count));
			ch.damage(dmg, new Bolt());
			if (!ch.isAlive()){
				killed = true;
			} else if (burns == FIRE){
				Buff.affect(ch, Burning.class).reignite(ch);
			} else if (burns == FROST){
				Buff.prolong(ch, Chill.class, 3f);
			}
			if (burns == LIGHTNING && ch == hit.get(0)){
				arc(hero, ch, hit, Math.round(dmg/2f));
			}
		}

		//33/67/100% to get the echo back
		if (killed && hero.hasTalent(Talent.LAST_GLANCE)
				&& Random.Float() < hero.pointsInTalent(Talent.LAST_GLANCE)/3f){
			gain(hero);
		}
	}

	//once more, to the closest other enemy within 2 tiles
	private void arc( Hero hero, Char from, ArrayList<Char> hit, int dmg ){
		PathFinder.buildDistanceMap(from.pos, BArray.not(Dungeon.level.solid, null), 2);
		Char next = null;
		for (Char ch : Actor.chars()){
			if (ch.alignment == Char.Alignment.ENEMY && !hit.contains(MobPart.body(ch))
					&& PathFinder.distance[ch.pos] != Integer.MAX_VALUE
					&& (next == null || PathFinder.distance[ch.pos] < PathFinder.distance[next.pos])){
				next = ch;
			}
		}
		if (next != null){
			hero.sprite.parent.addToFront(new Lightning(DungeonTilemap.tileCenterToWorld(from.pos),
					DungeonTilemap.tileCenterToWorld(next.pos), null));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			next.damage(dmg, new Bolt());
		}
	}

	@Override
	public void detach() {
		super.detach();
		ActionIndicator.clearAction(this);
	}

	@Override
	public int icon() {
		return count > 0 ? BuffIndicator.ECHOES : BuffIndicator.NONE;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(count);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", count, max((Hero) target));
	}

	private static final String COUNT = "count";
	private static final String ATTACKS = "attacks";
	private static final String ELEMENT = "element";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(COUNT, count);
		bundle.put(ATTACKS, attacks);
		bundle.put(ELEMENT, element);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		count = bundle.getInt(COUNT);
		attacks = bundle.getInt(ATTACKS);
		element = bundle.getInt(ELEMENT);
		if (count > 0) ActionIndicator.setAction(this);
	}

	@Override
	public String actionName() {
		return Messages.get(this, "action");
	}

	@Override
	public int actionIcon() {
		return HeroIcon.KINDLED;
	}

	@Override
	public Visual secondaryVisual() {
		BitmapText txt = new BitmapText(PixelScene.pixelFont);
		txt.text(Integer.toString(count));
		txt.hardlight(CharSprite.POSITIVE);
		txt.measure();
		return txt;
	}

	@Override
	public int indicatorColor() {
		return 0x2F6FB5;
	}

	@Override
	public void doAction() {
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell != null) look(Dungeon.hero, cell);
			}

			@Override
			public String prompt() {
				return Messages.get(TaciteGlaive.class, "prompt");
			}
		});
	}

}
