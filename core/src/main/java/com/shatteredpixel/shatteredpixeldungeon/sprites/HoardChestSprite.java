package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

public class HoardChestSprite extends MobSprite {

	public HoardChestSprite() {
		super();

		texture( Assets.Sprites.HOARD_CHEST );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		//shut, then open
		idle = new Animation( 1, true );
		idle.frames( frames, 0 );
		run = idle.clone();
		attack = idle.clone();
		die = new Animation( 3, false );
		die.frames( frames, 1, 1, 1 );

		play( idle );
	}

	//a chest doesnt face anyone
	@Override
	public void turnTo( int from, int to ) {
	}

	@Override
	public int blood() {
		return 0xFFFFCC33;
	}
}
