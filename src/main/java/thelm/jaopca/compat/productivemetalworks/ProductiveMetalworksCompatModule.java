package thelm.jaopca.compat.productivemetalworks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import thelm.jaopca.api.JAOPCAApi;
import thelm.jaopca.api.config.IDynamicSpecConfig;
import thelm.jaopca.api.helpers.IMiscHelper;
import thelm.jaopca.api.materials.IMaterial;
import thelm.jaopca.api.materials.MaterialType;
import thelm.jaopca.api.modules.IModule;
import thelm.jaopca.api.modules.IModuleData;
import thelm.jaopca.api.modules.JAOPCAModule;
import thelm.jaopca.utils.ApiImpl;
import thelm.jaopca.utils.MiscHelper;

@JAOPCAModule(modDependencies = "productivemetalworks")
public class ProductiveMetalworksCompatModule implements IModule {

	private static final Set<String> MELTING_BLACKLIST = new TreeSet<>(List.of(
			"allthemodium", "aluminium", "aluminum", "amethyst", "brass", "bronze", "charcoal", "coal", "constantan",
			"copper", "diamond", "electrum", "emerald", "enderium", "glowstone", "gold", "invar", "iridium", "iron",
			"lapis", "lead", "lumium", "meat", "netherite", "netherite_scrap", "nickel", "osmium", "platinum", "quartz",
			"redstone", "refined_glowstone", "refined_obsidian", "signalum", "silver", "steel", "tin", "unobtainium",
			"uranium", "vibranium", "zinc"));
	private static final Set<String> BASE_MELTING_BLACKLIST = new TreeSet<>();
	private static final Set<String> CREATE_MELTING_BLACKLIST = new TreeSet<>(List.of(
			"aluminium", "aluminum", "copper", "gold", "iron", "lead", "nickel", "osmium", "platinum", "silver", "tin",
			"uranium", "zinc"));
	private static final Set<String> MATERIAL_BLACKLIST = new TreeSet<>(List.of(
			"amethyst", "copper", "diamond", "emerald", "gold", "iron", "lapis", "meat", "netherite", "quartz"));
	private static final Set<String> STORAGE_BLOCK_BLACKLIST = new TreeSet<>(List.of(
			"amethyst", "copper", "diamond", "emerald", "glowstone", "gold", "iron", "lapis", "meat", "netherite",
			"quartz", "redstone"));
	private static final Set<String> NUGGET_BLACKLIST = new TreeSet<>(List.of(
			"gold", "iron"));
	private static final Set<String> PLATE_BLACKLIST = new TreeSet<>();
	private static final Set<String> GEAR_BLACKLIST = new TreeSet<>();
	private static final Set<String> ROD_BLACKLIST = new TreeSet<>();
	private static Set<String> configMaterialToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configStorageBlockToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configNuggetToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configDustToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configPlateToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configGearToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configRodToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configCreateCrushedToMoltenBlacklist = new TreeSet<>();
	private static Set<String> configToMaterialBlacklist = new TreeSet<>();
	private static Set<String> configToStorageBlockBlacklist = new TreeSet<>();
	private static Set<String> configToNuggetBlacklist = new TreeSet<>();
	private static Set<String> configToPlateBlacklist = new TreeSet<>();
	private static Set<String> configToGearBlacklist = new TreeSet<>();
	private static Set<String> configToRodBlacklist = new TreeSet<>();

