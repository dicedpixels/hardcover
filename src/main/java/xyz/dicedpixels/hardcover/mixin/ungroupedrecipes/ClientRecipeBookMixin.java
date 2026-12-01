package xyz.dicedpixels.hardcover.mixin.ungroupedrecipes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.UngroupedRecipes;

@Mixin(ClientRecipeBook.class)
abstract class ClientRecipeBookMixin {
    @ModifyExpressionValue(method = "categorizeAndGroupRecipes", at = @At(value = "INVOKE", target = "Ljava/util/OptionalInt;isEmpty()Z"))
    private static boolean hardcover$ungroup(boolean original) {
        return original || ConfigHolder.clientConfig.ungroupedRecipes;
    }

    @ModifyReturnValue(method = "getCollection", at = @At("RETURN"))
    private List<RecipeCollection> hardcover$populate(List<RecipeCollection> original) {
        return UngroupedRecipes.populate(original);
    }
}
