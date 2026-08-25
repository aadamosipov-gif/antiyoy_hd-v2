package yio.tro.onliyoy.lwjgl3;

import yio.tro.onliyoy.ISignInManagerYio;
import yio.tro.onliyoy.net.shared.NetSignInData;

/** Offline desktop development has no external identity provider. */
public final class DesktopSignInManager implements ISignInManagerYio {

    @Override
    public void apply(NetSignInData netSignInData) {
        netSignInData.reset();
        netSignInData.provider = "desktop-offline";
    }

    @Override
    public boolean isReady() {
        return true;
    }
}
