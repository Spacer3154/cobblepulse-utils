package fr.cobblepulse.utils.integration;

import fr.cobblepulse.utils.CobbleUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

/**
 * Pont optionnel vers CobblePulse Tools (fr.cobblepulse.tools.api.ToolsApi), par reflexion : aucune dependance de
 * compilation, sans effet si Tools est absent ou plus ancien.
 * - leurre Boss : multiplicateur de la chance de promotion d'une apparition causee par le joueur ;
 * - /repair : un leurre ne se repare que si lures.json l'autorise (allow_repair).
 */
public final class ToolsBridge {
    private static boolean init;
    private static Method boss, repair;

    private ToolsBridge() {}

    private static void init() {
        if (init) return;
        init = true;
        if (!FabricLoader.getInstance().isModLoaded("cobblepulse_tools")) return;
        try {
            Class<?> c = Class.forName("fr.cobblepulse.tools.api.ToolsApi");
            boss = c.getMethod("bossMultiplier", ServerPlayer.class);
            repair = c.getMethod("repair", ItemStack.class);
            CobbleUtils.LOG.info("[CobblePulse-Utils] CobblePulse Tools détecté : leurres Boss et /repair des leurres pris en charge.");
        } catch (Throwable t) {
            CobbleUtils.LOG.warn("[CobblePulse-Utils] API de CobblePulse Tools introuvable ({}) : leurres ignorés.", t.toString());
            boss = repair = null;
        }
    }

    /** Multiplicateur de chance de Boss (1 sans Tools, sans joueur ou sans leurre Boss). */
    public static double bossMultiplier(ServerPlayer player) {
        init();
        if (boss == null || player == null) return 1;
        try {
            double m = ((Number) boss.invoke(null, player)).doubleValue();
            return m > 0 && Double.isFinite(m) ? m : 1;
        } catch (Throwable t) {
            return 1;
        }
    }

    /** -1 : pas un leurre (reparation normale) ; 0 : leurre non reparable ou intact ; 1 : leurre repare. */
    public static int repair(ItemStack stack) {
        init();
        if (repair == null || stack == null || stack.isEmpty()) return -1;
        try {
            return ((Number) repair.invoke(null, stack)).intValue();
        } catch (Throwable t) {
            return -1;
        }
    }

    public static boolean present() {
        init();
        return boss != null;
    }
}
