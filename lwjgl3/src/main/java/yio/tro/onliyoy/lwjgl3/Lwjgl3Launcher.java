package yio.tro.onliyoy.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import yio.tro.onliyoy.BuildInfo;
import yio.tro.onliyoy.PlatformType;
import yio.tro.onliyoy.YioGdxGame;

public final class Lwjgl3Launcher {

    private Lwjgl3Launcher() {
    }

    public static void main(String[] args) {
        System.out.println("Starting " + BuildInfo.getDisplayVersion());

        YioGdxGame.platformType = PlatformType.pc;
        YioGdxGame game = new YioGdxGame();
        game.signInManager = new DesktopSignInManager();
        game.billingManager = new DesktopBillingManager();
        game.setOfflineModeOnStartup(true);

        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Antiyoy HD");
        configuration.setWindowedMode(1280, 720);
        configuration.setResizable(true);
        configuration.useVsync(true);
        configuration.setForegroundFPS(60);

        new Lwjgl3Application(game, configuration);
    }
}
