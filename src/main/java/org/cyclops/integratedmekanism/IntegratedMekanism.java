package org.cyclops.integratedmekanism;

import org.cyclops.integrateddynamics.gametest.integration.GameTester;
import org.cyclops.integratedmekanism.gametest.integration.TestChemicalStackOperators;
import org.cyclops.integratedmekanism.gametest.integration.TestIngredientsOperators;
import org.cyclops.integratedmekanism.gametest.integration.TestItemStackOperators;
import com.google.common.collect.Lists;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.cyclops.cyclopscore.gametest.GameTestLoaderHelpers;
import org.cyclops.integratedmekanism.gametest.*;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.apache.logging.log4j.Level;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.cyclopscore.config.ConfigHandlerCommon;
import org.cyclops.cyclopscore.infobook.IInfoBookRegistry;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.cyclopscore.modcompat.ModCompatLoader;
import org.cyclops.cyclopscore.proxy.IClientProxy;
import org.cyclops.cyclopscore.proxy.ICommonProxy;
import org.cyclops.integrateddynamics.IntegratedDynamics;
import org.cyclops.integrateddynamics.command.CommandTest;
import org.cyclops.integrateddynamics.core.event.IntegratedDynamicsSetupEvent;
import org.cyclops.integrateddynamics.core.ingredient.IngredientComponentHandlers;
import org.cyclops.integrateddynamics.core.part.PartTypes;
import org.cyclops.integrateddynamics.core.part.aspect.AspectRegistry;
import org.cyclops.integrateddynamics.infobook.OnTheDynamicsOfIntegrationBook;
import org.cyclops.integratedmekanism.capability.recipehandler.MekanismCapabilityLoader;
import org.cyclops.integratedmekanism.client.render.value.ValueTypeWorldRenderersMekanism;
import org.cyclops.integratedmekanism.gametest.integration.TestEntityOperators;
import org.cyclops.integratedmekanism.ingredient.IngredientComponentCapabilitiesMekanism;
import org.cyclops.integratedmekanism.ingredient.IngredientComponentHandlerChemical;
import org.cyclops.integratedmekanism.ingredient.MekanismIngredientComponents;
import org.cyclops.integratedmekanism.logicprogrammer.MekanismLogicProgrammerElementTypes;
import org.cyclops.integratedmekanism.logicprogrammer.MekanismLogicProgrammerIngredientConverters;
import org.cyclops.integratedmekanism.modcompat.integratedrest.ModCompatIntegratedRest;
import org.cyclops.integratedmekanism.modcompat.integratedscripting.ModCompatIntegratedScripting;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.ModCompatIntegratedStorage;
import org.cyclops.integratedmekanism.modcompat.integratedterminals.ModCompatIntegratedTerminals;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.ModCompatIntegratedTunnels;
import org.cyclops.integratedmekanism.network.NetworkCapabilityConstructorsMekanism;
import org.cyclops.integratedmekanism.operator.MekanismOperators;
import org.cyclops.integratedmekanism.part.PartTypesMekanism;
import org.cyclops.integratedmekanism.part.aspect.MekanismAspects;
import org.cyclops.integratedmekanism.part.aspect.listproxy.MekanismValueTypeListProxyFactories;
import org.cyclops.integratedmekanism.proxy.ClientProxy;
import org.cyclops.integratedmekanism.proxy.CommonProxy;
import org.cyclops.integratedmekanism.gametest.integration.TestChemicalStackOperators;
import org.cyclops.integratedmekanism.gametest.integration.TestIngredientsOperators;
import org.cyclops.integratedmekanism.gametest.integration.TestItemStackOperators;
import org.cyclops.integratedmekanism.value.MekanismValueTypes;

import java.lang.reflect.Field;
import java.util.List;

/**
 * The main mod class of this mod.
 * @author rubensworks (aka kroeserr)
 *
 */
@Mod(Reference.MOD_ID)
public class IntegratedMekanism extends ModBaseNeoForge<IntegratedMekanism> {

    public static IntegratedMekanism _instance;

    public IntegratedMekanism(IEventBus modEventBus) {
        super(Reference.MOD_ID, (instance) -> _instance = instance, modEventBus);

        modEventBus.addListener(EventPriority.LOW, this::onRegistriesLoad);
        modEventBus.addListener(EventPriority.LOW, this::afterCapabilitiesLoaded);
        modEventBus.addListener(this::onSetup);
        modEventBus.addListener(this::onRegistriesCreate);
        modEventBus.addListener(Capabilities::registerPartCapabilities);
        modEventBus.addListener(this::registerIntegrationGameTests);
    }

    public void onRegistriesCreate(NewRegistryEvent event) {
        IngredientComponentCapabilitiesMekanism.load();
        PartTypesMekanism.load();
        MekanismCapabilityLoader.load();
    }

    @Override
    protected void loadModCompats(ModCompatLoader modCompatLoader) {
        super.loadModCompats(modCompatLoader);

        // Mod compats
        modCompatLoader.addModCompat(new ModCompatIntegratedTunnels());
        modCompatLoader.addModCompat(new ModCompatIntegratedTerminals());
        modCompatLoader.addModCompat(new ModCompatIntegratedScripting());
        modCompatLoader.addModCompat(new ModCompatIntegratedRest());
        modCompatLoader.addModCompat(new ModCompatIntegratedStorage());
    }

    protected void onRegistriesLoad(RegisterEvent event) {
        event.register(IngredientComponent.REGISTRY.key(), MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK.getName(), () -> MekanismIngredientComponents.INGREDIENT_CHEMICALSTACK);
        IngredientComponentHandlers.REGISTRY.register(new IngredientComponentHandlerChemical());
    }

