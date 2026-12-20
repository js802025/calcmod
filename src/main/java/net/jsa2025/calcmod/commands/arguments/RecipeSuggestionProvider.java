package net.jsa2025.calcmod.commands.arguments;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public class RecipeSuggestionProvider implements ServerOnlyCustomSuggestion {
    
    @Override
    public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        // context.getSource().getWorld().getRecipeManager().keys().map(recipe -> {
        //     String item = recipe.getNamespace();
        //     if (item == null) {
        //         return item;
        //     }
        //     if (builder.getRemaining().isEmpty() || item.startsWith(builder.getRemaining())) {
        //         builder.suggest(item);
        //     }

        //     return item;
        // });
        Collection<RecipeHolder<?>> recipeStream = server.getRecipeManager().getRecipes();
        recipeStream.forEach(recipe -> {
            if (!recipe.value().display().isEmpty()) {
                String item = getFullPath(BuiltInRegistries.ITEM.getKey(recipe.value().display().get(0).result().resolveForFirstStack(SlotDisplayContext.fromLevel(context.getSource().level())).getItem()));
                if (item == null) {
                    return;
                }
                if (builder.getRemaining().isEmpty() || item.startsWith(builder.getRemaining()) || item.split(":")[1].startsWith(builder.getRemaining())) {
                    builder.suggest( item);
                }
            }
        });



        
    return builder.buildFuture();
    }

    public static String getFullPath(Identifier id) {
        return id.getNamespace() + ":" + id.getPath();
    }


}
