package org.cyclops.integratedmekanism.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import mekanism.api.Action;
import mekanism.api.RelativeSide;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.tile.TileEntityChemicalTank;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.cyclops.commoncapabilities.api.ingredient.storage.IIngredientComponentStorage;
import org.cyclops.integrateddynamics.core.evaluate.variable.ValueTypeLong;
import org.cyclops.integratedmekanism.GeneralConfig;
import org.cyclops.integratedmekanism.IntegratedMekanism;
import org.cyclops.integratedmekanism.Reference;
import org.cyclops.integratedmekanism.ingredient.ChemicalMatch;
import org.cyclops.integratedmekanism.ingredient.IngredientComponentStorageWrapperHandlerChemicalStack;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.battery.MekanismBatteryTypes;
import org.cyclops.integratedmekanism.part.PartTypesMekanism;
import org.cyclops.integratedmekanism.part.aspect.MekanismAspects;
import org.cyclops.integratedstorage.RegistryEntries;
import org.cyclops.integratedstorage.block.BlockIngredientBatteryConfig;
import org.cyclops.integratedstorage.blockentity.BlockEntityIngredientBattery;
import org.cyclops.integratedstorage.core.battery.ContentSummary;
import org.cyclops.integratedstorage.core.persist.StoreManager;
import org.cyclops.integratedstorage.core.store.CreativeIngredientStore;
import org.cyclops.integratedstorage.core.store.IIngredientStore;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.cyclops.integrateddynamics.gametest.GameTestHelpersIntegratedDynamics.testReadAspect;

// Not a @GameTestHolder, as those are always loaded, which crashes without Integrated Storage. Registered by ModCompatInitializerIntegratedStorage.
@PrefixGameTestTemplate(false)
public class GameTestsChemicalBattery {

    public static final String TEMPLATE_EMPTY = "empty10";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private static Block block(boolean creative) {
        return BuiltInRegistries.BLOCK.get(BlockIngredientBatteryConfig.getId(IntegratedMekanism._instance, MekanismBatteryTypes.CHEMICAL, creative));
    }

    private static ChemicalStack hydrogen(long amount) {
        return new ChemicalStack(MekanismChemicals.HYDROGEN, amount);
    }

    private static ChemicalStack oxygen(long amount) {
        return new ChemicalStack(MekanismChemicals.OXYGEN, amount);
    }

    private static BlockEntityIngredientBattery battery(GameTestHelper helper, BlockPos pos, boolean creative) {
        helper.setBlock(pos, block(creative));
        return helper.getBlockEntity(pos);
    }

    private static IChemicalHandler handler(GameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getLevel().getCapability(Capabilities.CHEMICAL.block(), helper.absolutePos(pos), side);
    }

    @SuppressWarnings("unchecked")
    private static IIngredientStore<ChemicalStack, Integer> store(BlockEntityIngredientBattery battery) {
        return (IIngredientStore<ChemicalStack, Integer>) battery.getStore();
    }

    private static long amount(IIngredientStore<ChemicalStack, Integer> store, ChemicalStack prototype) {
        return store.getQuantity(prototype, ChemicalMatch.TYPE);
    }

    private static void assertChemical(GameTestHelper helper, ChemicalStack actual, ChemicalStack expected, String message) {
        helper.assertTrue(actual.equals(expected), message + ": expected " + expected + ", got " + actual);
    }

