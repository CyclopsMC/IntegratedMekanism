package org.cyclops.integratedmekanism.ingredient;

import mekanism.api.chemical.ChemicalStack;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.cyclops.commoncapabilities.api.ingredient.IIngredientSerializer;

/**
 * Serializer for ChemicalStacks.
 * @author rubensworks
 */
public class IngredientSerializerChemicalStack implements IIngredientSerializer<ChemicalStack, Integer> {

    @Override
    public void serializeInstance(ValueOutput valueOutput, ChemicalStack chemicalStack) {
        valueOutput.store("i", ChemicalStack.OPTIONAL_CODEC, chemicalStack);
    }

    @Override
    public ChemicalStack deserializeInstance(ValueInput valueInput) throws IllegalArgumentException {
        return valueInput.read("i", ChemicalStack.OPTIONAL_CODEC).orElseThrow();
    }

    @Override
    public Tag serializeCondition(Integer matchCondition) {
        return IntTag.valueOf(matchCondition);
    }

    @Override
    public Integer deserializeCondition(Tag tag) throws IllegalArgumentException {
        if (!(tag instanceof IntTag)) {
            throw new IllegalArgumentException("This deserializer only accepts IntTag");
        }
        return tag.asInt().orElseThrow();
    }
}
