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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.graveyard.DeadKeeper;
import com.shatteredpixel.shatteredpixeldungeon.levels.graveyard.CandleVisual;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BoarSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeadKeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnufferSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HunterSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IjiraqSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FakePastySprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GoldThiefSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GravekeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SlasherSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VeskSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WardenGhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ToadSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BabyDragonSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AmalgamSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AshImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LeechSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BloodShrineSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RustMiteSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnitchSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WardsmithSprite;
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;

public class Orange_v1_X_Changes {

	private static final int ORANGE = 0xFF9933;

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){
		add_v1_10_Changes(changeInfos);
		add_v1_9_Changes(changeInfos);
		add_v1_8_Changes(changeInfos);
		add_v1_7_Changes(changeInfos);
		add_v1_6_Changes(changeInfos);
		add_v1_5_Changes(changeInfos);
		add_v1_4_Changes(changeInfos);
		add_v1_3_Changes(changeInfos);
		add_v1_2_Changes(changeInfos);
		add_v1_1_Changes(changeInfos);
		add_v1_0_Changes(changeInfos);
	}

	//every release gets its own full width heading, so nothing looks like it belongs to the one above
	private static void release( ArrayList<ChangeInfo> changeInfos, String version ){
		ChangeInfo changes = new ChangeInfo(version, true, "");
		changes.hardlight(ORANGE);
		changeInfos.add(changes);
	}

	private static ChangeInfo section( ArrayList<ChangeInfo> changeInfos, String key, int color ){
		ChangeInfo changes = new ChangeInfo(Messages.get(ChangesScene.class, key), false, null);
		changes.hardlight(color);
		changeInfos.add(changes);
		return changes;
	}

	public static void add_v1_10_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.10.0");

		ChangeInfo changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new BabyDragonSprite(), Messages.get(Orange_v1_X_Changes.class, "v1100_dragon_title"),
				Messages.get(Orange_v1_X_Changes.class, "v1100_dragon_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v1_X_Changes.class, "v1100_hidden_title"),
				Messages.get(Orange_v1_X_Changes.class, "v1100_hidden_text")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GOLD), Messages.get(Orange_v1_X_Changes.class, "v1100_loot_title"),
				Messages.get(Orange_v1_X_Changes.class, "v1100_loot_text")));

		changes.addButton( new ChangeButton( new BoarSprite(), Messages.get(Orange_v1_X_Changes.class, "v1100_jungle_title"),
				Messages.get(Orange_v1_X_Changes.class, "v1100_jungle_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SKULL_CHALICE), Messages.get(Orange_v1_X_Changes.class, "v1100_items_title"),
				Messages.get(Orange_v1_X_Changes.class, "v1100_items_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.STONE_ENCHANT), Messages.get(Orange_v1_X_Changes.class, "v1100_enchants_title"),
				Messages.get(Orange_v1_X_Changes.class, "v1100_enchants_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v1100_mayhem_title"),
				Messages.get(Orange_v1_X_Changes.class, "v1100_mayhem_text")));
	}

	public static void add_v1_9_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.9.5");

		ChangeInfo changes = section(changeInfos, "bugfixes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new BabyDragonSprite(), Messages.get(Orange_v1_X_Changes.class, "v195_dragon_title"),
				Messages.get(Orange_v1_X_Changes.class, "v195_dragon_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v195_mayhem_title"),
				Messages.get(Orange_v1_X_Changes.class, "v195_mayhem_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v195_fixes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v195_fixes_text")));

		release(changeInfos, "v1.9.4");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG_SHADOW), Messages.get(Orange_v1_X_Changes.class, "v194_shadow_title"),
				Messages.get(Orange_v1_X_Changes.class, "v194_shadow_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.MERC_CONTRACT), Messages.get(Orange_v1_X_Changes.class, "v194_merc_title"),
				Messages.get(Orange_v1_X_Changes.class, "v194_merc_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v194_mayhem_title"),
				Messages.get(Orange_v1_X_Changes.class, "v194_mayhem_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v194_retired_title"),
				Messages.get(Orange_v1_X_Changes.class, "v194_retired_text")));

		release(changeInfos, "v1.9.3");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_SOUL_JAR), Messages.get(Orange_v1_X_Changes.class, "v193_jar_title"),
				Messages.get(Orange_v1_X_Changes.class, "v193_jar_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.REVIVE_POTION), Messages.get(Orange_v1_X_Changes.class, "v193_revive_title"),
				Messages.get(Orange_v1_X_Changes.class, "v193_revive_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_BONE), Messages.get(Orange_v1_X_Changes.class, "v193_body_title"),
				Messages.get(Orange_v1_X_Changes.class, "v193_body_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v193_allies_title"),
				Messages.get(Orange_v1_X_Changes.class, "v193_allies_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new BabyDragonSprite(), Messages.get(Orange_v1_X_Changes.class, "v193_nerfs_title"),
				Messages.get(Orange_v1_X_Changes.class, "v193_nerfs_text")));

		changes = section(changeInfos, "bugfixes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v193_fixes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v193_fixes_text")));

		release(changeInfos, "v1.9.2");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new BabyDragonSprite(), Messages.get(Orange_v1_X_Changes.class, "v192_talents_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_talents_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v1_X_Changes.class, "v192_vault_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_vault_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_FEED), Messages.get(Orange_v1_X_Changes.class, "v192_feed_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_feed_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_BONE), Messages.get(Orange_v1_X_Changes.class, "v192_bone_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_bone_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHALLENGE_COLOR), Messages.get(Orange_v1_X_Changes.class, "v192_augments_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_augments_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG), Messages.get(Orange_v1_X_Changes.class, "v192_egg_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_egg_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v192_mayhem_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_mayhem_text")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG_FROST), Messages.get(Orange_v1_X_Changes.class, "v192_safe_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_safe_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new BabyDragonSprite(), Messages.get(Orange_v1_X_Changes.class, "v192_nerfs_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_nerfs_text")));

		changes = section(changeInfos, "bugfixes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v192_fixes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v192_fixes_text")));

		release(changeInfos, "v1.9.1");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( Icons.get(Icons.CHALLENGE_COLOR), Messages.get(Orange_v1_X_Changes.class, "v191_mayhem_title"),
				Messages.get(Orange_v1_X_Changes.class, "v191_mayhem_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v1_X_Changes.class, "v191_floors_title"),
				Messages.get(Orange_v1_X_Changes.class, "v191_floors_text")));

		changes.addButton( new ChangeButton( new LeechSprite(), Messages.get(Orange_v1_X_Changes.class, "v191_leech_title"),
				Messages.get(Orange_v1_X_Changes.class, "v191_leech_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RIFT_BOMB), Messages.get(Orange_v1_X_Changes.class, "v191_rift_title"),
				Messages.get(Orange_v1_X_Changes.class, "v191_rift_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CHAMPION_LAUREL), Messages.get(Orange_v1_X_Changes.class, "v191_laurel_title"),
				Messages.get(Orange_v1_X_Changes.class, "v191_laurel_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG), Messages.get(Orange_v1_X_Changes.class, "v191_oath_title"),
				Messages.get(Orange_v1_X_Changes.class, "v191_oath_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v191_hidden_title"),
				Messages.get(Orange_v1_X_Changes.class, "v191_hidden_text")));

	}

	public static void add_v1_8_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.8.1");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new AshImpSprite(), Messages.get(Orange_v1_X_Changes.class, "v181_ashimp_title"),
				Messages.get(Orange_v1_X_Changes.class, "v181_ashimp_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_WHISTLE), Messages.get(Orange_v1_X_Changes.class, "v181_dragon_title"),
				Messages.get(Orange_v1_X_Changes.class, "v181_dragon_text")));

		release(changeInfos, "v1.8.0");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new RustMiteSprite(), Messages.get(Orange_v1_X_Changes.class, "v180_rustmite_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_rustmite_text")));

		changes.addButton( new ChangeButton( new SnitchSprite(), Messages.get(Orange_v1_X_Changes.class, "v180_snitch_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_snitch_text")));

		changes.addButton( new ChangeButton( new WardsmithSprite(), Messages.get(Orange_v1_X_Changes.class, "v180_wardsmith_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_wardsmith_text")));

		changes.addButton( new ChangeButton( new BloodShrineSprite(), Messages.get(Orange_v1_X_Changes.class, "v180_bloodshrine_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_bloodshrine_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GOLDEN_KEY), Messages.get(Orange_v1_X_Changes.class, "v180_vault_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_vault_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CALTROPS), Messages.get(Orange_v1_X_Changes.class, "v180_caltrops_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_caltrops_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CHARGING_HORN), Messages.get(Orange_v1_X_Changes.class, "v180_horn_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_horn_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_SCALE), Messages.get(Orange_v1_X_Changes.class, "v180_scale_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_scale_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.dragonGear(ItemSpriteSheet.DRAGON_HEARTSTONE, 2)), Messages.get(Orange_v1_X_Changes.class, "v180_storm_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_storm_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG), Messages.get(Orange_v1_X_Changes.class, "v180_feed_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_feed_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES), Messages.get(Orange_v1_X_Changes.class, "v180_fixes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_fixes_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new IjiraqSprite(), Messages.get(Orange_v1_X_Changes.class, "v180_ijiraq_title"),
				Messages.get(Orange_v1_X_Changes.class, "v180_ijiraq_text")));

	}

	public static void add_v1_7_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.7.0");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CHAMPION_SPOILS), Messages.get(Orange_v1_X_Changes.class, "v170_champions_title"),
				Messages.get(Orange_v1_X_Changes.class, "v170_champions_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CHAMPION_DRAUGHT), Messages.get(Orange_v1_X_Changes.class, "v170_draught_title"),
				Messages.get(Orange_v1_X_Changes.class, "v170_draught_text")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new AmalgamSprite(), Messages.get(Orange_v1_X_Changes.class, "v170_amalgam_title"),
				Messages.get(Orange_v1_X_Changes.class, "v170_amalgam_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new IjiraqSprite(), Messages.get(Orange_v1_X_Changes.class, "v170_ijiraq_title"),
				Messages.get(Orange_v1_X_Changes.class, "v170_ijiraq_text")));

	}

	public static void add_v1_6_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.6.1");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v1_X_Changes.class, "v161_hidden_title"),
				Messages.get(Orange_v1_X_Changes.class, "v161_hidden_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SWORD), Messages.get(Orange_v1_X_Changes.class, "v161_art_title"),
				Messages.get(Orange_v1_X_Changes.class, "v161_art_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.NUTCRACKER), Messages.get(Orange_v1_X_Changes.class, "v161_rename_title"),
				Messages.get(Orange_v1_X_Changes.class, "v161_rename_text")));

		release(changeInfos, "v1.6.0");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v1_X_Changes.class, "v160_woolgate_title"),
				Messages.get(Orange_v1_X_Changes.class, "v160_woolgate_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GAMBLERS_AXE), Messages.get(Orange_v1_X_Changes.class, "v160_relics_title"),
				Messages.get(Orange_v1_X_Changes.class, "v160_relics_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG_FROST), Messages.get(Orange_v1_X_Changes.class, "v160_colours_title"),
				Messages.get(Orange_v1_X_Changes.class, "v160_colours_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.STYLUS), Messages.get(Orange_v1_X_Changes.class, "v160_enchants_title"),
				Messages.get(Orange_v1_X_Changes.class, "v160_enchants_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.JOURNAL), Messages.get(Orange_v1_X_Changes.class, "v160_journal_title"),
				Messages.get(Orange_v1_X_Changes.class, "v160_journal_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.INFO), Messages.get(Orange_v1_X_Changes.class, "v160_pools_title"),
				Messages.get(Orange_v1_X_Changes.class, "v160_pools_text")));

	}

	public static void add_v1_5_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.5.0");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS), Messages.get(Orange_v1_X_Changes.class, "v150_floors_title"),
				Messages.get(Orange_v1_X_Changes.class, "v150_floors_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GOLD, new ItemSprite.Glowing(0x8800FF)), Messages.get(Orange_v1_X_Changes.class, "v150_hoard_title"),
				Messages.get(Orange_v1_X_Changes.class, "v150_hoard_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DRAGON_EGG), Messages.get(Orange_v1_X_Changes.class, "v150_egg_title"),
				Messages.get(Orange_v1_X_Changes.class, "v150_egg_text")));

		changes.addButton( new ChangeButton( new BabyDragonSprite(), Messages.get(Orange_v1_X_Changes.class, "v150_teen_title"),
				Messages.get(Orange_v1_X_Changes.class, "v150_teen_text")));

		//the whole sprite is too big for a button, so just its head
		changes.addButton( new ChangeButton( new Image(Assets.Sprites.ADULT_DRAGON, 19, 0, 15, 16), Messages.get(Orange_v1_X_Changes.class, "v150_adult_title"),
				Messages.get(Orange_v1_X_Changes.class, "v150_adult_text")));

	}

	public static void add_v1_4_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.4.3");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( CandleVisual.image(true, false), Messages.get(Orange_v1_X_Changes.class, "v143_splash_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_splash_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new HeroIcon(HeroSubClass.CULTIST), Messages.get(Orange_v1_X_Changes.class, "v143_hex_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_hex_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.SHUFFLE), Messages.get(Orange_v1_X_Changes.class, "v143_altmode_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_altmode_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.INFO), Messages.get(Orange_v1_X_Changes.class, "v143_popup_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_popup_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.LANGS), Messages.get(Orange_v1_X_Changes.class, "v143_languages_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_languages_text")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new SlasherSprite(), Messages.get(Orange_v1_X_Changes.class, "v143_immune_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_immune_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.GOLD), Messages.get(Orange_v1_X_Changes.class, "v143_loot_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_loot_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DIRE_WOLF_PELT), Messages.get(Orange_v1_X_Changes.class, "v143_pelt_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_pelt_text")));

		changes = section(changeInfos, "bugfixes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.WARNING), Messages.get(Orange_v1_X_Changes.class, "v143_fixes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v143_fixes_text")));

		release(changeInfos, "v1.4.2");

		changes = section(changeInfos, "bugfixes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.WARNING), Messages.get(Orange_v1_X_Changes.class, "v142_fixes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v142_fixes_text")));

		release(changeInfos, "v1.4.1");

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new DeadKeeperSprite(), Messages.get(Orange_v1_X_Changes.class, "v141_lantern_range_title"),
				Messages.get(Orange_v1_X_Changes.class, "v141_lantern_range_text")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( CandleVisual.image(true, false), Messages.get(Orange_v1_X_Changes.class, "v141_candles_title"),
				Messages.get(Orange_v1_X_Changes.class, "v141_candles_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new SnufferSprite(), Messages.get(Orange_v1_X_Changes.class, "v141_snuffer_title"),
				Messages.get(Orange_v1_X_Changes.class, "v141_snuffer_text")));

		changes.addButton( new ChangeButton( new DeadKeeper.ScoutLantern().image(), Messages.get(Orange_v1_X_Changes.class, "v141_lantern_speed_title"),
				Messages.get(Orange_v1_X_Changes.class, "v141_lantern_speed_text")));

		changes = section(changeInfos, "bugfixes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.get(Icons.WARNING), Messages.get(Orange_v1_X_Changes.class, "v141_fixes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v141_fixes_text")));

		release(changeInfos, "v1.4.0");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new SlasherSprite(), Messages.get(Orange_v1_X_Changes.class, "v140_graveyard_title"),
				Messages.get(Orange_v1_X_Changes.class, "v140_graveyard_text")));

		changes.addButton( new ChangeButton( new GravekeeperSprite(), Messages.get(Orange_v1_X_Changes.class, "v140_gravekeeper_title"),
				Messages.get(Orange_v1_X_Changes.class, "v140_gravekeeper_text")));

		changes.addButton( new ChangeButton( new WardenGhostSprite(), Messages.get(Orange_v1_X_Changes.class, "v140_warden_title"),
				Messages.get(Orange_v1_X_Changes.class, "v140_warden_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.DEATH_MASK), Messages.get(Orange_v1_X_Changes.class, "v140_death_mask_title"),
				Messages.get(Orange_v1_X_Changes.class, "v140_death_mask_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.JOURNAL), Messages.get(Orange_v1_X_Changes.class, "v140_journal_title"),
				Messages.get(Orange_v1_X_Changes.class, "v140_journal_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new ToadSprite(), Messages.get(Orange_v1_X_Changes.class, "v140_jungle_title"),
				Messages.get(Orange_v1_X_Changes.class, "v140_jungle_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.STONE_BLAST), Messages.get(Orange_v1_X_Changes.class, "v140_runestone_title"),
				Messages.get(Orange_v1_X_Changes.class, "v140_runestone_text")));

	}

	public static void add_v1_3_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.3.3");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new GoldThiefSprite(), Messages.get(Orange_v1_X_Changes.class, "v133_gold_thief_title"),
				Messages.get(Orange_v1_X_Changes.class, "v133_gold_thief_text")));

		changes.addButton( new ChangeButton( new FakePastySprite(), Messages.get(Orange_v1_X_Changes.class, "v133_fake_pasty_title"),
				Messages.get(Orange_v1_X_Changes.class, "v133_fake_pasty_text")));

		release(changeInfos, "v1.3.2");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.JUNGLE_PIE), Messages.get(Orange_v1_X_Changes.class, "v132_jungle_pie_title"),
				Messages.get(Orange_v1_X_Changes.class, "v132_jungle_pie_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.JOURNAL), Messages.get(Orange_v1_X_Changes.class, "v132_bestiary_title"),
				Messages.get(Orange_v1_X_Changes.class, "v132_bestiary_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.POTION_HOLDER), Messages.get(Orange_v1_X_Changes.class, "v132_journal_order_title"),
				Messages.get(Orange_v1_X_Changes.class, "v132_journal_order_text")));

		changes.addButton( new ChangeButton( new BoarSprite(), Messages.get(Orange_v1_X_Changes.class, "v132_boar_title"),
				Messages.get(Orange_v1_X_Changes.class, "v132_boar_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.BEAST_MARROW), Messages.get(Orange_v1_X_Changes.class, "v132_amalgam_title"),
				Messages.get(Orange_v1_X_Changes.class, "v132_amalgam_text")));

		release(changeInfos, "v1.3.1");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WAND_IMPLOSION), Messages.get(Orange_v1_X_Changes.class, "v131_implosion_title"),
				Messages.get(Orange_v1_X_Changes.class, "v131_implosion_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RING_OBSIDIAN), Messages.get(Orange_v1_X_Changes.class, "v131_rings_title"),
				Messages.get(Orange_v1_X_Changes.class, "v131_rings_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.FIH_BLADE), Messages.get(Orange_v1_X_Changes.class, "v131_weapons_title"),
				Messages.get(Orange_v1_X_Changes.class, "v131_weapons_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SEALED_SCROLL), Messages.get(Orange_v1_X_Changes.class, "v131_sealed_scroll_title"),
				Messages.get(Orange_v1_X_Changes.class, "v131_sealed_scroll_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.FOOD_POUCH), Messages.get(Orange_v1_X_Changes.class, "v131_food_pouch_title"),
				Messages.get(Orange_v1_X_Changes.class, "v131_food_pouch_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new BoarSprite(), Messages.get(Orange_v1_X_Changes.class, "v131_boar_title"),
				Messages.get(Orange_v1_X_Changes.class, "v131_boar_text")));

		release(changeInfos, "v1.3.0");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new VeskSprite(), Messages.get(Orange_v1_X_Changes.class, "v130_vesk_title"),
				Messages.get(Orange_v1_X_Changes.class, "v130_vesk_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CULTIST_MASK), Messages.get(Orange_v1_X_Changes.class, "v130_cultist_title"),
				Messages.get(Orange_v1_X_Changes.class, "v130_cultist_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_TOME_DARK), Messages.get(Orange_v1_X_Changes.class, "v130_dark_tome_title"),
				Messages.get(Orange_v1_X_Changes.class, "v130_dark_tome_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_CAPE), Messages.get(Orange_v1_X_Changes.class, "v130_cape_of_thorns_title"),
				Messages.get(Orange_v1_X_Changes.class, "v130_cape_of_thorns_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_BEACON), Messages.get(Orange_v1_X_Changes.class, "v130_lloyds_beacon_title"),
				Messages.get(Orange_v1_X_Changes.class, "v130_lloyds_beacon_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.JUNGLE_BERRY), Messages.get(Orange_v1_X_Changes.class, "v130_jungle_title"),
				Messages.get(Orange_v1_X_Changes.class, "v130_jungle_text")));

	}

	public static void add_v1_2_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.2.2");

		ChangeInfo changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SKULL_CHALICE), Messages.get(Orange_v1_X_Changes.class, "v122_skull_chalice_title"),
				Messages.get(Orange_v1_X_Changes.class, "v122_skull_chalice_text")));

		changes.addButton( new ChangeButton( new BoarSprite(), Messages.get(Orange_v1_X_Changes.class, "v122_amber_eyes_title"),
				Messages.get(Orange_v1_X_Changes.class, "v122_amber_eyes_text")));

		release(changeInfos, "v1.2.1");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new BlacksmithSprite(), Messages.get(Orange_v1_X_Changes.class, "v121_masterwork_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_masterwork_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SKULL_CHALICE), Messages.get(Orange_v1_X_Changes.class, "v121_skull_chalice_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_skull_chalice_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.WELL_ENCHANTMENT), Messages.get(Orange_v1_X_Changes.class, "v121_magic_wells_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_magic_wells_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RING_TOPAZ), Messages.get(Orange_v1_X_Changes.class, "v121_ring_of_wealth_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_ring_of_wealth_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK), Messages.get(Orange_v1_X_Changes.class, "v121_spellbook_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_spellbook_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.CROSSBOW), Messages.get(Orange_v1_X_Changes.class, "v121_crossbow_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_crossbow_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RUNIC_BLADE), Messages.get(Orange_v1_X_Changes.class, "v121_runic_blade_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_runic_blade_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.WELL_AWARENESS), Messages.get(Orange_v1_X_Changes.class, "v121_well_of_awareness_title"),
				Messages.get(Orange_v1_X_Changes.class, "v121_well_of_awareness_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V061_BUGFIX, Messages.get(ChangesScene.class, "bugfixes"),
				Messages.get(Orange_v1_X_Changes.class, "v121_bugfixes_text")));

		release(changeInfos, "v1.2.0");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		//same spot shattered puts its commentary in the big updates
		changes.addButton( new ChangeButton( Icons.get(Icons.NEWS), Messages.get(Orange_v1_X_Changes.class, "v120_developer_commentary_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_developer_commentary_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.JUNGLE_BERRY), Messages.get(Orange_v1_X_Changes.class, "v120_jungle_floors_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_jungle_floors_text")));

		changes.addButton( new ChangeButton( new HunterSprite(), Messages.get(Orange_v1_X_Changes.class, "v120_monsters_quests_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_monsters_quests_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.BEAST_MARROW), Messages.get(Orange_v1_X_Changes.class, "v120_amalgam_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_amalgam_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.BADGES), Messages.get(Orange_v1_X_Changes.class, "v120_puzzle_rooms_badges_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_puzzle_rooms_badges_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.STAMPEDE_BOMB), Messages.get(Orange_v1_X_Changes.class, "v120_new_consumables_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_new_consumables_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.MAGIC_ORANGE), Messages.get(Orange_v1_X_Changes.class, "v120_magic_orange_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_magic_orange_text")));

		changes.addButton( new ChangeButton( new IjiraqSprite(), Messages.get(Orange_v1_X_Changes.class, "v120_ijiraq_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_ijiraq_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_CAPE), Messages.get(Orange_v1_X_Changes.class, "v120_cape_of_thorns_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_cape_of_thorns_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_ROSE3), Messages.get(Orange_v1_X_Changes.class, "v120_ghost_lore_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_ghost_lore_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_MEDIC_KIT), Messages.get(Orange_v1_X_Changes.class, "v120_medic_kit_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_medic_kit_text")));

		changes.addButton( new ChangeButton( new IjiraqSprite(), Messages.get(Orange_v1_X_Changes.class, "v120_ijiraq_drops_title"),
				Messages.get(Orange_v1_X_Changes.class, "v120_ijiraq_drops_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V061_BUGFIX, Messages.get(ChangesScene.class, "bugfixes"),
				Messages.get(Orange_v1_X_Changes.class, "v120_bugfixes_text")));
	}

	public static void add_v1_1_Changes( ArrayList<ChangeInfo> changeInfos ) {

		release(changeInfos, "v1.1.2");

		ChangeInfo changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_CITRINE2), Messages.get(Orange_v1_X_Changes.class, "v112_ascendant_citrine_title"),
				Messages.get(Orange_v1_X_Changes.class, "v112_ascendant_citrine_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( ChangeIcons.V081_MISC, Messages.get(Orange_v1_X_Changes.class, "v112_title_screen_icons_title"),
				Messages.get(Orange_v1_X_Changes.class, "v112_title_screen_icons_text")));

		release(changeInfos, "v1.1.1");

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( ChangeIcons.V061_BUGFIX, Messages.get(ChangesScene.class, "bugfixes"),
				Messages.get(Orange_v1_X_Changes.class, "v111_bugfixes_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_MEDIC_KIT), Messages.get(Orange_v1_X_Changes.class, "v111_medic_kit_title"),
				Messages.get(Orange_v1_X_Changes.class, "v111_medic_kit_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.RETURN_BEACON), Messages.get(Orange_v1_X_Changes.class, "v111_beacon_of_returning_title"),
				Messages.get(Orange_v1_X_Changes.class, "v111_beacon_of_returning_text")));

		release(changeInfos, "v1.1.0");

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_MEDIC_KIT), Messages.get(Orange_v1_X_Changes.class, "v110_orange_versions_changelog_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_orange_versions_changelog_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SPYGLASS_REPAIRED), Messages.get(Orange_v1_X_Changes.class, "v110_spyglass_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_spyglass_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.MOSSY_CLUMP), Messages.get(Orange_v1_X_Changes.class, "v110_mossy_clump_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_mossy_clump_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SUNDIAL), Messages.get(Orange_v1_X_Changes.class, "v110_dimensional_sundial_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_dimensional_sundial_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.SPYGLASS), Messages.get(Orange_v1_X_Changes.class, "v110_cracked_spyglass_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_cracked_spyglass_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_TALISMAN), Messages.get(Orange_v1_X_Changes.class, "v110_talisman_of_foresight_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_talisman_of_foresight_text")));

		changes.addButton( new ChangeButton( Icons.get(Icons.INFO), Messages.get(Orange_v1_X_Changes.class, "v110_about_screen_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_about_screen_text")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WAND_LIVING_EARTH), Messages.get(Orange_v1_X_Changes.class, "v110_earthen_guardian_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_earthen_guardian_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.PARCHMENT_SCRAP), Messages.get(Orange_v1_X_Changes.class, "v110_parchment_scrap_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_parchment_scrap_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_ROSE3), Messages.get(Orange_v1_X_Changes.class, "v110_dried_rose_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_dried_rose_text")));

		changes = section(changeInfos, "nerfs", CharSprite.NEGATIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.PARCHMENT_SCRAP), Messages.get(Orange_v1_X_Changes.class, "v110_parchment_scrap_2_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_parchment_scrap_2_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.WAND_LIVING_EARTH), Messages.get(Orange_v1_X_Changes.class, "v110_earthen_guardian_2_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_earthen_guardian_2_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_ROSE3), Messages.get(Orange_v1_X_Changes.class, "v110_dried_rose_2_title"),
				Messages.get(Orange_v1_X_Changes.class, "v110_dried_rose_2_text")));
	}

	public static void add_v1_0_Changes( ArrayList<ChangeInfo> changeInfos ) {

		ChangeInfo changes = new ChangeInfo("v1.0", true, "");
		changes.hardlight(ORANGE);
		changeInfos.add(changes);

		changes = section(changeInfos, "new", Window.TITLE_COLOR);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_MEDIC_KIT), Messages.get(Orange_v1_X_Changes.class, "v10_welcome_to_orange_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_welcome_to_orange_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_MEDIC_KIT), Messages.get(Orange_v1_X_Changes.class, "v10_medic_kit_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_medic_kit_text")));

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ARTIFACT_CAPE), Messages.get(Orange_v1_X_Changes.class, "v10_artifacts_return_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_artifacts_return_text")));

		changes.addButton( new ChangeButton( new TalentIcon(Talent.ATK_SPEED_ENHANCE), Messages.get(Orange_v1_X_Changes.class, "v10_universal_tier_3_talents_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_universal_tier_3_talents_text")));

		changes.addButton( new ChangeButton( new TalentIcon(Talent.MAX_HEALTH), Messages.get(Orange_v1_X_Changes.class, "v10_new_tier_1_2_talents_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_new_tier_1_2_talents_text")));

		changes.addButton( new ChangeButton( new TalentIcon(Talent.LETHAL_RAGE), Messages.get(Orange_v1_X_Changes.class, "v10_new_subclass_talents_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_new_subclass_talents_text")));

		changes = section(changeInfos, "changes", CharSprite.WARNING);

		changes.addButton( new ChangeButton( Icons.TALENT.get(), Messages.get(Orange_v1_X_Changes.class, "v10_interface_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_interface_text")));

		changes = section(changeInfos, "buffs", CharSprite.POSITIVE);

		changes.addButton( new ChangeButton( new ItemSprite(ItemSpriteSheet.ANKH), Messages.get(Orange_v1_X_Changes.class, "v10_blessed_ankh_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_blessed_ankh_text")));

		changes.addButton( new ChangeButton( ChangeIcons.V081_MISC, Messages.get(Orange_v1_X_Changes.class, "v10_sad_ghost_title"),
				Messages.get(Orange_v1_X_Changes.class, "v10_sad_ghost_text")));
	}
}
