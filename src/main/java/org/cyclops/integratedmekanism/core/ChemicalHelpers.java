package org.cyclops.integratedmekanism.core;

import mekanism.api.MekanismRegistries;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalIds;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.MekanismClient;
import net.minecraft.IdentifierException;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.integrateddynamics.api.evaluate.operator.IOperator;
import org.cyclops.integrateddynamics.api.evaluate.variable.IValueTypeListProxy;
import org.cyclops.integrateddynamics.api.part.PartTarget;
import org.cyclops.integratedmekanism.core.predicate.IngredientPredicateChemicalStackList;
import org.cyclops.integratedmekanism.core.predicate.IngredientPredicateChemicalStackOperator;
import org.cyclops.integratedmekanism.ingredient.ChemicalMatch;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedmekanism.value.ValueObjectTypeChemicalStack;
import org.cyclops.integratedtunnels.core.predicate.IngredientPredicate;

import javax.annotation.Nullable;
import java.util.stream.Stream;

/**
 * @author rubensworks
 */
public class ChemicalHelpers {

    public static final int BUCKET_VOLUME = FluidInstance.BUCKET_VOLUME;

    // Chemicals are a datapack registry, so they can only be resolved once a server or client level exists.
    public static RegistryAccess getRegistryAccess() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (FMLEnvironment.getDist().isClient()) {
            Level level = MekanismClient.tryGetClientWorld();
            if (level != null) {
                return level.registryAccess();
            }
        }
        throw new IllegalStateException("Tried to access the chemical registry while no level is loaded");
    }

    public static Registry<Chemical> getStackRegistry() {
        return getRegistryAccess().lookupOrThrow(MekanismRegistries.Keys.CHEMICAL);
    }

    public static Holder<Chemical> getChemical(ResourceKey<Chemical> key) {
        return getStackRegistry().getOrThrow(key);
    }

    public static Identifier getId(ChemicalStack chemicalStack) {
        return chemicalStack.isEmpty() ? ChemicalIds.EMPTY.identifier() : chemicalStack.typeHolder().unwrapKey().orElseThrow().identifier();
    }

    public static MutableComponent getDisplayName(ChemicalStack chemicalStack) {
        return Component.translatable(chemicalStack.getTranslationKey());
    }

    public static ChemicalStack getStack(ResourceHandler<ChemicalResource> handler, int index) {
        return handler.getResource(index).toStack(handler.getAmountAsInt(index));
    }

    public static int castAmount(long amount) {
        return IModHelpers.get().getBaseHelpers().castSafe(amount);
    }

    public static final IngredientPredicate<ChemicalStack, Integer> MATCH_NONE = new IngredientPredicate<ChemicalStack, Integer>(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, ChemicalStack.EMPTY, ChemicalMatch.EXACT, false, true, 0, false) {
        @Override
        public boolean test(ChemicalStack input) {
            return false;
        }

        @Override
        public boolean equals(Object obj) {
            return obj == ChemicalHelpers.MATCH_NONE;
        }

        @Override
        public int hashCode() {
            return 9991029;
        }
    };

    public static IngredientPredicate<ChemicalStack, Integer> matchAll(final long amount, final boolean exactAmount) {
        return new IngredientPredicate<ChemicalStack, Integer>(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, new ChemicalStack(getChemical(ChemicalIds.HYDROGEN), castAmount(amount)), exactAmount ? ChemicalMatch.AMOUNT : ChemicalMatch.ANY, false, false, (int) amount, exactAmount) {
            @Override
            public boolean test(ChemicalStack input) {
                return true;
            }
        };
    }

    protected static int getChemicalStackMatchFlags(final boolean checkChemical, final boolean checkAmount) {
        int matchFlags = ChemicalMatch.ANY;
        if (checkChemical)  matchFlags = matchFlags | ChemicalMatch.TYPE;
        if (checkAmount) matchFlags = matchFlags | ChemicalMatch.AMOUNT;
        return matchFlags;
    }

    public static IngredientPredicate<ChemicalStack, Integer> matchChemicalStack(final ChemicalStack chemicalStack, final boolean checkChemical,
                                                                                    final boolean checkAmount,
                                                                                    final boolean blacklist, final boolean exactAmount) {
        return new IngredientPredicate<ChemicalStack, Integer>(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, chemicalStack != null ? chemicalStack.copy() : null, getChemicalStackMatchFlags(checkChemical, checkAmount), blacklist, chemicalStack == null && !blacklist,
                chemicalStack == null ? 0 : chemicalStack.amount(), exactAmount) {
            @Override
            public boolean test(@Nullable ChemicalStack input) {
                boolean result = areChemicalStackEqual(input, chemicalStack, checkChemical, checkAmount);
                if (blacklist) {
                    result = !result;
                }
                return result;
            }
        };
    }

    public static IngredientPredicate<ChemicalStack, Integer> matchChemicalStacks(final IValueTypeListProxy<ValueObjectTypeChemicalStack, ValueObjectTypeChemicalStack.ValueChemicalStack> chemicalStacks,
                                                                                     final boolean checkChemical, final boolean checkAmount,
                                                                                     final boolean blacklist, final long amount, final boolean exactAmount) {
        return new IngredientPredicateChemicalStackList(blacklist, amount, exactAmount, chemicalStacks, getChemicalStackMatchFlags(checkChemical, checkAmount), checkChemical, checkAmount);
    }

    public static IngredientPredicate<ChemicalStack, Integer> matchPredicate(final PartTarget partTarget, final IOperator predicate,
                                                                                final long amount, final boolean exactAmount) {
        return new IngredientPredicateChemicalStackOperator(amount, exactAmount, predicate, partTarget);
    }

    public static boolean areChemicalStackEqual(ChemicalStack stackA, ChemicalStack stackB,
                                                boolean checkChemical, boolean checkAmount) {
        if (stackA == null && stackB == null) return true;
        if (stackA != null && stackB != null) {
            if (checkAmount && stackA.amount() != stackB.amount()) return false;
            if (checkChemical && stackA.getChemical() != stackB.getChemical()) return false;
            return true;
        }
        return false;
    }

    /**
     * Helper function to get a copy of the given chemical stack with the given amount.
     * @param prototype A prototype chemical stack.
     * @param count A new amount.
     * @return A copy of the given chemical stack with the given count.
     */
    public static ChemicalStack prototypeWithCount(ChemicalStack prototype, long count) {
        if (prototype == null || prototype.amount() != count) {
            if (prototype == null || prototype.isEmpty()) {
                return count == 0 ? null : new ChemicalStack(getChemical(ChemicalIds.HYDROGEN), castAmount(count));
            } else {
                prototype = prototype.copy();
                prototype.setAmount(castAmount(count));
            }
        }
        return prototype;
    }

    /**
     * Retrieves a Stream of chemicals that are registered to this tag name.
     *
     * @param name The tag name
     * @return A Stream containing chemicals registered for this tag
     */
    public static Stream<ChemicalStack> getChemicalTagValues(String name) throws IdentifierException {
        return getStackRegistry()
                .get(TagKey.create(MekanismRegistries.Keys.CHEMICAL, Identifier.parse(name)))
                .stream()
                .flatMap(chemicals -> chemicals.stream().map(chemical -> new ChemicalStack(chemical, BUCKET_VOLUME)));
    }

}
