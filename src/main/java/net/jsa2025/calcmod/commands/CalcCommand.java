package net.jsa2025.calcmod.commands;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import com.mojang.brigadier.CommandDispatcher;



import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.jsa2025.calcmod.CalcMod;
import net.jsa2025.calcmod.CalcModLogger;
import net.jsa2025.calcmod.commands.subcommands.*;

import net.jsa2025.calcmod.commands.subcommands.Random;
import net.jsa2025.calcmod.utils.CalcMessageBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;

import org.mariuszgromada.math.mxparser.mXparser;
import org.mariuszgromada.math.mxparser.Expression;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands.CommandSelection;
import org.mariuszgromada.math.mxparser.Function;
import org.mariuszgromada.math.mxparser.PrimitiveElement;


import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

public class CalcCommand {
    static DecimalFormat df = new DecimalFormat("#.##");
    static NumberFormat nf = NumberFormat.getInstance(new Locale("en", "US"));

    public static void register (CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registry) {
        LiteralArgumentBuilder<FabricClientCommandSource> command = ClientCommands.literal("calc");
        command = Basic.register(command);
        command = Storage.register(command);
        command = Nether.register(command);
        command = Overworld.register(command);
        command = SbToItem.register(command);
        command = ItemToSb.register(command);
        command = SecondsToHopperClock.register(command);
        command = SecondsToRepeater.register(command);
        command = ItemToStack.register(command);
        command = StackToItem.register(command);
        command = Rates.register(command);
        command = AllayStorage.register(command);
        command = Random.register(command);
        command = CraftClient.register(command, registry);
        command = SignalToItems.register(command);
        command = Piglin.register(command);
        command = Distance.register(command);
        command = ReverseCraftClient.register(command);
        command = Custom.register(command);
        command = Variables.register(command);
        command = Help.register(command);
        dispatcher.register(command);

    }
    
    public static void registerServer(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, CommandSelection env) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("calc");
        Basic.registerServer(command);
        command = Storage.registerServer(command);
        command = Nether.registerServer(command);
        command = Overworld.registerServer(command);
        command = SbToItem.registerServer(command);
        command = ItemToSb.registerServer(command);
        command = SecondsToHopperClock.registerServer(command);
        command = SecondsToRepeater.registerServer(command);
        command = ItemToStack.registerServer(command);
        command = StackToItem.registerServer(command);
        command = Rates.registerServer(command);
        command = AllayStorage.registerServer(command);
        command = Random.registerServer(command);
        command = Craft.registerServer(command, registry);
        command = SignalToItems.registerServer(command);
        command = Piglin.registerServer(command);
        command = Distance.registerServer(command);
        command = ReverseCraft.registerServer(command);
        command = Custom.registerServer(command);
        command = Variables.registerServer(command);
        command = Help.registerServer(command);

