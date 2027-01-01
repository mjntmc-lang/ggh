package combo.mixin;

import combo.ComboMod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    // Lets a spear jab (Lunge) go through early. The cooldown indicator is left alone.
    @Inject(method = "cannotAttackWithItem", at = @At("HEAD"), cancellable = true)
    private void combo$noLungeWait(ItemStack stack, int ticks, CallbackInfoReturnable<Boolean> cir) {
        if (ComboMod.singleplayer && ComboMod.lunge && stack.has(DataComponents.PIERCING_WEAPON)) {
            cir.setReturnValue(false);
        }
    }
}
