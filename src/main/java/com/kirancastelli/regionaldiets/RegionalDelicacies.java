package com.kirancastelli.regionaldiets;

import java.util.Comparator;
import java.util.List;

final class RegionalDelicacies {
    private RegionalDelicacies() { }

    static List<Selection> select(List<DietAvailability.Entry> prepared, long observed) {
        if (observed <= 0) {
            return List.of();
        }
        return prepared.stream().map(entry -> {
            long distinct = entry.ingredients().stream().distinct().count();
            boolean complex = entry.isDish() && (distinct >= 3 || distinct >= 2 && entry.steps() >= 2);
            boolean scarce = entry.stapleSamples() == 0 || entry.samples() <= observed / 5;
            return new Selection(entry, complex, scarce, distinct);
        }).filter(selection -> selection.complex() || selection.scarce())
            .sorted(Comparator.comparing(Selection::complex).reversed()
                .thenComparing(Comparator.comparing(Selection::scarce).reversed())
                .thenComparing(Comparator.comparingLong(Selection::distinct).reversed())
                .thenComparing(Comparator.comparingInt((Selection selection) -> selection.entry().steps()).reversed())
                .thenComparing(selection -> selection.entry().item()))
            .limit(3).toList();
    }

    record Selection(DietAvailability.Entry entry, boolean complex, boolean scarce, long distinct) {
        String reason() {
            return complex && scarce ? "both" : complex ? "complex" : "scarce";
        }
    }
}
