package thelm.jaopca.compat.productivemetalworks;

import net.minecraft.resources.ResourceLocation;
import thelm.jaopca.compat.productivemetalworks.recipes.BlockCastingRecipeSerializer;
import thelm.jaopca.compat.productivemetalworks.recipes.ItemCastingRecipeSerializer;
import thelm.jaopca.compat.productivemetalworks.recipes.ItemMeltingRecipeSerializer;
import thelm.jaopca.utils.ApiImpl;

public class ProductiveMetalworksHelper {

	public static final ProductiveMetalworksHelper INSTANCE = new ProductiveMetalworksHelper();

	private ProductiveMetalworksHelper() {}

	public boolean registerItemMeltingRecipe(ResourceLocation key, Object input, Object[] output, int minTemperature, int maxTemperature) {
		return ApiImpl.INSTANCE.registerRecipe(key, new ItemMeltingRecipeSerializer(key, input, output, minTemperature, maxTemperature));
	}

	public boolean registerItemMeltingRecipe(ResourceLocation key, Object input, Object[] output, int minTemperature) {
		return ApiImpl.INSTANCE.registerRecipe(key, new ItemMeltingRecipeSerializer(key, input, output, minTemperature));
	}

	public boolean registerItemCastingRecipe(ResourceLocation key, Object cast, Object input, int inputAmount, Object output, int outputCount, boolean consumeCast) {
		return ApiImpl.INSTANCE.registerRecipe(key, new ItemCastingRecipeSerializer(key, cast, input, inputAmount, output, outputCount, consumeCast));
	}

	public boolean registerBlockCastingRecipe(ResourceLocation key, Object cast, Object input, int inputAmount, Object output, int outputCount, boolean consumeCast) {
		return ApiImpl.INSTANCE.registerRecipe(key, new BlockCastingRecipeSerializer(key, cast, input, inputAmount, output, outputCount, consumeCast));
	}
}
