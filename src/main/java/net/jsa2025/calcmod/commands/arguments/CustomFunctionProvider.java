package net.jsa2025.calcmod.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.jsa2025.calcmod.commands.subcommands.Custom;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

public class CustomFunctionProvider implements ServerOnlyCustomSuggestion {

    @Override
    public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        ArrayList<String> parsedFuncs = Custom.getParsedFunctions();
        parsedFuncs.forEach((String func) -> {
            builder.suggest(func.split("= ")[0]);
        });


        return builder.buildFuture();
    }
    }
