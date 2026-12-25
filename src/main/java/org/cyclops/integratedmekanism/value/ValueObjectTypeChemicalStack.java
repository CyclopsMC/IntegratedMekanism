package org.cyclops.integratedmekanism.value;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.ChemicalResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.cyclops.integrateddynamics.api.evaluate.variable.IValueTypeNamed;
import org.cyclops.integrateddynamics.api.evaluate.variable.IValueTypeNullable;
import org.cyclops.integrateddynamics.api.evaluate.variable.IValueTypeUniquelyNamed;
import org.cyclops.integrateddynamics.core.evaluate.variable.ValueBase;
import org.cyclops.integrateddynamics.core.evaluate.variable.ValueObjectTypeBase;
import org.cyclops.integrateddynamics.core.logicprogrammer.ValueTypeItemStackLPElement;
import org.cyclops.integrateddynamics.core.logicprogrammer.ValueTypeLPElementBase;
import org.cyclops.integratedmekanism.Reference;
import org.cyclops.integratedmekanism.core.CapabilityHelpers;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;

import java.util.Objects;

/**
 * Value type with values that are fluidstacks.
 * @author rubensworks
 */
public class ValueObjectTypeChemicalStack extends ValueObjectTypeBase<ValueObjectTypeChemicalStack.ValueChemicalStack> implements
        IValueTypeNamed<ValueObjectTypeChemicalStack.ValueChemicalStack>,
        IValueTypeUniquelyNamed<ValueObjectTypeChemicalStack.ValueChemicalStack>,
        IValueTypeNullable<ValueObjectTypeChemicalStack.ValueChemicalStack> {

    public ValueObjectTypeChemicalStack() {
        super("chemicalstack", ValueObjectTypeChemicalStack.ValueChemicalStack.class);
    }

    @Override
    protected String getModId() {
        return Reference.MOD_ID;
    }

    @Override
    public ValueChemicalStack getDefault() {
        return ValueChemicalStack.of(ChemicalStack.EMPTY);
    }

    @Override
    public MutableComponent toCompactString(ValueChemicalStack value) {
        ChemicalStack chemicalStack = value.getRawValue();
        return !chemicalStack.isEmpty() ? ChemicalHelpers.getDisplayName(chemicalStack).append(String.format(" (%s mB)", chemicalStack.amount())) : Component.literal("");
    }

    @Override
    public void serialize(ValueOutput valueOutput, ValueChemicalStack value) {
        valueOutput.store("v", ChemicalStack.OPTIONAL_CODEC, value.getRawValue());
    }

    @Override
    public ValueChemicalStack deserialize(ValueInput valueInput) {
        return ValueChemicalStack.of(valueInput.read("v", ChemicalStack.OPTIONAL_CODEC).orElse(ChemicalStack.EMPTY));
    }

    @Override
    public String getName(ValueChemicalStack a) {
        return toCompactString(a).getString();
    }

    @Override
    public boolean isNull(ValueChemicalStack a) {
        return a.getRawValue().isEmpty();
    }

    @Override
    public ValueTypeLPElementBase createLogicProgrammerElement() {
        return new ValueTypeItemStackLPElement<>(this, new ValueTypeItemStackLPElement.IItemStackToValue<ValueObjectTypeChemicalStack.ValueChemicalStack>() {
            @Override
            public boolean isNullable() {
                return true;
            }

            @Override
            public Component validate(ItemStack itemStack) {
                return itemStack.isEmpty() ||
                        CapabilityHelpers.getChemicalHandler(itemStack).isPresent() ?
                        null :
                        Component.translatable("valuetype.integratedmekanism.error.chemical.no_chemical");
            }

            @Override
            public ValueObjectTypeChemicalStack.ValueChemicalStack getValue(ItemStack itemStack) {
                return ValueObjectTypeChemicalStack.ValueChemicalStack.of(CapabilityHelpers.getChemicalHandler(itemStack)
                        .filter(handler -> handler.size() > 0)
                        .map(handler -> ChemicalHelpers.getStack(handler, 0))
                        .orElse(ChemicalStack.EMPTY));
            }

            @Override
            public ItemStack getValueAsItemStack(ValueChemicalStack value) {
                return valueToItemStack(value.getRawValue());
            }
        });
    }

    public static ItemStack valueToItemStack(ChemicalStack chemicalStack) {
        ItemStack itemStack = new ItemStack(MekanismBlocks.BASIC_CHEMICAL_TANK);
        ResourceHandler<ChemicalResource> handler = ItemAccess.forStack(itemStack).getCapability(Capabilities.CHEMICAL.item());
        if (handler != null && !chemicalStack.isEmpty()) {
            try (Transaction transaction = Transaction.openRoot()) {
                handler.insert(ChemicalResource.of(chemicalStack), chemicalStack.amount(), transaction);
                transaction.commit();
            }
        }
        return itemStack;
    }

    @Override
    public String getUniqueName(ValueChemicalStack value) {
        ChemicalStack chemicalStack = value.getRawValue();
        return !chemicalStack.isEmpty() ?
                String.format("%s %s", ChemicalHelpers.getId(chemicalStack), chemicalStack.amount()) : "";
    }

    public static class ValueChemicalStack extends ValueBase {

        private final ChemicalStack chemicalStack;

        private ValueChemicalStack(ChemicalStack itemStack) {
            super(MekanismValueTypes.OBJECT_CHEMICALSTACK);
            this.chemicalStack = Objects.requireNonNull(itemStack, "Attempted to create a ValueChemicalStack for a null ChemicalStack.");
        }

        public static ValueChemicalStack of(ChemicalStack itemStack) {
            return new ValueChemicalStack(itemStack);
        }

        public ChemicalStack getRawValue() {
            return chemicalStack;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ValueChemicalStack && this.getRawValue().equals(((ValueChemicalStack) o).getRawValue());
        }

        @Override
        public int hashCode() {
            return chemicalStack.hashCode();
        }

        @Override
        public String toString() {
            return "ValueChemicalStack{" +
                    "chemicalStack=" + chemicalStack +
                    '}';
        }
    }

}
