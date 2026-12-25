package org.cyclops.integratedmekanism.modcompat.integratedterminals;

import com.google.common.collect.Lists;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.commoncapabilities.api.ingredient.storage.IIngredientComponentStorage;
import org.cyclops.cyclopscore.capability.item.ItemStackResourceHandlerContainerSlot;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.cyclopscore.ingredient.storage.IngredientStorageHelpers;
import org.cyclops.integratedmekanism.GeneralConfig;
import org.cyclops.integratedmekanism.core.CapabilityHelpers;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import org.cyclops.integratedmekanism.modcompat.integratedterminals.sorter.ChemicalStackIdSorter;
import org.cyclops.integratedmekanism.modcompat.integratedterminals.sorter.ChemicalStackNameSorter;
import org.cyclops.integratedmekanism.modcompat.integratedterminals.sorter.ChemicalStackQuantitySorter;
import org.cyclops.integratedterminals.api.ingredient.IIngredientComponentTerminalStorageHandler;
import org.cyclops.integratedterminals.api.ingredient.IIngredientComponentTerminalStorageHandlerClient;
import org.cyclops.integratedterminals.api.ingredient.IIngredientInstanceSorter;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Locale;

/**
 * @author rubensworks
 */
public class IngredientComponentTerminalStorageHandlerChemicalStack implements IIngredientComponentTerminalStorageHandler<ChemicalStack, Integer>  {

    private final IngredientComponent<ChemicalStack, Integer> ingredientComponent;

    public IngredientComponentTerminalStorageHandlerChemicalStack(IngredientComponent<ChemicalStack, Integer> ingredientComponent) {
        this.ingredientComponent = ingredientComponent;
    }

    @Override
    public IIngredientComponentTerminalStorageHandlerClient<ChemicalStack, Integer> getClient() {
        return new IngredientComponentTerminalStorageHandlerChemicalStackClient(this);
    }

    @Override
    public IngredientComponent<ChemicalStack, Integer> getComponent() {
        return ingredientComponent;
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(MekanismBlocks.BASIC_CHEMICAL_TANK);
    }

    @Override
    public String formatQuantity(ChemicalStack instance) {
        // Same as fluids
        return IModHelpers.get().getL10NHelpers().localize("gui.integratedterminals.terminal_storage.tooltip.fluid.amount",
                String.format(Locale.ROOT, "%,d", instance.amount()));
    }

    @Override
    public boolean isInstance(ItemStack itemStack) {
        return CapabilityHelpers.getChemicalHandler(itemStack).isPresent();
    }

    @Override
    public ChemicalStack getInstance(ItemStack itemStack) {
        return CapabilityHelpers.getChemicalHandler(itemStack)
                .map(handler -> handler.size() > 0 ? ChemicalHelpers.getStack(handler, 0) : ChemicalStack.EMPTY)
                .orElse(ChemicalStack.EMPTY);
    }

    @Override
    public long getMaxQuantity(ItemStack itemStack) {
        return CapabilityHelpers.getChemicalHandler(itemStack)
                .map(handler -> handler.size() > 0 ? handler.getCapacityAsLong(0, ChemicalResource.EMPTY) : 0)
                .orElse(0L);
    }

    @Override
    public int getInitialInstanceMovementQuantity() {
        return GeneralConfig.guiStorageChemicalInitialQuantity;
    }

    @Override
    public int getIncrementalInstanceMovementQuantity() {
        return GeneralConfig.guiStorageChemicalIncrementalQuantity;
    }

    @Override
    public int throwIntoWorld(IIngredientComponentStorage<ChemicalStack, Integer> storage, ChemicalStack chemicalStack, Player player) {
        return 0; // Dropping chemicals in the world is not supported
    }

    protected IIngredientComponentStorage<ChemicalStack, Integer> getChemicalStorage(IngredientComponent<ChemicalStack, Integer> component,
                                                                                        ResourceHandler<ChemicalResource> chemicalHandler) {
        return component
                .getStorageWrapperHandler(Capabilities.CHEMICAL.item())
                .wrapComponentStorage(chemicalHandler);
    }

