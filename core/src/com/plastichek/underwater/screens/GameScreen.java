package com.plastichek.underwater.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.plastichek.underwater.MyGdxGame;
import com.plastichek.underwater.controllers.TouchController;
import com.plastichek.underwater.entities.*;
import com.plastichek.underwater.world.GameWorld;
import com.plastichek.underwater.utils.Constants;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.graphics.Color;

public class GameScreen implements Screen {
    private final MyGdxGame game;
    private SpriteBatch batch;
    private OrthographicCamera gameCamera;
    private FitViewport gameViewport;
    private GameWorld gameWorld;
    private Bee bee;
    private Array<Flower> flowers;
    private Array<PollenCollectible> pollenCollectibles;
    private Array<PollenBullet> pollenBullets;
    private Array<Enemy> enemies;
    private BitmapFont font;
    private TouchController touchController;

    private ShapeRenderer shapeRenderer;

    private Sound shotSound;
    private Sound killSound;
    private Music backgroundMusic;

    private int score = 0;
    private float enemySpawnTimer = 0f;
    private static final float ENEMY_SPAWN_TIME = 3.0f;

    private float shootTimer = 0f;
    private static final float SHOOT_COOLDOWN = 0.15f;
    private boolean isShooting = false;

    private boolean shouldGoToGameOver = false;

