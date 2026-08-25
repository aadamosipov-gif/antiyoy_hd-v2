package yio.tro.onliyoy;

import com.badlogic.gdx.audio.Sound;

import java.util.concurrent.atomic.AtomicReference;

public class SoundThreadYio extends Thread {


    private final AtomicReference<Sound> pendingSound;
    private volatile boolean running;


    public SoundThreadYio() {
        super("antiyoy-sound");
        pendingSound = new AtomicReference<>();
        running = true;
    }


    public void playSound(Sound sound) {
        if (!running || sound == null) return;
        pendingSound.set(sound);
        interrupt();
    }


    @Override
    public void run() {
        while (running) {
            Sound sound = pendingSound.getAndSet(null);
            if (running && sound != null) {
                SoundManager.playSoundDirectly(sound);
            }

            try {
                Thread.sleep(15);
            } catch (InterruptedException e) {
                // Re-check the volatile lifecycle flag and any newly queued sound.
            }
        }

        pendingSound.set(null);
    }


    public void shutdown() {
        running = false;
        pendingSound.set(null);
        interrupt();
    }


    public boolean awaitTermination(long timeoutMillis) {
        try {
            join(timeoutMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return !isAlive();
    }
}
