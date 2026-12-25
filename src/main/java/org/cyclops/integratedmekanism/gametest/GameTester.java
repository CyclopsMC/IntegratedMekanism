package org.cyclops.integratedmekanism.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Rotation;
import org.cyclops.integrateddynamics.core.test.IntegrationTest;
import org.cyclops.integrateddynamics.gametest.integration.IntegrationMethodGameTestInstance;
import org.cyclops.integratedmekanism.Reference;
import org.cyclops.integratedmekanism.gametest.integration.TestChemicalStackOperators;
import org.cyclops.integratedmekanism.gametest.integration.TestIngredientsOperators;
import org.cyclops.integratedmekanism.gametest.integration.TestItemStackOperators;

import java.lang.reflect.Method;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Registers the integration test methods as game tests.
 * @author rubensworks
 */
public class GameTester {

    public static void registerIntegrationTests(BiConsumer<Identifier, GameTestInstance> registrar, Registry<TestEnvironmentDefinition<?>> testEnvironmentRegistry) {
        Holder.Reference<TestEnvironmentDefinition<?>> environment = testEnvironmentRegistry.getOrThrow(ResourceKey.create(
                Registries.TEST_ENVIRONMENT,
                Identifier.parse("default")
        ));
        for (Class<?> clazz : List.of(
                TestChemicalStackOperators.class,
                TestIngredientsOperators.class,
                TestItemStackOperators.class
        )) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (method.isAnnotationPresent(IntegrationTest.class)) {
                    IntegrationMethodGameTestInstance testInstance = new IntegrationMethodGameTestInstance(
                            new TestData<>(environment, Identifier.fromNamespaceAndPath(Reference.MOD_ID, "test"), 1, 1, true, Rotation.NONE),
                            Reference.MOD_ID,
                            clazz.getName(),
                            method.getName());
                    registrar.accept(testInstance.getId(), testInstance);
                }
            }
        }
    }

}
