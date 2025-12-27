package com.plastichek.underwater.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.plastichek.underwater.MyGdxGame;
import com.plastichek.underwater.utils.Constants;

public class Bee {

    private Texture texture;
    private Sprite sprite;
    private Body body;
    private MyGdxGame game;

    private int pollenCount = 0;
    public static final int MAX_POLLEN = 20;

    private static final float BEE_WIDTH = 1.5f;
    private static final float BEE_HEIGHT = 1.5f;

    private float speed = 12f;

    public Bee(MyGdxGame game, World world) {
        this.game = game;

        texture = game.assets.getBee();
        sprite = new Sprite(texture);
        sprite.setSize(BEE_WIDTH, BEE_HEIGHT);

        createBody(world);

        body.setTransform(
            Constants.WORLD_WIDTH / 2f,
            Constants.WORLD_HEIGHT / 2f,
            0
        );
    }

    private void createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.fixedRotation = true;
        bodyDef.linearDamping = 4f;

        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(BEE_WIDTH / 2f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 0.5f;
        fixtureDef.friction = 0.2f;
        fixtureDef.restitution = 0f;
        fixtureDef.filter.categoryBits = Constants.BIT_BEE;
        fixtureDef.filter.maskBits =
            Constants.BIT_FLOOR |
                Constants.BIT_FLOWER |
                Constants.BIT_ENEMY |
                Constants.BIT_POLLEN_COLLECTIBLE;

        body.createFixture(fixtureDef);
        shape.dispose();

        body.setUserData(this);
    }

    public void update(float delta) {
        Vector2 pos = body.getPosition();

        sprite.setPosition(
            pos.x - BEE_WIDTH / 2f,
            pos.y - BEE_HEIGHT / 2f
        );

        clampToWorld();
    }

    private void clampToWorld() {
        Vector2 pos = body.getPosition();
        Vector2 vel = body.getLinearVelocity();

        float halfW = BEE_WIDTH / 2f;
        float halfH = BEE_HEIGHT / 2f;

        float minX = halfW;
        float maxX = Constants.WORLD_WIDTH - halfW;
        float minY = halfH;
        float maxY = Constants.WORLD_HEIGHT - halfH;

        float clampedX = Math.max(minX, Math.min(maxX, pos.x));
        float clampedY = Math.max(minY, Math.min(maxY, pos.y));

        if (clampedX != pos.x || clampedY != pos.y) {
            body.setTransform(clampedX, clampedY, 0);
            body.setLinearVelocity(
                clampedX != pos.x ? 0 : vel.x,
                clampedY != pos.y ? 0 : vel.y
            );
        }
    }

    public void moveLeft() {
        body.applyLinearImpulse(-speed * 0.1f, 0,
            body.getPosition().x, body.getPosition().y, true);
    }

    public void moveRight() {
        body.applyLinearImpulse(speed * 0.1f, 0,
            body.getPosition().x, body.getPosition().y, true);
    }

    public void moveUp() {
        body.applyLinearImpulse(0, speed * 0.1f,
            body.getPosition().x, body.getPosition().y, true);
    }

    public void moveDown() {
        body.applyLinearImpulse(0, -speed * 0.1f,
            body.getPosition().x, body.getPosition().y, true);
    }

    public boolean addPollen() {
        if (pollenCount < MAX_POLLEN) {
            pollenCount++;
            return true;
        }
        return false;
    }

    public boolean usePollen() {
        if (pollenCount > 0) {
            pollenCount--;
            return true;
        }
        return false;
    }

    public int getPollenCount() {
        return pollenCount;
    }

    public Vector2 getPosition() {
        return body.getPosition();
    }

    public void render(SpriteBatch batch) {
        sprite.draw(batch);
    }

    public void dispose() {
    }

    public Body getBody() {
        return body;
    }
}
