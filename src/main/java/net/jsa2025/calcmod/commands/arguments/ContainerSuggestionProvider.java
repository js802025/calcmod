package net.jsa2025.calcmod.commands.arguments;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;

public final class ContainerSuggestionProvider {
    public static final Map<String, Integer> containers = Map.ofEntries(
            Map.entry("shulker_box", 27),
            Map.entry("chest", 27),
            Map.entry("barrel", 27),
            Map.entry("trapped_chest", 27),
            Map.entry("double_chest", 54),
            Map.entry("dropper", 9),
            Map.entry("dispenser", 9),
            Map.entry("hopper", 5),
            Map.entry("hopper_minecart", 5),
            Map.entry("brewing_stand", 5),
            Map.entry("furnace", 3),
            Map.entry("blast_furnace", 3),
            Map.entry("smoker", 3));

    private ContainerSuggestionProvider() {}

    // Server: .suggests(SuggestionProviders.serverOnly(ContainerSuggestionProvider::suggestServer))
    public static CompletableFuture<Suggestions> suggestServer(MinecraftServer server,
                                                               CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return suggestions(builder);
    }

    // Client: .suggests((context, builder) -> ContainerSuggestionProvider.suggestions(builder))
    public static CompletableFuture<Suggestions> suggestions(SuggestionsBuilder builder) {
        for (String container : containers.keySet()) {
            if (builder.getRemaining().isEmpty() || container.startsWith(builder.getRemaining())) {
                builder.suggest(container);
            }
        }
        return builder.buildFuture();
    }
}