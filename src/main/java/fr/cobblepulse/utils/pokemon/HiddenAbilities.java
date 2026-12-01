package fr.cobblepulse.utils.pokemon;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import fr.cobblepulse.utils.CobbleUtils;
import fr.cobblepulse.utils.config.Cfg;
import kotlin.Unit;

import java.util.Random;

/**
 * Talent cache des Pokemon sauvages. Cobblemon ne le donne jamais a l'etat sauvage ; ici, chaque apparition naturelle
 * (spawner de Cobblemon : marche, peche, appats) a 1 chance sur {@code general.json → wild.hidden_ability_rate}
 * (150 par defaut, comme Pixelmon ; 0 = jamais) d'avoir le talent cache de sa forme. Le leurre Talent cache de
 * CobblePulse Tools fait son propre tirage en plus. Un talent impose par l'apparition (ability=... d'un datapack)
 * n'est jamais remplace, et les Pokemon crees par commande (/pokespawn, /pokegive) ne sont pas concernes.
 */
public final class HiddenAbilities {
    private static final Random RND = new Random();

    private HiddenAbilities() {}

    public static void init() {
        CobblemonEvents.POKEMON_ENTITY_SPAWN.subscribe(Priority.NORMAL, e -> {
            try {
                if (!e.isCanceled()) {
                    maybeGive(e.getEntity(), RND.nextDouble());
                }
            } catch (Throwable t) {
                CobbleUtils.LOG.warn("[CobblePulse-Utils] Talent caché à l'apparition : {}", t.toString());
            }
            return Unit.INSTANCE;
        });
    }

    /** Chance (0 a 1) d'avoir le talent cache a l'apparition : 1 / taux, 0 si le taux vaut 0. */
    public static double chance() {
        double rate = Cfg.general.wild.hiddenAbilityRate;
        return rate > 0 ? Math.min(1, 1 / rate) : 0;
    }

    /** Talent cache de la forme du Pokemon (priorite basse dans Cobblemon), sinon null. */
    public static PotentialAbility hidden(Pokemon pk) {
        if (pk == null || pk.getForm() == null) return null;
        for (PotentialAbility a : pk.getForm().getAbilities()) {
            if (a.getPriority() == Priority.LOW) return a;
        }
        return null;
    }

    /** Tirage pour un Pokemon sauvage qui vient d'apparaitre ({@code roll} dans [0, 1[). Vrai si le talent a ete donne. */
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
