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

package com.shatteredpixel.shatteredpixeldungeon.ui.changelist;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.BadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BabyDragonSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlackMarketDealerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CartographerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FrostwingSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GravekeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HalvardSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IjiraqSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MireLurkerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.OldWyrmSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RimeWardenSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SheepSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnowLurkerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnufferSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class Orange_v2_X_Changes {

	private static final int ORANGE = 0xFF9933;

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){
		add_v2_1_Changes(changeInfos);
		add_v2_0_Changes(changeInfos);
	}

	private static ChangeInfo release( ArrayList<ChangeInfo> changeInfos, String version ){
		ChangeInfo changes = new ChangeInfo(version, true, "");
		changes.hardlight(ORANGE);
		changeInfos.add(changes);
		return changes;
	}

	private static ChangeInfo section( ArrayList<ChangeInfo> changeInfos, String key, int color ){
		ChangeInfo changes = new ChangeInfo(Messages.get(ChangesScene.class, key), false, null);
		changes.hardlight(color);
		changeInfos.add(changes);
		return changes;
	}

	private static Image devAvatar(){
		Image avatar = new Image(Assets.Interfaces.ORANGE_AVATAR);
		avatar.scale.set(0.5f);
		return avatar;
	}

	public static void add_v2_1_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v2.1.5");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( HeroSprite.avatar(HeroClass.MAGESEEKER, 1), Messages.get(Orange_v2_X_Changes.class, "v215_seeker_title"),
				Messages.get(Orange_v2_X_Changes.class, "v215_seeker_text")));

		release(changeInfos, "v2.1.4");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( Icons.get(Icons.CHALLENGE_COLOR), Messages.get(Orange_v2_X_Changes.class, "v214_mayhem_title"),
				Messages.get(Orange_v2_X_Changes.class, "v214_mayhem_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v2_X_Changes.class, "v214_descent_title"),
				Messages.get(Orange_v2_X_Changes.class, "v214_descent_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.LANGS), Messages.get(Orange_v2_X_Changes.class, "v214_viet_title"),
				Messages.get(Orange_v2_X_Changes.class, "v214_viet_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V061_BUGFIX, Messages.get(ChangesScene.class, "bugfixes"),
				Messages.get(Orange_v2_X_Changes.class, "v214_fixes_text")));

		release(changeInfos, "v2.1.3");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new SheepSprite(), Messages.get(Orange_v2_X_Changes.class, "v213_floors_title"),
				Messages.get(Orange_v2_X_Changes.class, "v213_floors_text")));

		changes.addButton( new ChangeButton( new Image(Assets.Environment.ORANGE_ROOMS, 0, 0, 16, 16), Messages.get(Orange_v2_X_Changes.class, "v213_rooms_title"),
				Messages.get(Orange_v2_X_Changes.class, "v213_rooms_text")));

		release(changeInfos, "v2.1.2");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v2_X_Changes.class, "v212_region_title"),
				Messages.get(Orange_v2_X_Changes.class, "v212_region_text")));

		changes.addButton( new ChangeButton( BadgeBanner.image(Badges.Badge.LIGHTS_OUT.image), Messages.get(Orange_v2_X_Changes.class, "v212_badge_title"),
				Messages.get(Orange_v2_X_Changes.class, "v212_badge_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new GravekeeperSprite(), Messages.get(Orange_v2_X_Changes.class, "v212_keeper_title"),
				Messages.get(Orange_v2_X_Changes.class, "v212_keeper_text")));

		changes.addButton( new ChangeButton( new SnowLurkerSprite(), Messages.get(Orange_v2_X_Changes.class, "v212_lurker_title"),
				Messages.get(Orange_v2_X_Changes.class, "v212_lurker_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V081_MISC, Messages.get(ChangesScene.class, "misc"),
				Messages.get(Orange_v2_X_Changes.class, "v212_misc_text")));

		release(changeInfos, "v2.1.1");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RITUAL_DAGGER), Messages.get(Orange_v2_X_Changes.class, "v211_dagger_title"),
				Messages.get(Orange_v2_X_Changes.class, "v211_dagger_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SCROLL_FROST), Messages.get(Orange_v2_X_Changes.class, "v211_scrolls_title"),
				Messages.get(Orange_v2_X_Changes.class, "v211_scrolls_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.DISPLAY), Messages.get(Orange_v2_X_Changes.class, "v211_effects_title"),
				Messages.get(Orange_v2_X_Changes.class, "v211_effects_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new RimeWardenSprite(), Messages.get(Orange_v2_X_Changes.class, "v211_warden_title"),
				Messages.get(Orange_v2_X_Changes.class, "v211_warden_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V081_MISC, Messages.get(ChangesScene.class, "misc"),
				Messages.get(Orange_v2_X_Changes.class, "v211_misc_text")));

		release(changeInfos, "v2.1");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new FrostwingSprite(), Messages.get(Orange_v2_X_Changes.class, "v210_frozen_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_frozen_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.THAW_HEART), Messages.get(Orange_v2_X_Changes.class, "v210_frozenboss_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_frozenboss_text")));

		changes.addButton( new ChangeButton( new HalvardSprite(), Messages.get(Orange_v2_X_Changes.class, "v210_halvard_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_halvard_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WAND_BIFROST), Messages.get(Orange_v2_X_Changes.class, "v210_rime_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_rime_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.DISPLAY), Messages.get(Orange_v2_X_Changes.class, "v210_effects_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_effects_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RISING_BLADE), Messages.get(Orange_v2_X_Changes.class, "v210_relic_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_relic_text"),
				Messages.get(Orange_v2_X_Changes.class, "v210_relic_text2")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_SOUL_JAR), Messages.get(Orange_v2_X_Changes.class, "v210_jar_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_jar_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG), Messages.get(Orange_v2_X_Changes.class, "v210_level_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_level_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_SCALE), Messages.get(Orange_v2_X_Changes.class, "v210_gear_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_gear_text")));

		changes.addButton( new ChangeButton( new GnollSprite(), Messages.get(Orange_v2_X_Changes.class, "v210_captive_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_captive_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v2_X_Changes.class, "v210_woolgate_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_woolgate_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GAMBLERS_DIE), Messages.get(Orange_v2_X_Changes.class, "v210_die_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_die_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V081_MISC, Messages.get(ChangesScene.class, "misc"),
				Messages.get(Orange_v2_X_Changes.class, "v210_misc_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V061_BUGFIX, Messages.get(ChangesScene.class, "bugfixes"),
				Messages.get(Orange_v2_X_Changes.class, "v210_fixes_text"),
				Messages.get(Orange_v2_X_Changes.class, "v210_fixes_text2")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CHAMPION_LAUREL), Messages.get(Orange_v2_X_Changes.class, "v210_laurel_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_laurel_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WISHBONE), Messages.get(Orange_v2_X_Changes.class, "v210_trinkets_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_trinkets_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WAND_IMPLOSION), Messages.get(Orange_v2_X_Changes.class, "v210_items_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_items_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARMOR_HUNTRESS), Messages.get(Orange_v2_X_Changes.class, "v210_heroes_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_heroes_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new IjiraqSprite(), Messages.get(Orange_v2_X_Changes.class, "v210_enemies_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_enemies_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.BONE_HALBERD), Messages.get(Orange_v2_X_Changes.class, "v210_nerfs_title"),
				Messages.get(Orange_v2_X_Changes.class, "v210_nerfs_text")));
	}

	public static void add_v2_0_Changes( ArrayList<ChangeInfo> changeInfos ) {

		ChangeInfo changes = release(changeInfos, "v2.0");

		changes.addButton( new ChangeButton( devAvatar(), Messages.get(Orange_v2_X_Changes.class, "v200_dev_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_dev_text")));

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_WHISTLE), Messages.get(Orange_v2_X_Changes.class, "v200_whistle_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_whistle_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WYRMBONE_GREATSWORD), Messages.get(Orange_v2_X_Changes.class, "v200_wyrmbone_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_wyrmbone_text")));

		changes.addButton( new ChangeButton( new OldWyrmSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_wyrm_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_wyrm_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.HOOKBLADE), Messages.get(Orange_v2_X_Changes.class, "v200_weapons_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_weapons_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARMOR_SCALE), Messages.get(Orange_v2_X_Changes.class, "v200_glyphs_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_glyphs_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RING_AMBER), Messages.get(Orange_v2_X_Changes.class, "v200_kinship_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_kinship_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_CENSER), Messages.get(Orange_v2_X_Changes.class, "v200_censer_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_censer_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GAMBLERS_DIE), Messages.get(Orange_v2_X_Changes.class, "v200_die_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_die_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS_BLOOD_MOON), Messages.get(Orange_v2_X_Changes.class, "v200_feelings_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_feelings_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.OMEN_STONE), Messages.get(Orange_v2_X_Changes.class, "v200_omenstone_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_omenstone_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS_GOLD_RUSH), Messages.get(Orange_v2_X_Changes.class, "v200_omenroad_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_omenroad_text")));

		changes.addButton( new ChangeButton( new MireLurkerSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_enemies_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_enemies_text")));

		changes.addButton( new ChangeButton( new CartographerSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_npcs_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_npcs_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS_SECRETS), Messages.get(Orange_v2_X_Changes.class, "v200_rooms_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_rooms_text")));

		changes.addButton( new ChangeButton( new BlackMarketDealerSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_market_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_market_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CURSED_CHEST), Messages.get(Orange_v2_X_Changes.class, "v200_chest_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_chest_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WISHBONE), Messages.get(Orange_v2_X_Changes.class, "v200_wishbone_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_wishbone_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.MOONCAKE), Messages.get(Orange_v2_X_Changes.class, "v200_festival_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_festival_text")));

		Image mayhem = Icons.get(Icons.CHALLENGE_COLOR);
		mayhem.hardlight(2f, 1.1f, 0.4f);
		changes.addButton( new ChangeButton( mayhem, Messages.get(Orange_v2_X_Changes.class, "v200_mayhem_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_mayhem_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.DISPLAY), Messages.get(Orange_v2_X_Changes.class, "v200_ui_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_ui_text")));

		changes.addButton( new ChangeButton( new BabyDragonSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_allies_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_allies_text")));

		changes.addButton( new ChangeButton( new GravekeeperSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_gravekeeper_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_gravekeeper_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG), Messages.get(Orange_v2_X_Changes.class, "v200_oath_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_oath_text")));

		changes.addButton( new ChangeButton( new GhostSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_quests_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_quests_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.PREFS), Messages.get(Orange_v2_X_Changes.class, "v200_qol_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_qol_text")));

		//buffs and nerfs are about whatever changed, a stronger enemy is a buff too
		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_MEDIC_KIT), Messages.get(Orange_v2_X_Changes.class, "v200_medkit_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_medkit_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WAND_FROST), Messages.get(Orange_v2_X_Changes.class, "v200_wands_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_wands_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_CHAINS), Messages.get(Orange_v2_X_Changes.class, "v200_chains_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_chains_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GRAVE_MATCH), Messages.get(Orange_v2_X_Changes.class, "v200_loot_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_loot_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new SnufferSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_snuffer_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_snuffer_text")));

		changes.addButton( new ChangeButton( new IjiraqSprite(), Messages.get(Orange_v2_X_Changes.class, "v200_ijiraq_title"),
				Messages.get(Orange_v2_X_Changes.class, "v200_ijiraq_text")));
	}

}
