package top.morenrx.limbuscombat.client.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

import java.util.List;

public record AttackTypeTooltipData(List<PhysicalAttackType> types) implements TooltipComponent {
}
