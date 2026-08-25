package yio.tro.onliyoy.stuff;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AtlasLoaderParsingTest {

    @Test
    void parsesCrLfAndLfWithoutTruncatingDimensions() {
        String lf = "compression=2.0\nrows=1024\nlegacy_region.png#0 7 160 160\n";
        AtlasLoader.AtlasStructure lfStructure = AtlasLoader.parseStructure(lf);
        AtlasLoader.AtlasStructure crlfStructure = AtlasLoader.parseStructure(lf.replace("\n", "\r\n"));

        assertStructure(lfStructure);
        assertStructure(crlfStructure);
    }

    @Test
    void rejectsMalformedEntriesInsteadOfTruncatingThem() {
        assertThrows(IllegalArgumentException.class,
                () -> AtlasLoader.parseStructure("rows=1024\nbroken.png#0 0 160\n"));
        assertThrows(IllegalArgumentException.class,
                () -> AtlasLoader.parseStructure("rows=102x\nvalid.png#0 0 160 160\n"));
    }

    private void assertStructure(AtlasLoader.AtlasStructure structure) {
        assertEquals(1024, structure.rows);
        RectangleYio region = structure.mapMetrics.get("legacy_region.png");
        assertEquals(0, region.x);
        assertEquals(7, region.y);
        assertEquals(160, region.width);
        assertEquals(160, region.height);
    }
}
