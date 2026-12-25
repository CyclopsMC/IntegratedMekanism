package org.cyclops.integratedmekanism.ingredient;

import mekanism.api.chemical.ChemicalStack;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.commoncapabilities.api.ingredient.capability.IngredientComponentCapabilityAttacherAdapter;
import org.cyclops.commoncapabilities.api.ingredient.capability.IngredientComponentCapabilityAttacherManager;
import org.cyclops.cyclopscore.modcompat.capabilities.DefaultCapabilityProvider;
import org.cyclops.integrateddynamics.Capabilities;
import org.cyclops.integrateddynamics.api.ingredient.capability.IPositionedAddonsNetworkIngredientsHandler;

import java.util.Optional;

/**
 * @author rubensworks
 */
public class IngredientComponentCapabilitiesMekanism {

    public static Identifier INGREDIENT_CHEMICALSTACK_ID = Identifier.tryParse("mekanism:chemicalstack");

    public static void load() {
        IngredientComponentCapabilityAttacherManager attacherManager = new IngredientComponentCapabilityAttacherManager();

        // Network handler
        attacherManager.addAttacher(new IngredientComponentCapabilityAttacherAdapter<ChemicalStack, Integer>(INGREDIENT_CHEMICALSTACK_ID, Capabilities.PositionedAddonsNetworkIngredientsHandler.INGREDIENT) {
            @Override
            public ICapabilityProvider<IngredientComponent<ChemicalStack, Integer>, Void, IPositionedAddonsNetworkIngredientsHandler<ChemicalStack, Integer>> createCapabilityProvider(IngredientComponent<ChemicalStack, Integer> ingredientComponent) {
                return new DefaultCapabilityProvider<>((network) -> (Optional) network.getCapability(org.cyclops.integratedmekanism.Capabilities.ChemicalNetwork.NETWORK));
            }
        });
    }
}
