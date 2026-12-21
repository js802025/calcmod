package net.jsa2025.calcmod.commands.subcommands;


import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;


import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.jsa2025.calcmod.commands.arguments.CIdentifierArgumentType;

import net.jsa2025.calcmod.commands.CalcCommand;


import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.*;
import java.util.logging.Logger;

import net.jsa2025.calcmod.commands.arguments.IdentifierArgumentType;
import net.jsa2025.calcmod.commands.arguments.RecipeSuggestionProvider;
import net.jsa2025.calcmod.utils.CalcMessageBuilder;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;


public class Craft {
    static DecimalFormat df = new DecimalFormat("#.##");
    static NumberFormat nf = NumberFormat.getInstance(new Locale("en", "US"));

    
    public static LiteralArgumentBuilder<CommandSourceStack> registerServer(LiteralArgumentBuilder<CommandSourceStack> command, CommandBuildContext registry) {
        command.then(Commands.literal("craft").then(Commands.argument("item", IdentifierArgument.id()).suggests(SuggestionProviders.serverOnly(RecipeSuggestionProvider::suggestServer))
                                .then(Commands.literal("depth").then( Commands.argument("level", IntegerArgument.integer())
                                        .then(Commands.argument("amount", StringArgument.greedyString())
                                                .executes((ctx) -> {
                                                    CalcMessageBuilder message = execute(ctx.getSource().getPlayer(), IdentifierArgumentType.getRecipeArgument(ctx, "item"), StringArgumentType.getString(ctx, "amount"), IntegerArgumentType.getInteger(ctx, "level"), ctx.getSource().getPlayer().registryAccess());
                                                    CalcCommand.sendMessageServer(ctx.getSource(), message);
                                                    return 1;
                                                })))
                                ).then(Commands.argument("amount", StringArgument.greedyString())
                                        .executes((ctx) -> {
                                            CalcMessageBuilder message = execute(ctx.getSource().getPlayer(), IdentifierArgumentType.getRecipeArgument(ctx, "item"), StringArgumentType.getString(ctx, "amount"), 1, ctx.getSource().getPlayer().registryAccess());
                                            CalcCommand.sendMessageServer(ctx.getSource(), message);
                                            return 1;
                                        })))
                        .then(Commands.literal("help").executes(ctx -> {
                            CalcMessageBuilder message = Help.execute("craft");
                            CalcCommand.sendMessageServer(ctx.getSource(), message);
                            return 1;
                        })));
        return command;
    }



    public static CalcMessageBuilder execute(ServerPlayer player, Recipe item, String amount, int steps, RegistryAccess registryManager) {
        var is = item.placementInfo().ingredients();
        var outputSize = ((RecipeDisplay)item.display().get(0)).result().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getCount();
        double inputAmount = Math.floor(CalcCommand.getParsedExpression(player, amount));
        int a = (int) Math.ceil(inputAmount/outputSize);

        HashMap<String, Map.Entry<ItemStack, Integer>> ingredients = getIngredients(player, player.level().recipeAccess(), registryManager, Optional.ofNullable(is), a, steps);
        CalcMessageBuilder messageBuilder = new CalcMessageBuilder()
                .addFromArray(new String[] {"Ingredients to craft ", "input", " ", "input", ": \n"}, new String[] {nf.format(inputAmount), ((RecipeDisplay) item.display().get(0)).result().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getItemName().getString()}, new String[] {});

        for (Map.Entry<String, Map.Entry<ItemStack, Integer>> entry : ingredients.entrySet()) {
            String key = entry.getKey();
            ItemStack value = entry.getValue().getKey();
            int stackSize = value.getMaxStackSize();
            double sb = Math.floor(entry.getValue().getValue()/(stackSize*27));
            String sbString = nf.format(sb);
            int remainder = entry.getValue().getValue() % (stackSize*27);
            double stacks = Math.floor(remainder/stackSize);
            String stacksString = nf.format(stacks);
            remainder = remainder % stackSize;
            String items = nf.format(remainder);
            if (sb > 0) {
                messageBuilder.addString(key+": ");
                messageBuilder.addResult("SBs: "+sbString + ", Stacks: "+stacksString+", Items: "+items+"\n");
            } else if (stacks > 0) {
                messageBuilder.addString(key + ": " );
                messageBuilder.addResult("Stacks: "+stacksString+", Items: "+items+"\n");
            } else {
                messageBuilder.addString(key + ": " );
                messageBuilder.addResult("Items: "+items+"\n");
            }
        }

        return messageBuilder;
    }



