package ziyue.tjmetro.mapping;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LegacyGameRulesTest {
    @Test void convertsHistoricalNamesAndStringValuesWithoutTouchingOtherMods() {
        var original=JsonParser.parseString("{\"playerDetectRange\":\"7\",\"minecraft:smokeAlarmRange\":\"12\",\"preventBlockFalling\":\"true\",\"othermod:setting\":\"retained\"}");
        var migrated=LegacyGameRules.migrate(JsonOps.INSTANCE,original).getAsJsonObject();
        assertEquals(7,migrated.get("tjmetro:player_detect_range").getAsInt());
        assertTrue(migrated.get("tjmetro:player_detect_range").getAsJsonPrimitive().isNumber());
        assertEquals(12,migrated.get("tjmetro:smoke_alarm_range").getAsInt());
        assertTrue(migrated.get("tjmetro:prevent_block_falling").getAsBoolean());
        assertEquals("retained",migrated.get("othermod:setting").getAsString());
        assertTrue(original.getAsJsonObject().has("playerDetectRange"));
        assertFalse(migrated.has("playerDetectRange"));
        assertEquals(migrated,LegacyGameRules.migrate(JsonOps.INSTANCE,migrated));
    }
    @Test void explicitModernValueTakesPriorityAndEncodingRemainsNative() {
        var input=JsonParser.parseString("{\"playerDetectRange\":\"7\",\"tjmetro:player_detect_range\":9}");
        var result=LegacyGameRules.migrate(JsonOps.INSTANCE,input).getAsJsonObject();
        assertEquals(9,result.get("tjmetro:player_detect_range").getAsInt());assertEquals(1,result.size());
    }
}
