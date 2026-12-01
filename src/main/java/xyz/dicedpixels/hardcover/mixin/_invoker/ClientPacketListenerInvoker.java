package xyz.dicedpixels.hardcover.mixin._invoker;

import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientPacketListener.class)
public interface ClientPacketListenerInvoker {
    @Invoker("refreshRecipeBook")
    void hardcover$refreshRecipeBook(ClientRecipeBook book);
}
