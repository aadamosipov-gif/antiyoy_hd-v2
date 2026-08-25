package yio.tro.onliyoy;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

final class HeadlessGdxTestSupport {

    private HeadlessGdxTestSupport() {
    }

    static HeadlessApplication start() throws InterruptedException {
        final CountDownLatch created = new CountDownLatch(1);
        HeadlessApplicationConfiguration configuration = new HeadlessApplicationConfiguration();
        configuration.updatesPerSecond = -1;
        HeadlessApplication application = new HeadlessApplication(new ApplicationAdapter() {
            @Override
            public void create() {
                created.countDown();
            }
        }, configuration);
        if (!created.await(5, TimeUnit.SECONDS)) {
            application.exit();
            throw new IllegalStateException("Timed out starting the libGDX headless backend");
        }
        return application;
    }
}
