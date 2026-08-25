package yio.tro.onliyoy.game.export_import;

import org.junit.jupiter.api.Test;
import yio.tro.onliyoy.game.core_model.CoreModel;
import yio.tro.onliyoy.game.core_model.EntityType;
import yio.tro.onliyoy.game.core_model.HColor;
import yio.tro.onliyoy.game.core_model.PlayerEntity;
import yio.tro.onliyoy.game.core_model.ruleset.RulesType;
import yio.tro.onliyoy.game.general.LevelSize;
import yio.tro.onliyoy.stuff.RectangleYio;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelCodeRoundTripSmokeTest {

    @Test
    void exportsAndLoadsDeterministicCoreSections() {
        CoreModel source = createModel();
        source.getHex(0, 0).setColor(HColor.yellow);
        source.currentUnitId = 17;
        source.turnsManager.turnIndex = 1;
        source.turnsManager.lap = 3;

        String levelCode = export(source);
        assertTrue(levelCode.startsWith("onliyoy_level_code#client_init:small,-1#"));
        assertTrue(levelCode.endsWith("#"));

        IwExtractLevelSize sizeReader = new IwExtractLevelSize();
        sizeReader.perform(levelCode);
        assertEquals(LevelSize.small, sizeReader.levelSize);

        CoreModel loaded = createModel();
        new IwCoreGraph(loaded).perform(levelCode);
        loaded.resetHexes();
        new IwCoreRules(loaded).perform(levelCode);
        new IwCoreHexes(loaded).perform(levelCode);
        new IwCoreCurrentIds(loaded).perform(levelCode);
        new IwCorePlayerEntities(loaded).perform(levelCode);
        new IwReadiness(loaded).perform(levelCode);
        new IwCoreTurn(loaded).perform(levelCode);
        new IwCoreDiplomacy(loaded).perform(levelCode);
        new IwCoreMailBasket(loaded).perform(levelCode);
        new IwCoreFogOfWar(loaded).perform(levelCode);

        assertEquals(source.encodeHexes(), loaded.encodeHexes());
        assertEquals(source.entitiesManager.encode(), loaded.entitiesManager.encode());
        assertEquals(source.encodeRules(), loaded.encodeRules());
        assertEquals(source.turnsManager.encode(), loaded.turnsManager.encode());
        assertEquals(source.currentUnitId, loaded.currentUnitId);
        assertEquals(levelCode, export(loaded));
    }

    private CoreModel createModel() {
        CoreModel model = new CoreModel("level-code-smoke");
        RectangleYio bounds = new RectangleYio();
        bounds.set(0, 0, 130, 208);
        model.buildGraph(bounds, 9.1f);
        model.setRules(RulesType.def, 1);

        ArrayList<PlayerEntity> entities = new ArrayList<PlayerEntity>();
        PlayerEntity human = new PlayerEntity(model.entitiesManager, EntityType.human, HColor.yellow);
        human.setName("Human");
        entities.add(human);
        PlayerEntity ai = new PlayerEntity(model.entitiesManager, EntityType.ai_balancer, HColor.green);
        ai.setName("Robot");
        entities.add(ai);
        model.entitiesManager.initialize(entities);
        return model;
    }

    private String export(CoreModel model) {
        ExportParameters parameters = new ExportParameters();
        parameters.setInitialLevelSize(LevelSize.small);
        parameters.setAiVersionCode(-1);
        parameters.setCoreModel(model);
        return new ExportManager().perform(parameters);
    }
}
