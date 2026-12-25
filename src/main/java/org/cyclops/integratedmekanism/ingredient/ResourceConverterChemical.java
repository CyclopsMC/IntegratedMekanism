package org.cyclops.integratedmekanism.ingredient;

import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import org.cyclops.commoncapabilities.api.ingredient.IResourceConverter;

/**
 * @author rubensworks
 */
public class ResourceConverterChemical implements IResourceConverter<ChemicalResource, ChemicalStack> {
    public static final ResourceConverterChemical INSTANCE = new ResourceConverterChemical();

    @Override
    public ChemicalStack fromResource(ChemicalResource resource, int amount) {
        return resource.toStack(amount);
    }

    @Override
    public ChemicalResource toResource(ChemicalStack ingredient) {
        return ChemicalResource.of(ingredient);
    }
}
