package yio.tro.onliyoy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import yio.tro.onliyoy.stuff.factor_yio.FactorYio;
import yio.tro.onliyoy.stuff.factor_yio.MovementType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreSmokeTest {

    private static HeadlessApplication application;

    @BeforeAll
    static void startBackend() throws InterruptedException {
        application = HeadlessGdxTestSupport.start();
    }

    @AfterAll
    static void stopBackend() {
        application.exit();
    }

    @Test
    void coreUtilitiesRunUnderHeadlessBackend() {
        assertNotNull(Gdx.app);
        assertEquals(PlatformType.pc, PlatformType.valueOf("pc"));
        assertTrue(BuildInfo.getDisplayVersion().contains(BuildInfo.VERSION));

        FactorYio factor = new FactorYio();
        factor.setValues(0, 0);
        factor.appear(MovementType.simple, 1);
        factor.move();
        assertTrue(factor.getValue() > 0);
    }
}
