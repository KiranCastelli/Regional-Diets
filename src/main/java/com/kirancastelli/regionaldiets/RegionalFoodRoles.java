package com.kirancastelli.regionaldiets;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;

record RegionalFoodRoles(DietAvailability menu, Set<ResourceLocation> staples, Set<ResourceLocation> delicacies) {
    static RegionalFoodRoles resolve(DietCommands diet, net.minecraft.commands.CommandSourceStack source,
                                     DietCommands.Context context) {
        var menu = diet.menu(source, context);
        var delicacies = delicacySelections(diet, source, context, menu)
            .stream().map(choice -> choice.entry().item()).collect(Collectors.toUnmodifiableSet());
        var staples = diet.staples(menu).stream().limit(8).map(DietAvailability.Entry::item)
            .collect(Collectors.toUnmodifiableSet());
        return new RegionalFoodRoles(menu, staples, delicacies);
    }

    static java.util.List<RegionalDelicacies.Selection> delicacySelections(DietCommands diet,
        net.minecraft.commands.CommandSourceStack source, DietCommands.Context context, DietAvailability menu) {
        var surveyed = context.currentBiome() == null || context.composition().biomes().containsKey(context.currentBiome())
            ? menu : DietAvailability.resolve(diet.index(source), context.composition().biomes());
        return RegionalDelicacies.select(diet.preparedFoods(surveyed), context.composition().observed());
    }

    ResourceLocation family(ResourceLocation item) {
        var seen = new java.util.HashSet<ResourceLocation>();
        while (seen.add(item)) {
            var entry = menu.available().get(item);
            if (entry == null || entry.ingredients().isEmpty()) {
                break;
            }
            var input = entry.ingredients().getFirst();
            if (entry.ingredients().stream().anyMatch(ingredient -> !ingredient.equals(input))) {
                break;
            }
            item = input;
        }
        return item;
    }
}