	static {
		if(ModList.get().isLoaded("allthemodium")) {
			List<String> materials = List.of("allthemodium", "unobtainium", "vibranium");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
			PLATE_BLACKLIST.addAll(materials);
			ROD_BLACKLIST.addAll(materials);
		}
		if(ModList.get().isLoaded("alltheores")) {
			List<String> materials = List.of("aluminium", "aluminum", "brass", "bronze", "constantan", "copper",
					"electrum", "enderium", "gold", "invar", "iridium", "iron", "lead", "lumium", "netherite",
					"nickel", "osmium", "platinum", "signalum", "silver", "steel", "tin", "uranium", "zinc");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
			PLATE_BLACKLIST.addAll(materials);
			GEAR_BLACKLIST.addAll(materials);
			ROD_BLACKLIST.addAll(materials);
		}
		if(ModList.get().isLoaded("create")) {
			List<String> materials = List.of("brass", "copper", "gold", "iron", "zinc");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
			PLATE_BLACKLIST.addAll(materials);
		}
		if(ModList.get().isLoaded("create_ironworks")) {
			List<String> materials = List.of("bronze", "steel", "tin");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
			PLATE_BLACKLIST.addAll(materials);
		}
		if(ModList.get().isLoaded("ftbmaterials")) {
			List<String> materials = List.of("aluminium", "aluminum", "brass", "bronze", "constantan", "copper",
					"electrum", "enderium", "gold", "invar", "iron", "lead", "lumium", "netherite", "nickel",
					"obsidian", "osmium", "platinum", "refined_glowstone", "signalum", "silver", "steel", "tin",
					"uranium", "zinc");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
			PLATE_BLACKLIST.addAll(materials);
			GEAR_BLACKLIST.addAll(materials);
			ROD_BLACKLIST.addAll(materials);
		}
		if(ModList.get().isLoaded("immersiveengineering")) {
			List<String> materials = List.of("aluminium", "aluminum", "constantan", "copper", "electrum", "lead",
					"nickel", "silver", "steel", "uranium");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
		}
		if(ModList.get().isLoaded("magistuarmory")) {
			MATERIAL_BLACKLIST.add("steel");
			NUGGET_BLACKLIST.add("steel");
			PLATE_BLACKLIST.add("steel");
		}
		if(ModList.get().isLoaded("mekanism")) {
			List<String> materials = List.of("bronze", "lead", "osmium", "refined_glowstone", "refined_obsidian",
					"steel", "tin", "uranium");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
		}
		if(ModList.get().isLoaded("modern_industrialization")) {
			List<String> materials = List.of("aluminium", "aluminum", "bronze", "electrum", "invar", "iridium",
					"lead", "nickel", "platinum", "silver", "steel", "tin", "uranium");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			NUGGET_BLACKLIST.addAll(materials);
			PLATE_BLACKLIST.addAll(materials);
			Collections.addAll(GEAR_BLACKLIST, "aluminium", "aluminum", "bronze", "invar", "steel", "tin");
			Collections.addAll(ROD_BLACKLIST, "aluminium", "aluminum", "bronze", "invar", "steel", "tin", "uranium");
		}
		if(ModList.get().isLoaded("oritech")) {
			List<String> materials = List.of("adamant", "biosteel", "duratium", "electrum", "energite", "fluxite",
					"nickel", "platinum", "steel");
			Collections.addAll(BASE_MELTING_BLACKLIST, "adamant", "biosteel", "duratium", "energite", "fluxite");
			MATERIAL_BLACKLIST.addAll(materials);
			STORAGE_BLOCK_BLACKLIST.addAll(materials);
			Collections.addAll(NUGGET_BLACKLIST, "nickel", "platinum");
		}
	}

	@Override
	public String getName() {
		return "productivemetalworks_compat";
	}

	@Override
	public Set<MaterialType> getMaterialTypes() {
		return EnumSet.allOf(MaterialType.class);
	}