    protected void afterCapabilitiesLoaded(InterModEnqueueEvent event) {
        MekanismIngredientComponents.registerStorageWrapperHandlers();
    }

    protected void onSetup(IntegratedDynamicsSetupEvent event) {
        MekanismValueTypeListProxyFactories.load();
        MekanismValueTypes.load();
        MekanismOperators.load();
        MekanismLogicProgrammerElementTypes.load();

        // Inject aspects into ID parts
        AspectRegistry.getInstance().register(PartTypes.WORLD_READER, Lists.newArrayList(
                MekanismAspects.Read.World.DOUBLE_RADIATION
        ));
        AspectRegistry.getInstance().register(PartTypes.MACHINE_READER, Lists.newArrayList(
                MekanismAspects.Read.Machine.DOUBLE_FISSIONREACTOR_DAMAGE,
                MekanismAspects.Read.Machine.DOUBLE_FISSIONREACTOR_BURNRATE,
                MekanismAspects.Read.Machine.DOUBLE_FISSIONREACTOR_BURNRATEMAX,
                MekanismAspects.Read.Machine.DOUBLE_FISSIONREACTOR_BURNRATELIMIT,
                MekanismAspects.Read.Machine.LONG_FISSIONREACTOR_HEATERATE,
                MekanismAspects.Read.Machine.DOUBLE_FISSIONREACTOR_ENVIRONMENTLOSS
        ));

        // Add test classes
        CommandTest.CLASSES.addAll(List.of(
                TestChemicalStackOperators.class.getName(),
                TestIngredientsOperators.class.getName(),
                TestItemStackOperators.class.getName(),
                TestEntityOperators.class.getName()
        ));

        if (getModHelpers().getMinecraftHelpers().isClientSide()) {
            ValueTypeWorldRenderersMekanism.load();
            MekanismLogicProgrammerIngredientConverters.load();
        }

        getModEventBus().addListener(new NetworkCapabilityConstructorsMekanism()::onNetworkLoad);

        // Initialize info book
        IntegratedDynamics._instance.getRegistryManager().getRegistry(IInfoBookRegistry.class)
                .registerSection(this,
                        OnTheDynamicsOfIntegrationBook.getInstance(), "info_book.integrateddynamics.manual",
                        "/data/" + Reference.MOD_ID + "/info/mekanism_info.xml");
        IntegratedDynamics._instance.getRegistryManager().getRegistry(IInfoBookRegistry.class)
                .registerSection(this,
                        OnTheDynamicsOfIntegrationBook.getInstance(), "info_book.integrateddynamics.tutorials",
                        "/data/" + Reference.MOD_ID + "/info/mekanism_tutorials.xml");
    }

    @Override
    protected CreativeModeTab.Builder constructDefaultCreativeModeTab(CreativeModeTab.Builder builder) {
        return super.constructDefaultCreativeModeTab(builder)
                .icon(() -> new ItemStack(RegistryEntries.PART_CHEMICAL_READER));
    }

    @Override
    public void onConfigsRegister(ConfigHandlerCommon configHandler) {
        super.onConfigsRegister(configHandler);

        configHandler.addConfigurable(new GeneralConfig());
    }

    @Override
    protected IClientProxy constructClientProxy() {
        return new ClientProxy();
    }

    @Override
    protected ICommonProxy constructCommonProxy() {
        return new CommonProxy();
    }

    @Override
    public Class<?>[] getGameTestClasses() {
        return new Class<?>[] {
                GameTestsAdvancements.class,
                GameTestsAspectsReadChemical.class,
                GameTestsAspectsReadMachineFission.class,
                GameTestsAspectsReadWorld.class,
                GameTestsCapabilitiesTemperature.class,
                GameTestsCapabilitiesWorker.class,
                GameTestsChemicalRecipeHandler.class,
        };
    }

    protected void registerIntegrationGameTests(RegisterGameTestsEvent event) {
        if (GameTestLoaderHelpers.areGameTestsEnabled(getModId())) {
            GameTester.registerIntegrationTests(getModId(), List.of(
                    TestChemicalStackOperators.class,
                    TestIngredientsOperators.class,
                    TestItemStackOperators.class
            ), event::registerTest, getTestEnvironmentRegistry(event));
        }
    }

    /**
     * Register game test classes that depend on an optional mod.
     * @param testClasses The game test classes.
     */
    public void registerCompatGameTests(Class<?>... testClasses) {
        getModEventBus().addListener((RegisterGameTestsEvent event) -> {
            if (GameTestLoaderHelpers.areGameTestsEnabled(getModId())) {
                GameTestLoaderHelpers.registerCommonTests(getModId(), testClasses, event::registerTest, getTestEnvironmentRegistry(event));
            }
        });
    }

    @SuppressWarnings("unchecked")
    protected static Registry<TestEnvironmentDefinition<?>> getTestEnvironmentRegistry(RegisterGameTestsEvent event) {
        try {
            Field field = RegisterGameTestsEvent.class.getDeclaredField("environmentsRegistry");
            field.setAccessible(true);
            return (Registry<TestEnvironmentDefinition<?>>) field.get(event);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Log a new info message for this mod.
     * @param message The message to show.
     */
    public static void clog(String message) {
        clog(Level.INFO, message);
    }

    /**
     * Log a new message of the given level for this mod.
     * @param level The level in which the message must be shown.
     * @param message The message to show.
     */
    public static void clog(Level level, String message) {
        IntegratedMekanism._instance.getLoggerHelper().log(level, message);
    }

}
