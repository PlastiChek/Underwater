package com.plastichek.underwater.world;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.plastichek.underwater.utils.Constants;

public class GameWorld {
    private World world;

    public GameWorld() {
        world = new World(new Vector2(0, -9.8f), true);
        createWorldBounds();
    }

    private void createWorldBounds() {
        createWall(Constants.WORLD_WIDTH/2, -0.5f, Constants.WORLD_WIDTH, 1f);
        createWall(Constants.WORLD_WIDTH/2, Constants.WORLD_HEIGHT+0.5f, Constants.WORLD_WIDTH, 1f);
        createWall(-0.5f, Constants.WORLD_HEIGHT/2, 1f, Constants.WORLD_HEIGHT);
        createWall(Constants.WORLD_WIDTH+0.5f, Constants.WORLD_HEIGHT/2, 1f, Constants.WORLD_HEIGHT);
    }

    private void createWall(float x, float y, float width, float height) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(x, y);
        Body body = world.createBody(bodyDef);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(width/2, height/2);
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.filter.categoryBits = Constants.BIT_FLOOR;
        fixtureDef.filter.maskBits = Constants.BIT_BEE | Constants.BIT_POLLEN_BULLET | Constants.BIT_ENEMY;
        body.createFixture(fixtureDef);
        shape.dispose();
    }

    public World getWorld() { return world; }
    public void update(float delta) { world.step(delta, 6, 2); }
    public void dispose() { world.dispose(); }
}
