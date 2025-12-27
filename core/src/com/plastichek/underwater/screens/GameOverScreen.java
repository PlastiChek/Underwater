package com.plastichek.underwater.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Matrix4;
import com.plastichek.underwater.MyGdxGame;

public class GameOverScreen implements Screen {
    private final MyGdxGame game;
    private final int score;
    private final int record;
    private BitmapFont font;
    private GlyphLayout layout;
    private Music backgroundMusic;

    public GameOverScreen(MyGdxGame game, int score) {
        this.game = game;
        this.score = score;
        this.record = game.record;

        font = new BitmapFont();
        font.getData().setScale(3f);
        layout = new GlyphLayout();

        backgroundMusic = game.assets.getBackgroundMusic();
        backgroundMusic.stop();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
        game.batch.begin();

        drawCentered("GAME OVER", Gdx.graphics.getHeight() - 100);
        drawCentered("Score: " + score, Gdx.graphics.getHeight() - 180);
        drawCentered("Record: " + record, Gdx.graphics.getHeight() - 260);
        drawCentered("Touch screen or press any key", Gdx.graphics.getHeight() - 360);
        drawCentered("to start again", Gdx.graphics.getHeight() - 410);

        game.batch.end();

        if (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
            game.setScreen(new GameScreen(game));
        }
    }

    private void drawCentered(String text, float y) {
        layout.setText(font, text);
        float x = (Gdx.graphics.getWidth() - layout.width) / 2f;
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(game.batch, text, x, y);
    }

    @Override public void dispose() {
        font.dispose();
    }

    @Override public void show() {}
    @Override public void resize(int w, int h) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
