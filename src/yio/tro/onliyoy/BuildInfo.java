package yio.tro.onliyoy;

/** Build metadata kept static so identical sources produce identical bytecode. */
public final class BuildInfo {

    public static final String VERSION = "0.0.0-m0";
    public static final String UPSTREAM_COMMIT = "120bd3c60eef1eccdda583cd5d9d70b1c493e4f5";

    private BuildInfo() {
    }

    public static String getDisplayVersion() {
        return "Antiyoy HD " + VERSION + " (upstream " + UPSTREAM_COMMIT.substring(0, 7) + ")";
    }
}
