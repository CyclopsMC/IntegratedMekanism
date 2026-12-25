package org.cyclops.integratedmekanism.gametest;

import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.inventory.qio.IQIOFrequency;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import mekanism.api.resource.IResourceContainer;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;

/**
 * Helpers for game tests that interact with Mekanism chemical handlers and containers.
 * @author rubensworks
 */
public class GameTestHelpersMekanism {

    /**
     * @return The remainder that could not be inserted.
     */
    public static ChemicalStack insertChemical(ResourceHandler<ChemicalResource> handler, ChemicalStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = handler.insert(ChemicalResource.of(stack), stack.amount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return stack.copyWithAmount(stack.amount() - inserted);
        }
    }

    /**
     * @return The remainder that could not be inserted.
     */
    public static ChemicalStack insertChemical(ResourceHandler<ChemicalResource> handler, int tank, ChemicalStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = handler.insert(tank, ChemicalResource.of(stack), stack.amount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return stack.copyWithAmount(stack.amount() - inserted);
        }
    }

    /**
     * @return The extracted chemical matching the given stack.
     */
    public static ChemicalStack extractChemical(ResourceHandler<ChemicalResource> handler, ChemicalStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = handler.extract(ChemicalResource.of(stack), stack.amount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return stack.copyWithAmount(extracted);
        }
    }

    /**
     * @return The extracted chemical from the given tank.
     */
    public static ChemicalStack extractChemical(ResourceHandler<ChemicalResource> handler, int tank, long amount, boolean simulate) {
        ChemicalResource resource = handler.getResource(tank);
        if (resource.isEmpty() || amount <= 0) {
            return ChemicalStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = handler.extract(tank, resource, ChemicalHelpers.castAmount(amount), tx);
            if (!simulate) {
                tx.commit();
            }
            return resource.toStack(extracted);
        }
    }

    /**
     * @return The extracted chemical of the first non-empty tank.
     */
    public static ChemicalStack extractChemical(ResourceHandler<ChemicalResource> handler, long amount, boolean simulate) {
        for (int tank = 0; tank < handler.size(); tank++) {
            ChemicalResource resource = handler.getResource(tank);
            if (!resource.isEmpty()) {
                try (Transaction tx = Transaction.openRoot()) {
                    int extracted = handler.extract(resource, ChemicalHelpers.castAmount(amount), tx);
                    if (!simulate) {
                        tx.commit();
                    }
                    return resource.toStack(extracted);
                }
            }
        }
        return ChemicalStack.EMPTY;
    }

    public static ChemicalStack getStack(IChemicalTank tank) {
        return tank.resource().toStack(tank.amountAsInt());
    }

    public static void setStack(IChemicalTank tank, ChemicalStack stack) {
        tank.setContents(ChemicalResource.of(stack), stack.amount(), null);
    }

    public static void setFluid(IResourceContainer<FluidResource> tank, FluidStack stack) {
        tank.setContents(FluidResource.of(stack), stack.getAmount(), null);
    }

    public static void insertEnergy(TileEntityMekanism tile, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            tile.getEnergyContainer().insert(amount, tx);
            tx.commit();
        }
    }

    public static void qioInsert(IQIOFrequency frequency, ItemStack type, long amount) {
        try (Transaction tx = Transaction.openRoot()) {
            frequency.massInsert(ItemResource.of(type), amount, tx);
            tx.commit();
        }
    }

}
