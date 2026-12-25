package org.cyclops.integratedmekanism.logicprogrammer;

import net.minecraft.resources.Identifier;
import org.cyclops.integrateddynamics.api.logicprogrammer.ILogicProgrammerElementType;
import org.cyclops.integrateddynamics.api.logicprogrammer.IValueTypeLogicProgrammerElement;
import org.cyclops.integratedmekanism.Reference;

import java.util.List;

/**
 * Value type element type for chemical recipes.
 * @author rubensworks
 */
public class ValueTypeRecipeChemicalLPElementType implements ILogicProgrammerElementType<IValueTypeLogicProgrammerElement> {

    @Override
    public IValueTypeLogicProgrammerElement getByName(Identifier name) {
        return new ValueTypeRecipeChemicalLPElement();
    }

    @Override
    public Identifier getName(IValueTypeLogicProgrammerElement element) {
        return getUniqueName();
    }

    @Override
    public Identifier getUniqueName() {
        return Identifier.fromNamespaceAndPath(Reference.MOD_ID, "valuetype_recipe_chemical");
    }

    @Override
    public List<IValueTypeLogicProgrammerElement> createElements() {
        return List.of(new ValueTypeRecipeChemicalLPElement());
    }

}
