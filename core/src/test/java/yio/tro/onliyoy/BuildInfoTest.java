package yio.tro.onliyoy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuildInfoTest {

    @Test
    void runtimeMetadataMatchesAuthoritativeBuildProperties() {
        assertEquals(System.getProperty("project.version"), BuildInfo.VERSION);
        assertEquals(System.getProperty("project.upstreamCommit"), BuildInfo.UPSTREAM_COMMIT);
    }
}
