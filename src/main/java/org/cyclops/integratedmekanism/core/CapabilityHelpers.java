package org.cyclops.integratedmekanism.core;

import mekanism.api.chemical.ChemicalResource;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;

import java.util.Optional;

/**
 * @author rubensworks
 */
public class CapabilityHelpers {

    public static boolean hasChemical(ResourceHandler<ChemicalResource> handler) {
        int tanks = handler.size();
        for (int i = 0; i < tanks; i++) {
            if (!handler.getResource(i).isEmpty() && handler.getAmountAsLong(i) > 0) {
                return true;
            }
        }
        return false;
    }

    public static Optional<ResourceHandler<ChemicalResource>> getChemicalHandler(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return Optional.empty();
        }
        return getChemicalHandler(ItemAccess.forStack(itemStack));
    }

    public static Optional<ResourceHandler<ChemicalResource>> getChemicalHandler(ItemAccess itemAccess) {
        return Optional.ofNullable(itemAccess.getCapability(Capabilities.CHEMICAL.item()));
    }
}