    @Override
    public ChemicalStack insertIntoContainer(IIngredientComponentStorage<ChemicalStack, Integer> storage, AbstractContainerMenu container, int containerSlot, ChemicalStack maxInstance, @Nullable Player player, boolean transferFullSelection) {
        return CapabilityHelpers.getChemicalHandler(ItemStackResourceHandlerContainerSlot.asItemAccess(container, containerSlot))
                .<ChemicalStack>map(chemicalHandler -> {
                    IIngredientComponentStorage<ChemicalStack, Integer> itemStorage = getChemicalStorage(storage.getComponent(), chemicalHandler);
                    ChemicalStack moved = ChemicalStack.EMPTY;
                    try (var tx = Transaction.openRoot()) {
                        moved = IngredientStorageHelpers.moveIngredientsIterative(storage, itemStorage, maxInstance,
                                ingredientComponent.getMatcher().getExactMatchNoQuantityCondition(), tx);
                        tx.commit();
                    }
                    container.broadcastChanges();
                    return moved;
                })
                .orElse(ChemicalStack.EMPTY);
    }

    @Override
    public void extractActiveStackFromPlayerInventory(IIngredientComponentStorage<ChemicalStack, Integer> storage, AbstractContainerMenu container, Inventory playerInventory, long moveQuantityPlayerSlot) {
        CapabilityHelpers.getChemicalHandler(ItemAccess.forPlayerCursor(playerInventory.player, container))
                .ifPresent(chemicalHandler -> {
                    IIngredientComponentStorage<ChemicalStack, Integer> itemStorage = getChemicalStorage(storage.getComponent(), chemicalHandler);
                    try (var tx = Transaction.openRoot()) {
                        IngredientStorageHelpers.moveIngredientsIterative(itemStorage, storage, moveQuantityPlayerSlot, tx);
                        tx.commit();
                    }
                });
    }

    @Override
    public void extractMaxFromContainerSlot(IIngredientComponentStorage<ChemicalStack, Integer> storage, AbstractContainerMenu container, int containerSlot, Inventory playerInventory, int limit) {
        Slot slot = container.getSlot(containerSlot);
        if (slot.mayPickup(playerInventory.player)) {
            CapabilityHelpers.getChemicalHandler(ItemStackResourceHandlerContainerSlot.asItemAccess(container, containerSlot))
                    .ifPresent(chemicalHandler -> {
                        IIngredientComponentStorage<ChemicalStack, Integer> itemStorage = getChemicalStorage(storage.getComponent(), chemicalHandler);
                        try (var tx = Transaction.openRoot()) {
                            // Not Long.MAX_VALUE: an infinite source (creative tank) into an unbounded storage would iterate for ages
                            IngredientStorageHelpers.moveIngredientsIterative(itemStorage, storage, limit == -1 ? Integer.MAX_VALUE : limit, tx);
                            tx.commit();
                        }
                    });
        }
    }

    @Override
    public long getActivePlayerStackQuantity(Inventory playerInventory, AbstractContainerMenu container) {
        return CapabilityHelpers.getChemicalHandler(ItemAccess.forPlayerCursor(playerInventory.player, container))
                .map(chemicalHandler -> chemicalHandler.size() > 0 ? chemicalHandler.getAmountAsLong(0) : 0L)
                .orElse(0L);
    }

    @Override
    public void drainActivePlayerStackQuantity(Inventory playerInventory, AbstractContainerMenu container, long quantityIn) {
        CapabilityHelpers.getChemicalHandler(ItemAccess.forPlayerCursor(playerInventory.player, container))
                .ifPresent(chemicalHandler -> {
                    long quantity = quantityIn;
                    while (quantity > 0) {
                        if (chemicalHandler.size() == 0 || chemicalHandler.getResource(0).isEmpty()) {
                            break;
                        }
                        int drained;
                        try (var tx = Transaction.openRoot()) {
                            drained = chemicalHandler.extract(chemicalHandler.getResource(0), ChemicalHelpers.castAmount(quantity), tx);
                            tx.commit();
                        }
                        if (drained <= 0) {
                            break;
                        }
                        quantity -= drained;
                    }
                });
    }

    @Override
    public Collection<IIngredientInstanceSorter<ChemicalStack>> getInstanceSorters() {
        return Lists.newArrayList(
                new ChemicalStackNameSorter(),
                new ChemicalStackIdSorter(),
                new ChemicalStackQuantitySorter()
        );
    }
}
