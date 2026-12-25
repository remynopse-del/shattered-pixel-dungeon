package com.shatteredpixel.shatteredpixeldungeon.world.terra;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Save-backed refuge progress. Map generation and upgrade requirements are handled elsewhere. */
public class TerraProgress implements Bundlable {

    public enum SettlementStage { CAMP, SAFE_CAMP, WORK_YARD, SETTLEMENT, ESTABLISHED_REFUGE }

    private static final String STAGE = "stage";
    private static final String POIS = "discovered_pois";
    private static final String NPCS = "rescued_npcs";
    private static final String RECIPES = "unlocked_recipes";
    private static final String QUESTS = "completed_quests";
    private static final String RESOURCE_NAMES = "resource_names";
    private static final String RESOURCE_COUNTS = "resource_counts";

    private SettlementStage stage = SettlementStage.CAMP;
    private final TreeSet<String> discoveredPois = new TreeSet<>();
    private final TreeSet<String> rescuedNpcs = new TreeSet<>();
    private final TreeSet<String> unlockedRecipes = new TreeSet<>();
    private final TreeSet<String> completedQuests = new TreeSet<>();
    private final TreeMap<String, Integer> depositedResources = new TreeMap<>();

    public SettlementStage stage() { return stage; }

    /** The caller must validate requirements before advancing the stage. */
    public boolean advanceStage(SettlementStage next) {
        if (next == null || next.ordinal() <= stage.ordinal()) return false;
        stage = next;
        return true;
    }

    public boolean discoverPOI(String id) { return add(discoveredPois, id); }
    public boolean rescueNPC(String id) { return add(rescuedNpcs, id); }
    public boolean unlockRecipe(String id) { return add(unlockedRecipes, id); }
    public boolean completeQuest(String id) { return add(completedQuests, id); }

    public void depositResource(String id, int amount) {
        String key = clean(id);
        if (key == null || amount <= 0) return;
        long total = (long) depositedResources.getOrDefault(key, 0) + amount;
        depositedResources.put(key, (int) Math.min(Integer.MAX_VALUE, total));
    }

    public int depositedResourceCount(String id) {
        String key = clean(id);
        return key == null ? 0 : depositedResources.getOrDefault(key, 0);
    }

    public boolean hasDiscoveredPOI(String id) { return contains(discoveredPois, id); }
    public boolean hasRescuedNPC(String id) { return contains(rescuedNpcs, id); }
    public boolean hasUnlockedRecipe(String id) { return contains(unlockedRecipes, id); }
    public boolean hasCompletedQuest(String id) { return contains(completedQuests, id); }

    public Set<String> discoveredPOIs() { return Collections.unmodifiableSet(discoveredPois); }
    public Set<String> rescuedNPCs() { return Collections.unmodifiableSet(rescuedNpcs); }
    public Set<String> unlockedRecipes() { return Collections.unmodifiableSet(unlockedRecipes); }
    public Set<String> completedQuests() { return Collections.unmodifiableSet(completedQuests); }
    public Map<String, Integer> depositedResources() { return Collections.unmodifiableMap(depositedResources); }

    private static boolean add(Set<String> set, String id) {
        String key = clean(id);
        return key != null && set.add(key);
    }

    private static boolean contains(Set<String> set, String id) {
        String key = clean(id);
        return key != null && set.contains(key);
    }

    private static String clean(String id) {
        if (id == null) return null;
        String value = id.trim();
        return value.isEmpty() ? null : value;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put(STAGE, stage.name());
        bundle.put(POIS, discoveredPois.toArray(new String[0]));
        bundle.put(NPCS, rescuedNpcs.toArray(new String[0]));
        bundle.put(RECIPES, unlockedRecipes.toArray(new String[0]));
        bundle.put(QUESTS, completedQuests.toArray(new String[0]));
        String[] names = depositedResources.keySet().toArray(new String[0]);
        int[] counts = new int[names.length];
        for (int i = 0; i < names.length; i++) counts[i] = depositedResources.get(names[i]);
        bundle.put(RESOURCE_NAMES, names);
        bundle.put(RESOURCE_COUNTS, counts);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        stage = SettlementStage.CAMP;
        try {
            if (bundle.contains(STAGE)) stage = SettlementStage.valueOf(bundle.getString(STAGE));
        } catch (IllegalArgumentException ignored) {
            stage = SettlementStage.CAMP;
        }
        discoveredPois.clear();
        rescuedNpcs.clear();
        unlockedRecipes.clear();
        completedQuests.clear();
        depositedResources.clear();
        restoreSet(discoveredPois, bundle, POIS);
        restoreSet(rescuedNpcs, bundle, NPCS);
        restoreSet(unlockedRecipes, bundle, RECIPES);
        restoreSet(completedQuests, bundle, QUESTS);
        if (bundle.contains(RESOURCE_NAMES) && bundle.contains(RESOURCE_COUNTS)) {
            String[] names = bundle.getStringArray(RESOURCE_NAMES);
            int[] counts = bundle.getIntArray(RESOURCE_COUNTS);
            if (names != null && counts != null) {
                for (int i = 0; i < Math.min(names.length, counts.length); i++) {
                    String key = clean(names[i]);
                    if (key != null && counts[i] > 0) depositedResources.put(key, counts[i]);
                }
            }
        }
    }

    private static void restoreSet(Set<String> target, Bundle bundle, String key) {
        if (!bundle.contains(key)) return;
        String[] values = bundle.getStringArray(key);
        if (values == null) return;
        for (String value : values) {
            String cleaned = clean(value);
            if (cleaned != null) target.add(cleaned);
        }
    }
}
