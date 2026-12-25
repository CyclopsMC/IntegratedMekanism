package org.cyclops.integratedmekanism.gametest;

import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.CommandSourceStack;
import org.cyclops.integratedmekanism.core.CapabilityHelpers;
import mekanism.api.chemical.ChemicalIds;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import mekanism.api.RelativeSide;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.ChemicalResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tile.TileEntityChemicalTank;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import org.cyclops.cyclopscore.gametest.GameTest;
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
public class GameTestsChemicalBattery {

    public static final String TEMPLATE_EMPTY = Reference.MOD_ID + ":empty10";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private static Block block(boolean creative) {
        return BuiltInRegistries.BLOCK.getValue(BlockIngredientBatteryConfig.getId(IntegratedMekanism._instance, MekanismBatteryTypes.CHEMICAL, creative));
    }

    private static ChemicalStack hydrogen(long amount) {
        return new ChemicalStack(ChemicalHelpers.getChemical(ChemicalIds.HYDROGEN), ChemicalHelpers.castAmount(amount));
    }

    private static ChemicalStack oxygen(long amount) {
        return new ChemicalStack(ChemicalHelpers.getChemical(ChemicalIds.OXYGEN), ChemicalHelpers.castAmount(amount));
    }

    private static BlockEntityIngredientBattery battery(GameTestHelper helper, BlockPos pos, boolean creative) {
        helper.setBlock(pos, block(creative));
        return helper.getBlockEntity(pos, BlockEntityIngredientBattery.class);
    }

