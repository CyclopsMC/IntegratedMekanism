package org.cyclops.integratedmekanism.modcompat.integratedstorage.capability;

import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import org.cyclops.integratedmekanism.ingredient.ResourceConverterChemical;
import org.cyclops.integratedstorage.capability.ingredient.IngredientComponentStorageBattery;
import org.cyclops.integratedstorage.capability.resource.ResourceHandlerBattery;

/**
 * Exposes a chemical battery, placed or as item, as chemical tanks.
 *
 * Each tank holds one stored chemical type,
 * followed by one empty tank.
 *
 * @author rubensworks
 */
public class ChemicalHandlerBattery extends ResourceHandlerBattery<ChemicalResource, ChemicalStack> {

    public ChemicalHandlerBattery(IngredientComponentStorageBattery<ChemicalStack, Integer> storage) {
        super(storage, ResourceConverterChemical.INSTANCE, false);
    }

}
