package yio.tro.onliyoy.game.export_import;

import org.junit.jupiter.api.Test;
import yio.tro.onliyoy.game.core_model.CoreModel;
import yio.tro.onliyoy.game.core_model.EntityType;
import yio.tro.onliyoy.game.core_model.HColor;
import yio.tro.onliyoy.game.core_model.Hex;
import yio.tro.onliyoy.game.core_model.PieceType;
import yio.tro.onliyoy.game.core_model.PlayerEntity;
import yio.tro.onliyoy.game.core_model.Relation;
import yio.tro.onliyoy.game.core_model.RelationType;
import yio.tro.onliyoy.game.core_model.core_provinces.Province;
import yio.tro.onliyoy.game.general.LevelSize;
import yio.tro.onliyoy.stuff.RectangleYio;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyLevelCodeFixtureTest {

    private static final String FIXTURE = "/fixtures/upstream-120bd3c-rich-level-code.txt";

    @Test
    void importsImmutableUpstreamFixtureWithConcreteLegacySemantics() throws IOException {
        String levelCode = readFixture();
        IwExtractLevelSize sizeReader = new IwExtractLevelSize();
        sizeReader.perform(levelCode);
        assertEquals(LevelSize.small, sizeReader.levelSize);

        CoreModel model = new CoreModel("legacy-fixture-import");
        model.buildGraph(new RectangleYio(0, 0, 130, 208), 9.1f);
        new IwCoreRules(model).perform(levelCode);
        new IwCorePlayerEntities(model).perform(levelCode);
        new IwCoreGraph(model).perform(levelCode);
        model.resetHexes();
        new IwCoreHexes(model).perform(levelCode);
        model.provincesManager.builder.doGrantPermission();
        model.provincesManager.builder.apply();
        new IwCoreCurrentIds(model).perform(levelCode);
        new IwCoreProvinces(model).perform(levelCode);
        new IwReadiness(model).perform(levelCode);
        new IwCoreTurn(model).perform(levelCode);
        new IwCoreDiplomacy(model).perform(levelCode);
        new IwCoreMailBasket(model).perform(levelCode);
        new IwCoreFogOfWar(model).perform(levelCode);

        assertEquals(2, model.entitiesManager.entities.length);
        PlayerEntity human = model.entitiesManager.getEntity(HColor.yellow);
        PlayerEntity ai = model.entitiesManager.getEntity(HColor.green);
        assertNotNull(human);
        assertNotNull(ai);
        assertEquals(EntityType.human, human.type);
        assertEquals("LegacyHuman", human.name);
        assertEquals(EntityType.ai_balancer, ai.type);
        assertEquals("LegacyRobot", ai.name);

        Province yellow = model.provincesManager.getProvince(HColor.yellow);
        Province green = model.provincesManager.getProvince(HColor.green);
        assertNotNull(yellow);
        assertNotNull(green);
        assertEquals(3, yellow.getHexes().size());
        assertEquals(5, yellow.getId());
        assertEquals(125, yellow.getMoney());
        assertEquals("Oldhaven", yellow.getCityName());
        assertEquals(3, green.getHexes().size());
        assertEquals(8, green.getId());
        assertEquals(77, green.getMoney());
        assertEquals("Greentower", green.getCityName());
        assertEquals(12, model.provincesManager.currentId);

        assertHex(model, 0, 0, HColor.yellow, PieceType.city, -1);
        assertHex(model, 1, 0, HColor.yellow, PieceType.peasant, 41);
        assertHex(model, 0, 1, HColor.yellow, null, -1);
        assertHex(model, -2, 0, HColor.green, PieceType.tower, -1);
        assertHex(model, -3, 0, HColor.green, null, -1);
        assertHex(model, -2, -1, HColor.green, null, -1);

        assertEquals(43, model.currentUnitId);
        assertEquals(1, model.turnsManager.turnIndex);
        assertEquals(7, model.turnsManager.lap);
        assertTrue(model.readinessManager.isReady(model.getHex(1, 0)));
        assertTrue(model.diplomacyManager.enabled);
        Relation relation = human.getRelation(ai);
        assertNotNull(relation);
        assertEquals(RelationType.friend, relation.type);
        assertEquals(4, relation.lock);
        assertFalse(model.fogOfWarManager.enabled);
    }

    private String readFixture() throws IOException {
        try (InputStream input = getClass().getResourceAsStream(FIXTURE)) {
            assertNotNull(input, "Missing immutable upstream fixture");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8).trim();
        }
    }

    private void assertHex(CoreModel model, int c1, int c2, HColor color, PieceType piece, int unitId) {
        Hex hex = model.getHex(c1, c2);
        assertNotNull(hex);
        assertEquals(color, hex.color);
        assertEquals(piece, hex.piece);
        assertEquals(unitId, hex.unitId);
    }
}
