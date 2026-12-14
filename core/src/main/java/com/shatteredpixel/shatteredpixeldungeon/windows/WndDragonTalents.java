package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//the dragon's talents, opened from the whistle
public class WndDragonTalents extends Window {

	private static final int WIDTH = 135;
	private static final int BTN_HEIGHT = 18;
	private static final int GAP = 2;

	private final BabyDragon dragon;
	private final RenderedTextBlock header;
	private final RedButton[] names = new RedButton[3];
	private final RedButton[] plus = new RedButton[3];

	public WndDragonTalents( BabyDragon dragon ) {
		super();
		this.dragon = dragon;

		IconTitle title = new IconTitle( new ItemSprite( ItemSpriteSheet.DRAGON_WHISTLE ),
				Messages.get(this, "class_" + dragon.kind) );
		title.setRect( 0, 0, WIDTH, 0 );
		add( title );

		header = PixelScene.renderTextBlock( 7 );
		add( header );
		header.text( Messages.get(this, "tier_1", dragon.points()) );
		header.setPos( 0, title.bottom() + 2*GAP );

		float y = header.bottom() + 2*GAP;
		for (int i = 0; i < names.length; i++) {
			final int slot = i;
			final int talent = dragon.kind * 3 + i;
			names[i] = new RedButton( "", 6 ) {
				@Override
				protected void onClick() {
					GameScene.show( new WndTitledMessage( new ItemSprite( ItemSpriteSheet.DRAGON_WHISTLE ),
							Messages.get(WndDragonTalents.class, "name_" + talent),
							Messages.get(WndDragonTalents.class, "desc_" + talent) ) );
				}
			};
			names[i].setRect( 0, y, WIDTH - BTN_HEIGHT - GAP, BTN_HEIGHT );
			add( names[i] );

			plus[i] = new RedButton( "+" ) {
				@Override
				protected void onClick() {
					WndDragonTalents.this.dragon.learn( slot );
					refresh();
				}
			};
			plus[i].setRect( WIDTH - BTN_HEIGHT, y, BTN_HEIGHT, BTN_HEIGHT );
			add( plus[i] );

			y += BTN_HEIGHT + GAP;
		}

		refresh();
		resize( WIDTH, (int)y - GAP );
	}

	private void refresh() {
		header.text( Messages.get(this, "tier_1", dragon.points()) );
		for (int i = 0; i < names.length; i++) {
			names[i].text( Messages.get(this, "name_" + (dragon.kind * 3 + i))
					+ " " + dragon.talentRanks[i] + "/" + BabyDragon.MAX_RANK );
			plus[i].visible = plus[i].active = dragon.points() > 0 && dragon.talentRanks[i] < BabyDragon.MAX_RANK;
		}
	}

}