    static HashMap<String, Map.Entry<ItemStack, Integer>> getIngredients(ServerPlayer player, RecipeManager manager, RegistryAccess registryManager, Optional<List<Ingredient>> is, int amount_needed, int steps) {
        HashMap<String, Map.Entry<ItemStack, Integer>> ingredients = new HashMap<String, Map.Entry<ItemStack, Integer>>();
        //    CalcMod.LOGGER.info("Step"+steps+is.get(0).getMatchingStacks()[0].getName().getString());
        for (Ingredient ingredient : is.get()) {
            //    ingredient.getMatchingItems().get(0).getKey().get().toString()

            //     CalcMod.LOGGER.info("Step1"+steps+is.get(0).getMatchingStacks()[0].getName().getString());

            //        CalcMod.LOGGER.info(manager.get(ingredient.getMatchingStacks()[0].getRegistryEntry().getKey().get().getValue()).get().value().getIngredients().get(0).getMatchingStacks()[0].getName().getString());
            if (!ingredient.display().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).isEmpty()) {
                if (ingredients.containsKey(ingredient.display().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getItemName().getString())) {
                    ingredients.put(ingredient.display().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getItemName().getString(), Map.entry(ingredients.get(ingredient.display().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getItemName().getString()).getKey(), ingredients.get(ingredient.display().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getItemName().getString()).getValue()+amount_needed));
                } else {
                    //         CalcMod.LOGGER.info("Step2"+steps+is.get(0).getMatchingStacks()[0].getName().getString());
                    ingredients.put(ingredient.display().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getItemName().getString(), Map.entry(ingredient.display().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())), amount_needed));
                }
                //      CalcMod.LOGGER.info("Step4"+ingredients.get(ingredient.getMatchingItems().get(0).getIdAsString()).getValue());

            }
        }
        HashMap<String, Map.Entry<ItemStack, Integer>> ex_ingredients = new HashMap<String, Map.Entry<ItemStack, Integer>>();

        for (Map.Entry<ItemStack, Integer> ingredient : ingredients.values()) {
            if (steps == 1) {
                // CalcMod.LOGGER.info(is.get(0).getMatchingStacks()[0].getName().getString());
                return  ingredients;
            } else {
                // CalcMod.LOGGER.info("new");
                //     CalcMod.LOGGER.info(manager.get(ingredient.getRegistryEntry().getKey().get().getValue()).get().value().getIngredients().get(0).getMatchingStacks()[0].getName().getString());
                Optional<Identifier> ing_id = Optional.of(BuiltInRegistries.ITEM.getKey(ingredient.getKey().getItem()));
             //   CalcMod.LOGGER.info(ing_id.get().toString());
                if (ing_id.get().toString() .contains("ingot")) {

                    Optional<Identifier> finalIng_id = ing_id;
                    //  CalcMod.LOGGER.info(finalIng_id.get().toString() + "_from_" + finalIng_id.get().toString() .split("_")[0] + "_block");
                    ing_id = Optional.ofNullable(manager.getRecipes().stream().filter(x ->
                            Objects.equals(x.id().identifier().toString(), finalIng_id.get().toString() + "_from_" + finalIng_id.get().toString().split("_")[0] + "_block")
                    ).findFirst().get().id().identifier());
                }
                Optional<Identifier> finalIng_id1 = ing_id;
                if (manager.getRecipes().stream().filter(val -> Objects.equals(finalIng_id1.get(), val.id().identifier())).count() > 0) {
                    Recipe<?> recipe = manager.getRecipes().stream().filter(val -> Objects.equals(finalIng_id1.get(), val.id().identifier())).findFirst().get().value();
                    List<Ingredient> sis = recipe.placementInfo().ingredients();
                    //       CalcMod.LOGGER.info(String.valueOf(ingredient.getValue()));
                    //    CalcMod.LOGGER.info(String.valueOf(recipe.getResult(registryManager).getCount()));
                    //      CalcMod.LOGGER.info(String.valueOf((double) ingredient.getValue() / (double) recipe.getResult(registryManager).getCount()));
                    HashMap<String, Map.Entry<ItemStack, Integer>> sub_ingredients = getIngredients(player, manager, registryManager, Optional.ofNullable(sis), (int) Math.ceil((double) ingredient.getValue() / (double) recipe.display().get(0).result().resolveForFirstStack(SlotDisplayContext.fromLevel(player.level())).getCount()), steps - 1);
                    //     CalcMod.LOGGER.info(recipe.getResult(registryManager).getName().getString());
                    //     ingredients.remove(recipe.getResult(registryManager).getName().getString());
                    for (String item : sub_ingredients.keySet()) {
                        if (ex_ingredients.containsKey(item)) {
                            ex_ingredients.put(item, Map.entry(ingredients.get(item).getKey(), ingredients.get(item).getValue() + sub_ingredients.get(item).getValue()));
                        } else {
                            ex_ingredients.put(item, Map.entry(sub_ingredients.get(item).getKey(), sub_ingredients.get(item).getValue()));
                        }
                    }
                } else {
                    ex_ingredients.put(ingredient.getKey().getItemName().getString(), Map.entry(ingredient.getKey(), ingredient.getValue()));
                }
            }
        }

        return ex_ingredients;
    }

    public static String helpMessage = """
            §b§LCraft:§r§f
                    Given a desired item and the quantity to be crafted §7§o(can be in expression form)§r§f, returns the amounts of the items needed to craft the amount of the desired item.
                    Depth specifies how many levels of recursive crafting to perform on the recipe. Default depth is 1.\s
                        §eUsage: /calc craft <item> <amount>§f
                        §eUsage: /calc craft <item> <depth> <amount>§f
            """;
    
}
