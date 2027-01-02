package org.mtr.mapping.mapper;

/**
 * MTR 對外的按鍵、滑鼠編號沿用 GLFW。Minecraft 26.2 本身就使用 GLFW，所以這裡是原值轉換
 * （26.3 改用 SDL，上游移植版才需要對照表）。
 */
public final class LegacyInput {
    public static int keyToNative(int key){return key;}
    public static int keyToLegacy(int key){return key;}
    public static int modifiersToLegacy(int value){return value;}
    public static int modifiersToNative(int value){return value;}
    public static int mouseToLegacy(int button){return button;}
    public static int mouseToNative(int button){return button;}
    private LegacyInput(){}
}
