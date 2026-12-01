package xyz.dicedpixels.hardcover.feature;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.NameAndId;
import xyz.dicedpixels.hardcover.config.ConfigHolder;

public interface RecipeUnlocker {
    static void init() {
        ServerPlayConnectionEvents.JOIN.register((listener, _, server) -> unlock(listener, server));
    }

    private static void unlock(ServerGamePacketListenerImpl listener, MinecraftServer server) {
        if (ConfigHolder.clientConfig.unlockAllRecipes && server.isSingleplayerOwner(
            new NameAndId(listener.player.getGameProfile()))) {
            var player = listener.player;
            var book = player.getRecipeBook();
            for (var recipe : server.getRecipeManager().getLearnableRecipes()) {
                if (!book.contains(recipe.id())) {
                    book.add(recipe.id());
                    CriteriaTriggers.RECIPE_UNLOCKED.trigger(player, recipe);
                }
            }
        }
    }
}
