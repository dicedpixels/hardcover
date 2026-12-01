package xyz.dicedpixels.hardcover.mixin.creativetabs;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.CreativeTabs;

@Mixin(CraftingRecipeBookComponent.class)
abstract class CraftingRecipeBookComponentMixin {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;<init>(Lnet/minecraft/world/inventory/RecipeBookMenu;Ljava/util/List;)V"), index = 1)
    private static List<TabInfo> hardcover$tabInfos(List<TabInfo> original) {
        return ConfigHolder.clientConfig.creativeTabs && CreativeTabs.hasTabs() ? CreativeTabs.tabInfo() : original;
    }
}
