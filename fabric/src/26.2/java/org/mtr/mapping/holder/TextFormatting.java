package org.mtr.mapping.holder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;

public enum TextFormatting {
	BLACK(net.minecraft.ChatFormatting.BLACK),
	DARK_BLUE(net.minecraft.ChatFormatting.DARK_BLUE),
	DARK_GREEN(net.minecraft.ChatFormatting.DARK_GREEN),
	DARK_AQUA(net.minecraft.ChatFormatting.DARK_AQUA),
	DARK_RED(net.minecraft.ChatFormatting.DARK_RED),
	DARK_PURPLE(net.minecraft.ChatFormatting.DARK_PURPLE),
	GOLD(net.minecraft.ChatFormatting.GOLD),
	GRAY(net.minecraft.ChatFormatting.GRAY),
	DARK_GRAY(net.minecraft.ChatFormatting.DARK_GRAY),
	BLUE(net.minecraft.ChatFormatting.BLUE),
	GREEN(net.minecraft.ChatFormatting.GREEN),
	AQUA(net.minecraft.ChatFormatting.AQUA),
	RED(net.minecraft.ChatFormatting.RED),
	LIGHT_PURPLE(net.minecraft.ChatFormatting.LIGHT_PURPLE),
	YELLOW(net.minecraft.ChatFormatting.YELLOW),
	WHITE(net.minecraft.ChatFormatting.WHITE),
	OBFUSCATED(net.minecraft.ChatFormatting.OBFUSCATED),
	BOLD(net.minecraft.ChatFormatting.BOLD),
	STRIKETHROUGH(net.minecraft.ChatFormatting.STRIKETHROUGH),
	UNDERLINE(net.minecraft.ChatFormatting.UNDERLINE),
	ITALIC(net.minecraft.ChatFormatting.ITALIC),
	RESET(net.minecraft.ChatFormatting.RESET);

	public final net.minecraft.ChatFormatting data;

	TextFormatting(net.minecraft.ChatFormatting data) {
		this.data = data;
	}

	public static TextFormatting convert(net.minecraft.ChatFormatting data) {
		return data == null ? null : values()[data.ordinal()];
	}

	public boolean equals(TextFormatting other) {
		return other != null && data == other.data;
	}

	public static TextFormatting byColorIndex(int colorIndex) {
		return colorIndex >= 0 && colorIndex < 16 ? values()[colorIndex] : null;
	}

	public static TextFormatting byCode(char code) {
		return convert(net.minecraft.ChatFormatting.getByCode(code));
	}

	public boolean isModifier() {
		return ordinal() >= OBFUSCATED.ordinal() && ordinal() < RESET.ordinal();
	}

	public static String strip(String value) {
		return net.minecraft.ChatFormatting.stripFormatting(value);
	}

	public boolean isColor() {
		return ordinal() < OBFUSCATED.ordinal();
	}

	public Integer getColorValue() {
		final net.minecraft.network.chat.TextColor textColor = net.minecraft.network.chat.TextColor.fromLegacyFormat(data);
		return textColor == null ? null : textColor.getValue();
	}

	public String getName() {
		return data.name().toLowerCase(Locale.ROOT);
	}

	public int getColorIndex() {
		return isColor() ? ordinal() : -1;
	}

	public static TextFormatting byName(String name) {
		if (name == null) {
			return null;
		}
		try {
			return valueOf(name.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException ignored) {
			return null;
		}
	}

	public static Collection<String> getNames(boolean includeColors, boolean includeModifiers) {
		final Collection<String> names = new ArrayList<>();
		for (TextFormatting formatting : values()) {
			if ((includeColors && formatting.isColor()) || (includeModifiers && formatting.isModifier())) {
				names.add(formatting.getName());
			}
		}
		return names;
	}

	public static TextFormatting getRedMapped() {
		return RED;
	}

	public static TextFormatting getDarkPurpleMapped() {
		return DARK_PURPLE;
	}

	public static TextFormatting getStrikethroughMapped() {
		return STRIKETHROUGH;
	}

	public static TextFormatting getDarkGreenMapped() {
		return DARK_GREEN;
	}

	public static TextFormatting getYellowMapped() {
		return YELLOW;
	}

	public static TextFormatting getDarkGrayMapped() {
		return DARK_GRAY;
	}

	public static TextFormatting getAquaMapped() {
		return AQUA;
	}

	public static TextFormatting getWhiteMapped() {
		return WHITE;
	}

	public static TextFormatting getItalicMapped() {
		return ITALIC;
	}

	public static TextFormatting getDarkBlueMapped() {
		return DARK_BLUE;
	}

	public static TextFormatting getGreenMapped() {
		return GREEN;
	}

	public static TextFormatting getDarkRedMapped() {
		return DARK_RED;
	}

	public static TextFormatting getBlackMapped() {
		return BLACK;
	}

	public static TextFormatting getBoldMapped() {
		return BOLD;
	}

	public static TextFormatting getLightPurpleMapped() {
		return LIGHT_PURPLE;
	}

	public static TextFormatting getGrayMapped() {
		return GRAY;
	}

	public static TextFormatting getGoldMapped() {
		return GOLD;
	}

	public static TextFormatting getObfuscatedMapped() {
		return OBFUSCATED;
	}

	public static TextFormatting getBlueMapped() {
		return BLUE;
	}

	public static TextFormatting getResetMapped() {
		return RESET;
	}

	public static TextFormatting getDarkAquaMapped() {
		return DARK_AQUA;
	}

	public static TextFormatting getUnderlineMapped() {
		return UNDERLINE;
	}
}
