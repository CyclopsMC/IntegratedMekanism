package org.cyclops.integratedmekanism.capability.chemicalhandler;

import net.minecraft.world.entity.decoration.ItemFrame;
import mekanism.api.chemical.ChemicalResource;
import mekanism.common.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.cyclops.commoncapabilities.modcompat.vanilla.capability.VanillaEntityItemFrameCapabilityDelegator;

/**
 * A chemical handler for entity item frames that have a chemical handler.
 * @author rubensworks
 */
public class VanillaEntityItemFrameChemicalHandler extends VanillaEntityItemFrameCapabilityDelegator<ResourceHandler<ChemicalResource>> implements ResourceHandler<ChemicalResource> {

    public VanillaEntityItemFrameChemicalHandler(ItemFrame entity) {
        super(entity);
    }

    @Override
    protected ItemCapability<ResourceHandler<ChemicalResource>, ItemAccess> getCapabilityType() {
        return Capabilities.CHEMICAL.item();
    }

    @Override
    public int size() {
        return getCapability()
                .map(ResourceHandler::size)
                .orElse(0);
    }

    @Override
    public ChemicalResource getResource(int slot) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.getResource(slot))
                .orElse(ChemicalResource.EMPTY);
    }

    @Override
    public long getAmountAsLong(int slot) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.getAmountAsLong(slot))
                .orElse(0L);
    }

    @Override
    public long getCapacityAsLong(int slot, ChemicalResource resource) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.getCapacityAsLong(slot, resource))
                .orElse(0L);
    }

    @Override
    public boolean isValid(int slot, ChemicalResource resource) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.isValid(slot, resource))
                .orElse(false);
    }

    @Override
    public int insert(int slot, ChemicalResource resource, int amount, TransactionContext transactionContext) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.insert(slot, resource, amount, transactionContext))
                .orElse(0);
    }

    @Override
    public int insert(ChemicalResource resource, int amount, TransactionContext transactionContext) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.insert(resource, amount, transactionContext))
                .orElse(0);
    }

    @Override
    public int extract(int slot, ChemicalResource resource, int amount, TransactionContext transactionContext) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.extract(slot, resource, amount, transactionContext))
                .orElse(0);
    }

    @Override
    public int extract(ChemicalResource resource, int amount, TransactionContext transactionContext) {
        return getCapability()
                .map(chemicalHandler -> chemicalHandler.extract(resource, amount, transactionContext))
                .orElse(0);
    }
}
