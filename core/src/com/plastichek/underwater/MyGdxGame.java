package com.plastichek.underwater;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.plastichek.underwater.managers.GameAssetManager;
import com.plastichek.underwater.screens.GameOverScreen;
import com.plastichek.underwater.screens.LoadingScreen;

public class MyGdxGame extends Game {
    public SpriteBatch batch;
    public GameAssetManager assets;
    public int record = 0;

    @Override
    public void create() {
        batch = new SpriteBatch();
        assets = new GameAssetManager();
        setScreen(new LoadingScreen(this));
    }

    @Override
    public void dispose() {
        batch.dispose();
        assets.dispose();
    }

    public void onPlayerLose(int score) {
        if (score > record) record = score;
        setScreen(new GameOverScreen(this, score));
    }
}
