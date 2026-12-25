package org.cyclops.integratedmekanism.gametest;

import mekanism.api.chemical.ChemicalIds;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.cyclops.cyclopscore.gametest.GameTest;
import org.cyclops.integratedmekanism.Reference;
import org.cyclops.integratedmekanism.core.CapabilityHelpers;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedmekanism.modcompat.integratedterminals.IngredientComponentTerminalStorageHandlerChemicalStack;

// Not a @GameTestHolder, as those are always loaded, which crashes without Integrated Terminals. Registered by ModCompatInitializerIntegratedTerminals.
public class GameTestsTerminalChemical {

    public static final String TEMPLATE_EMPTY = Reference.MOD_ID + ":empty10";
    private static final int SLOT = 9;

    private static IngredientComponentTerminalStorageHandlerChemicalStack handler() {
        return new IngredientComponentTerminalStorageHandlerChemicalStack(MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK);
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testPredictQuickMoveFromCreativeTankTerminates(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().clearContent();
        AbstractContainerMenu menu = player.inventoryMenu;
        try (var tx = Transaction.openRoot()) {
            menu.getSlot(SLOT).set(ContainerType.CHEMICAL.getFilledVariant(MekanismBlocks.CREATIVE_CHEMICAL_TANK.getItemHolder(),
                    ChemicalHelpers.getChemical(ChemicalIds.HYDROGEN), tx));
        }

        ChemicalStack moved = handler().predictExtractMaxFromContainerSlot(menu, SLOT, player.getInventory(), -1);

        helper.assertValueEqual(moved.amount(), Integer.MAX_VALUE, "predicted amount");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testPredictQuickMoveFromTankMovesContents(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().clearContent();
        AbstractContainerMenu menu = player.inventoryMenu;
        ItemStack tank = new ItemStack(MekanismBlocks.BASIC_CHEMICAL_TANK.get());
        GameTestHelpersMekanism.insertChemical(CapabilityHelpers.getChemicalHandler(tank).orElseThrow(),
                new ChemicalStack(ChemicalHelpers.getChemical(ChemicalIds.OXYGEN), 1000), false);
        menu.getSlot(SLOT).set(tank);

        ChemicalStack moved = handler().predictExtractMaxFromContainerSlot(menu, SLOT, player.getInventory(), -1);

        helper.assertValueEqual(moved.amount(), 1000, "predicted amount");
        helper.succeed();
    }

}
