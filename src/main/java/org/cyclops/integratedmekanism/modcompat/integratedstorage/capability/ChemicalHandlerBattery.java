package org.cyclops.integratedmekanism.modcompat.integratedstorage.capability;

import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import org.cyclops.integratedstorage.capability.ingredient.IngredientComponentStorageBattery;
import org.cyclops.integratedstorage.core.store.IIngredientStore;

/**
 * Exposes a chemical battery, placed or as item, as chemical tanks.
 *
 * Each tank holds one stored chemical type,
 * followed by one empty tank.
 * Like the item handler of item batteries, chemicals inserted into any tank go into the battery.
 *
 * @author rubensworks
 */
public class ChemicalHandlerBattery implements IChemicalHandler {

    private final IngredientComponentStorageBattery<ChemicalStack, Integer> storage;
    private final Integer exactMatchCondition;

    public ChemicalHandlerBattery(IngredientComponentStorageBattery<ChemicalStack, Integer> storage) {
        this.storage = storage;
        this.exactMatchCondition = storage.getComponent().getMatcher().getExactMatchNoQuantityCondition();
    }

    protected IIngredientStore<ChemicalStack, Integer> getStore() {
        return storage.getStore();
    }

    protected boolean isTypeTank(int tank) {
        return tank >= 0 && tank < getStore().getTypeCount();
    }

    protected long getFreeCapacity() {
        long capacity = getStore().getCapacity();
        return capacity == Long.MAX_VALUE ? Long.MAX_VALUE : Math.max(0, capacity - getStore().getUsed());
    }

    @Override
    public int getChemicalTanks() {
        return getStore().getTypeCount() + 1;
    }

    @Override
    public ChemicalStack getChemicalInTank(int tank) {
        if (!isTypeTank(tank)) {
            return ChemicalStack.EMPTY;
        }
        return getStore().getSlotPrototype(tank).copyWithAmount(getStore().getSlotQuantity(tank));
    }

    // Changes the contents by the difference with the current contents of the tank, as far as the battery allows
    @Override
    public void setChemicalInTank(int tank, ChemicalStack stack) {
        ChemicalStack current = getChemicalInTank(tank);
        if (!current.isEmpty() && ChemicalStack.isSameChemical(current, stack)) {
            if (stack.getAmount() > current.getAmount()) {
                storage.insert(stack.copyWithAmount(stack.getAmount() - current.getAmount()), false);
            } else if (stack.getAmount() < current.getAmount()) {
                getStore().extract(current, exactMatchCondition, current.getAmount() - stack.getAmount(), false);
            }
        } else {
            if (!current.isEmpty()) {
                getStore().extract(current, exactMatchCondition, current.getAmount(), false);
            }
            if (!stack.isEmpty()) {
                storage.insert(stack.copy(), false);
            }
        }
    }

    @Override
    public long getChemicalTankCapacity(int tank) {
        long amount = isTypeTank(tank) ? getStore().getSlotQuantity(tank) : 0;
        long free = getFreeCapacity();
        return free > Long.MAX_VALUE - amount ? Long.MAX_VALUE : amount + free;
    }

    @Override
    public boolean isValid(int tank, ChemicalStack stack) {
        return storage.canAccept(stack);
    }

    @Override
    public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
        if (stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }
        return storage.insert(stack, action.simulate());
    }

    // Inserts once, since every tank inserts into the whole battery, so trying the next tanks would over-report simulations
    @Override
    public ChemicalStack insertChemical(ChemicalStack stack, Action action) {
        return insertChemical(0, stack, action);
    }

    @Override
    public ChemicalStack extractChemical(int tank, long amount, Action action) {
        if (!isTypeTank(tank) || amount <= 0) {
            return ChemicalStack.EMPTY;
        }
        return getStore().extract(getStore().getSlotPrototype(tank), exactMatchCondition, amount, action.simulate());
    }

}
