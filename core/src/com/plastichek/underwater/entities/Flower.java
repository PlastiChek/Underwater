package com.plastichek.underwater.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

import com.plastichek.underwater.MyGdxGame;
import com.plastichek.underwater.utils.Constants;

public class Flower {
    private static final float POLLEN_INTERVAL = 1.0f;
    private Texture texture;
    private Sprite sprite;
    private Body body;
    private float pollenTimer = 0f;
    private boolean spawnReady = false;

    public Flower(MyGdxGame game, World world, float x, float y) {
        texture = game.assets.getFlower();
        sprite = new Sprite(texture);
        sprite.setSize(1.2f, 1.2f);
        createBody(world, x, y);
    }

    private void createBody(World world, float x, float y) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(x, y);
        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(0.5f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;
        fixtureDef.filter.categoryBits = Constants.BIT_FLOWER;

        body.createFixture(fixtureDef);
        shape.dispose();
        body.setUserData(this);
    }

    public void update(float delta) {
        pollenTimer += delta;
        if (pollenTimer >= POLLEN_INTERVAL) {
            spawnReady = true;
            pollenTimer = 0f;
        }
    }

    public boolean shouldSpawnPollen() {
        if (spawnReady) {
            spawnReady = false;
            return true;
        }
        return false;
    }

    public Vector2 getPollenSpawnPosition() {
        return new Vector2(body.getPosition().x, body.getPosition().y + 0.8f);
    }

    public Body getBody() {
        return body;
    }

    public void render(SpriteBatch batch) {
        sprite.setPosition(body.getPosition().x - sprite.getWidth() / 2f,
            body.getPosition().y - sprite.getHeight() / 2f);
        sprite.draw(batch);
    }

    public void dispose() {
    }
}
