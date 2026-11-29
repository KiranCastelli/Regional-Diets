package com.kirancastelli.regionaldiets;

import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

record EcologySnapshot(List<Group> groups, Set<ResourceLocation> scopeExclusions, List<String> warnings,
                       PackRuleDiagnostics rules) {
    static final EcologySnapshot EMPTY = new EcologySnapshot(List.of(), Set.of(), List.of(), PackRuleDiagnostics.EMPTY);

    record Group(ResourceLocation id, EcologyGroup definition, String source, Set<ResourceLocation> biomes,
                 Set<ResourceLocation> exclusions) {
    }
}
