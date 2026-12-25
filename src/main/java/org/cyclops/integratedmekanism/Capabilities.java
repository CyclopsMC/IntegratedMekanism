package org.cyclops.integratedmekanism;

import mekanism.api.chemical.ChemicalResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.minecraft.resources.Identifier;
import org.cyclops.commoncapabilities.api.ingredient.storage.IIngredientComponentStorageHandler;
import org.cyclops.integrateddynamics.api.network.NetworkCapability;
import org.cyclops.integrateddynamics.api.part.PartCapability;
import org.cyclops.integrateddynamics.core.part.event.RegisterPartCapabilitiesEvent;
import org.cyclops.integratedmekanism.ingredient.IngredientComponentStorageWrapperHandlerChemicalStack;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedmekanism.network.IChemicalNetwork;

/**
 * @author rubensworks
 */
public class Capabilities {
    public static final class ChemicalNetwork {
        public static final NetworkCapability<IChemicalNetwork> NETWORK = NetworkCapability.create(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "chemical_network"), IChemicalNetwork.class);
    }
    public static final class ChemicalHandler {
        public static final NetworkCapability<ResourceHandler<ChemicalResource>> NETWORK = NetworkCapability.create(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "chemical_handler"), ResourceHandler.asClass());
        public static final PartCapability<ResourceHandler<ChemicalResource>> PART = PartCapability.create(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "chemical_handler"), ResourceHandler.asClass());
    }
    public static final class IngredientComponentStorageHandler {
        public static final PartCapability<IIngredientComponentStorageHandler> PART = PartCapability.create(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "ingredient_component_storage_handler"), IIngredientComponentStorageHandler.class);
    }

    public static void registerPartCapabilities(RegisterPartCapabilitiesEvent event) {
        event.register(mekanism.common.capabilities.Capabilities.CHEMICAL.block(), Capabilities.ChemicalHandler.PART);
        event.register(org.cyclops.commoncapabilities.api.capability.Capabilities.IngredientComponentStorageHandler.BLOCK, Capabilities.IngredientComponentStorageHandler.PART);

        MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK.setStorageWrapperHandler(Capabilities.ChemicalHandler.PART, new IngredientComponentStorageWrapperHandlerChemicalStack<>(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, Capabilities.ChemicalHandler.PART));
    }
}