    public GameScreen(MyGdxGame game) {
        this.game = game;
        this.batch = game.batch;

        gameCamera = new OrthographicCamera();
        gameCamera.setToOrtho(false, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        gameViewport = new FitViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, gameCamera);

        gameWorld = new GameWorld();
        font = new BitmapFont();
        font.getData().setScale(1.8f);
        touchController = new TouchController();

        shapeRenderer = new ShapeRenderer();

        bee = new Bee(game, gameWorld.getWorld());
        flowers = new Array<>();
        pollenCollectibles = new Array<>();
        pollenBullets = new Array<>();
        enemies = new Array<>();

        createFlowers();
        createStems();
        setupContactListener();

        shotSound = game.assets.getShotSound();
        killSound = game.assets.getKillSound();

        backgroundMusic = game.assets.getBackgroundMusic();
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.5f);
        backgroundMusic.play();
    }

    private void createFlowers() {
        float spacing = Constants.WORLD_WIDTH / (Constants.FLOWER_COUNT + 1);
        for (int i = 0; i < Constants.FLOWER_COUNT; i++) {
            float x = spacing * (i + 1);
            float y = Constants.WORLD_HEIGHT * 0.7f;
            flowers.add(new Flower(game, gameWorld.getWorld(), x, y));
        }
    }

    private void createStems() {
        for (Flower flower : flowers) {
            float x = flower.getBody().getPosition().x;

            BodyDef bd = new BodyDef();
            bd.type = BodyDef.BodyType.StaticBody;
            Body stem = gameWorld.getWorld().createBody(bd);
            stem.setTransform(x, Constants.WORLD_HEIGHT / 2f, 0);

            PolygonShape shape = new PolygonShape();
            shape.setAsBox(0.15f, Constants.WORLD_HEIGHT / 2f);

            FixtureDef fd = new FixtureDef();
            fd.shape = shape;
            fd.isSensor = true;
            fd.filter.categoryBits = Constants.BIT_STEM;
            fd.filter.maskBits = Constants.BIT_ENEMY;

            stem.createFixture(fd);
            shape.dispose();
        }
    }

    private void setupContactListener() {
        gameWorld.getWorld().setContactListener(new ContactListener() {
            @Override public void beginContact(Contact contact) {
                Fixture a = contact.getFixtureA();
                Fixture b = contact.getFixtureB();
                Object ua = a.getBody().getUserData();
                Object ub = b.getBody().getUserData();

                if ((ua instanceof Bee && ub instanceof PollenCollectible) || (ub instanceof Bee && ua instanceof PollenCollectible)) {
                    PollenCollectible p = (ua instanceof PollenCollectible) ? (PollenCollectible) ua : (PollenCollectible) ub;
                    if (bee.addPollen()) {
                        p.collect();
                        score += 10;
                    }
                }

                if ((ua instanceof PollenBullet && ub instanceof Enemy) || (ub instanceof PollenBullet && ua instanceof Enemy)) {
                    PollenBullet bullet = (ua instanceof PollenBullet) ? (PollenBullet) ua : (PollenBullet) ub;
                    Enemy enemy = (ua instanceof Enemy) ? (Enemy) ua : (Enemy) ub;
                    bullet.hit();
                    enemy.takeDamage(1);
                    if (!enemy.isActive()) {
                        score += 50;
                        killSound.play(0.8f);
                    }
                }

                if ((ua instanceof Enemy && (ub instanceof Flower || ub instanceof Bee)) ||
                    (ub instanceof Enemy && (ua instanceof Flower || ua instanceof Bee))) {
                    shouldGoToGameOver = true;
                }
            }
            @Override public void endContact(Contact contact) {}
            @Override public void preSolve(Contact contact, Manifold oldManifold) {}
            @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
        });
    }

    @Override
    public void render(float delta) {
        if (shouldGoToGameOver) {
            game.onPlayerLose(score);
            return;
        }

        shootTimer += delta;
        enemySpawnTimer += delta;
        touchController.update();
        gameWorld.update(delta);
        bee.update(delta);
        handleInput(delta);

        for (Flower flower : flowers) {
            flower.update(delta);
            if (flower.shouldSpawnPollen()) {
                pollenCollectibles.add(new PollenCollectible(game, gameWorld.getWorld(), flower.getPollenSpawnPosition()));
            }
        }

        for (int i = pollenCollectibles.size - 1; i >= 0; i--) {
            PollenCollectible p = pollenCollectibles.get(i);
            p.update(delta);
            if (p.isCollected()) pollenCollectibles.removeIndex(i);
        }

        for (int i = pollenBullets.size - 1; i >= 0; i--) {
            PollenBullet b = pollenBullets.get(i);
            b.update(delta);
            if (!b.isActive()) pollenBullets.removeIndex(i);
        }

        if (enemySpawnTimer >= ENEMY_SPAWN_TIME) {
            spawnEnemy();
            enemySpawnTimer = 0;
        }

        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);
            e.update(delta);
            if (!e.isActive()) enemies.removeIndex(i);
        }

        Gdx.gl.glClearColor(0.4f, 0.7f, 1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(gameCamera.combined);
        batch.begin();
        batch.draw(game.assets.getBackground(), 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        batch.end();

        shapeRenderer.setProjectionMatrix(gameCamera.combined);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(new Color(0f, 0.4f, 0f, 1f));
        for (Flower flower : flowers) {
            float x = flower.getBody().getPosition().x;
            float stemHeight = flower.getBody().getPosition().y - 0.5f;
            shapeRenderer.rect(x - 0.15f, 0.2f, 0.3f, stemHeight);
        }
        shapeRenderer.end();

        batch.setProjectionMatrix(gameCamera.combined);
        batch.begin();
        for (Flower f : flowers) f.render(batch);
        for (PollenCollectible p : pollenCollectibles) p.render(batch);
        for (PollenBullet b : pollenBullets) b.render(batch);
        for (Enemy e : enemies) e.render(batch);
        bee.render(batch);
        batch.end();

        batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
        batch.begin();
        font.setColor(1, 1, 1, 1);
        font.draw(batch, "Score: " + score, 30, Gdx.graphics.getHeight() - 30);
        font.draw(batch, "Pollen: " + bee.getPollenCount() + "/" + Bee.MAX_POLLEN, Gdx.graphics.getWidth() - 300, Gdx.graphics.getHeight() - 30);
        font.setColor(0.9f, 0.9f, 0.9f, 0.8f);
        if (Gdx.app.getType() == com.badlogic.gdx.Application.ApplicationType.Desktop) {
            font.draw(batch, "WASD/Arrows - move, SPACE - shoot down", Gdx.graphics.getWidth() / 2f - 400, 50);
        } else {
            font.draw(batch, "Use buttons below", Gdx.graphics.getWidth() / 2f - 150, 50);
        }
        batch.end();

        touchController.render(batch);
    }

    private void handleInput(float delta) {
        boolean usingTouch = false;
        if (touchController.isLeftPressed()) { bee.moveLeft(); usingTouch = true; }
        if (touchController.isRightPressed()) { bee.moveRight(); usingTouch = true; }
        if (touchController.isUpPressed()) { bee.moveUp(); usingTouch = true; }
        if (touchController.isDownPressed()) { bee.moveDown(); usingTouch = true; }
        if (touchController.isShootPressed()) { isShooting = true; usingTouch = true; }
        else isShooting = false;

        if (!usingTouch) {
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) bee.moveLeft();
            else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) bee.moveRight();
            if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) bee.moveUp();
            if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) bee.moveDown();
            isShooting = Gdx.input.isKeyPressed(Input.Keys.SPACE);
        }

        if (isShooting && shootTimer >= SHOOT_COOLDOWN) {
            shoot();
            shootTimer = 0;
        }

        if (Gdx.input.justTouched() && !touchController.isTouchingUI(Gdx.input.getX(), Gdx.input.getY())) {
            shoot();
        }
    }

    private void shoot() {
        if (bee.usePollen()) {
            Vector2 pos = bee.getPosition();
            pollenBullets.add(new PollenBullet(game, gameWorld.getWorld(), new Vector2(pos.x, pos.y - 0.6f)));
            shotSound.play(0.7f);
        }
    }

    private void spawnEnemy() {
        Flower target = flowers.get((int)(Math.random() * flowers.size));
        float x = target.getBody().getPosition().x;
        Vector2 spawnPos = new Vector2(x, 0.5f);

        int type = (int)(Math.random() * 3);
        Enemy enemy;
        switch (type) {
            case 0: enemy = new Caterpillar(game, gameWorld.getWorld(), spawnPos); break;
            case 1: enemy = new Spider(game, gameWorld.getWorld(), spawnPos); break;
            default: enemy = new Wasp(game, gameWorld.getWorld(), spawnPos); break;
        }
        enemies.add(enemy);
    }

    @Override public void resize(int width, int height) {
        gameViewport.update(width, height, true);
        touchController.dispose();
        touchController = new TouchController();
    }

    @Override public void dispose() {
        bee.dispose();
        for (Flower f : flowers) f.dispose();
        gameWorld.dispose();
        font.dispose();
        touchController.dispose();
        shapeRenderer.dispose();
        if (shotSound != null) shotSound.dispose();
        if (killSound != null) killSound.dispose();
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.dispose();
        }
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { dispose(); }
}
