package top.morenrx.limbuscombat.compat.neat;

import vazkii.neat.NeatConfig;

public final class NeatCompat {
    // Matches vazkii.neat.HealthBarRenderer's plate world scale (0.0267f).
    private static final double NEAT_PLATE_SCALE = 0.0267D;
    private static final double CLEARANCE_ABOVE_NEAT = 0.35D;
    private static final double MIN_OFFSET_ABOVE_NAME_TAG = 0.95D;

    private NeatCompat() {
    }

    /**
     * Returns the Y offset above EntityAttachment.NAME_TAG so the stagger indicator
     * always sits cleanly above Neat's overhead health bar plate.
     */
    public static double getStaggerLabelOffsetAboveNameTag() {
        if (NeatConfig.instance == null) {
            return MIN_OFFSET_ABOVE_NAME_TAG;
        }
        double plateTop = NeatConfig.instance.heightAbove()
                + (NeatConfig.instance.backgroundHeight() + NeatConfig.instance.backgroundPadding()) * NEAT_PLATE_SCALE;
        return Math.max(MIN_OFFSET_ABOVE_NAME_TAG, plateTop + CLEARANCE_ABOVE_NEAT);
    }
}
