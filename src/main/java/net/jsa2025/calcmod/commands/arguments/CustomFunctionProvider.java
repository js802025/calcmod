package net.jsa2025.calcmod.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.jsa2025.calcmod.commands.subcommands.Custom;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;

import java.util.concurrent.CompletableFuture;

public final class CustomFunctionProvider {
    private CustomFunctionProvider() {}

    // Server: .suggests(SuggestionProviders.serverOnly(CustomFunctionProvider::suggestServer))
    public static CompletableFuture<Suggestions> suggestServer(MinecraftServer server,
                                                               CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return suggestions(builder);
    }

    // Client: .suggests((context, builder) -> CustomFunctionProvider.suggestions(builder))
    public static CompletableFuture<Suggestions> suggestions(SuggestionsBuilder builder) {
        for (String func : Custom.getParsedFunctions()) {
            builder.suggest(func.split("= ")[0]);
        }
        return builder.buildFuture();
    }
}