package com.plastichek.underwater.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.plastichek.underwater.MyGdxGame;
import com.plastichek.underwater.utils.Constants;

public class Caterpillar extends Enemy {

    private static final float WIDTH = 64;
    private static final float HEIGHT = 64;

    public Caterpillar(MyGdxGame game, World world, Vector2 position) {
        super(game, world, position, true);
    }

    @Override
    protected void createBody(World world, Vector2 position) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(position);

        body = world.createBody(bodyDef);

        texture = game.assets.getCaterpillar();
        sprite = new Sprite(texture);
        sprite.setSize(WIDTH / Constants.PPM, HEIGHT / Constants.PPM);

        health = 2;
        speed = 1.5f;

        PolygonShape shape = new PolygonShape();
        shape.setAsBox((WIDTH / 2) / Constants.PPM, (HEIGHT / 2) / Constants.PPM);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;
        fixtureDef.filter.categoryBits = Constants.BIT_ENEMY;
        fixtureDef.filter.maskBits = Constants.BIT_POLLEN_BULLET |
            Constants.BIT_FLOWER |
            Constants.BIT_BEE |
            Constants.BIT_STEM;

        body.createFixture(fixtureDef);
        shape.dispose();
        body.setUserData(this);
    }
}
