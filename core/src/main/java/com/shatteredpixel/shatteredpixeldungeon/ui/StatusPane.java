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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bifrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.effects.CircleArc;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.DragonWhistle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDragon;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.ColorMath;
import com.watabou.utils.GameMath;

public class StatusPane extends Component {

	private NinePatch bg;
	private Image avatar;
	private Button heroInfo;
	public static float talentBlink;
	private float warning;

	public static final float FLASH_RATE = (float)(Math.PI*1.5f); //1.5 blinks per second

	private int lastTier = 0;

	private Image lostHP;
	private HealthBar.Drain drain = new HealthBar.Drain();
	private Image shieldHP;
	private Image hp;
	private Image bifrost;
	private Image Dot; //a visual darkening over HP and shield that shows total incoming DOT
	private BitmapText hpText;
	private Button heroInfoOnBar;

	//the dragon gets a smaller pane of its own, like a second party member
	private NinePatch petBg;
	private Image petAvatar;
	private int petSub = -1;
	private Button petInfo;
	private Image petHP;
	private BitmapText petHPText;
	private Image petExp;
	private BitmapText petExpText;
	private BitmapText petLevel;
	private BuffIndicator petBuffs;
	private Object pet; //the egg or the baby shown, null hides the pane
	private float petWarning;
	//takes over from the pane once there are two or more
	private AllyBar allies;
	private ArrayList<Object> party = new ArrayList<>();
	private float partyWait = 0;

	private Image exp;
	private BitmapText expText;

	private int lastLvl = -1;

	private BitmapText level;

	private BuffIndicator buffs;
	private Compass compass;

	private BusyIndicator busy;
	private CircleArc counter;

	private boolean large;

	//potentially extends the hero portrait space to avoid some cutouts
	public static float heroPaneExtraWidth = 0;
	private NinePatch heroPaneCutout;
	//potentially shrinks and/or repositions the hp bar to avoid some cutouts
	public static int hpBarMaxWidth = 50;
	private Image hpCutout;
	//potentially adjusts the row(s) of the the buff indicator to avoid some cutouts
	public static float[] buffBarRowMaxWidths;
	public static float[] buffBarRowAdjusts;

	public StatusPane( boolean large ){
		super();

		String asset = Assets.Interfaces.status();

		this.large = large;

		if (large)  bg = new NinePatch( asset, 0, 64, 41, 39, 33, 0, 4, 0 );
		else        bg = new NinePatch( asset, 0,  0, 82, 38, 32, 0, 5, 0 );
		add( bg );

		heroPaneCutout = new NinePatch(asset, 0, 0, 5, 36, 4, 0, 0, 0);
		heroPaneCutout.visible = false;
		add(heroPaneCutout);

		hpCutout = new Image(asset, 90, 0, 12, 9);
		hpCutout.visible = false;
		add(hpCutout);

		heroInfo = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				bg.brightness(1.2f);
				heroPaneCutout.brightness(1.2f);
			}

			@Override
			protected void onPointerUp() {
				bg.resetColor();
				heroPaneCutout.resetColor();
			}

			@Override
			protected void onClick () {
				Camera.main.panTo( Dungeon.hero.sprite.center(), 5f );
				GameScene.show( new WndHero() );
			}
			
