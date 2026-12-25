package org.cyclops.integratedmekanism.ingredient;

import mekanism.api.chemical.ChemicalIds;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.chat.MutableComponent;
import org.cyclops.commoncapabilities.api.ingredient.IIngredientMatcher;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;

/**
 * Matcher for ChemicalStacks.
 * @author rubensworks
 */
public class IngredientMatcherChemicalStack implements IIngredientMatcher<ChemicalStack, Integer> {

    @Override
    public boolean isInstance(Object object) {
        return object instanceof ChemicalStack;
    }

    @Override
    public Integer getAnyMatchCondition() {
        return ChemicalMatch.ANY;
    }

    @Override
    public Integer getExactMatchCondition() {
        return ChemicalMatch.EXACT;
    }

    @Override
    public Integer getQuantityMatchCondition() {
        return ChemicalMatch.AMOUNT;
    }

    @Override
    public Integer getExactMatchNoQuantityCondition() {
        return ChemicalMatch.TYPE;
    }

    @Override
    public Integer withCondition(Integer matchCondition, Integer with) {
        return matchCondition | with;
    }

    @Override
    public Integer withoutCondition(Integer matchCondition, Integer without) {
        return matchCondition & ~without;
    }

    @Override
    public boolean hasCondition(Integer matchCondition, Integer searchCondition) {
        return (matchCondition & searchCondition) > 0;
    }

    @Override
    public int hash(ChemicalStack instance) {
        if (instance.isEmpty()) {
            return 0;
        }

        int code = 1;
        code = 31 * code + instance.getChemical().hashCode();
        code = 31 * code + instance.amount();
        return code;
    }

    @Override
    public ChemicalStack copy(ChemicalStack instance) {
        if (instance.isEmpty()) {
            return getEmptyInstance();
        }
        return instance.copy();
    }

    @Override
    public long getQuantity(ChemicalStack instance) {
        return instance.amount();
    }

    @Override
    public boolean matches(ChemicalStack a, ChemicalStack b, Integer matchCondition) {
        return ChemicalMatch.areStacksEqual(a, b, matchCondition);
    }

    @Override
    public ChemicalStack getEmptyInstance() {
        return ChemicalStack.EMPTY;
    }

    @Override
    public ChemicalStack getNonEmptyInstance() {
        return new ChemicalStack(ChemicalHelpers.getChemical(ChemicalIds.HYDROGEN), ChemicalHelpers.BUCKET_VOLUME);
    }

    @Override
    public boolean isEmpty(ChemicalStack instance) {
        return instance.isEmpty();
    }

    @Override
    public ChemicalStack withQuantity(ChemicalStack instance, long quantity) {
        if (quantity == 0) {
            return getEmptyInstance();
        }
        if (instance.isEmpty()) {
            return new ChemicalStack(ChemicalHelpers.getChemical(ChemicalIds.HYDROGEN), ChemicalHelpers.castAmount(quantity));
        }
        if (instance.amount() == quantity) {
            return instance;
        }
        ChemicalStack copy = instance.copy();
        copy.setAmount(ChemicalHelpers.castAmount(quantity));
        return copy;
    }

    @Override
    public long getMaximumQuantity() {
        return Integer.MAX_VALUE;
    }

    @Override
    public int conditionCompare(Integer a, Integer b) {
        return Integer.compare(a, b);
    }

    @Override
    public String localize(ChemicalStack instance) {
        return getDisplayName(instance).getString();
    }

    @Override
    public MutableComponent getDisplayName(ChemicalStack instance) {
        return ChemicalHelpers.getDisplayName(instance);
    }

    @Override
    public String toString(ChemicalStack instance) {
        return String.format("%s %s", ChemicalHelpers.getId(instance), instance.amount());
    }

    @Override
    public int compare(ChemicalStack o1, ChemicalStack o2) {
        if (o1.isEmpty()) {
            if (o2.isEmpty()) {
                return 0;
            } else {
                return -1;
            }
        } else if (o2.isEmpty()) {
            return 1;
        } else if (o1.getChemical() == o2.getChemical()) {
            return o1.amount() - o2.amount();
        }
        return ChemicalHelpers.getId(o1).compareTo(ChemicalHelpers.getId(o2));
    }

}
