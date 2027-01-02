package org.mtr.mapping.holder;

import javax.annotation.ParametersAreNonnullByDefault;
import org.mtr.mapping.tool.HolderBase;

@ParametersAreNonnullByDefault
public final class VertexFormat extends HolderBase<com.mojang.blaze3d.vertex.VertexFormat> {
   public VertexFormat(com.mojang.blaze3d.vertex.VertexFormat data) {
      super(data);
   }

}
