package top.morenrx.limbuscombat.init;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.LoadingModList;

import java.util.function.BooleanSupplier;

public class LCCompat {
    public static final BooleanSupplier JADE = isModLoaded("jade");
    public static final BooleanSupplier NEAT = isModLoaded("neat");
    public static final BooleanSupplier FIELD_GUIDE = isModLoaded("fieldguide");
    public static final BooleanSupplier ENHANCED_BOSS_BARS = isModLoaded("enhanced_boss_bars");
    public static final BooleanSupplier LYRA = isModLoaded("lyra");
    public static final BooleanSupplier SUMMONER = isModLoaded("summoner");
    public static final BooleanSupplier DAMAGE_INFO = isModLoaded("damage_info");
    public static final BooleanSupplier EMI = isModLoaded("emi");
    public static final BooleanSupplier CATALYST = isModLoaded("catalyst");

    private static BooleanSupplier isModLoaded(String modId) {
        return () -> ModList.get() != null
                ? ModList.get().isLoaded(modId)
                : (LoadingModList.get() != null && LoadingModList.get().getModFileById(modId) != null);
    }
}