	@Override
	public void defineModuleConfig(IModuleData moduleData, IDynamicSpecConfig config) {
		IMiscHelper helper = MiscHelper.INSTANCE;
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.materialToMoltenMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have ingot/gem melting recipes added."),
				configMaterialToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.storageBlockToMoltenMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have storage block melting recipes added."),
				configStorageBlockToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.nuggetToMoltenMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have nugget melting recipes added."),
				configNuggetToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.dustToMoltenMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have dust melting recipes added."),
				configDustToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.plateToMoltenMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have plate melting recipes added."),
				configPlateToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.gearToMoltenMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have gear melting recipes added."),
				configGearToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.rodToMoltenMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have rod melting recipes added."),
				configRodToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.createCrushedToMoltenBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have Create melting recipes added."),
				configCreateCrushedToMoltenBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.toMaterialMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have ingot/gem casting recipes added."),
				configToMaterialBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.toStorageBlockMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have storage block casting recipes added."),
				configToStorageBlockBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.toNuggetMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have nugget casting recipes added."),
				configToNuggetBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.toPlateMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have plate casting recipes added."),
				configToPlateBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.toGearMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have gear casting recipes added."),
				configToGearBlacklist);
		helper.caclulateMaterialSet(
				config.getDefinedStringList("recipes.toRodMaterialBlacklist", new ArrayList<>(),
						helper.configMaterialPredicate(), "The materials that should not have rod casting recipes added."),
				configToRodBlacklist);
	}

	@Override
	public void onCommonSetup(IModuleData moduleData, FMLCommonSetupEvent event) {
		JAOPCAApi api = ApiImpl.INSTANCE;
		ProductiveMetalworksHelper helper = ProductiveMetalworksHelper.INSTANCE;
		IMiscHelper miscHelper = MiscHelper.INSTANCE;
		Set<ResourceLocation> itemTags = api.getItemTags();
		Set<ResourceLocation> fluidTags = api.getFluidTags();
		Item ingotCast = BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivemetalworks:ingot_cast"));
		Item gemCast = BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivemetalworks:gem_cast"));
		Item nuggetCast = BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivemetalworks:nugget_cast"));
		Item plateCast = BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivemetalworks:plate_cast"));
		Item gearCast = BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivemetalworks:gear_cast"));
		Item rodCast = BuiltInRegistries.ITEM.get(ResourceLocation.parse("productivemetalworks:rod_cast"));
		for(IMaterial material : moduleData.getMaterials()) {
			MaterialType type = material.getType();
			String name = material.getName();
			boolean isIngot = type.isIngot();
			if(!type.isDust()) {
				ResourceLocation moltenLocation = miscHelper.getTagLocation("molten", name, "_");
				int baseAmount = isIngot ? 90 : 100;
				if(fluidTags.contains(moltenLocation)) {
					if(!MELTING_BLACKLIST.contains(name) && !BASE_MELTING_BLACKLIST.contains(name) && !configMaterialToMoltenBlacklist.contains(name)) {
						ResourceLocation materialLocation = miscHelper.getTagLocation(type.getFormName(), name);
						helper.registerItemMeltingRecipe(
								miscHelper.getRecipeKey("productivemetalworks.material_to_molten", name),
								materialLocation, new Object[] {moltenLocation, baseAmount}, 1000);
					}
					if(!MELTING_BLACKLIST.contains(name) && !BASE_MELTING_BLACKLIST.contains(name) && !configStorageBlockToMoltenBlacklist.contains(name)) {
						ResourceLocation storageBlockLocation = miscHelper.getTagLocation("storage_blocks", name);
						if(itemTags.contains(storageBlockLocation)) {
							helper.registerItemMeltingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.storage_block_to_molten", name),
									storageBlockLocation, new Object[] {moltenLocation, baseAmount*(material.isSmallStorageBlock() ? 4 : 9)}, 1000);
						}
					}
					if(!MELTING_BLACKLIST.contains(name) && !BASE_MELTING_BLACKLIST.contains(name) && !configNuggetToMoltenBlacklist.contains(name)) {
						ResourceLocation nuggetLocation = miscHelper.getTagLocation("nuggets", name);
						if(itemTags.contains(nuggetLocation)) {
							helper.registerItemMeltingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.nugget_to_molten", name),
									nuggetLocation, new Object[] {moltenLocation, (int)Math.floor(baseAmount/9F)}, 1000);
						}
					}
					if(!MELTING_BLACKLIST.contains(name) && !BASE_MELTING_BLACKLIST.contains(name) && !configDustToMoltenBlacklist.contains(name)) {
						ResourceLocation dustLocation = miscHelper.getTagLocation("dusts", name);
						if(itemTags.contains(dustLocation)) {
							helper.registerItemMeltingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.dust_to_molten", name),
									dustLocation, new Object[] {moltenLocation, baseAmount}, 1000);
						}
					}
					if(!MELTING_BLACKLIST.contains(name) && !configPlateToMoltenBlacklist.contains(name)) {
						ResourceLocation plateLocation = miscHelper.getTagLocation("plates", name);
						if(itemTags.contains(plateLocation)) {
							helper.registerItemMeltingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.plate_to_molten", name),
									plateLocation, new Object[] {moltenLocation, baseAmount}, 1000);
						}
					}
					if(!MELTING_BLACKLIST.contains(name) && !configGearToMoltenBlacklist.contains(name)) {
						ResourceLocation gearLocation = miscHelper.getTagLocation("gears", name);
						if(itemTags.contains(gearLocation)) {
							helper.registerItemMeltingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.gear_to_molten", name),
									gearLocation, new Object[] {moltenLocation, baseAmount*4}, 1000);
						}
					}
					if(!MELTING_BLACKLIST.contains(name) && !configRodToMoltenBlacklist.contains(name)) {
						ResourceLocation rodLocation = miscHelper.getTagLocation("rods", name);
						if(itemTags.contains(rodLocation)) {
							helper.registerItemMeltingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.gear_to_molten", name),
									rodLocation, new Object[] {moltenLocation, (int)Math.floor(baseAmount/2F)}, 1000);
						}
					}
					if(!CREATE_MELTING_BLACKLIST.contains(name) && !configCreateCrushedToMoltenBlacklist.contains(name)) {
						ResourceLocation crushedLocation = miscHelper.getTagLocation("create:crushed_raw_materials", name);
						if(itemTags.contains(crushedLocation)) {
							helper.registerItemMeltingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.create_crushed_to_molten", name),
									crushedLocation, new Object[] {moltenLocation, baseAmount}, 1000);
						}
					}
					if(!MATERIAL_BLACKLIST.contains(name) && !configToMaterialBlacklist.contains(name)) {
						ResourceLocation materialLocation = miscHelper.getTagLocation(type.getFormName(), name);
						helper.registerItemCastingRecipe(
								miscHelper.getRecipeKey("productivemetalworks.molten_to_material", name),
								(isIngot ? ingotCast : gemCast), moltenLocation, baseAmount, materialLocation, 1, false);
					}
					if(!STORAGE_BLOCK_BLACKLIST.contains(name) && !configToStorageBlockBlacklist.contains(name)) {
						ResourceLocation storageBlockLocation = miscHelper.getTagLocation("storage_blocks", name);
						if(itemTags.contains(storageBlockLocation)) {
							helper.registerBlockCastingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.molten_to_storage_block", name),
									Ingredient.EMPTY, moltenLocation, baseAmount*(material.isSmallStorageBlock() ? 4 : 9), storageBlockLocation, 1, false);
						}
					}
					if(!NUGGET_BLACKLIST.contains(name) && !configToNuggetBlacklist.contains(name)) {
						ResourceLocation nuggetLocation = miscHelper.getTagLocation("nuggets", name);
						if(itemTags.contains(nuggetLocation)) {
							helper.registerItemCastingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.molten_to_nugget", name),
									nuggetCast, moltenLocation, (int)Math.ceil(baseAmount/9F), nuggetLocation, 1, false);
						}
					}
					if(!PLATE_BLACKLIST.contains(name) && !configToPlateBlacklist.contains(name)) {
						ResourceLocation plateLocation = miscHelper.getTagLocation("plates", name);
						if(itemTags.contains(plateLocation)) {
							helper.registerItemCastingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.molten_to_plate", name),
									plateCast, moltenLocation, baseAmount, plateLocation, 1, false);
						}
					}
					if(!GEAR_BLACKLIST.contains(name) && !configToGearBlacklist.contains(name)) {
						ResourceLocation gearLocation = miscHelper.getTagLocation("gears", name);
						if(itemTags.contains(gearLocation)) {
							helper.registerItemCastingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.molten_to_gear", name),
									gearCast, moltenLocation, baseAmount, gearLocation, 1, false);
						}
					}
					if(!ROD_BLACKLIST.contains(name) && !configToRodBlacklist.contains(name)) {
						ResourceLocation rodLocation = miscHelper.getTagLocation("rods", name);
						if(itemTags.contains(rodLocation)) {
							helper.registerItemCastingRecipe(
									miscHelper.getRecipeKey("productivemetalworks.molten_to_rod", name),
									rodCast, moltenLocation, (int)Math.ceil(baseAmount/2F), rodLocation, 1, false);
						}
					}
				}
			}
		}
	}
}
