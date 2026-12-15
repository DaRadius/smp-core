package dev.smp.core.feature;

import dev.smp.core.SMPCore;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Keeps every feature and switches each one on or off to match config.yml. */
public final class FeatureManager {

    private final SMPCore plugin;
    private final Map<String, Feature> features = new LinkedHashMap<>();

    public FeatureManager(SMPCore plugin) {
        this.plugin = plugin;
    }

    public void register(Feature feature) {
        features.put(feature.key(), feature);
    }

    /** Reads the switches from config.yml and turns features on or off to match. */
    public void applyConfig() {
        for (Feature feature : features.values()) {
            boolean wanted = plugin.getConfig().getBoolean("features." + feature.key(), true);
            if (wanted) {
                feature.enable();
            } else {
                feature.disable();
            }
        }
    }

    public void disableAll() {
        features.values().forEach(Feature::disable);
    }

    public Collection<Feature> all() {
        return Collections.unmodifiableCollection(features.values());
    }
}
