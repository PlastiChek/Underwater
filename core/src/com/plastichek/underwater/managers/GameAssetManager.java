package com.plastichek.underwater.managers;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

public class GameAssetManager {
    public static final String BACKGROUND = "background.png";
    public static final String BEE = "bee.png";
    public static final String WASP = "wasp.png";
    public static final String CATERPILLAR = "caterpillar.png";
    public static final String SPIDER = "spider.png";
    public static final String STING = "sting.png";
    public static final String FLOWER = "flower.png";
    public static final String POLLEN = "pollen.png";

    public static final String SHOT_SOUND = "shot1.mp3";
    public static final String KILL_SOUND = "splash.mp3";

    public static final String BACKGROUND_MUSIC = "backgroundtheme.mp3";

    private final AssetManager manager;

    public GameAssetManager() {
        manager = new AssetManager();
    }

    public void loadAllAssets() {
        manager.load(BACKGROUND, Texture.class);
        manager.load(BEE, Texture.class);
        manager.load(WASP, Texture.class);
        manager.load(CATERPILLAR, Texture.class);
        manager.load(SPIDER, Texture.class);
        manager.load(STING, Texture.class);
        manager.load(FLOWER, Texture.class);
        manager.load(POLLEN, Texture.class);

        manager.load(SHOT_SOUND, Sound.class);
        manager.load(KILL_SOUND, Sound.class);
        manager.load(BACKGROUND_MUSIC, Music.class);
    }

    public boolean update() {
        return manager.update();
    }

    public float getProgress() {
        return manager.getProgress();
    }

    private Texture createColorTexture(int w, int h, Color c) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setColor(c);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    public Texture getBackground() { return manager.isLoaded(BACKGROUND) ? manager.get(BACKGROUND, Texture.class) : createColorTexture(640, 480, new Color(0.5f, 0.8f, 1f, 1)); }
    public Texture getBee() { return manager.isLoaded(BEE) ? manager.get(BEE, Texture.class) : createColorTexture(64, 64, Color.YELLOW); }
    public Texture getWasp() { return manager.isLoaded(WASP) ? manager.get(WASP, Texture.class) : createColorTexture(48, 48, Color.BLACK); }
    public Texture getCaterpillar() { return manager.isLoaded(CATERPILLAR) ? manager.get(CATERPILLAR, Texture.class) : createColorTexture(32, 32, Color.GREEN); }
    public Texture getSpider() { return manager.isLoaded(SPIDER) ? manager.get(SPIDER, Texture.class) : createColorTexture(40, 40, Color.RED); }
    public Texture getSting() { return manager.isLoaded(STING) ? manager.get(STING, Texture.class) : createColorTexture(16, 16, Color.WHITE); }
    public Texture getFlower() { return manager.isLoaded(FLOWER) ? manager.get(FLOWER, Texture.class) : createColorTexture(32, 64, Color.PINK); }
    public Texture getPollen() { return manager.isLoaded(POLLEN) ? manager.get(POLLEN, Texture.class) : createColorTexture(8, 8, Color.YELLOW); }

    public Sound getShotSound() { return manager.get(SHOT_SOUND, Sound.class); }
    public Sound getKillSound() { return manager.get(KILL_SOUND, Sound.class); }
    public Music getBackgroundMusic() { return manager.get(BACKGROUND_MUSIC, Music.class); }

    public void dispose() {
        manager.dispose();
    }
}
