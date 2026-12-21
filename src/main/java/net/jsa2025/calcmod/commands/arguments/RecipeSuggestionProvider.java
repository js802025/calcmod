package net.jsa2025.calcmod.commands.arguments;

import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public final class RecipeSuggestionProvider {
    private RecipeSuggestionProvider() {}

    // Server: .suggests(SuggestionProviders.serverOnly(RecipeSuggestionProvider::suggestServer))
    public static CompletableFuture<Suggestions> suggestServer(MinecraftServer server,
                                                               CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        ContextMap displayContext = SlotDisplayContext.fromLevel(server.overworld());
        String remaining = builder.getRemaining();

        server.getRecipeManager().getRecipes().forEach(recipe -> {
            if (recipe.value().display().isEmpty()) {
                return;
            }
            String item = getFullPath(BuiltInRegistries.ITEM.getKey(
                    recipe.value().display().get(0).result()
                            .resolveForFirstStack(displayContext).getItem()));

            if (remaining.isEmpty() || item.startsWith(remaining) || item.split(":")[1].startsWith(remaining)) {
                builder.suggest(item);
            }
        });

        return builder.buildFuture();
    }

    public static String getFullPath(Identifier id) {
        return id.getNamespace() + ":" + id.getPath();
    }
}