			@Override
			public GameAction keyAction() {
				return SPDAction.HERO_INFO;
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
			}
		};
		add(heroInfo);

		avatar = HeroSprite.avatar( Dungeon.hero );
		add( avatar );

		talentBlink = 0;

		compass = new Compass( Statistics.amuletObtained ? Dungeon.level.entrance() : Dungeon.level.exit() );
		add( compass );

		if (large)  lostHP = new Image(asset, 0, 103, 128, 9);
		else        lostHP = new Image(asset, 0, 40, 50, 4);
		add(lostHP);

		if (large)  shieldHP = new Image(asset, 0, 112, 128, 9);
		else        shieldHP = new Image(asset, 0, 44, 50, 4);
		add(shieldHP);

		if (large)  hp = new Image(asset, 0, 103, 128, 9);
		else        hp = new Image(asset, 0, 40, 50, 4);
		add( hp );

		if (large)  bifrost = new Image(asset, 0, 103, 128, 9);
		else        bifrost = new Image(asset, 0, 40, 50, 4);
		bifrost.tint(0xD95FE0, 0.75f);
		add( bifrost );

		if (large)  Dot = new Image(asset, 0, 103, 128, 9);
		else        Dot = new Image(asset, 0, 40, 50, 4);
		Dot.hardlight(0, 0, 0);
		Dot.alpha(0.25f);
		add( Dot );

		hpText = new BitmapText(PixelScene.pixelFont);
		hpText.alpha(0.6f);
		add(hpText);

		heroInfoOnBar = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				bg.brightness(1.2f);
				heroPaneCutout.brightness(1.2f);
			}

			@Override
			protected void onPointerUp() {
				bg.resetColor();
				heroPaneCutout.resetColor();
			}

			@Override
			protected void onClick () {
				Camera.main.panTo( Dungeon.hero.sprite.center(), 5f );
				GameScene.show( new WndHero() );
			}
		};
		add(heroInfoOnBar);

		allies = new AllyBar();
		add( allies );

		if (large)  petBg = new NinePatch( asset, 0, 64, 41, 39, 33, 0, 4, 0 );
		else        petBg = new NinePatch( asset, 0,  0, 82, 38, 32, 0, 5, 0 );
		add( petBg );

		petInfo = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				petBg.brightness(1.2f);
			}

			@Override
			protected void onPointerUp() {
				petBg.resetColor();
			}

			@Override
			protected void onClick () {
				DragonWhistle whistle = Dungeon.hero.belongings.getItem(DragonWhistle.class);
				if (whistle != null && whistle.away != null && whistle.away == pet) {
					//resting, the whistle's window can call it back
					GameScene.show( new WndUseItem( null, whistle ) );
				} else if (pet instanceof BabyDragon) {
					Camera.main.panTo( ((BabyDragon) pet).sprite.center(), 5f );
					GameScene.show( new WndDragon( (BabyDragon) pet, WndDragon.INFO ) );
				} else if (pet instanceof DragonEgg) {
					//its item window, so healing potions can be poured from here
					GameScene.show( new WndUseItem( null, (DragonEgg) pet ) );
				} else if (pet instanceof Mob) {
					Camera.main.panTo( ((Mob) pet).sprite.center(), 5f );
					GameScene.show( new WndInfoMob( (Mob) pet ) );
				}
			}

			@Override
			protected String hoverText() {
				if (pet instanceof Mob)    return Messages.titleCase(((Mob) pet).name());
				else if (pet instanceof DragonEgg) return Messages.titleCase(((DragonEgg) pet).name());
				else                               return null;
			}
		};
		add( petInfo );

		//its hp bar is shorter than yours
		if (large)  petHP = new Image(asset, 38, 103, 90, 9);
		else        petHP = new Image(asset, 14, 40, 36, 4);
		add( petHP );

		petHPText = new BitmapText(PixelScene.pixelFont);
		petHPText.alpha(0.6f);
		add( petHPText );

		if (large)  petExp = new Image(asset, 0, 121, 90, 7);
		else        petExp = new Image(asset, 0, 48, 17, 4);
		add( petExp );

		petExpText = new BitmapText(PixelScene.pixelFont);
		petExpText.hardlight( 0xFFFFAA );
		petExpText.alpha(0.6f);
		add( petExpText );

		petLevel = new BitmapText( PixelScene.pixelFont);
		petLevel.hardlight( 0xFFFFAA );
		add( petLevel );

		petBg.visible = petInfo.visible = petInfo.active = false;
		petHP.visible = petHPText.visible = petExp.visible = petExpText.visible = petLevel.visible = false;

		if (large)  exp = new Image(asset, 0, 121, 128, 7);
		else        exp = new Image(asset, 0, 48, 17, 4);
		add( exp );

		expText = new BitmapText(PixelScene.pixelFont);
		expText.hardlight( 0xFFFFAA );
		expText.alpha(0.6f);
		add(expText);

		level = new BitmapText( PixelScene.pixelFont);
		level.hardlight( 0xFFFFAA );
		add( level );

		buffs = new BuffIndicator( Dungeon.hero, large );
		add( buffs );

		busy = new BusyIndicator();
		add( busy );

		counter = new CircleArc(18, 4.25f);
		counter.color( 0x808080, true );
		counter.show(this, busy.center(), 0f);
	}

	@Override
	protected void layout() {

		height = large ? 39 : 38;

		float heroPaneWidth = 30 + heroPaneExtraWidth;

		bg.x = x + heroPaneExtraWidth;
		bg.y = y;
		if (large)  bg.size( 160, bg.height ); //HP bars must be 128px wide atm
		else        bg.size(hpBarMaxWidth+32, bg.height ); //default max right is 50px health bar + 32

		avatar.x = bg.x - avatar.width / 2f + 15;
		avatar.y = bg.y - avatar.height / 2f + 16;
		PixelScene.align(avatar);

		heroInfo.setRect( x, y, heroPaneWidth, large ? 40 : 36 );

		compass.x = avatar.x + avatar.width / 2f - compass.origin.x;
		compass.y = avatar.y + avatar.height / 2f - compass.origin.y;
		PixelScene.align(compass);

		if (large) {
			exp.x = x + 30;
			exp.y = y + 30;

			hp.x = lostHP.x = shieldHP.x = Dot.x = x + 30;
			hp.y = lostHP.y = shieldHP.y = Dot.y = bifrost.y = y + 19;

			hpText.x = hp.x + (128 - hpText.width())/2f;
			hpText.y = hp.y + 1;
			PixelScene.align(hpText);

			expText.x = exp.x + (128 - expText.width())/2f;
			expText.y = exp.y;
			PixelScene.align(expText);

			heroInfoOnBar.setRect(heroInfo.right(), y + 19, 130, 20);

			//little extra for 14th buff
			buffs.setRect(x + 31, y, 142, 16);

			busy.x = x + bg.width + 1;
			busy.y = y + bg.height - 9;
		} else {
			exp.x = x+2;
			exp.y = y+30;

			if (heroPaneExtraWidth > 0){
				heroPaneCutout.visible = true;
				heroPaneCutout.x = x;
				heroPaneCutout.y = y;
				heroPaneCutout.size(heroPaneExtraWidth+4, heroPaneCutout.height);
			}

			float hpleft = x + heroPaneWidth;
			if (hpBarMaxWidth < 82){
				//the class variable assumes the left of the bar can't move, but we can inset it 9px
				int hpWidth = (int)hpBarMaxWidth;
				if (hpWidth <= 41){
					hpleft -= 9;
					hpWidth += 9;
					hpCutout.visible = true;
					hpCutout.x = hpleft - 2;
					hpCutout.y = y;
				}
				hp.frame(50-hpWidth, 40, 50, 4);
				lostHP.frame(50-hpWidth, 40, 50, 4);
				bifrost.frame(50-hpWidth, 40, 50, 4);
				shieldHP.frame(50-hpWidth, 44, 50, 4);
			}

			hp.x = lostHP.x = shieldHP.x = Dot.x = hpleft;
			hp.y = lostHP.y = shieldHP.y = Dot.y = bifrost.y = y + 2;

			hpText.scale.set(PixelScene.align(0.5f));
			hpText.x = hp.x + 1;
			hpText.y = hp.y + (hp.height - (hpText.baseLine()+hpText.scale.y))/2f;
			hpText.y -= 0.001f; //prefer to be slightly higher
			PixelScene.align(hpText);

			expText.scale.set(PixelScene.align(0.5f));
			expText.x = exp.x + 1;
			expText.y = exp.y + (exp.height - (expText.baseLine()+expText.scale.y))/2f;
			expText.y -= 0.001f; //prefer to be slightly higher
			PixelScene.align(expText);

			heroInfoOnBar.setRect(heroInfo.right(), y, 50, 9);

			if (buffBarRowMaxWidths != null){
				buffs.rowWidthLimits = buffBarRowMaxWidths;
			}
			if (buffBarRowAdjusts != null){
				buffs.rowHeightAdjusts = buffBarRowAdjusts;
			}
			buffs.setRect( x + heroPaneWidth + 1, y + 8, 55, 16 );

			busy.x = x + 1;
			busy.y = y + 37;
		}

		//under yours, or above it on the large interface where yours is at the bottom
		petBg.x = bg.x;
		if (large) {
			petBg.y = y - 39;
			petBg.size( 122, petBg.height );
		} else {
			petBg.y = y + 39;
			petBg.size( 68, petBg.height );
		}
		petInfo.setRect( petBg.x, petBg.y, 30, large ? 39 : 36 );
		allies.setPos( bg.x + 1, large ? y - 27 : y + 39 );

		if (petAvatar != null) {
			petAvatar.x = petBg.x + 15 - petAvatar.width / 2f;
			petAvatar.y = petBg.y + 16 - petAvatar.height / 2f;
			PixelScene.align(petAvatar);
		}

		petHP.x = petBg.x + 30;
		if (large) {
			petHP.y = petBg.y + 19;
			petExp.x = petBg.x + 30;
			petExp.y = petBg.y + 30;

			petHPText.y = petHP.y + 1;
			petExpText.y = petExp.y;

			if (petBuffs != null) petBuffs.setRect( petBg.x + 31, petBg.y, 142, 16 );
		} else {
			petHP.y = petBg.y + 2;
			petExp.x = petBg.x + 2;
			petExp.y = petBg.y + 30;

			petHPText.scale.set(PixelScene.align(0.5f));
			petHPText.x = petHP.x + 1;
			petHPText.y = petHP.y + (petHP.height - (petHPText.baseLine()+petHPText.scale.y))/2f;
			petHPText.y -= 0.001f; //prefer to be slightly higher
			PixelScene.align(petHPText);

			petExpText.scale.set(PixelScene.align(0.5f));
			petExpText.x = petExp.x + 1;
			petExpText.y = petExp.y + (petExp.height - (petExpText.baseLine()+petExpText.scale.y))/2f;
			petExpText.y -= 0.001f;
			PixelScene.align(petExpText);

			if (petBuffs != null) petBuffs.setRect( petBg.x + 31, petBg.y + 8, 55, 16 );
		}

		counter.point(busy.center());
	}

	//how far the panes reach above this one's top
	public float extraHeight(){
		if (large && pet != null) return 39;
		if (large && allies.visible) return 27;
		return 0;
	}

	//where the dragon's pane ends, 0 if its not in the way up top
	public float petBottom(){
		if (!large && pet != null) return petBg.y + petBg.height;
		if (!large && allies.visible) return allies.bottom();
		return 0;
	}

	public float petRight(){
		if (allies.visible) return allies.right();
		return petBg.x + petBg.width();
	}

	private static final int[] warningColors = new int[]{0x660000, 0xCC0000, 0x660000};

	private int oldHP = 0;
	private int oldShield = 0;
	private int oldMax = 0;

	@Override
	public void update() {
		super.update();
		
		int health = Dungeon.hero.HP;
		int shield = Dungeon.hero.shielding();
		int incomingDOT = Dungeon.hero.incomingDOT();
		int max = Dungeon.hero.HT;

		if (!Dungeon.hero.isAlive()) {
			avatar.tint(0x000000, 0.5f);
		} else if ((health/(float)max) < 0.334f) {
			warning += Game.elapsed * 5f *(0.4f - (health/(float)max));
			warning %= 1f;
			avatar.tint(ColorMath.interpolate(warning, warningColors), 0.5f );
		} else if (talentBlink > 0.33f){ //stops early so it doesn't end in the middle of a blink
			talentBlink -= Game.elapsed;
			avatar.tint(1, 1, 0, (float)Math.abs(Math.cos(talentBlink*FLASH_RATE))/2f);
		} else {
			avatar.resetColor();
		}

		float healthPercent = health/(float)max;
		float shieldPercent = shield/(float)max;
		float DOTPercent    = incomingDOT/(float)max;
		drain.update(health, max);
		float lostPercent   = (drain.level - health)/max;
		Bifrost frost = Dungeon.hero.buff(Bifrost.class);
		float bifrostPercent = frost == null ? 0 : frost.left()/(float)max;

		if (healthPercent + shieldPercent > 1f){
			float excess = healthPercent + shieldPercent;
			healthPercent /= excess;
			shieldPercent /= excess;
			DOTPercent    /= excess;
			bifrostPercent /= excess;
		}

		hp.scale.x = healthPercent;
		shieldHP.scale.x = healthPercent + shieldPercent;
		lostHP.scale.x = Math.min(1, shieldHP.scale.x + lostPercent);
		lostHP.tint(drain.white() ? 0xFFFFFF : 0xFFC04D, 1);
		Dot.scale.x = Math.min(DOTPercent, shieldHP.scale.x);
		Dot.x = shieldHP.x + shieldHP.width() - Dot.width();
		bifrost.scale.x = Math.min(bifrostPercent, healthPercent);
		bifrost.x = hp.x + hp.width() - bifrost.width();
		bifrost.visible = bifrostPercent > 0;

		if (oldHP != health || oldShield != shield || oldMax != max){
			if (shield <= 0) {
				hpText.text(health + "/" + max);
			} else {
				hpText.text(health + "+" + shield + "/" + max);
			}
			oldHP = health;
			oldShield = shield;
			oldMax = max;
		}

		//one ally gets the pane, two or more get a row of portraits
		//four times a second is plenty, this walks every creature on the floor
		if ((partyWait -= Game.elapsed) <= 0) {
			party = AllyBar.find();
			partyWait = 0.25f;
		}
		Object found = null;
		boolean resting = false;
		if (party.size() == 1) {
			found = party.get(0);
			resting = found instanceof AdultDragon && !Dungeon.level.mobs.contains(found);
		}
		if (partyWait == 0.25f && allies.show( party.size() >= 2 ? party : null )) {
			layout();
			GameScene.layoutTags();
		}

		//the grown dragon changes its looks once it has a subclass, the egg with its colour
		int sub = found instanceof BabyDragon ? ((BabyDragon) found).subclass : -1;
		if (found instanceof DragonEgg) sub = ((DragonEgg) found).kind;
		if (found != pet || sub != petSub) {
			pet = found;
			petSub = sub;

			if (petAvatar != null) {
				remove(petAvatar);
				petAvatar.destroy();
				petAvatar = null;
			}
			if (petBuffs != null) {
				BuffIndicator.setPetInstance(null);
				remove(petBuffs);
				petBuffs.destroy();
				petBuffs = null;
			}
			if (pet instanceof DragonEgg) {
				petAvatar = new ItemSprite( ((DragonEgg) pet).image() );
				add(petAvatar);
			} else if (pet instanceof BabyDragon) {
				//the grown one is too big for the box, so just its head
				if (pet instanceof AdultDragon) petAvatar = new Image( BabyDragon.sheetFor( ((BabyDragon) pet).kind, sub ), 19, 0, 15, 16 );
				else                            petAvatar = ((BabyDragon) pet).sprite();
				add(petAvatar);
				petBuffs = new BuffIndicator( (BabyDragon) pet, large );
				BuffIndicator.setPetInstance(petBuffs);
				add(petBuffs);
			} else if (pet instanceof Mob) {
				petAvatar = ((Mob) pet).sprite();
				petAvatar.scale.set( Math.min( 1f, 24f / Math.max( petAvatar.width, petAvatar.height ) ) );
				add(petAvatar);
			}

			petBg.visible = petInfo.visible = petInfo.active = pet != null;
			petHP.visible = petHPText.visible = pet != null;
			//only the egg and the dragon have an age to show
			petExp.visible = petExpText.visible = petLevel.visible = pet instanceof DragonEgg || pet instanceof BabyDragon;
			layout();
			//the game log and boss bar may need to move
			GameScene.layoutTags();
		}

		if (pet != null) {
			int petHealth, petShield = 0, petMax, petAge, petAgeExp;
			if (pet instanceof DragonEgg) {
				petHealth = ((DragonEgg) pet).hp();
				petShield = ((DragonEgg) pet).shield;
				petMax = ((DragonEgg) pet).maxHp();
				petAge = ((DragonEgg) pet).age;
				petAgeExp = ((DragonEgg) pet).ageExp;
			} else if (pet instanceof BabyDragon) {
				petHealth = ((BabyDragon) pet).HP;
				petShield = ((BabyDragon) pet).shielding();
				petMax = ((BabyDragon) pet).HT;
				petAge = ((BabyDragon) pet).age;
				petAgeExp = ((BabyDragon) pet).ageExp;
			} else {
				petHealth = ((Mob) pet).HP;
				petShield = ((Mob) pet).shielding();
				petMax = ((Mob) pet).HT;
				petAge = 0;
				petAgeExp = 0;
			}

			float petPercent = Math.max(0, petHealth / (float)petMax);
			petHP.scale.x = Math.min(1, petPercent);

			//the xp bar and level box are its age
			if (!(pet instanceof DragonEgg || pet instanceof BabyDragon)) {
				petExp.scale.x = 0;
				petExpText.text("");
			} else if (petAge >= BabyDragon.MAX_AGE || (petAge >= 21 && !(pet instanceof AdultDragon))) {
				petExp.scale.x = 1;
				petExpText.text("MAX");
			} else if (pet instanceof DragonEgg && petAge >= 7) {
				//ready to hatch, this is what it has stored
				petExp.scale.x = 1;
				petExpText.text("+" + petAgeExp);
			} else {
				petExp.scale.x = Math.min(1, petAgeExp / (float)BabyDragon.maxExp(petAge, pet instanceof DragonEgg ? ((DragonEgg) pet).kind : ((BabyDragon) pet).kind));
				petExpText.text(petAgeExp + "/" + BabyDragon.maxExp(petAge, pet instanceof DragonEgg ? ((DragonEgg) pet).kind : ((BabyDragon) pet).kind));
			}

			if (petShield <= 0) petHPText.text(petHealth + "/" + petMax);
			else                petHPText.text(petHealth + "+" + petShield + "/" + petMax);
			petHPText.measure();
			petExpText.measure();

			if (large){
				petHPText.x = petHP.x + (90 - petHPText.width())/2f;
				petExpText.x = petExp.x + (90 - petExpText.width())/2f;
				petLevel.text( "lv. " + petAge );
				petLevel.measure();
				petLevel.x = petBg.x + (30f - petLevel.width()) / 2f;
				petLevel.y = petBg.y + 33f - petLevel.baseLine() / 2f;
			} else {
				petLevel.text( Integer.toString( petAge ) );
				petLevel.measure();
				petLevel.x = petBg.x + 25.5f - petLevel.width() / 2f;
				petLevel.y = petBg.y + 31.0f - petLevel.baseLine() / 2f;
			}
			PixelScene.align(petLevel);

			if (petPercent < 0.3f) {
				petWarning += Game.elapsed * 5f *(0.4f - petPercent);
				petWarning %= 1f;
				petAvatar.tint(ColorMath.interpolate(petWarning, warningColors), 0.5f );
			} else {
				petAvatar.resetColor();
			}

			//greyed out while it rests
			if (resting) petAvatar.alpha( 0.4f );
			if (petBuffs != null) petBuffs.visible = !resting;
		}

		if (large) {
			exp.scale.x = (128 / exp.width) * Dungeon.hero.exp / Dungeon.hero.maxExp();

			hpText.measure();
			hpText.x = hp.x + (128 - hpText.width())/2f;

			expText.text(Dungeon.hero.exp + "/" + Dungeon.hero.maxExp());
			expText.measure();
			expText.x = hp.x + (128 - expText.width())/2f;

		} else {
			exp.scale.x = ((17 + heroPaneExtraWidth) / exp.width) * Dungeon.hero.exp / Dungeon.hero.maxExp();
			expText.text(Dungeon.hero.exp + "/" + Dungeon.hero.maxExp());
		}

		if (Dungeon.hero.lvl != lastLvl) {

			if (lastLvl != -1) {
				showStarParticles();
			}

			lastLvl = Dungeon.hero.lvl;

			if (large){
				level.text( "lv. " + lastLvl );
				level.measure();
				level.x = x + (30f - level.width()) / 2f;
				level.y = y + 33f - level.baseLine() / 2f;
			} else {
				level.text( Integer.toString( lastLvl ) );
				level.measure();
				level.x = x + heroPaneExtraWidth + 25.5f - level.width() / 2f;
				level.y = y + 31.0f - level.baseLine() / 2f;
			}
			PixelScene.align(level);
		}

		int tier = Dungeon.hero.tier();
		if (tier != lastTier) {
			lastTier = tier;
			avatar.copy( HeroSprite.avatar( Dungeon.hero ) );
		}

		counter.setSweep((1f - Actor.now()%1f)%1f);
	}

	public void updateAvatar(){
		avatar.copy( HeroSprite.avatar( Dungeon.hero ) );
	}

	public void alpha( float value ){
		value = GameMath.gate(0, value, 1f);
		bg.alpha(value);
		heroPaneCutout.alpha(value);
		hpCutout.alpha(value);
		avatar.alpha(value);
		shieldHP.alpha(value);
		lostHP.alpha(value);
		hp.alpha(value);
		bifrost.alpha(value);
		hpText.alpha(0.6f*value);
		petBg.alpha(value);
		if (petAvatar != null) petAvatar.alpha(value);
		petHP.alpha(value);
		petHPText.alpha(0.6f*value);
		petExp.alpha(value);
		petExpText.alpha(0.6f*value);
		petLevel.alpha(value);
		exp.alpha(value);
		if (expText != null) expText.alpha(0.6f*value);
		level.alpha(value);
		compass.alpha(value);
		busy.alpha(value);
		counter.alpha(value);
	}

	public void showStarParticles(){
		Emitter emitter = (Emitter)recycle( Emitter.class );
		emitter.revive();
		emitter.pos( avatar.center() );
		emitter.burst( Speck.factory( Speck.STAR ), 12 );
	}

}
