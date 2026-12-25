package org.cyclops.integratedmekanism.ingredient;

import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import net.neoforged.neoforge.capabilities.BaseCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.commoncapabilities.ingredient.storage.IngredientComponentStorageWrapperHandlerResourceHandler;

/**
 * Chemical storage wrapper handler for chemical {@link ResourceHandler}s.
 * @author rubensworks
 */
public class IngredientComponentStorageWrapperHandlerChemicalStack<C>
        extends IngredientComponentStorageWrapperHandlerResourceHandler<C, ChemicalResource, ChemicalStack, Integer> {

    public IngredientComponentStorageWrapperHandlerChemicalStack(IngredientComponent<ChemicalStack, Integer> ingredientComponent,
                                                                 BaseCapability<? extends ResourceHandler<ChemicalResource>, C> handlerCapability) {
        super(ingredientComponent, handlerCapability, ResourceConverterChemical.INSTANCE);
    }

}