    private static ResourceHandler<ChemicalResource> handler(GameTestHelper helper, BlockPos pos, Direction side) {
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
            CommandSourceStack source = player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.forLevel(PermissionLevel.byId(2))).withSuppressedOutput();
            int result = helper.getLevel().getServer().getCommands().parseBox().parse("integratedstorage testbattery integratedmekanism:chemical" + arguments, ParseContext.of(source)).unpack()
                    .executeAll(source, (context, success, r) -> {});
            helper.assertValueEqual(result, expectedResult, "command result");
        } catch (CommandSyntaxException e) {
            throw new GameTestAssertException(Component.literal("Command failed: " + e.getMessage()), (int) helper.getTick());
        }
        List<ItemStack> items = player.getInventory().getNonEquipmentItems().stream()
                .filter(itemStack -> !itemStack.isEmpty())
                .toList();
        helper.assertValueEqual(items.size(), 1, "given items");
        helper.assertTrue(items.getFirst().is(block(false).asItem()), "chemical battery");
        return items.getFirst();
    }

    private static IIngredientStore<ChemicalStack, Integer> store(ItemStack itemStack) {
        return StoreManager.getInstance().get(itemStack.get(RegistryEntries.COMPONENT_STORE_ID), MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK);
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryHandlerOnAllSides(GameTestHelper helper) {
        battery(helper, POS, false);
        helper.assertTrue(handler(helper, POS, null) != null, "null side");
        for (Direction side : Direction.values()) {
            helper.assertTrue(handler(helper, POS, side) != null, "side " + side);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryHandlerInsertExtract(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, false);
        ResourceHandler<ChemicalResource> handler = handler(helper, POS, Direction.UP);
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, hydrogen(1000), false).isEmpty(), "inserted hydrogen");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, oxygen(500), true).isEmpty(), "simulated oxygen");
        helper.assertValueEqual(handler.size(), 2, "tanks after simulation");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, oxygen(500), false).isEmpty(), "inserted oxygen");
        helper.assertValueEqual(handler.size(), 3, "tanks");
        assertChemical(helper, ChemicalHelpers.getStack(handler, 0), hydrogen(1000), "hydrogen tank");
        assertChemical(helper, ChemicalHelpers.getStack(handler, 1), oxygen(500), "oxygen tank");
        helper.assertTrue(handler.getResource(2).isEmpty(), "insert tank is empty");
        long free = GeneralConfig.chemicalBatteryCapacity - 1500;
        helper.assertValueEqual(handler.getCapacityAsLong(0, ChemicalResource.EMPTY), 1000 + free, "hydrogen tank capacity");
        helper.assertValueEqual(handler.getCapacityAsLong(2, ChemicalResource.EMPTY), free, "insert tank capacity");
        helper.assertValueEqual(amount(store(battery), hydrogen(1)), 1000L, "stored hydrogen");

        assertChemical(helper, GameTestHelpersMekanism.extractChemical(handler, hydrogen(400), false), hydrogen(400), "extracted hydrogen");
        assertChemical(helper, GameTestHelpersMekanism.extractChemical(handler, 10000, false), hydrogen(600), "extracted the first tank");
        assertChemical(helper, ChemicalHelpers.getStack(handler, 0), oxygen(500), "oxygen moved into the freed tank");
        assertChemical(helper, GameTestHelpersMekanism.extractChemical(handler, oxygen(500), true), oxygen(500), "simulated extraction");
        assertChemical(helper, GameTestHelpersMekanism.extractChemical(handler, oxygen(500), false), oxygen(500), "extracted oxygen");
        helper.assertValueEqual(handler.size(), 1, "tanks after extracting");
        helper.succeed();
    }

    // Any tank inserts into the whole battery, so the default insert would over-report by trying each tank
    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryHandlerSimulatesOnce(GameTestHelper helper) {
        battery(helper, POS, false);
        ResourceHandler<ChemicalResource> handler = handler(helper, POS, Direction.UP);
        long capacity = GeneralConfig.chemicalBatteryCapacity;
        GameTestHelpersMekanism.insertChemical(handler, hydrogen(capacity - 1000), false);
        GameTestHelpersMekanism.insertChemical(handler, oxygen(500), false);
        assertChemical(helper, GameTestHelpersMekanism.insertChemical(handler, oxygen(2000), true), oxygen(1500), "simulated remainder");
        assertChemical(helper, GameTestHelpersMekanism.insertChemical(handler, oxygen(2000), false), oxygen(1500), "remainder");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, hydrogen(1), false).equals(hydrogen(1)), "full");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryHandlerTankAccess(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, false);
        ResourceHandler<ChemicalResource> handler = handler(helper, POS, Direction.UP);
        helper.assertTrue(handler.isValid(0, ChemicalResource.of(hydrogen(1))), "hydrogen is valid");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, 0, ChemicalStack.EMPTY, false).isEmpty(), "empty insert");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, 0, hydrogen(300), false).isEmpty(), "inserted into the insert tank");
        assertChemical(helper, GameTestHelpersMekanism.insertChemical(handler, 0, oxygen(200), false), oxygen(200), "inserted another type into a type tank");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, 1, oxygen(200), false).isEmpty(), "inserted into the insert tank after a type tank");
        helper.assertTrue(GameTestHelpersMekanism.extractChemical(handler, 0, 0, false).isEmpty(), "zero extraction");
        assertChemical(helper, GameTestHelpersMekanism.extractChemical(handler, 1, 1000, false), oxygen(200), "extracted from the second tank");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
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

    @GameTest(template = TEMPLATE_EMPTY)
    public void testCreativeChemicalBattery(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, true);
        @SuppressWarnings("unchecked")
        CreativeIngredientStore<ChemicalStack, Integer> store = (CreativeIngredientStore<ChemicalStack, Integer>) battery.getStore();
        store.add(hydrogen(1));
        ResourceHandler<ChemicalResource> handler = handler(helper, POS, Direction.UP);
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, hydrogen(5000), false).isEmpty(), "provided type is voided");
        assertChemical(helper, GameTestHelpersMekanism.insertChemical(handler, oxygen(5000), false), oxygen(5000), "other type is refused");
        for (int i = 0; i < 3; i++) {
            assertChemical(helper, GameTestHelpersMekanism.extractChemical(handler, hydrogen(100000), false), hydrogen(100000), "extracted from creative");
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

    @GameTest(template = TEMPLATE_EMPTY)
    public void testCreativeChemicalBatteryReadAmountTotal(GameTestHelper helper) {
        creativeBattery(helper, POS.west(), hydrogen(1), oxygen(1));
        // Each creative type holds the maximum int chemical amount
        testReadAspect(POS, helper, PartTypesMekanism.CHEMICAL_READER, MekanismAspects.Read.Chemical.LONG_AMOUNTTOTAL, ValueTypeLong.ValueLong.of(2L * Integer.MAX_VALUE));
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testCreativeChemicalBatteryReadCapacityTotal(GameTestHelper helper) {
        creativeBattery(helper, POS.west(), hydrogen(1));
        testReadAspect(POS, helper, PartTypesMekanism.CHEMICAL_READER, MekanismAspects.Read.Chemical.LONG_CAPACITYTOTAL, ValueTypeLong.ValueLong.of(Long.MAX_VALUE));
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testCreativeChemicalBatteryWrappedMaxQuantity(GameTestHelper helper) {
        creativeBattery(helper, POS, hydrogen(1));
        IIngredientComponentStorage<ChemicalStack, Integer> storage = new IngredientComponentStorageWrapperHandlerChemicalStack<>(
                MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK, Capabilities.CHEMICAL.block())
                .wrapComponentStorage(handler(helper, POS, Direction.UP));
        helper.assertValueEqual(storage.getMaxQuantity(), Long.MAX_VALUE, "max quantity");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 200)
    public void testChemicalBatteryFilledByMekanismTank(GameTestHelper helper) {
        BlockEntityIngredientBattery battery = battery(helper, POS, false);
        BlockPos posTank = POS.above();
        helper.setBlock(posTank, MekanismBlocks.BASIC_CHEMICAL_TANK.get());
        TileEntityChemicalTank tank = helper.getBlockEntity(posTank, TileEntityChemicalTank.class);
        ConfigInfo config = tank.getConfig().getConfig(TransmissionType.CHEMICAL);
        for (RelativeSide side : RelativeSide.values()) {
            config.setDataType(DataType.OUTPUT, side);
        }
        config.setEjecting(true);
        GameTestHelpersMekanism.setStack(tank.getChemicalTank(), hydrogen(3000));
        helper.succeedWhen(() -> {
            helper.assertValueEqual(amount(store(battery), hydrogen(1)), 3000L, "hydrogen in the battery");
            helper.assertTrue(tank.getChemicalTank().isEmpty(), "tank is empty");
        });
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryItemHandler(GameTestHelper helper) {
        ItemStack itemStack = new ItemStack(block(false));
        ResourceHandler<ChemicalResource> handler = CapabilityHelpers.getChemicalHandler(itemStack).orElse(null);
        helper.assertTrue(handler != null, "chemical handler");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, hydrogen(1000), true).isEmpty(), "simulated");
        helper.assertTrue(!itemStack.has(RegistryEntries.COMPONENT_STORE_ID), "no store after simulating");
        helper.assertTrue(GameTestHelpersMekanism.insertChemical(handler, hydrogen(1000), false).isEmpty(), "inserted");
        helper.assertTrue(itemStack.has(RegistryEntries.COMPONENT_STORE_ID), "store after inserting");
        assertChemical(helper, GameTestHelpersMekanism.extractChemical(handler, 300, false), hydrogen(300), "extracted");
        helper.assertValueEqual(handler.getCapacityAsLong(0, ChemicalResource.EMPTY), GeneralConfig.chemicalBatteryCapacity, "capacity");

        // The contents stay with the battery when it is placed
        BlockPos absolutePos = helper.absolutePos(POS);
        ((BlockItem) itemStack.getItem()).place(new BlockPlaceContext(helper.getLevel(), player(helper), InteractionHand.MAIN_HAND, itemStack.copy(),
                new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false)));
        assertChemical(helper, ChemicalHelpers.getStack(handler(helper, POS, Direction.UP), 0), hydrogen(700), "placed contents");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryStacksAcceptNothing(GameTestHelper helper) {
        ItemStack itemStack = new ItemStack(block(false), 2);
        ResourceHandler<ChemicalResource> handler = CapabilityHelpers.getChemicalHandler(itemStack).orElse(null);
        helper.assertTrue(handler != null, "chemical handler");
        assertChemical(helper, GameTestHelpersMekanism.insertChemical(handler, hydrogen(1000), false), hydrogen(1000), "stacks accept nothing");
        helper.assertTrue(!itemStack.has(RegistryEntries.COMPONENT_STORE_ID), "no store");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryKeepsContentsWhenBroken(GameTestHelper helper) {
        battery(helper, POS, false);
        GameTestHelpersMekanism.insertChemical(handler(helper, POS, Direction.UP), hydrogen(1234), false);
        FakePlayer player = player(helper);
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        List<ItemStack> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(2)).stream()
                .map(ItemEntity::getItem)
                .toList();
        helper.assertValueEqual(drops.size(), 1, "dropped items");
        ItemStack drop = drops.getFirst();
        helper.assertTrue(drop.is(block(false).asItem()), "dropped the battery");
        ResourceHandler<ChemicalResource> handler = CapabilityHelpers.getChemicalHandler(drop).orElse(null);
        assertChemical(helper, ChemicalHelpers.getStack(handler, 0), hydrogen(1234), "contents of the dropped battery");
        ContentSummary summary = drop.get(RegistryEntries.COMPONENT_CONTENT_SUMMARY);
        helper.assertTrue(summary != null && summary.used() == 1234, "content summary");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalBatteryCombination(GameTestHelper helper) {
        ItemStack inputA = new ItemStack(block(false));
        GameTestHelpersMekanism.insertChemical(CapabilityHelpers.getChemicalHandler(inputA).orElse(null), hydrogen(1000), false);
        ItemStack inputB = new ItemStack(block(false));
        GameTestHelpersMekanism.insertChemical(CapabilityHelpers.getChemicalHandler(inputB).orElse(null), oxygen(300), false);

        List<ItemStack> items = new ArrayList<>(List.of(inputA, inputB));
        while (items.size() < 9) {
            items.add(ItemStack.EMPTY);
        }
        CraftingInput input = CraftingInput.of(3, 3, items);
        ItemStack output = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(output.is(block(false).asItem()), "chemical battery");
        helper.assertValueEqual(output.get(RegistryEntries.COMPONENT_CAPACITY), 2 * GeneralConfig.chemicalBatteryCapacity, "summed capacity");
        output.onCraftedBySystem(helper.getLevel());
        IIngredientStore<ChemicalStack, Integer> store = StoreManager.getInstance().get(output.get(RegistryEntries.COMPONENT_STORE_ID), MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK);
        helper.assertValueEqual(amount(store, hydrogen(1)), 1000L, "merged hydrogen");
        helper.assertValueEqual(amount(store, oxygen(1)), 300L, "merged oxygen");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testChemicalTestBatteryCommand(GameTestHelper helper) {
        ItemStack battery = giveTestBattery(helper, " 3", 3);
        helper.assertValueEqual(battery.get(RegistryEntries.COMPONENT_CAPACITY), (long) GeneralConfig.chemicalBatteryCapacity, "capacity");
        IIngredientStore<ChemicalStack, Integer> store = store(battery);
        helper.assertValueEqual(store.getTypeCount(), 3, "types");
        for (ChemicalStack prototype : MekanismBatteryTypes.CHEMICAL.getKnownPrototypes(helper.getLevel()).subList(0, 3)) {
            helper.assertValueEqual(amount(store, prototype), 1000L, "amount of " + prototype);
        }
        ResourceHandler<ChemicalResource> handler = CapabilityHelpers.getChemicalHandler(battery).orElse(null);
        helper.assertValueEqual(handler.size(), 4, "tanks of the item");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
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
