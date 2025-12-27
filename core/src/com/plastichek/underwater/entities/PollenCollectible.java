package com.plastichek.underwater.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.plastichek.underwater.MyGdxGame;
import com.plastichek.underwater.utils.Constants;

public class PollenCollectible {

    private Texture texture;
    private Sprite sprite;
    private Body body;
    private boolean collected = false;

    private static final float POLLEN_SIZE = 0.25f;

    public PollenCollectible(MyGdxGame game, World world, Vector2 position) {
        texture = game.assets.getPollen();
        sprite = new Sprite(texture);
        sprite.setSize(POLLEN_SIZE, POLLEN_SIZE);

        createBody(world, position);
    }

    private void createBody(World world, Vector2 position) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(position);

        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(POLLEN_SIZE / 2f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;
        fixtureDef.filter.categoryBits = Constants.BIT_POLLEN_COLLECTIBLE;
        fixtureDef.filter.maskBits = Constants.BIT_BEE;

        body.createFixture(fixtureDef);
        shape.dispose();

        body.setUserData(this);
    }

    public void update(float delta) {
        if (collected) return;

        sprite.setPosition(
            body.getPosition().x - POLLEN_SIZE / 2f,
            body.getPosition().y - POLLEN_SIZE / 2f
        );
    }

    public void collect() {
        collected = true;
    }

    public boolean isCollected() {
        return collected;
    }

    public void render(SpriteBatch batch) {
        if (!collected) {
            sprite.draw(batch);
        }
    }

    public Body getBody() {
        return body;
    }

    public void dispose() {
    }
}
