package top.morenrx.limbuscombat.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class PlayerResistanceKnowledge implements INBTSerializable<CompoundTag> {
    private final Map<ResourceLocation, Byte> unlockedMaskByEntity = new HashMap<>();

    public boolean isUnlocked(EntityType<?> entityType, PhysicalAttackType attackType) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        return isUnlocked(id, attackType);
    }

    public boolean isUnlocked(ResourceLocation entityId, PhysicalAttackType attackType) {
        byte mask = unlockedMaskByEntity.getOrDefault(entityId, (byte) 0);
        return (mask & attackType.getMask()) != 0;
    }

    public boolean unlock(EntityType<?> entityType, Collection<PhysicalAttackType> attackTypes) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        byte oldMask = unlockedMaskByEntity.getOrDefault(id, (byte) 0);
        byte newMask = oldMask;
        for (PhysicalAttackType type : attackTypes) {
            newMask = (byte) (newMask | type.getMask());
        }
        if (newMask != oldMask) {
            unlockedMaskByEntity.put(id, newMask);
            return true;
        }
        return false;
    }

    public void unlockAll(Collection<ResourceLocation> entityIds) {
        byte all = (byte) (PhysicalAttackType.SLASH.getMask()
                | PhysicalAttackType.PIERCE.getMask()
                | PhysicalAttackType.BLUNT.getMask());
        for (ResourceLocation id : entityIds) {
            unlockedMaskByEntity.put(id, all);
        }
    }

    public void clear() {
        unlockedMaskByEntity.clear();
    }

    public Map<ResourceLocation, Byte> getRawMap() {
        return unlockedMaskByEntity;
    }

    public void replaceFrom(Map<ResourceLocation, Byte> map) {
        unlockedMaskByEntity.clear();
        unlockedMaskByEntity.putAll(map);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag root = new CompoundTag();
        CompoundTag entities = new CompoundTag();
        for (Map.Entry<ResourceLocation, Byte> entry : unlockedMaskByEntity.entrySet()) {
            entities.putByte(entry.getKey().toString(), entry.getValue());
        }
        root.put("Entities", entities);
        return root;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        unlockedMaskByEntity.clear();
        if (tag.contains("Entities")) {
            CompoundTag entities = tag.getCompound("Entities");
            for (String key : entities.getAllKeys()) {
                ResourceLocation id = ResourceLocation.tryParse(key);
                if (id != null) {
                    unlockedMaskByEntity.put(id, entities.getByte(key));
                }
            }
        }
    }
}
