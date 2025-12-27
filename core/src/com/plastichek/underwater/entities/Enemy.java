package com.plastichek.underwater.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;
import com.plastichek.underwater.MyGdxGame;

public abstract class Enemy {

    protected Texture texture;
    protected Sprite sprite;
    protected Body body;
    protected MyGdxGame game;

    protected int health;
    protected float speed;
    protected boolean active = true;
    protected boolean movesOnlyOnStem;

    public Enemy(MyGdxGame game, World world, Vector2 position, boolean movesOnlyOnStem) {
        this.game = game;
        this.movesOnlyOnStem = movesOnlyOnStem;
        createBody(world, position);
    }

    protected abstract void createBody(World world, Vector2 position);

    public void update(float delta) {
        if (!active) return;

        Vector2 pos = body.getPosition();

        body.setLinearVelocity(0, speed);

        sprite.setPosition(
            pos.x - sprite.getWidth() / 2f,
            pos.y - sprite.getHeight() / 2f
        );

        if (health <= 0) {
            active = false;
            body.setLinearVelocity(0, 0);
        }
    }

    public void render(SpriteBatch batch) {
        if (active) sprite.draw(batch);
    }

    public void takeDamage(int dmg) {
        health -= dmg;
    }

    public boolean isActive() {
        return active;
    }

    public Body getBody() {
        return body;
    }

    public void dispose() {
    }
}
