package com.plastichek.underwater.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.plastichek.underwater.MyGdxGame;
import com.plastichek.underwater.utils.Constants;

public class LoadingScreen implements Screen {
    private final MyGdxGame game;
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private BitmapFont font;

    public LoadingScreen(MyGdxGame game) {
        this.game = game;
        this.batch = game.batch;
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        game.assets.loadAllAssets();
    }

    @Override public void show() {}

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (game.assets.update()) {
            game.setScreen(new GameScreen(game));
        }

        batch.begin();
        batch.setProjectionMatrix(camera.combined);
        String loadingText = "Loading... " + (int)(game.assets.getProgress() * 100) + "%";
        font.draw(batch, loadingText, Constants.WORLD_WIDTH/2, Constants.WORLD_HEIGHT/2, 0, Align.center, false);
        batch.end();
    }

    @Override public void resize(int width, int height) { camera.setToOrtho(false, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { dispose(); }
    @Override public void dispose() { font.dispose(); }
}
