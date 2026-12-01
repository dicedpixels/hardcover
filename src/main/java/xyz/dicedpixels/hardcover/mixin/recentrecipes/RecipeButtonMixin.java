package xyz.dicedpixels.hardcover.mixin.recentrecipes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.resources.Identifier;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import xyz.dicedpixels.hardcover.feature.RecentRecipes;
import xyz.dicedpixels.hardcover.gui.Sprites;

@Mixin(RecipeButton.class)
abstract class RecipeButtonMixin {
    @Shadow
    private RecipeCollection collection;

    @ModifyExpressionValue(method = "extractContents", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeButton;SLOT_CRAFTABLE_SPRITE:Lnet/minecraft/resources/Identifier;", opcode = Opcodes.GETSTATIC))
    private Identifier hardcover$craftable(Identifier original) {
        return hardcover$recent(Sprites.SLOT_CRAFTABLE_RECENT, original);
    }

    @ModifyExpressionValue(method = "extractContents", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeButton;SLOT_MANY_CRAFTABLE_SPRITE:Lnet/minecraft/resources/Identifier;", opcode = Opcodes.GETSTATIC))
    private Identifier hardcover$craftableMany(Identifier original) {
        return hardcover$recent(Sprites.SLOT_CRAFTABLE_MANY_RECENT, original);
    }

    @Unique
    private Identifier hardcover$recent(Identifier recent, Identifier original) {
        return RecentRecipes.isEnabled() && RecentRecipes.isRecent(collection) ? recent : original;
    }

    @ModifyExpressionValue(method = "extractContents", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeButton;SLOT_UNCRAFTABLE_SPRITE:Lnet/minecraft/resources/Identifier;", opcode = Opcodes.GETSTATIC))
    private Identifier hardcover$uncraftable(Identifier original) {
        return hardcover$recent(Sprites.SLOT_UNCRAFTABLE_RECENT, original);
    }

    @ModifyExpressionValue(method = "extractContents", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeButton;SLOT_MANY_UNCRAFTABLE_SPRITE:Lnet/minecraft/resources/Identifier;", opcode = Opcodes.GETSTATIC))
    private Identifier hardcover$uncraftableMany(Identifier original) {
        return hardcover$recent(Sprites.SLOT_UNCRAFTABLE_MANY_RECENT, original);
    }
}
