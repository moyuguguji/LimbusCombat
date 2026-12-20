package top.morenrx.limbuscombat.compat.emi;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiStackList;
import dev.emi.emi.search.SearchStack;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.searchtree.SuffixArray;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class EmiSearchHelper {
    private EmiSearchHelper() {
    }

    public static Map<PhysicalAttackType, List<String>> buildTermLookup() {
        Map<PhysicalAttackType, List<String>> lookup = new EnumMap<>(PhysicalAttackType.class);
        for (PhysicalAttackType type : PhysicalAttackType.values()) {
            Set<String> terms = new LinkedHashSet<>(2);
            String localized = I18n.get(type.getTranslationKey()).toLowerCase(Locale.ROOT).trim();
            if (!localized.isEmpty()) {
                terms.add(localized);
            }
            terms.add(type.getSerializedName().toLowerCase(Locale.ROOT));
            lookup.put(type, List.copyOf(terms));
        }
        return lookup;
    }

    public static void indexAttackTypes(SuffixArray<SearchStack> tooltips, SuffixArray<EmiStack> aliases) {
        if (EmiStackList.stacks == null || EmiStackList.stacks.isEmpty()) {
            return;
        }
        Map<PhysicalAttackType, List<String>> termLookup = buildTermLookup();
        for (EmiStack stack : EmiStackList.stacks) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            try {
                ItemStack itemStack = stack.getItemStack();
                if (itemStack == null || itemStack.isEmpty()) {
                    continue;
                }
                EnumSet<PhysicalAttackType> types = WeaponTypeHelper.getItemDisplayAttackTypes(itemStack);
                if (types.isEmpty()) {
                    continue;
                }
                SearchStack searchStack = new SearchStack(stack);
                EmiStack strictStack = stack.copy().comparison(EmiPort.compareStrict());
                for (PhysicalAttackType type : types) {
                    List<String> terms = termLookup.get(type);
                    if (terms == null) {
                        continue;
                    }
                    for (String term : terms) {
                        if (tooltips != null) {
                            tooltips.add(searchStack, term);
                        }
                        if (aliases != null) {
                            aliases.add(strictStack, term);
                        }
                    }
                }
            } catch (Exception ignored) {
                // Keep EMI search baking resilient against modded ItemStack edge cases.
            }
        }
    }

    public static List<Component> getSearchComponents(ItemStack stack) {
        EnumSet<PhysicalAttackType> types = WeaponTypeHelper.getItemDisplayAttackTypes(stack);
        if (types.isEmpty()) {
            return List.of();
        }
        List<Component> extra = new ArrayList<>(types.size() * 2);
        for (PhysicalAttackType type : types) {
            Component localized = Component.translatable(type.getTranslationKey());
            extra.add(localized);
            String serialized = type.getSerializedName();
            if (!localized.getString().toLowerCase(Locale.ROOT).equals(serialized)) {
                extra.add(Component.literal(serialized));
            }
        }
        return extra;
    }
}
