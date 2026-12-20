package top.morenrx.limbuscombat.access;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

public interface ILimbusDamageInfo {
    @Nullable
    PhysicalAttackType limbus_combat$getAttackType();

    void limbus_combat$setAttackType(@Nullable PhysicalAttackType type);

    void limbus_combat$renderAttackTypeIcon(VertexConsumer consumer, Quaternionf cameraRot, Vec3 cameraPos, float partialTick);
}
