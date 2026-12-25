package org.cyclops.integratedmekanism.capability.recipehandler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.ChemicalStackTemplate;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import org.cyclops.commoncapabilities.IngredientComponents;
import org.cyclops.commoncapabilities.api.capability.fluidhandler.FluidMatch;
import org.cyclops.commoncapabilities.api.capability.itemhandler.ItemMatch;
import org.cyclops.commoncapabilities.api.capability.recipehandler.IPrototypedIngredientAlternatives;
import org.cyclops.commoncapabilities.api.capability.recipehandler.IRecipeDefinition;
import org.cyclops.commoncapabilities.api.capability.recipehandler.IRecipeHandler;
import org.cyclops.commoncapabilities.api.capability.recipehandler.RecipeDefinition;
import org.cyclops.commoncapabilities.api.ingredient.*;
import org.cyclops.commoncapabilities.api.capability.recipehandler.RecipeHandlerHelpers;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * @author rubensworks
 */
public abstract class MekanismRecipeHandler<R extends MekanismRecipe<?, ?, ?>> implements IRecipeHandler {

    private final IMekanismRecipeTypeProvider<?, ?, ?, ? extends R, ?> recipeType;
    private final Supplier<Level> levelSupplier;
    private final Set<IngredientComponent<?, ?>> inputComponents;
    private final Set<IngredientComponent<?, ?>> outputComponents;

    public static Map<IMekanismRecipeTypeProvider<?, ?, ?, ?, ?>, Collection<IRecipeDefinition>> CACHED_RECIPES = Maps.newHashMap();

    protected MekanismRecipeHandler(IMekanismRecipeTypeProvider<?, ?, ?, ? extends R, ?> recipeType, Supplier<Level> levelSupplier, Set<IngredientComponent<?, ?>> inputComponents, Set<IngredientComponent<?, ?>> outputComponents) {
        this.recipeType = recipeType;
        this.levelSupplier = levelSupplier;
        this.inputComponents = inputComponents;
        this.outputComponents = outputComponents;
    }

    public IMekanismRecipeTypeProvider<?, ?, ?, ? extends R, ?> getRecipeType() {
        return recipeType;
    }

    public Level getLevel() {
        return levelSupplier.get();
    }

    public ContextMap getContextMap() {
        return SlotDisplayContext.fromLevel(getLevel());
    }

    @Override
    public Set<IngredientComponent<?, ?>> getRecipeInputComponents() {
        return inputComponents;
    }

    @Override
    public Set<IngredientComponent<?, ?>> getRecipeOutputComponents() {
        return outputComponents;
    }

    @Override
    public final Collection<IRecipeDefinition> getRecipes() {
        Collection<IRecipeDefinition> cached = CACHED_RECIPES.get(getRecipeType());
        if (cached == null) {
            cached = getRecipesUncached();
            CACHED_RECIPES.put(getRecipeType(), cached);
        }
        return cached;
    }

    public Collection<IRecipeDefinition> getRecipesUncached() {
        return recipeType.getRecipes(getLevel()).stream()
                .filter(this::isValid)
                .<IRecipeDefinition>map(recipeHolder -> {
                    Map<IngredientComponent<?, ?>, List<IPrototypedIngredientAlternatives<?, ?>>> inputs = Maps.newIdentityHashMap();
                    recipeToInputs(recipeHolder.value(), inputs);
                    Map<IngredientComponent<?, ?>, List<?>> outputs = Maps.newIdentityHashMap();
                    recipeToOutputs(recipeHolder.value(), outputs);
                    return new RecipeDefinition(inputs, new MixedIngredients(outputs));
                })
                .toList();
    }

    protected boolean isValid(RecipeHolder<? extends R> recipe) {
        return true;
    }

    @Override
    public @Nullable IMixedIngredients simulate(IMixedIngredients input) {
        for (IngredientComponent<?, ?> recipeInputComponent : getRecipeInputComponents()) {
            if (!isValidSizeInput(recipeInputComponent, input.getInstances(recipeInputComponent).size())) {
                return null;
            }
        }

        @Nullable R recipe = recipeType.findFirst(getLevel(), (pRecipe) -> doesRecipeMatchInput(pRecipe, input));

        if (recipe != null) {
            Map<IngredientComponent<?, ?>, List<?>> outputs = Maps.newIdentityHashMap();
            recipeToOutputsSimulated(recipe, input, outputs);
            return new MixedIngredients(outputs);
        }

        return null;
    }

    protected abstract void recipeToInputs(R recipe, Map<IngredientComponent<?, ?>, List<IPrototypedIngredientAlternatives<?, ?>>> inputs);

    protected abstract void recipeToOutputs(R recipe, Map<IngredientComponent<?, ?>, List<?>> outputs);

    protected abstract void recipeToOutputsSimulated(R recipe, IMixedIngredients input, Map<IngredientComponent<?, ?>, List<?>> outputs);

    protected abstract boolean doesRecipeMatchInput(R recipe, IMixedIngredients input);

    public static List<IPrototypedIngredient<ChemicalStack, Integer>> getPrototypesFromChemicalIngredient(ChemicalStackIngredient ingredient) {
        return ingredient.ingredient().chemicals().stream()
                .map(chemical -> new PrototypedIngredient<>(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, new ChemicalStack(chemical, ingredient.amount()), ItemMatch.ITEM))
                .collect(Collectors.toList());
    }

    public static List<IPrototypedIngredient<ItemStack, Integer>> getPrototypesFromItemIngredient(ItemStackIngredient ingredient) {
        return Lists.newArrayList(RecipeHandlerHelpers.getPrototypesFromIngredient(ingredient.ingredient()).getAlternatives());
    }

    public static List<IPrototypedIngredient<FluidStack, Integer>> getPrototypesFromFluidIngredient(FluidStackIngredient ingredient) {
        return ingredient.ingredient().ingredient().fluids().stream()
                .map(fluid -> new PrototypedIngredient<>(IngredientComponents.FLUIDSTACK, new FluidStack(fluid, ingredient.ingredient().amount()), FluidMatch.FLUID))
                .collect(Collectors.toList());
    }

    public static ItemStack toStack(@Nullable ItemStackTemplate template) {
        return template == null ? ItemStack.EMPTY : template.create();
    }

    public static FluidStack toStack(@Nullable FluidStackTemplate template) {
        return template == null ? FluidStack.EMPTY : template.create();
    }

    public static ChemicalStack toStack(@Nullable ChemicalStackTemplate template) {
        return template == null ? ChemicalStack.EMPTY : template.create();
    }
}
