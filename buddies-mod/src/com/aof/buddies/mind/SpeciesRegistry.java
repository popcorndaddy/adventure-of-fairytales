package com.aof.buddies.mind;

import java.util.*;

/**
 * Every loaded species, by id and by entity type. A reload that fails for one species keeps that species' last
 * good profile, so a typo in a data pack never strips a creature of its mind.
 */
public final class SpeciesRegistry {
    private final Map<String, SpeciesProfile> byId = new LinkedHashMap<>();
    private final Map<String, SpeciesProfile> byEntity = new HashMap<>();
    private final List<String> lastLog = new ArrayList<>();

    public Optional<SpeciesProfile> get(String id) { return Optional.ofNullable(byId.get(id)); }
    public Optional<SpeciesProfile> forEntity(String entityType) { return Optional.ofNullable(byEntity.get(entityType)); }
    public Collection<SpeciesProfile> all() { return Collections.unmodifiableCollection(byId.values()); }
    public List<String> lastLog() { return Collections.unmodifiableList(lastLog); }

    /** Registers a species built in Java (validated the same way). */
    public boolean register(SpeciesProfile sp) {
        var r = SpeciesValidator.check(sp, List.of());
        log(r);
        if (r.ok()) put(sp);
        return r.ok();
    }

    /** Loads (or reloads) species from id -> JSON text. Returns how many loaded cleanly. */
    public int load(Map<String, String> sources) {
        lastLog.clear();
        int good = 0;
        for (var e : sources.entrySet()) {
            String id = e.getKey();
            List<String> problems = new ArrayList<>();
            SpeciesProfile sp;
            try {
                sp = SpeciesProfile.fromJson(id, Json.object(e.getValue()), problems);
            } catch (RuntimeException ex) {
                lastLog.add("ERROR " + id + ": " + ex.getMessage() + (byId.containsKey(id) ? " (keeping the previous version)" : ""));
                continue;
            }
            var r = SpeciesValidator.check(sp, problems);
            log(r);
            if (r.ok()) { put(sp); good++; }
            else if (byId.containsKey(id)) lastLog.add("       " + id + ": keeping the previous version");
        }
        return good;
    }

    private void put(SpeciesProfile sp) {
        SpeciesProfile old = byId.put(sp.id, sp);
        if (old != null) byEntity.remove(old.entity);
        byEntity.put(sp.entity, sp);
    }

    private void log(SpeciesValidator.Report r) {
        r.errors().forEach(x -> lastLog.add("ERROR " + x));
        r.warnings().forEach(x -> lastLog.add("warn  " + x));
    }
}
