package com.plastichek.underwater.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.plastichek.underwater.MyGdxGame;
import com.plastichek.underwater.utils.Constants;

public class PollenBullet {
    private static final float SIZE = 0.4f;
    private static final float SPEED = -18f;
    private Texture texture;
    private Sprite sprite;
    private Body body;
    private boolean active = true;

    public PollenBullet(MyGdxGame game, World world, Vector2 position) {
        texture = game.assets.getSting();
        sprite = new Sprite(texture);
        sprite.setSize(SIZE, SIZE);
        createBody(world, position);
        body.setLinearVelocity(0, SPEED);
    }

    private void createBody(World world, Vector2 position) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(position);
        bodyDef.fixedRotation = true;
        bodyDef.gravityScale = 0f;
        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(SIZE / 2f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;
        fixtureDef.filter.categoryBits = Constants.BIT_POLLEN_BULLET;
        fixtureDef.filter.maskBits = Constants.BIT_ENEMY;

        body.createFixture(fixtureDef);
        shape.dispose();
        body.setUserData(this);
    }

    public void update(float delta) {
        if (!active) return;
        Vector2 pos = body.getPosition();
        sprite.setPosition(pos.x - sprite.getWidth() / 2f, pos.y - sprite.getHeight() / 2f);
        if (pos.y < -2f) active = false;
    }

    public void render(SpriteBatch batch) {
        if (active) sprite.draw(batch);
    }

    public void hit() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public Body getBody() {
        return body;
    }
}
