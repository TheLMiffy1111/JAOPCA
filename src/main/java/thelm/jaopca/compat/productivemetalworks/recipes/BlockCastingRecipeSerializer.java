package thelm.jaopca.compat.productivemetalworks.recipes;

import java.util.Objects;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonElement;

import cy.jdkdigital.productivemetalworks.recipe.BlockCastingRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import thelm.jaopca.api.recipes.IRecipeSerializer;
import thelm.jaopca.utils.MiscHelper;

public class BlockCastingRecipeSerializer implements IRecipeSerializer {

	private static final Logger LOGGER = LogManager.getLogger();

	public final Identifier key;
	public final Object cast;
	public final Object input;
	public final int inputAmount;
	public final Object output;
	public final int outputCount;
	public final boolean consumeCast;

	public BlockCastingRecipeSerializer(Identifier key, Object cast, Object input, int inputAmount, Object output, int outputCount, boolean consumeCast) {
		this.key = Objects.requireNonNull(key);
		this.cast = cast;
		this.input = input;
		this.inputAmount = inputAmount;
		this.output = output;
		this.outputCount = outputCount;
		this.consumeCast = consumeCast;
	}

	@Override
	public JsonElement get() {
		SizedFluidIngredient fluidIng = MiscHelper.INSTANCE.getSizedFluidIngredient(input, inputAmount);
		if(fluidIng == null) {
			throw new IllegalArgumentException("Empty ingredient in recipe "+key+": "+input);
		}
		Ingredient ing = MiscHelper.INSTANCE.getIngredient(cast);
		ItemStackTemplate out = MiscHelper.INSTANCE.getItemStackTemplate(output, outputCount);
		if(out == null) {
			throw new IllegalArgumentException("Empty output in recipe "+key+": "+output);
		}
		BlockCastingRecipe recipe = new BlockCastingRecipe(Optional.ofNullable(ing), fluidIng, out, consumeCast);
		return MiscHelper.INSTANCE.serializeRecipe(recipe);
	}
}