        dispatcher.register(command);
    }

    private static final ExecutorService CALC_EXECUTOR = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "calcmod-eval");
        t.setDaemon(true);
        return t;
    });


    public static double getParsedExpression(Entity player, String in, Integer... nonstackable) {
        int stackSize;
        if (nonstackable.length == 0) stackSize = 64;
        else stackSize = nonstackable[0];
        HashMap<String, Double> vars = new HashMap<>();
        vars.put("dub64", 3456.0);
        vars.put("dub16", 864.0);
        vars.put("dub1", 54.0);
        vars.put("sb64", 1728.0);
        vars.put("sb16", 432.0);
        vars.put("sb1", 27.0);
        vars.put("stack64", 64.0);
        vars.put("stack16", 16.0);
        vars.put("stack1", 1.0);
        vars.put("min", 60.0);
        vars.put("hour", 3600.0);
        vars.put("k", 1000.0);
        vars.put("m", 1000000.0);
        vars.put("hour", 3600.0);
        vars.put("beac", 164.0);
        vars.put("beac1", 9.0);
        vars.put("beac2", 34.0);
        vars.put("beac3", 83.0);
        vars.put("beac4", 164.0);
        if (Objects.nonNull(player)) {
            vars.put("x", (double) player.blockPosition().getX());
            vars.put("y", (double) player.blockPosition().getY());
            vars.put("z", (double) player.blockPosition().getZ());
            vars.put("health", (double) ((Player) player).getHealth());
        }
       //
        vars.put("dub", vars.get("dub"+ stackSize));
        vars.put("sb", vars.get("sb"+stackSize));
        vars.put("stack", vars.get("stack"+stackSize));
        String withVars = in;
        ArrayList<String> parsedCustomFunctions = Custom.getParsedFunctions();
        parsedCustomFunctions.sort((s1, s2) -> (s2.length() - s1.length()));
        //hide funcs from replace
        for (int f = 0; f< parsedCustomFunctions.size(); f++) {
            String func = parsedCustomFunctions.get(f);
            withVars = withVars.replaceAll(func.split("[(]")[0]+"[(]", "func"+f+"(");
            func = func.replaceAll(func.split("[(]")[0]+"[(]", "func"+f+"(");
            String[] funcVars = func.split("[(]")[1].split("[)]")[0].split(", ");
            for (int v = 0; v < funcVars.length; v++) {
                func = func.replaceAll(funcVars[v], "var"+f+v);
            }


            parsedCustomFunctions.set(f, func);
        }
        ArrayList<PrimitiveElement> primitiveElements = new ArrayList<>();
        for (String key : vars.keySet()) {
            //switch out variables in func unless override by local
            for (int f = 0; f< parsedCustomFunctions.size(); f++) {
                String func = parsedCustomFunctions.get(f);
                String expression = func.split("= ")[1].replaceAll(key, "("+vars.get(key)+")");
                if (!contains(func.split(" =")[0].split("[(]")[1].replace("[)]", "").split(","), key)) {
                    parsedCustomFunctions.set(f, func.split("= ")[0] + "= " + expression);
                }
            }
            withVars = withVars.replaceAll(key, "("+vars.get(key)+")");
        }
        withVars = withVars.replaceAll("(\\d*),(\\d+)", "$1$2");


        for (int f = 0; f < parsedCustomFunctions.size(); f++) {
            CalcModLogger.LOGGER.info(parsedCustomFunctions.get(f));
            primitiveElements.add(new Function(parsedCustomFunctions.get(f)));
        }
        String finalWithVars = withVars;
        Future<Double> future = CALC_EXECUTOR.submit(() -> {
            mXparser.resetCancelCurrentCalculationFlag();
            return new Expression(finalWithVars, primitiveElements.toArray(new PrimitiveElement[0])).calculate();
        }
        );

        double out = 0;
        try {
            out = future.get(200, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            out = Double.POSITIVE_INFINITY;
            mXparser.cancelCurrentCalculation();
            future.cancel(true);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            out = Double.POSITIVE_INFINITY;
        } catch (ExecutionException e){
            out = Double.POSITIVE_INFINITY;
        }
        return out;
        }
    static boolean contains(String[] array, String value) {
        for (String str : array) {
            if (str.equals(value)) {
                return true;
            }
        }
        return false;
    }
    public static String getParsedStack(double items, int stacksize) {
        if (items >= 64) {
            return "Stacks: "+nf.format(Math.floor(items / stacksize))+", Items: "+ nf.format(items % stacksize);
        } else {
            return nf.format(items);
        }
    }
    
//    public static void sendMessage(FabricClientCommandSource source, String[] message, Boolean... isHelpMessage) {
//        var messageText = Text.literal("");
//        String m = "";
//        for (var i = 0; i < message.length; i++) {
//           if (i % 2 == 0) {
//            messageText.append(Text.literal(message[i]));
//            m += message[i];
//           } else {
//            messageText.append(Text.literal("§a"+message[i]+"§f").setStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, message[i]))));
//            m += message[i];
//           }
//
//        }
//
//
//        if (isHelpMessage.length > 0) {
//            if (isHelpMessage[0]) {
//                source.getPlayer().sendMessage(messageText);
//                return;
//            }
//        }
//        messageText.append(Text.literal(" "));
//        source.getPlayer().sendMessage(messageText.append(Text.literal("§7[Click to Copy]§f").setStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, m.replaceAll("§a", "").replaceAll("§f", ""))))));
//    }
    
    public static void sendMessage(FabricClientCommandSource source, CalcMessageBuilder messageBuilder) {
        source.sendFeedback(messageBuilder.generateStyledText());

    }
    
    public static void sendMessageServer(CommandSourceStack source, String[] message, Boolean... isHelpMessage) {
        var messageText = Component.literal("");
        String m = "";
        for (var i = 0; i < message.length; i++) {
           if (i % 2 == 0) {
            messageText.append(Component.literal(message[i]));
            m += message[i];
           } else {
            messageText.append(Component.literal("§a"+message[i]+"§f").setStyle(Style.EMPTY.withClickEvent(new ClickEvent.CopyToClipboard(message[i]))));
            m += message[i];
           }

        }


        if (isHelpMessage.length > 0) {
            if (isHelpMessage[0]) {
                source.getPlayer().sendSystemMessage(messageText);
                return;
            } 
        }
        messageText.append(Component.literal(" "));
        source.sendChatMessage(OutgoingChatMessage.create(PlayerChatMessage.system("hello")), true, ChatType.bind(ChatType.SAY_COMMAND, source));
        source.sendSystemMessage(messageText.append(Component.literal("§7[Click to Copy]§f").setStyle(Style.EMPTY.withClickEvent(new ClickEvent.CopyToClipboard(m.replaceAll("§a", "").replaceAll("§f", "")))))
                );
    }
    
    public static void sendMessageServer(CommandSourceStack source, CalcMessageBuilder messageBuilder) {
        source.sendSuccess(new Supplier<Component>() {
            @Override
            public Component get() {
                return messageBuilder.generateStyledText();
            }
        }, Objects.isNull(source.getPlayer()));

    }

    


}