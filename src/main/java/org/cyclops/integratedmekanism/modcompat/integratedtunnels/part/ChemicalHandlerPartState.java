package org.cyclops.integratedmekanism.modcompat.integratedtunnels.part;

import mekanism.api.chemical.ChemicalResource;
import mekanism.common.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.cyclops.integratedmekanism.network.IChemicalNetwork;
import org.cyclops.integratedtunnels.core.part.IPartTypeInterfacePositionedAddon;

/**
 * @author rubensworks
 */
public class ChemicalHandlerPartState implements ResourceHandler<ChemicalResource> {
    private final IPartTypeInterfacePositionedAddon.IState<IChemicalNetwork, ResourceHandler<ChemicalResource>, ?, ?> state;

    public ChemicalHandlerPartState(IPartTypeInterfacePositionedAddon.IState<IChemicalNetwork, ResourceHandler<ChemicalResource>, ?, ?> state) {
        this.state = state;
    }

    protected ResourceHandler<ChemicalResource> getChemicalHandler() {
        return (ResourceHandler<ChemicalResource>) state.getPositionedAddonsNetwork().getChannelExternal(Capabilities.CHEMICAL.block(), state.getChannel());
    }

    @Override
    public int size() {
        if (!state.isNetworkAndPositionValid()) {
            return 0;
        }
        state.disablePosition();
        int ret = getChemicalHandler().size();
        state.enablePosition();
        return ret;
    }

    @Override
    public ChemicalResource getResource(int tank) {
        if (!state.isNetworkAndPositionValid()) {
            return ChemicalResource.EMPTY;
        }
        state.disablePosition();
        ChemicalResource ret = getChemicalHandler().getResource(tank);
        state.enablePosition();
        return ret;
    }

    @Override
    public long getAmountAsLong(int tank) {
        if (!state.isNetworkAndPositionValid()) {
            return 0;
        }
        state.disablePosition();
        long ret = getChemicalHandler().getAmountAsLong(tank);
        state.enablePosition();
        return ret;
    }

    @Override
    public long getCapacityAsLong(int tank, ChemicalResource chemicalResource) {
        if (!state.isNetworkAndPositionValid()) {
            return 0;
        }
        state.disablePosition();
        long ret = getChemicalHandler().getCapacityAsLong(tank, chemicalResource);
        state.enablePosition();
        return ret;
    }

    @Override
    public boolean isValid(int tank, ChemicalResource chemicalResource) {
        if (!state.isNetworkAndPositionValid()) {
            return false;
        }
        state.disablePosition();
        boolean ret = getChemicalHandler().isValid(tank, chemicalResource);
        state.enablePosition();
        return ret;
    }

    @Override
    public int insert(int tank, ChemicalResource resource, int amount, TransactionContext transaction) {
        if (!state.isNetworkAndPositionValid()) {
            return 0;
        }
        state.disablePosition();
        int ret = getChemicalHandler().insert(tank, resource, amount, transaction);
        state.enablePosition();
        return ret;
    }

    @Override
    public int insert(ChemicalResource resource, int amount, TransactionContext transaction) {
        if (!state.isNetworkAndPositionValid()) {
            return 0;
        }
        state.disablePosition();
        int ret = getChemicalHandler().insert(resource, amount, transaction);
        state.enablePosition();
        return ret;
    }

    @Override
    public int extract(int tank, ChemicalResource resource, int amount, TransactionContext transaction) {
        if (!state.isNetworkAndPositionValid()) {
            return 0;
        }
        state.disablePosition();
        int ret = getChemicalHandler().extract(tank, resource, amount, transaction);
        state.enablePosition();
        return ret;
    }

    @Override
    public int extract(ChemicalResource resource, int amount, TransactionContext transaction) {
        if (!state.isNetworkAndPositionValid()) {
            return 0;
        }
        state.disablePosition();
        int ret = getChemicalHandler().extract(resource, amount, transaction);
        state.enablePosition();
        return ret;
    }
}
