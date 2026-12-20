package top.morenrx.limbuscombat.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import top.morenrx.limbuscombat.LimbusCombat;

public class LCTags {
    public static class Items {
        public static final TagKey<Item> SLASH = create("slash");
        public static final TagKey<Item> PIERCE = create("pierce");
        public static final TagKey<Item> BLUNT = create("blunt");

        private static TagKey<Item> create(String name) {
            return TagKey.create(Registries.ITEM, LimbusCombat.id(name));
        }
    }

    public static class EntityTypes {
        public static final TagKey<EntityType<?>> SLASH_PROJECTILES = create("slash_projectiles");
        public static final TagKey<EntityType<?>> PIERCE_PROJECTILES = create("pierce_projectiles");
        public static final TagKey<EntityType<?>> BLUNT_PROJECTILES = create("blunt_projectiles");
        public static final TagKey<EntityType<?>> STAGGER_IMMUNE = create("stagger_immune");

        private static TagKey<EntityType<?>> create(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, LimbusCombat.id(name));
        }
    }
}
