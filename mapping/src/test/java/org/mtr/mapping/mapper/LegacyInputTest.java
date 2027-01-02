package org.mtr.mapping.mapper;

import com.mojang.blaze3d.platform.InputConstants;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** 26.2 使用 GLFW，MTR 的按鍵編號應原值對應到 Minecraft 的常數 */
class LegacyInputTest {
    @Test void matchesMinecraftKeyConstants() {
        assertEquals(InputConstants.KEY_A,LegacyInput.keyToNative(65));
        assertEquals(InputConstants.KEY_ESCAPE,LegacyInput.keyToNative(256));
        assertEquals(InputConstants.KEY_LSHIFT,LegacyInput.keyToNative(340));
        assertEquals(-1,LegacyInput.keyToLegacy(-1));
    }
    @Test void matchesMinecraftMouseButtons() {
        assertEquals(InputConstants.MOUSE_BUTTON_LEFT,LegacyInput.mouseToNative(0));
        assertEquals(InputConstants.MOUSE_BUTTON_RIGHT,LegacyInput.mouseToNative(1));
        assertEquals(InputConstants.MOUSE_BUTTON_MIDDLE,LegacyInput.mouseToNative(2));
    }
    @Test void preservesAllModifierCombinations() {
        for(int modifiers=0;modifiers<64;modifiers++)assertEquals(modifiers,LegacyInput.modifiersToLegacy(LegacyInput.modifiersToNative(modifiers)));
    }
}