    private static FakePlayer player(GameTestHelper helper) {
        FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "integratedmekanism_test"));
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    private static ItemStack giveTestBattery(GameTestHelper helper, String arguments, int expectedResult) {
        FakePlayer player = player(helper);
        try {
            int result = helper.getLevel().getServer().getCommands().getDispatcher().execute("integratedstorage testbattery integratedmekanism:chemical" + arguments,
                    player.createCommandSourceStack().withPermission(2).withSuppressedOutput());
            helper.assertValueEqual(result, expectedResult, "command result");
        } catch (CommandSyntaxException e) {
            throw new GameTestAssertException("Command failed: " + e.getMessage());
        }
        List<ItemStack> items = player.getInventory().items.stream()
                .filter(itemStack -> !itemStack.isEmpty())
                .toList();
        helper.assertValueEqual(items.size(), 1, "given items");
        helper.assertTrue(items.getFirst().is(block(false).asItem()), "chemical battery");
        return items.getFirst();
    }

    private static IIngredientStore<ChemicalStack, Integer> store(ItemStack itemStack) {
        return StoreManager.getInstance().get(itemStack.get(RegistryEntries.COMPONENT_STORE_ID), MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK);
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryHandlerOnAllSides(GameTestHelper helper) {
        battery(helper, POS, false);
        helper.assertTrue(handler(helper, POS, null) != null, "null side");
        for (Direction side : Direction.values()) {
            helper.assertTrue(handler(helper, POS, side) != null, "side " + side);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryHandlerInsertExtract(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, false);
        IChemicalHandler handler = handler(helper, POS, Direction.UP);
        helper.assertTrue(handler.insertChemical(hydrogen(1000), Action.EXECUTE).isEmpty(), "inserted hydrogen");
        helper.assertTrue(handler.insertChemical(oxygen(500), Action.SIMULATE).isEmpty(), "simulated oxygen");
        helper.assertValueEqual(handler.getChemicalTanks(), 2, "tanks after simulation");
        helper.assertTrue(handler.insertChemical(oxygen(500), Action.EXECUTE).isEmpty(), "inserted oxygen");
        helper.assertValueEqual(handler.getChemicalTanks(), 3, "tanks");
        assertChemical(helper, handler.getChemicalInTank(0), hydrogen(1000), "hydrogen tank");
        assertChemical(helper, handler.getChemicalInTank(1), oxygen(500), "oxygen tank");
        helper.assertTrue(handler.getChemicalInTank(2).isEmpty(), "insert tank is empty");
        long free = GeneralConfig.chemicalBatteryCapacity - 1500;
        helper.assertValueEqual(handler.getChemicalTankCapacity(0), 1000 + free, "hydrogen tank capacity");
        helper.assertValueEqual(handler.getChemicalTankCapacity(2), free, "insert tank capacity");
        helper.assertValueEqual(amount(store(battery), hydrogen(1)), 1000L, "stored hydrogen");

        assertChemical(helper, handler.extractChemical(hydrogen(400), Action.EXECUTE), hydrogen(400), "extracted hydrogen");
        assertChemical(helper, handler.extractChemical(10000, Action.EXECUTE), hydrogen(600), "extracted the first tank");
        assertChemical(helper, handler.getChemicalInTank(0), oxygen(500), "oxygen moved into the freed tank");
        assertChemical(helper, handler.extractChemical(oxygen(500), Action.SIMULATE), oxygen(500), "simulated extraction");
        assertChemical(helper, handler.extractChemical(oxygen(500), Action.EXECUTE), oxygen(500), "extracted oxygen");
        helper.assertValueEqual(handler.getChemicalTanks(), 1, "tanks after extracting");
        helper.succeed();
    }

    // Any tank inserts into the whole battery, so the default insert would over-report by trying each tank
    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryHandlerSimulatesOnce(GameTestHelper helper) {
        battery(helper, POS, false);
        IChemicalHandler handler = handler(helper, POS, Direction.UP);
        long capacity = GeneralConfig.chemicalBatteryCapacity;
        handler.insertChemical(hydrogen(capacity - 1000), Action.EXECUTE);
        handler.insertChemical(oxygen(500), Action.EXECUTE);
        assertChemical(helper, handler.insertChemical(oxygen(2000), Action.SIMULATE), oxygen(1500), "simulated remainder");
        assertChemical(helper, handler.insertChemical(oxygen(2000), Action.EXECUTE), oxygen(1500), "remainder");
        helper.assertTrue(handler.insertChemical(hydrogen(1), Action.EXECUTE).equals(hydrogen(1)), "full");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryHandlerTankAccess(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, false);
        IChemicalHandler handler = handler(helper, POS, Direction.UP);
        helper.assertTrue(handler.isValid(0, hydrogen(1)), "hydrogen is valid");
        helper.assertTrue(handler.insertChemical(0, ChemicalStack.EMPTY, Action.EXECUTE).isEmpty(), "empty insert");
        helper.assertTrue(handler.insertChemical(0, hydrogen(300), Action.EXECUTE).isEmpty(), "inserted into the insert tank");
        helper.assertTrue(handler.insertChemical(0, oxygen(200), Action.EXECUTE).isEmpty(), "inserted into a type tank");
        helper.assertTrue(handler.extractChemical(0, 0, Action.EXECUTE).isEmpty(), "zero extraction");
        assertChemical(helper, handler.extractChemical(1, 1000, Action.EXECUTE), oxygen(200), "extracted from the second tank");
        handler.setChemicalInTank(0, hydrogen(100));
        helper.assertValueEqual(amount(store(battery), hydrogen(1)), 100L, "set lowers the amount");
        handler.setChemicalInTank(0, hydrogen(700));
        helper.assertValueEqual(amount(store(battery), hydrogen(1)), 700L, "set raises the amount");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryIngredientStorage(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, false);
        BlockPos absolutePos = helper.absolutePos(POS);
        IIngredientComponentStorage<ChemicalStack, Integer> storage = MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK.getBlockStorage(
                helper.getLevel(), absolutePos, helper.getLevel().getBlockState(absolutePos), helper.getLevel().getBlockEntity(absolutePos), Direction.UP);
        helper.assertTrue(storage.insert(hydrogen(1000), false).isEmpty(), "inserted");
        helper.assertValueEqual(amount(store(battery), hydrogen(1)), 1000L, "stored");
        assertChemical(helper, storage.extract(400L, false), hydrogen(400), "extracted");
        helper.assertValueEqual(storage.getMaxQuantity(), GeneralConfig.chemicalBatteryCapacity, "capacity");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testCreativeChemicalBattery(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, true);
        @SuppressWarnings("unchecked")
        CreativeIngredientStore<ChemicalStack, Integer> store = (CreativeIngredientStore<ChemicalStack, Integer>) battery.getStore();
        store.add(hydrogen(1));
        IChemicalHandler handler = handler(helper, POS, Direction.UP);
        helper.assertTrue(handler.insertChemical(hydrogen(5000), Action.EXECUTE).isEmpty(), "provided type is voided");
        assertChemical(helper, handler.insertChemical(oxygen(5000), Action.EXECUTE), oxygen(5000), "other type is refused");
        for (int i = 0; i < 3; i++) {
            assertChemical(helper, handler.extractChemical(hydrogen(100000), Action.EXECUTE), hydrogen(100000), "extracted from creative");
        }
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static void creativeBattery(GameTestHelper helper, BlockPos pos, ChemicalStack... chemicals) {
        CreativeIngredientStore<ChemicalStack, Integer> store = (CreativeIngredientStore<ChemicalStack, Integer>) battery(helper, pos, true).getStore();
        for (ChemicalStack chemical : chemicals) {
            store.add(chemical);
        }
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testCreativeChemicalBatteryReadAmountTotal(GameTestHelper helper) {
        creativeBattery(helper, POS.west(), hydrogen(1), oxygen(1));
        testReadAspect(POS, helper, PartTypesMekanism.CHEMICAL_READER, MekanismAspects.Read.Chemical.LONG_AMOUNTTOTAL, ValueTypeLong.ValueLong.of(Long.MAX_VALUE));
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testCreativeChemicalBatteryReadCapacityTotal(GameTestHelper helper) {
        creativeBattery(helper, POS.west(), hydrogen(1));
        testReadAspect(POS, helper, PartTypesMekanism.CHEMICAL_READER, MekanismAspects.Read.Chemical.LONG_CAPACITYTOTAL, ValueTypeLong.ValueLong.of(Long.MAX_VALUE));
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testCreativeChemicalBatteryWrappedMaxQuantity(GameTestHelper helper) {
        creativeBattery(helper, POS, hydrogen(1));
        IIngredientComponentStorage<ChemicalStack, Integer> storage = new IngredientComponentStorageWrapperHandlerChemicalStack<>(
                MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, Capabilities.CHEMICAL.block())
                .wrapComponentStorage(handler(helper, POS, Direction.UP));
        helper.assertValueEqual(storage.getMaxQuantity(), Long.MAX_VALUE, "max quantity");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID, timeoutTicks = 200)
    public void testChemicalBatteryFilledByMekanismTank(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, false);
        BlockPos posTank = POS.above();
        helper.setBlock(posTank, MekanismBlocks.BASIC_CHEMICAL_TANK.get());
        TileEntityChemicalTank tank = helper.getBlockEntity(posTank);
        ConfigInfo config = tank.getConfig().getConfig(TransmissionType.CHEMICAL);
        for (RelativeSide side : RelativeSide.values()) {
            config.setDataType(DataType.OUTPUT, side);
        }
        config.setEjecting(true);
        tank.getChemicalTank().setStack(hydrogen(3000));
        helper.succeedWhen(() -> {
            helper.assertValueEqual(amount(store(battery), hydrogen(1)), 3000L, "hydrogen in the battery");
            helper.assertTrue(tank.getChemicalTank().isEmpty(), "tank is empty");
        });
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryItemHandler(GameTestHelper helper) {
        ItemStack itemStack = new ItemStack(block(false));
        IChemicalHandler handler = itemStack.getCapability(Capabilities.CHEMICAL.item());
        helper.assertTrue(handler != null, "chemical handler");
        helper.assertTrue(handler.insertChemical(hydrogen(1000), Action.SIMULATE).isEmpty(), "simulated");
        helper.assertTrue(!itemStack.has(RegistryEntries.COMPONENT_STORE_ID), "no store after simulating");
        helper.assertTrue(handler.insertChemical(hydrogen(1000), Action.EXECUTE).isEmpty(), "inserted");
        helper.assertTrue(itemStack.has(RegistryEntries.COMPONENT_STORE_ID), "store after inserting");
        assertChemical(helper, handler.extractChemical(300, Action.EXECUTE), hydrogen(300), "extracted");
        helper.assertValueEqual(handler.getChemicalTankCapacity(0), GeneralConfig.chemicalBatteryCapacity, "capacity");

        // The contents stay with the battery when it is placed
        BlockPos absolutePos = helper.absolutePos(POS);
        ((BlockItem) itemStack.getItem()).place(new BlockPlaceContext(helper.getLevel(), player(helper), InteractionHand.MAIN_HAND, itemStack.copy(),
                new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false)));
        assertChemical(helper, handler(helper, POS, Direction.UP).getChemicalInTank(0), hydrogen(700), "placed contents");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryStacksAcceptNothing(GameTestHelper helper) {
        ItemStack itemStack = new ItemStack(block(false), 2);
        IChemicalHandler handler = itemStack.getCapability(Capabilities.CHEMICAL.item());
        helper.assertTrue(handler != null, "chemical handler");
        assertChemical(helper, handler.insertChemical(hydrogen(1000), Action.EXECUTE), hydrogen(1000), "stacks accept nothing");
        helper.assertTrue(!itemStack.has(RegistryEntries.COMPONENT_STORE_ID), "no store");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryKeepsContentsWhenBroken(GameTestHelper helper) {
        battery(helper, POS, false);
        handler(helper, POS, Direction.UP).insertChemical(hydrogen(1234), Action.EXECUTE);
        FakePlayer player = player(helper);
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        List<ItemStack> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(2)).stream()
                .map(ItemEntity::getItem)
                .toList();
        helper.assertValueEqual(drops.size(), 1, "dropped items");
        ItemStack drop = drops.getFirst();
        helper.assertTrue(drop.is(block(false).asItem()), "dropped the battery");
        IChemicalHandler handler = drop.getCapability(Capabilities.CHEMICAL.item());
        assertChemical(helper, handler.getChemicalInTank(0), hydrogen(1234), "contents of the dropped battery");
        ContentSummary summary = drop.get(RegistryEntries.COMPONENT_CONTENT_SUMMARY);
        helper.assertTrue(summary != null && summary.used() == 1234, "content summary");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalBatteryCombination(GameTestHelper helper) {
        ItemStack inputA = new ItemStack(block(false));
        inputA.getCapability(Capabilities.CHEMICAL.item()).insertChemical(hydrogen(1000), Action.EXECUTE);
        ItemStack inputB = new ItemStack(block(false));
        inputB.getCapability(Capabilities.CHEMICAL.item()).insertChemical(oxygen(300), Action.EXECUTE);

        List<ItemStack> items = new ArrayList<>(List.of(inputA, inputB));
        while (items.size() < 9) {
            items.add(ItemStack.EMPTY);
        }
        CraftingInput input = CraftingInput.of(3, 3, items);
        ItemStack output = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(output.is(block(false).asItem()), "chemical battery");
        helper.assertValueEqual(output.get(RegistryEntries.COMPONENT_CAPACITY), 2 * GeneralConfig.chemicalBatteryCapacity, "summed capacity");
        output.onCraftedBySystem(helper.getLevel());
        IIngredientStore<ChemicalStack, Integer> store = StoreManager.getInstance().get(output.get(RegistryEntries.COMPONENT_STORE_ID), MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK);
        helper.assertValueEqual(amount(store, hydrogen(1)), 1000L, "merged hydrogen");
        helper.assertValueEqual(amount(store, oxygen(1)), 300L, "merged oxygen");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalTestBatteryCommand(GameTestHelper helper) {
        ItemStack battery = giveTestBattery(helper, " 3", 3);
        helper.assertValueEqual(battery.get(RegistryEntries.COMPONENT_CAPACITY), (long) GeneralConfig.chemicalBatteryCapacity, "capacity");
        IIngredientStore<ChemicalStack, Integer> store = store(battery);
        helper.assertValueEqual(store.getTypeCount(), 3, "types");
        for (ChemicalStack prototype : MekanismBatteryTypes.CHEMICAL.getKnownPrototypes(helper.getLevel()).subList(0, 3)) {
            helper.assertValueEqual(amount(store, prototype), 1000L, "amount of " + prototype);
        }
        IChemicalHandler handler = battery.getCapability(Capabilities.CHEMICAL.item());
        helper.assertValueEqual(handler.getChemicalTanks(), 4, "tanks of the item");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testChemicalTestBatteryCommandAllChemicals(GameTestHelper helper) {
        List<ChemicalStack> prototypes = MekanismBatteryTypes.CHEMICAL.getKnownPrototypes(helper.getLevel());
        helper.assertTrue(prototypes.size() > 10, "chemicals of Mekanism");
        helper.assertTrue(prototypes.stream().noneMatch(ChemicalStack::isEmpty), "no empty chemical");
        ItemStack battery = giveTestBattery(helper, "", prototypes.size());
        helper.assertValueEqual(battery.get(RegistryEntries.COMPONENT_CAPACITY),
                Math.max((long) GeneralConfig.chemicalBatteryCapacity, prototypes.size() * 1000L), "capacity");
        IIngredientStore<ChemicalStack, Integer> store = store(battery);
        helper.assertValueEqual(store.getTypeCount(), prototypes.size(), "types");
        helper.assertValueEqual(amount(store, hydrogen(1)), 1000L, "hydrogen");
        helper.succeed();
    }

}
