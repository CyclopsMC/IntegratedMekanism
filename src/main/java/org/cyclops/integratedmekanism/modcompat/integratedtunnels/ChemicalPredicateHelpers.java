package org.cyclops.integratedmekanism.modcompat.integratedtunnels;

import mekanism.api.chemical.ChemicalIds;
import mekanism.api.chemical.ChemicalStack;
import org.cyclops.integrateddynamics.api.evaluate.operator.IOperator;
import org.cyclops.integrateddynamics.api.evaluate.variable.IValueTypeListProxy;
import org.cyclops.integrateddynamics.api.part.PartTarget;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import org.cyclops.integratedmekanism.ingredient.ChemicalMatch;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.predicate.IngredientPredicateChemicalStackList;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.predicate.IngredientPredicateChemicalStackOperator;
import org.cyclops.integratedmekanism.value.ValueObjectTypeChemicalStack;
import org.cyclops.integratedtunnels.core.predicate.IngredientPredicate;

import javax.annotation.Nullable;

/**
 * Chemical predicate helpers, separate from {@link ChemicalHelpers} as they require Integrated Tunnels.
 * @author rubensworks
 */
public class ChemicalPredicateHelpers {

    public static final IngredientPredicate<ChemicalStack, Integer> MATCH_NONE = new IngredientPredicate<ChemicalStack, Integer>(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, ChemicalStack.EMPTY, ChemicalMatch.EXACT, false, true, 0, false) {
        @Override
        public boolean test(ChemicalStack input) {
            return false;
        }

        @Override
        public boolean equals(Object obj) {
            return obj == ChemicalPredicateHelpers.MATCH_NONE;
        }

        @Override
        public int hashCode() {
            return 9991029;
        }
    };

    public static IngredientPredicate<ChemicalStack, Integer> matchAll(final long amount, final boolean exactAmount) {
        return new IngredientPredicate<ChemicalStack, Integer>(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, new ChemicalStack(ChemicalHelpers.getChemical(ChemicalIds.HYDROGEN), ChemicalHelpers.castAmount(amount)), exactAmount ? ChemicalMatch.AMOUNT : ChemicalMatch.ANY, false, false, (int) amount, exactAmount) {
            @Override
            public boolean test(ChemicalStack input) {
                return true;
            }
        };
    }

    private static int getChemicalStackMatchFlags(final boolean checkChemical, final boolean checkAmount) {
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
                boolean result = ChemicalHelpers.areChemicalStackEqual(input, chemicalStack, checkChemical, checkAmount);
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

}
