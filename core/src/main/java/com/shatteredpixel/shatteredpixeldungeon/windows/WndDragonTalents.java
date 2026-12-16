package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AdultDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BabyDragon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

//the dragon's talents, opened from the whistle
public class WndDragonTalents extends Window {

	private static final int WIDTH = 135;
	private static final int BTN_HEIGHT = 17;
	private static final int GAP = 1;

	private final BabyDragon dragon;
	//the three class talents, then the three subclass ones once it has one
	private final RenderedTextBlock[] headers = new RenderedTextBlock[2];
	private final RedButton[] names = new RedButton[6];
	private final RedButton[] plus = new RedButton[6];

	public WndDragonTalents( BabyDragon dragon ) {
		super();
		this.dragon = dragon;

		String called = Messages.get(this, "class_" + dragon.kind);
		if (dragon.subclass >= 0) called += " - " + Messages.get(this, "sub_" + dragon.subclass);
		IconTitle title = new IconTitle( dragon.subclass >= 0 ? art( dragon.subclass, 2 )
				: new ItemSprite( ItemSpriteSheet.DRAGON_WHISTLE ), called );
		title.setRect( 0, 0, WIDTH, 0 );
		add( title );

		float y = tier( 0, title.bottom() + 3*GAP );
		if (dragon instanceof AdultDragon) {
			if (dragon.subclass >= 0) y = tier( 1, y + 2*GAP );
			else                      y = picks( y + 2*GAP );
		}

		refresh();
		resize( WIDTH, (int)Math.ceil( y - GAP ) );
	}

	//column and row on the talent sheet
	private static Image art( int x, int y ) {
		return new Image( Assets.Interfaces.DRAGON_TALENTS, 16*x, 16*y, 16, 16 );
	}

	private float tier( int tier, float y ) {
		headers[tier] = PixelScene.renderTextBlock( 7 );
		add( headers[tier] );
		headers[tier].text( Messages.get(this, "tier_" + (tier+1), 0) );
		headers[tier].setPos( 0, y );
		y = headers[tier].bottom() + 2*GAP;

		for (int i = 0; i < 3; i++) {
			final int slot = 3*tier + i;
			final int talent = tier == 0 ? colourTalent( dragon.kind, i ) : 9 + dragon.subclass*3 + i;
			final int column = tier == 1 ? talent - 9 : talent >= BabyDragon.HEX_BITE ? talent - 12 : talent;
			final int row = tier;
			names[slot] = new RedButton( "", 6 ) {
				@Override
				protected void onClick() {
					GameScene.show( new WndTitledMessage( art( column, row ),
							Messages.get(WndDragonTalents.class, "name_" + talent),
							Messages.get(WndDragonTalents.class, "desc_" + talent) ) );
				}
			};
			names[slot].icon( art( column, row ) );
			names[slot].setRect( 0, y, WIDTH - BTN_HEIGHT - GAP, BTN_HEIGHT );
			add( names[slot] );

			plus[slot] = new RedButton( "+" ) {
				@Override
				protected void onClick() {
					WndDragonTalents.this.dragon.learn( slot );
					refresh();
				}
			};
			plus[slot].setRect( WIDTH - BTN_HEIGHT, y, BTN_HEIGHT, BTN_HEIGHT );
			add( plus[slot] );

			y += BTN_HEIGHT + GAP;
		}
		return y;
	}

	//a grown dragon without one picks here
	private float picks( float y ) {
		RenderedTextBlock ask = PixelScene.renderTextBlock( Messages.get(this, "pick"), 7 );
		ask.setPos( 0, y );
		add( ask );
		y = ask.bottom() + 2*GAP;

		for (int i = 0; i < 4; i++) {
			final int sub = i;
			RedButton btn = new RedButton( Messages.get(this, "sub_" + sub), 6 ) {
				@Override
				protected void onClick() {
					GameScene.show( new WndOptions( art( sub, 2 ),
							Messages.get(WndDragonTalents.class, "sub_" + sub),
							Messages.get(WndDragonTalents.class, "subdesc_" + sub),
							Messages.get(WndDragonTalents.class, "choose"),
							Messages.get(WndDragonTalents.class, "cancel") ) {
						@Override
						protected void onSelect( int index ) {
							if (index == 0) {
								((AdultDragon) WndDragonTalents.this.dragon).choose( sub );
								WndDragonTalents.this.hide();
								GameScene.show( new WndDragonTalents( WndDragonTalents.this.dragon ) );
							}
						}
					} );
				}
			};
			btn.icon( art( sub, 2 ) );
			btn.setRect( (i % 2)*(WIDTH + GAP)/2f, y + (i / 2)*(BTN_HEIGHT + 3), (WIDTH - GAP)/2f, BTN_HEIGHT + 2 );
			add( btn );
		}
		return y + 2*(BTN_HEIGHT + 3);
	}

	private void refresh() {
		for (int slot = 0; slot < names.length; slot++) {
			if (names[slot] == null) continue;
			int talent = slot < 3 ? colourTalent( dragon.kind, slot ) : 9 + dragon.subclass*3 + slot - 3;
			int left = slot < 3 ? dragon.points() : dragon.subPoints();
			headers[slot/3].text( Messages.get(this, "tier_" + (slot/3 + 1), left) );
			names[slot].text( Messages.get(this, "name_" + talent)
					+ " " + dragon.talentRanks[slot] + "/" + BabyDragon.MAX_RANK );
			plus[slot].visible = plus[slot].active = left > 0 && dragon.talentRanks[slot] < BabyDragon.MAX_RANK;
		}
	}

	private static int colourTalent( int kind, int i ){
		if (kind == BabyDragon.SHADOW) return BabyDragon.HEX_BITE + i;
		return kind*3 + i;
	}
}
