package yio.tro.onliyoy;

import com.badlogic.gdx.audio.Sound;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import yio.tro.onliyoy.game.debug.DebugFlags;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SoundLifecycleTest {

    @AfterEach
    void cleanUpSoundManager() {
        SoundManager.shutdown();
    }

    @Test
    void workerPlaysBeforeShutdownAndStopsIdempotently() throws InterruptedException {
        TrackingSound sound = new TrackingSound();
        SettingsManager.getInstance().soundEnabled = true;
        DebugFlags.testingModeEnabled = false;
        SoundThreadYio worker = new SoundThreadYio();
        worker.start();

        worker.playSound(sound);
        assertTrue(sound.played.await(2, TimeUnit.SECONDS));

        worker.shutdown();
        assertTrue(worker.awaitTermination(2000));
        worker.shutdown();
        assertTrue(worker.awaitTermination(2000));
        assertFalse(worker.isAlive());
        assertEquals(1, sound.playCount.get());
    }

    @Test
    void managerStopsWorkerBeforeDisposingSoundsAndCanShutdownTwice() throws Exception {
        TrackingSound sound = new TrackingSound();
        HashMap<SoundType, Sound> sounds = new HashMap<>();
        sounds.put(SoundType.button, sound);
        setSoundMap(sounds);
        setShuttingDown(false);
        SoundThreadYio worker = new SoundThreadYio();
        SoundManager.soundThreadYio = worker;
        worker.start();

        SettingsManager.getInstance().soundEnabled = true;
        DebugFlags.testingModeEnabled = false;
        SoundManager.playSound(SoundType.button, true);
        assertTrue(sound.played.await(2, TimeUnit.SECONDS));

        SoundManager.shutdown();
        SoundManager.shutdown();

        assertFalse(worker.isAlive());
        assertEquals(1, sound.playCount.get());
        assertEquals(1, sound.disposeCount.get());
        assertFalse(sound.disposedWhileWorkerAlive);
    }

    private void setSoundMap(HashMap<SoundType, Sound> sounds) throws Exception {
        Field field = SoundManager.class.getDeclaredField("mapSounds");
        field.setAccessible(true);
        field.set(null, sounds);
    }

    private void setShuttingDown(boolean value) throws Exception {
        Field field = SoundManager.class.getDeclaredField("shuttingDown");
        field.setAccessible(true);
        field.setBoolean(null, value);
    }

    private static class TrackingSound implements Sound {

        final CountDownLatch played = new CountDownLatch(1);
        final AtomicInteger playCount = new AtomicInteger();
        final AtomicInteger disposeCount = new AtomicInteger();
        volatile boolean disposedWhileWorkerAlive;

        @Override
        public long play() {
            playCount.incrementAndGet();
            played.countDown();
            return 1;
        }

        @Override
        public long play(float volume) { return play(); }

        @Override
        public long play(float volume, float pitch, float pan) { return play(); }

        @Override
        public long loop() { return 0; }

        @Override
        public long loop(float volume) { return 0; }

        @Override
        public long loop(float volume, float pitch, float pan) { return 0; }

        @Override
        public void stop() { }

        @Override
        public void pause() { }

        @Override
        public void resume() { }

        @Override
        public void dispose() {
            disposedWhileWorkerAlive = SoundManager.soundThreadYio != null && SoundManager.soundThreadYio.isAlive();
            disposeCount.incrementAndGet();
        }

        @Override
        public void stop(long soundId) { }

        @Override
        public void pause(long soundId) { }

        @Override
        public void resume(long soundId) { }

        @Override
        public void setLooping(long soundId, boolean looping) { }

        @Override
        public void setPitch(long soundId, float pitch) { }

        @Override
        public void setVolume(long soundId, float volume) { }

        @Override
        public void setPan(long soundId, float pan, float volume) { }
    }
}
