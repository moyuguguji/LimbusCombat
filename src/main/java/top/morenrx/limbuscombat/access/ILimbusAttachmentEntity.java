package top.morenrx.limbuscombat.access;

import top.morenrx.limbuscombat.api.PhysicalAttackType;

import java.util.EnumSet;
import java.util.Set;

public interface ILimbusAttachmentEntity {
    EnumSet<PhysicalAttackType> limbus_combat$getAttackTypes();

    void limbus_combat$setAttackTypes(Set<PhysicalAttackType> types);
}
