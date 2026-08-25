package yio.tro.onliyoy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import yio.tro.onliyoy.game.debug.DebugFlags;

import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;

public class SoundManager {

    private static final Object lifecycleLock = new Object();
    private static final long SHUTDOWN_TIMEOUT_MILLIS = 2000;
    public static SoundThreadYio soundThreadYio;
    private static HashMap<SoundType, Sound> mapSounds = new HashMap<>();
    private static boolean shuttingDown;


    public static void loadSounds() {
        shutdown();
        synchronized (lifecycleLock) {
            if (soundThreadYio != null) {
                throw new IllegalStateException("Previous sound worker is still running");
            }
        }

        HashMap<SoundType, Sound> loadedSounds = new HashMap<>();
        for (SoundType soundType : SoundType.values()) {
            loadedSounds.put(soundType, loadSound("" + soundType));
        }

        synchronized (lifecycleLock) {
            mapSounds = loadedSounds;
            shuttingDown = false;
            startThread();
        }
    }


    private static void startThread() {
        soundThreadYio = new SoundThreadYio();
        soundThreadYio.setPriority(1);
        soundThreadYio.start();
    }


    private static Sound loadSound(String name) {
        Sound sound;
        try {
            sound = Gdx.audio.newSound(Gdx.files.internal("sound/" + name + getExtension()));
        } catch (Exception e) {
            sound = null;
            System.out.println("SoundManager.loadSound: can't load " + name);
        }
        return sound;
    }


    private static String getExtension() {
        if (YioGdxGame.platformType == PlatformType.ios || YioGdxGame.platformType == PlatformType.pc) {
            return ".mp3";
        }
        return ".ogg";
    }


    public static void playSound(SoundType soundType) {
        playSound(soundType, false);
    }


    public static void playSound(SoundType soundType, boolean force) {
        if (!force && DebugFlags.humanImitation) return;
        synchronized (lifecycleLock) {
            if (shuttingDown) return;
            playSound(mapSounds.get(soundType));
        }
    }


    private static void playSound(Sound sound) {
        if (sound == null) return;
        if (soundThreadYio == null) return;
        soundThreadYio.playSound(sound);
    }


    protected static void playSoundDirectly(Sound sound) {
        if (!SettingsManager.getInstance().soundEnabled) return;
        if (DebugFlags.testingModeEnabled) return;
        sound.play();
    }


    public static void shutdown() {
        synchronized (lifecycleLock) {
            shuttingDown = true;

            if (soundThreadYio != null) {
                soundThreadYio.shutdown();
                if (!soundThreadYio.awaitTermination(SHUTDOWN_TIMEOUT_MILLIS)) {
                    System.err.println("SoundManager.shutdown: sound thread did not stop within timeout");
                    return;
                }
                soundThreadYio = null;
            }

            Set<Sound> uniqueSounds = new HashSet<>(mapSounds.values());
            uniqueSounds.remove(null);
            for (Sound sound : uniqueSounds) {
                try {
                    sound.dispose();
                } catch (RuntimeException e) {
                    System.err.println("SoundManager.shutdown: failed to dispose sound: " + e.getMessage());
                }
            }
            mapSounds.clear();
        }
    }
}
