package net.jsa2025.calcmod.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class BarterSuggestionProvider {
    public static final Map<String, Double> barter = Map.ofEntries(
            Map.entry("soul_speed_book", 91.8),
            Map.entry("soul_speed_boots", 57.375),
            Map.entry("splash_fire_potion", 57.375),
            Map.entry("fire_potion", 57.375),
            Map.entry("iron_nugget", 1.996),
            Map.entry("ender_pearl", 15.3),
            Map.entry("string", 3.825),
            Map.entry("nether_quartz", 2.7),
            Map.entry("obsidian", 11.475),
            Map.entry("crying_obsidian", 5.7375),
            Map.entry("fire_charge", 11.475),
            Map.entry("leather", 3.825),
            Map.entry("soul_sand", 2.295),
            Map.entry("nether_brick", 2.295),
            Map.entry("spectral_arrow", 1.275),
            Map.entry("gravel", 0.96),
            Map.entry("blackstone", 0.96));

    public BarterSuggestionProvider() {}

    // Server commands:
    // .suggests(SuggestionProviders.serverOnly(BarterSuggestionProvider::suggestServer))
    public static CompletableFuture<Suggestions> suggestServer(MinecraftServer server,
                                                               CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return suggestions(builder);
    }

    // Client commands (unchanged behavior):
    // .suggests((context, builder) -> BarterSuggestionProvider.suggestions(builder))
    public static CompletableFuture<Suggestions> suggestions(SuggestionsBuilder builder) {
        for (String b : barter.keySet()) {
            if (builder.getRemaining().isEmpty() || b.startsWith(builder.getRemaining())) {
                builder.suggest(b);
            }
        }
        return builder.buildFuture();
    }
}