package org.cyclops.integratedmekanism.modcompat.integratedtunnels.part;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.ChemicalResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.cyclops.integrateddynamics.api.network.INetwork;
import org.cyclops.integrateddynamics.api.network.IPartNetwork;
import org.cyclops.integrateddynamics.api.network.PositionedAddonsNetworkIngredientsFilter;
import org.cyclops.integrateddynamics.api.part.PartCapability;
import org.cyclops.integrateddynamics.api.part.PartTarget;
import org.cyclops.integrateddynamics.api.part.write.IPartTypeWriter;
import org.cyclops.integratedmekanism.Capabilities;
import org.cyclops.integratedmekanism.GeneralConfig;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import org.cyclops.integratedmekanism.network.IChemicalNetwork;
import org.cyclops.integratedtunnels.core.TunnelHelpers;
import org.cyclops.integratedtunnels.core.part.PartStatePositionedAddon;

import java.util.Optional;

/**
 * @author rubensworks
 */
public class PartStateChemical<P extends IPartTypeWriter> extends PartStatePositionedAddon<P, IChemicalNetwork, ChemicalStack> {

    public PartStateChemical(int inventorySize, boolean canReceive, boolean canExtract) {
        super(inventorySize, canReceive, canExtract);
    }

    @Override
    public <T> Optional<T> getCapability(P partType, PartCapability<T> capability, INetwork network, IPartNetwork partNetwork, PartTarget target) {
        if (capability == Capabilities.ChemicalHandler.PART) {
            return (Optional<T>) Optional.of(new Handler(this));
        }
        return super.getCapability(partType, capability, network, partNetwork, target);
    }
    public static class Handler implements ResourceHandler<ChemicalResource> {

        private final PartStateChemical partState;

        public Handler(PartStateChemical partState) {
            this.partState = partState;
        }

        protected ResourceHandler<ChemicalResource> getChemicalHandler() {
            return ((IChemicalNetwork) partState.getPositionedAddonsNetwork()).getChannelExternal(mekanism.common.capabilities.Capabilities.CHEMICAL.block(), TunnelHelpers.getPassiveInteractionChannel(partState));
        }

        protected boolean isValid() {
            return partState.getPositionedAddonsNetwork() != null && partState.getStorageFilter() != null;
        }

        protected PositionedAddonsNetworkIngredientsFilter<ChemicalStack> getFilter() {
            return partState.getStorageFilter();
        }

        @Override
        public int size() {
            return isValid() ? getChemicalHandler().size() : 0;
        }

        @Override
        public ChemicalResource getResource(int tank) {
            if (isValid()) {
                ResourceHandler<ChemicalResource> handler = getChemicalHandler();
                ChemicalResource resource = handler.getResource(tank);
                if (getFilter().testView(resource.toStack(handler.getAmountAsInt(tank)))) {
                    return resource;
                }
            }
            return ChemicalResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int tank) {
            if (isValid()) {
                ResourceHandler<ChemicalResource> handler = getChemicalHandler();
                long amount = handler.getAmountAsLong(tank);
                if (getFilter().testView(handler.getResource(tank).toStack(ChemicalHelpers.castAmount(amount)))) {
                    return amount;
                }
            }
            return 0;
        }

        @Override
        public long getCapacityAsLong(int tank, ChemicalResource resource) {
            return isValid() ? getChemicalHandler().getCapacityAsLong(tank, resource) : 0;
        }

        @Override
        public boolean isValid(int tank, ChemicalResource resource) {
            return isValid() && getFilter().testInsertion(resource.toStack(1)) && getChemicalHandler().isValid(tank, resource);
        }

        protected int rateLimit(int amount) {
            return (int) Math.min(amount, GeneralConfig.chemicalRateLimit);
        }

        @Override
        public int insert(int tank, ChemicalResource resource, int amount, TransactionContext transaction) {
            return insert(resource, amount, transaction);
        }

        @Override
        public int insert(ChemicalResource resource, int amount, TransactionContext transaction) {
            return partState.canReceive() && isValid() && getFilter().testInsertion(resource.toStack(amount)) ? getChemicalHandler().insert(resource, rateLimit(amount), transaction) : 0;
        }

        @Override
        public int extract(int tank, ChemicalResource resource, int amount, TransactionContext transaction) {
            return partState.canExtract() && isValid() && getFilter().testExtraction(resource.toStack(amount)) ? getChemicalHandler().extract(tank, resource, rateLimit(amount), transaction) : 0;
        }

        @Override
        public int extract(ChemicalResource resource, int amount, TransactionContext transaction) {
            return partState.canExtract() && isValid() && getFilter().testExtraction(resource.toStack(amount)) ? getChemicalHandler().extract(resource, rateLimit(amount), transaction) : 0;
        }
    }
}
