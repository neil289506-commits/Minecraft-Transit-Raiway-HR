package ziyue.tjmetro.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.gamerules.GameRuleMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ziyue.tjmetro.mapping.LegacyGameRules;

@Mixin(GameRuleMap.class)
public abstract class LegacyGameRulesMixin {
    @ModifyExpressionValue(method="<clinit>",at=@At(value="INVOKE",target="Lcom/mojang/serialization/Codec;xmap(Ljava/util/function/Function;Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;"))
    private static Codec<GameRuleMap> tjmetro$migrateLegacyRules(Codec<GameRuleMap> original){return LegacyGameRules.wrap(original);}
}
