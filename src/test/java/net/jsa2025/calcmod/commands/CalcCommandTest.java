package net.jsa2025.calcmod.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.SharedConstants;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.CustomSuggestion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalcCommandTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void parsesExpressionsAndStorageUnits() {
        assertEquals(14, CalcCommand.getParsedExpression(null, "2+3*4"));
        assertEquals(1792, CalcCommand.getParsedExpression(null, "sb+stack"));
        assertEquals(32, CalcCommand.getParsedExpression(null, "2*stack", 16));
    }

    @Test
    void registersClientCraftCommands() {
        var dispatcher = new CommandDispatcher<FabricClientCommandSource>();
        CalcCommand.register(dispatcher, null);
        checkCraft(dispatcher);
    }

    @Test
    void registersServerCraftCommands() {
        var dispatcher = new CommandDispatcher<CommandSourceStack>();
        CalcCommand.registerServer(dispatcher, null, Commands.CommandSelection.DEDICATED);
        checkSerializable(dispatcher.getRoot());
        checkCraft(dispatcher);
    }

    // Fabric validates these wrappers during server command registration.
    private static void checkSerializable(CommandNode<CommandSourceStack> node) {
        if (node instanceof ArgumentCommandNode<CommandSourceStack, ?> argument) {
            SerializableArgument.unwrapOrThrow(argument.getType());
            if (argument.getCustomSuggestions() != null) {
                CustomSuggestion.unwrapOrThrow(argument.getCustomSuggestions()).serializable();
            }
        }
        node.getChildren().forEach(CalcCommandTest::checkSerializable);
    }

    private static <S> void checkCraft(CommandDispatcher<S> dispatcher) {
        for (String args : new String[]{"64", "depth 2 64"}) {
            var result = dispatcher.parse("calc craft minecraft:stick " + args, (S) null);
            assertFalse(result.getReader().canRead());
            var context = result.getContext().build(result.getReader().getString());
            assertNotNull(context.getCommand());
            assertEquals("64", context.getArgument("amount", String.class));
        }
    }
}
