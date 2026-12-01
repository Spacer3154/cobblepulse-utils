package fr.cobblepulse.utils.mixin;

import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnAction;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import fr.cobblepulse.utils.pokemon.HiddenAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Apparition naturelle d'un Pokemon (spawner de Cobblemon : marche, peche, appats) : tirage du talent cache des que
 * l'entite est creee, avec les proprietes de l'apparition sous la main (un talent qu'elles imposent est conserve).
 */
@Mixin(value = PokemonSpawnAction.class, remap = false)
public abstract class PokemonSpawnActionMixin implements HiddenAbilities.Hooked {
    @Inject(method = "createEntity()Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;", at = @At("RETURN"), require = 0, remap = false)
    private void cobblepulse$hiddenAbility(CallbackInfoReturnable<PokemonEntity> cir) {
        HiddenAbilities.onSpawnAction(((PokemonSpawnAction) (Object) this).getProps(), cir.getReturnValue());
    }
}
