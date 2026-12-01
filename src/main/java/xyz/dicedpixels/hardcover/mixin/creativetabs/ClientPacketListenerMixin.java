package xyz.dicedpixels.hardcover.mixin.creativetabs;

import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.CreativeTabs;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Inject(method = "refreshRecipeBook", at = @At("TAIL"))
    private void hardcover$invalidate(ClientRecipeBook book, CallbackInfo callback) {
        CreativeTabs.invalidate();
    }
}
