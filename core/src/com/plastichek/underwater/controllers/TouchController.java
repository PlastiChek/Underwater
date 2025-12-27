package com.plastichek.underwater.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector2;

public class TouchController {

    private Circle leftButton, rightButton, upButton, downButton, shootButton;
    private float buttonRadius;
    private float margin;
    private float screenWidth, screenHeight;

    private boolean leftPressed, rightPressed, upPressed, downPressed, shootPressed;

    private ShapeRenderer shapeRenderer;
    private BitmapFont font;

    public TouchController() {
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();

        buttonRadius = Math.min(screenWidth, screenHeight) * 0.07f;
        margin = buttonRadius * 1.5f;

        float baseX = margin + buttonRadius * 2;
        float baseY = margin + buttonRadius * 2;

        leftButton = new Circle(baseX - buttonRadius * 1.5f, baseY, buttonRadius);
        rightButton = new Circle(baseX + buttonRadius * 1.5f, baseY, buttonRadius);
        upButton = new Circle(baseX, baseY + buttonRadius * 1.5f, buttonRadius);
        downButton = new Circle(baseX, baseY - buttonRadius * 1.5f, buttonRadius);

        shootButton = new Circle(
            screenWidth - margin - buttonRadius * 2,
            margin + buttonRadius * 2,
            buttonRadius * 1.3f
        );

        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(buttonRadius * 0.05f);
    }

    public void update() {
        leftPressed = rightPressed = upPressed = downPressed = shootPressed = false;

        for (int i = 0; i < 10; i++) {
            if (Gdx.input.isTouched(i)) {
                Vector2 pos = new Vector2(
                    Gdx.input.getX(i),
                    screenHeight - Gdx.input.getY(i)
                );

                if (leftButton.contains(pos)) leftPressed = true;
                if (rightButton.contains(pos)) rightPressed = true;
                if (upButton.contains(pos)) upPressed = true;
                if (downButton.contains(pos)) downPressed = true;
                if (shootButton.contains(pos)) shootPressed = true;
            }
        }
    }

    public void render(SpriteBatch batch) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(leftPressed ? Color.GRAY : Color.WHITE);
        shapeRenderer.circle(leftButton.x, leftButton.y, leftButton.radius);

        shapeRenderer.setColor(rightPressed ? Color.GRAY : Color.WHITE);
        shapeRenderer.circle(rightButton.x, rightButton.y, rightButton.radius);

        shapeRenderer.setColor(upPressed ? Color.GRAY : Color.WHITE);
        shapeRenderer.circle(upButton.x, upButton.y, upButton.radius);

        shapeRenderer.setColor(downPressed ? Color.GRAY : Color.WHITE);
        shapeRenderer.circle(downButton.x, downButton.y, downButton.radius);

        shapeRenderer.setColor(shootPressed ? Color.RED : Color.YELLOW);
        shapeRenderer.circle(shootButton.x, shootButton.y, shootButton.radius);

        shapeRenderer.end();

        batch.begin();
        font.setColor(Color.BLACK);

        font.draw(batch, "<", leftButton.x - 8, leftButton.y + 8);
        font.draw(batch, ">", rightButton.x - 8, rightButton.y + 8);
        font.draw(batch, "^", upButton.x - 8, upButton.y + 8);
        font.draw(batch, "v", downButton.x - 8, downButton.y + 8);
        font.draw(batch, "FIRE", shootButton.x - 20, shootButton.y + 8);
        batch.end();
    }

    public boolean isLeftPressed() {
        return leftPressed;
    }

    public boolean isRightPressed() {
        return rightPressed;
    }

    public boolean isUpPressed() {
        return upPressed;
    }

    public boolean isDownPressed() {
        return downPressed;
    }

    public boolean isShootPressed() {
        return shootPressed;
    }

    public boolean isTouchingUI(float x, float y) {
        Vector2 pos = new Vector2(x, screenHeight - y);

        return leftButton.contains(pos) ||
            rightButton.contains(pos) ||
            upButton.contains(pos) ||
            downButton.contains(pos) ||
            shootButton.contains(pos);
    }


    public void dispose() {
        shapeRenderer.dispose();
        font.dispose();
    }
}
