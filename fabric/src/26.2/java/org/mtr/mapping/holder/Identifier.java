package org.mtr.mapping.holder;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.mtr.mapping.tool.HolderBase;

public final class Identifier extends HolderBase<net.minecraft.resources.Identifier> implements Comparable<Identifier> {

	public Identifier(net.minecraft.resources.Identifier data) {
		super(data);
	}

	public static Identifier cast(HolderBase<?> data) {
		return new Identifier((net.minecraft.resources.Identifier) data.data);
	}

	public static boolean isInstance(HolderBase<?> data) {
		return data.data instanceof net.minecraft.resources.Identifier;
	}

	public static Identifier fromCommandInput(StringReader reader) throws CommandSyntaxException {
		return new Identifier(net.minecraft.resources.Identifier.read(reader));
	}

	public String getNamespace() {
		return data.getNamespace();
	}

	public static Identifier tryParse(String value) {
		final net.minecraft.resources.Identifier identifier = net.minecraft.resources.Identifier.tryParse(value);
		return identifier == null ? null : new Identifier(identifier);
	}

	public String getPath() {
		return data.getPath();
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof Identifier identifier && data.equals(identifier.data);
	}

	@Override
	public int hashCode() {
		return data.hashCode();
	}

	@Override
	public int compareTo(Identifier other) {
		return data.compareTo(other.data);
	}

	public Identifier(String id) {
		this(net.minecraft.resources.Identifier.parse(id));
	}

	public Identifier(String namespace, String path) {
		this(net.minecraft.resources.Identifier.fromNamespaceAndPath(namespace, path));
	}
}
