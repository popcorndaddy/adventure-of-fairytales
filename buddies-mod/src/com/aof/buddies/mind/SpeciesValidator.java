package com.aof.buddies.mind;

import java.util.*;

/**
 * Checks a species against the authoring contract. Errors stop a species from loading (the last good version is
 * kept); warnings are printed so an author can see what is thin or odd. Nothing here guesses or repairs.
 */
public final class SpeciesValidator {
    private SpeciesValidator() {}

    public static final Set<String> DANGER = Set.of("harmless", "low", "moderate", "high", "deadly", "boss", "unknown");
    public static final Set<String> SOCIAL = Set.of("solitary", "pair", "family", "herd", "pack", "colony", "swarm", "flock");
    public static final Set<String> DIET = Set.of("none", "herbivore", "carnivore", "omnivore", "insectivore", "magical", "mineral");

    public record Report(List<String> errors, List<String> warnings) {
        public boolean ok() { return errors.isEmpty(); }
        @Override public String toString() {
            StringBuilder b = new StringBuilder();
            errors.forEach(e -> b.append("ERROR ").append(e).append('\n'));
            warnings.forEach(w -> b.append("warn  ").append(w).append('\n'));
            return b.toString();
        }
    }

    public static Report check(SpeciesProfile sp, List<String> parseProblems) {
        List<String> err = new ArrayList<>(parseProblems), warn = new ArrayList<>();
        String id = sp.id;
        if (!id.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+")) err.add(id + ": id must be namespace:path in lower case");
        if (sp.traits.size() < 6) warn.add(id + ": only " + sp.traits.size() + " traits set; unset traits default to 0.3-0.7");
        if (sp.emotions.isEmpty()) err.add(id + ": must feel at least one emotion");
        if (sp.modules.isEmpty()) warn.add(id + ": has no modules, so it will only wander, rest, eat and look around");
        for (String m : sp.modules) if (!Modules.known(m)) err.add(id + ": unknown module \"" + m + "\"");
        if (sp.modules.contains("prey") && !sp.feels(Emotion.FEAR)) err.add(id + ": prey module needs the fear emotion");
        if (sp.modules.contains("predator") && !sp.needs.containsKey(Need.HUNGER)) warn.add(id + ": predator with no hunger need only hunts when angry");
        if (sp.modules.contains("territorial") && !sp.needs.containsKey(Need.TERRITORY)) warn.add(id + ": territorial with no territory need never patrols");
        if (sp.modules.contains("social") && !sp.needs.containsKey(Need.SOCIAL)) warn.add(id + ": social with no social need never seeks kin");
        if (sp.modules.contains("inventory_companion") && !sp.modules.contains("companion")) err.add(id + ": inventory_companion needs the companion module");
        if (sp.modules.contains("inventory_companion") && !sp.can("sort")) err.add(id + ": inventory_companion needs the \"sort\" capability");
        if (sp.has(Instinct.PREY) && sp.has(Instinct.PREDATOR) && !sp.modules.contains("prey")) warn.add(id + ": both prey and predator instincts; add the prey module so it can flee");
        for (var e : sp.needs.entrySet()) if (e.getValue() < 0 || e.getValue() > 1) err.add(id + ": need " + e.getKey().id + " must rise between 0 and 1 per minute");
        if (!DANGER.contains(sp.guide.danger())) err.add(id + ": guide.danger must be one of " + new TreeSet<>(DANGER));
        if (sp.guide.description().isBlank()) err.add(id + ": guide.description is required (the Book of Creatures shows it)");
        else if (sp.guide.description().length() > 600) warn.add(id + ": guide.description is long for one book page");
        if (!SOCIAL.contains(sp.social.structure())) err.add(id + ": social.structure must be one of " + new TreeSet<>(SOCIAL));
        if (sp.social.groupMin() < 1 || sp.social.groupMax() < sp.social.groupMin()) err.add(id + ": social.group must be [min >= 1, max >= min]");
        if (!DIET.contains(sp.diet.type())) err.add(id + ": diet.type must be one of " + new TreeSet<>(DIET));
        if (sp.habitat.lightMin() > sp.habitat.lightMax() || sp.habitat.lightMin() < 0 || sp.habitat.lightMax() > 15) err.add(id + ": habitat.light must be [min, max] inside 0..15");
        if (sp.habitat.yMin() > sp.habitat.yMax()) err.add(id + ": habitat.elevation must be [min, max]");
        if (sp.guide.tame() != null && !sp.modules.contains("companion") && !sp.can("tamed_by_own_code")) warn.add(id + ": guide says how to tame it but it has no companion module");
        Set<String> behaviours = new HashSet<>();
        for (Behavior b : Modules.behaviorsFor(sp)) behaviours.add(b.id());
        behaviours.add("territory");
        for (String w : sp.weights.keySet()) if (!behaviours.contains(w)) warn.add(id + ": weights name \"" + w + "\", which this species doesn't have");
        return new Report(err, warn);
    }
}
