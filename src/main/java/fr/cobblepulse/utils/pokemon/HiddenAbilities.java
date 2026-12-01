package fr.cobblepulse.utils.pokemon;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnAction;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import fr.cobblepulse.utils.CobbleUtils;
import fr.cobblepulse.utils.config.Cfg;

import java.util.Random;

/**
 * Talent cache des Pokemon sauvages. Cobblemon ne le donne jamais a l'etat sauvage ; ici, chaque apparition naturelle
 * (spawner de Cobblemon : marche, peche, appats, /spawnpokemonfrompool) a 1 chance sur
 * {@code general.json → wild.hidden_ability_rate} (150 par defaut, comme Pixelmon ; 0 = jamais) d'avoir le talent cache
 * de sa forme, especes des datapacks comprises. Un talent impose par le fichier d'apparition (ability=...) est conserve,
 * et les Pokemon crees par commande (/pokespawn, /pokegive) ne sont pas concernes. Le leurre Talent cache de
 * CobblePulse Tools fait son propre tirage en plus. Le tirage est fait par mixin/PokemonSpawnActionMixin.
 */
public final class HiddenAbilities {
    private static final Random RND = new Random();

    /** Pose sur PokemonSpawnAction par le mixin : prouve que le tirage est branche. */
    public interface Hooked {}

    private HiddenAbilities() {}

    public static void init() {
        if (!hooked()) {
            CobbleUtils.LOG.warn("[CobblePulse-Utils] Talent caché des sauvages inactif : PokemonSpawnAction.createEntity introuvable dans cette version de Cobblemon.");
        }
    }

    public static boolean hooked() {
        return Hooked.class.isAssignableFrom(PokemonSpawnAction.class);
    }

    /** Chance (0 a 1) d'avoir le talent cache a l'apparition : 1 / taux, 0 si le taux vaut 0. */
    public static double chance() {
        double rate = Cfg.general.wild.hiddenAbilityRate;
        return rate > 0 ? Math.min(1, 1 / rate) : 0;
    }

    /** Appele par le mixin a la creation d'un Pokemon par une apparition naturelle. */
    public static void onSpawnAction(PokemonProperties props, PokemonEntity entity) {
        try {
            onSpawnAction(props, entity, RND.nextDouble());
        } catch (Throwable t) {
            CobbleUtils.LOG.warn("[CobblePulse-Utils] Talent caché à l'apparition : {}", t.toString());
        }
    }

    /** Tirage ({@code roll} dans [0, 1[) sauf si les proprietes de l'apparition imposent un talent. */
    public static boolean onSpawnAction(PokemonProperties props, PokemonEntity entity, double roll) {
        if (props != null && props.getAbility() != null && !props.getAbility().isBlank()) return false;
        return maybeGive(entity, roll);
    }

    /** Talent cache de la forme du Pokemon (priorite basse dans Cobblemon), sinon null. */
    public static PotentialAbility hidden(Pokemon pk) {
        if (pk == null || pk.getForm() == null) return null;
        for (PotentialAbility a : pk.getForm().getAbilities()) {
            if (a.getPriority() == Priority.LOW) return a;
        }
        return null;
    }

    /** Tirage pour un Pokemon sauvage ({@code roll} dans [0, 1[). Vrai si le talent a ete donne. */
    public static boolean maybeGive(PokemonEntity entity, double roll) {
        if (entity == null) return false;
        Pokemon pk = entity.getPokemon();
        if (pk == null || !pk.isWild() || pk.getAbility().getForced()) return false;
        if (roll >= chance()) return false;
        return give(pk);
    }

    /** Donne le talent cache (faux si l'espece n'en a pas ou l'a deja). */
    public static boolean give(Pokemon pk) {
        PotentialAbility h = hidden(pk);
        if (h == null || pk.getAbility().getTemplate() == h.getTemplate()) return false;
        pk.updateAbility(h.getTemplate().create(false, Priority.LOW));
        return true;
    }
}
