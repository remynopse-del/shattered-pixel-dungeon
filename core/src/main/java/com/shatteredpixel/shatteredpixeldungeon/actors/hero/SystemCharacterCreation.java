package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * Player-selected System character profile and portable deterministic starting essence roll.
 * Nature candidates and essence names/rarities are community-index references, not publisher canon.
 * The 44-point starting budget and background bonuses are provisional game-design data pending
 * a verified Scofox source locator; they are not established HWFWM or LAW rules.
 * The four attributes are profile data only; they do not yet alter SPD combat calculations.
 */
public final class SystemCharacterCreation {
    public static final int SCHEMA_VERSION = 1;
    public static final int NATURE_CATALOGUE_VERSION = 1;
    public static final int BACKGROUND_RULES_VERSION = 1;
    public static final int ESSENCE_CATALOGUE_VERSION = 1;
    public static final int ESSENCE_RULE_VERSION = 1;
    // Provisional game-design budget; not a verified book-canon or LAW/Scofox threshold.
    public static final int STARTING_ATTRIBUTE_TOTAL = 44;

    private static final String[] NATURE_IDS = {
        "outworlder", "celestine", "draconian", "elf", "goblin", "human",
        "lehenik", "leonid", "merfolk", "runic", "smoulder", "valash"
    };
    private static final String[] NATURE_NAMES = {
        "Outworlder", "Celestine", "Draconian", "Elf", "Goblin", "Human",
        "Lehenik", "Leonid", "Merfolk", "Runic", "Smoulder", "Valash"
    };
    private static final String[] BACKGROUND_IDS = {
        "guard", "scout", "scholar", "survivor", "artisan", "field_medic"
    };
    private static final String[] BACKGROUND_NAMES = {
        "Guard", "Scout", "Scholar", "Survivor", "Artisan", "Field Medic"
    };
    // Provisional game-design distributions. Each background adds four points; source provenance is pending.
    private static final int[][] BACKGROUND_BONUSES = {
        {3, 0, 0, 1}, {0, 3, 1, 0}, {0, 1, 3, 0},
        {0, 1, 0, 3}, {2, 0, 2, 0}, {0, 0, 1, 3}
    };
    // Names and rarity labels from the versioned PROJECT SYSTEM community-index catalogue.
    private static final String[][] ESSENCES = {
        {"adept", "Adept", "Common"},
        {"ape", "Ape", "Common"},
        {"air", "Air", "Common"},
        {"armour", "Armour", "Common"},
        {"axe", "Axe", "Common"},
        {"bat", "Bat", "Common"},
        {"bear", "Bear", "Common"},
        {"bee", "Bee", "Common"},
        {"bird", "Bird", "Common"},
        {"bow", "Bow", "Common"},
        {"cage", "Cage", "Common"},
        {"cat", "Cat", "Common"},
        {"cattle", "Cattle", "Common"},
        {"chain", "Chain", "Common"},
        {"cloth", "Cloth", "Common"},
        {"coral", "Coral", "Common"},
        {"crocodile", "Crocodile", "Common"},
        {"deer", "Deer", "Common"},
        {"dog", "Dog", "Common"},
        {"duck", "Duck", "Common"},
        {"earth", "Earth", "Common"},
        {"eye", "Eye", "Common"},
        {"feast", "Feast", "Common"},
        {"fire", "Fire", "Common"},
        {"fish", "Fish", "Common"},
        {"flea", "Flea", "Common"},
        {"foot", "Foot", "Common"},
        {"fork", "Fork", "Common"},
        {"fox", "Fox", "Common"},
        {"frog", "Frog", "Common"},
        {"fungus", "Fungus", "Common"},
        {"goat", "Goat", "Common"},
        {"grazen", "Grazen", "Common"},
        {"gun", "Gun", "Common"},
        {"hair", "Hair", "Common"},
        {"hammer", "Hammer", "Common"},
        {"hand", "Hand", "Common"},
        {"heidel", "Heidel", "Common"},
        {"hook", "Hook", "Common"},
        {"horse", "Horse", "Common"},
        {"hunt", "Hunt", "Common"},
        {"iron", "Iron", "Common"},
        {"knife", "Knife", "Common"},
        {"lizard", "Lizard", "Common"},
        {"locust", "Locust", "Common"},
        {"magic", "Magic", "Common"},
        {"manatee", "Manatee", "Common"},
        {"might", "Might", "Common"},
        {"monkey", "Monkey", "Common"},
        {"mouse", "Mouse", "Common"},
        {"needle", "Needle", "Common"},
        {"net", "Net", "Common"},
        {"octopus", "Octopus", "Common"},
        {"pangolin", "Pangolin", "Common"},
        {"paper", "Paper", "Common"},
        {"plant", "Plant", "Common"},
        {"rabbit", "Rabbit", "Common"},
        {"rake", "Rake", "Common"},
        {"rat", "Rat", "Common"},
        {"sceptre", "Sceptre", "Common"},
        {"shark", "Shark", "Common"},
        {"shield", "Shield", "Common"},
        {"ship", "Ship", "Common"},
        {"shovel", "Shovel", "Common"},
        {"sickle", "Sickle", "Common"},
        {"skunk", "Skunk", "Common"},
        {"sloth", "Sloth", "Common"},
        {"snake", "Snake", "Common"},
        {"spear", "Spear", "Common"},
        {"spider", "Spider", "Common"},
        {"spike", "Spike", "Common"},
        {"staff", "Staff", "Common"},
        {"swift", "Swift", "Common"},
        {"sword", "Sword", "Common"},
        {"technology", "Technology", "Common"},
        {"thread", "Thread", "Common"},
        {"tooth", "Tooth", "Common"},
        {"trap", "Trap", "Common"},
        {"tree", "Tree", "Common"},
        {"trowel", "Trowel", "Common"},
        {"turtle", "Turtle", "Common"},
        {"vehicle", "Vehicle", "Common"},
        {"wasp", "Wasp", "Common"},
        {"water", "Water", "Common"},
        {"whale", "Whale", "Common"},
        {"wheel", "Wheel", "Common"},
        {"whip", "Whip", "Common"},
        {"wind", "Wind", "Common"},
        {"wolf", "Wolf", "Common"},
        {"balance", "Balance", "Uncommon"},
        {"blood", "Blood", "Uncommon"},
        {"bone", "Bone", "Uncommon"},
        {"claw", "Claw", "Uncommon"},
        {"cloud", "Cloud", "Uncommon"},
        {"cold", "Cold", "Uncommon"},
        {"dance", "Dance", "Uncommon"},
        {"dark", "Dark", "Uncommon"},
        {"death", "Death", "Uncommon"},
        {"dust", "Dust", "Uncommon"},
        {"flesh", "Flesh", "Uncommon"},
        {"glass", "Glass", "Uncommon"},
        {"growth", "Growth", "Uncommon"},
        {"ice", "Ice", "Uncommon"},
        {"knowledge", "Knowledge", "Uncommon"},
        {"life", "Life", "Uncommon"},
        {"light", "Light", "Uncommon"},
        {"lightning", "Lightning", "Uncommon"},
        {"mirror", "Mirror", "Uncommon"},
        {"pure", "Pure", "Uncommon"},
        {"sand", "Sand", "Uncommon"},
        {"smoke", "Smoke", "Uncommon"},
        {"song", "Song", "Uncommon"},
        {"venom", "Venom", "Uncommon"},
        {"crystal", "Crystal", "Rare"},
        {"deep", "Deep", "Rare"},
        {"echo", "Echo", "Rare"},
        {"gathering", "Gathering", "Rare"},
        {"hunger", "Hunger", "Rare"},
        {"moon", "Moon", "Rare"},
        {"resolute", "Resolute", "Rare"},
        {"serene", "Serene", "Rare"},
        {"star", "Star", "Rare"},
        {"sun", "Sun", "Rare"},
        {"zeal", "Zeal", "Rare"},
        {"corrupt", "Corrupt", "Epic"},
        {"discord", "Discord", "Epic"},
        {"elemental", "Elemental", "Epic"},
        {"harmonic", "Harmonic", "Epic"},
        {"malign", "Malign", "Epic"},
        {"omen", "Omen", "Epic"},
        {"potent", "Potent", "Epic"},
        {"renewal", "Renewal", "Epic"},
        {"rune", "Rune", "Epic"},
        {"shimmer", "Shimmer", "Epic"},
        {"tentacle", "Tentacle", "Epic"},
        {"wing", "Wing", "Epic"},
        {"dimension", "Dimension", "Legendary"},
        {"myriad", "Myriad", "Legendary"},
        {"sin", "Sin", "Legendary"},
        {"vast", "Vast", "Legendary"},
        {"visage", "Visage", "Legendary"},
        {"void", "Void", "Legendary"}
    };
    // Original game-design odds, not percentages supplied by HWFWM or LAW.
    // Book sources support rarity labels and relative scarcity, but no universal gacha rates.
    private static final int[] RARITY_WEIGHTS = {7500, 1800, 500, 150, 50};
    private static final String[] RARITIES = {"Common", "Uncommon", "Rare", "Epic", "Legendary"};

    private static String pendingNature;
    private static String pendingBackground;
    private static long pendingSeed;
    private static Creation pendingCreation;

    private SystemCharacterCreation() {}

    /** Maps the 12 selectable nature IDs onto the eight supplied visual families. */
    public static int spriteRow(String natureId) {
        if (natureId == null) return 0;
        switch (natureId) {
            case "outworlder": case "human": return 0;
            case "elf": return 1;
            case "draconian": case "runic": return 2;
            case "smoulder": return 3;
            case "lehenik": return 4;
            case "goblin": case "merfolk": return 5;
            case "leonid": return 6;
            case "celestine": case "valash": return 7;
            default: return 0;
        }
    }

    public static String[] natureIds() { return NATURE_IDS.clone(); }
    public static String[] natureNames() { return NATURE_NAMES.clone(); }
    public static String[] backgroundIds() { return BACKGROUND_IDS.clone(); }
    public static String[] backgroundNames() { return BACKGROUND_NAMES.clone(); }

    public static String natureName(String id) {
        int i = indexOf(NATURE_IDS, id);
        if (i < 0) throw new IllegalArgumentException("Unknown nature: " + id);
        return NATURE_NAMES[i];
    }

    public static String backgroundName(String id) {
        int i = indexOf(BACKGROUND_IDS, id);
        if (i < 0) throw new IllegalArgumentException("Unknown background: " + id);
        return BACKGROUND_NAMES[i];
    }

    public static int[] previewAttributes(String backgroundId) {
        int index = indexOf(BACKGROUND_IDS, backgroundId);
        if (index < 0) throw new IllegalArgumentException("Unknown background: " + backgroundId);
        int[] result = {10, 10, 10, 10};
        for (int i = 0; i < 4; i++) result[i] += BACKGROUND_BONUSES[index][i];
        if (result[0] + result[1] + result[2] + result[3] != STARTING_ATTRIBUTE_TOTAL) {
            throw new IllegalStateException("Background violates the 44-point starting budget");
        }
        return result;
    }

    public static final class Creation {
        public final String natureId, natureName, backgroundId, backgroundName;
        public final int power, speed, spirit, recovery;
        public final long seed;
        public final String essenceId, essenceName, rarity;
        public final int rarityWeight, totalWeight;
        public final String essenceCatalogueId;
        public final int essenceCatalogueVersion, essenceRuleVersion;

        private Creation(String natureId, String natureName, String backgroundId, String backgroundName,
                         int[] attributes, long seed, String[] essence, int rarityWeight) {
            this.natureId = natureId;
            this.natureName = natureName;
            this.backgroundId = backgroundId;
            this.backgroundName = backgroundName;
            this.power = attributes[0];
            this.speed = attributes[1];
            this.spirit = attributes[2];
            this.recovery = attributes[3];
            this.seed = seed;
            this.essenceId = essence[0];
            this.essenceName = essence[1];
            this.rarity = essence[2];
            this.rarityWeight = rarityWeight;
            this.totalWeight = 10000;
            this.essenceCatalogueId = "hwfwm-known-essence-reference";
            this.essenceCatalogueVersion = ESSENCE_CATALOGUE_VERSION;
            this.essenceRuleVersion = ESSENCE_RULE_VERSION;
        }
    }

    public static Creation create(String natureId, String backgroundId, long gameSeed) {
        int ni = indexOf(NATURE_IDS, natureId);
        if (ni < 0) throw new IllegalArgumentException("Unknown nature: " + natureId);
        int[] attributes = previewAttributes(backgroundId);
        long seed = gameSeed & Long.MAX_VALUE;
        int rarityRoll = boundedHashRoll(seed, 0, 10000);
        int selectedTier = -1;
        int cursor = rarityRoll;
        for (int i = 0; i < RARITY_WEIGHTS.length; i++) {
            if (cursor < RARITY_WEIGHTS[i]) { selectedTier = i; break; }
            cursor -= RARITY_WEIGHTS[i];
        }
        if (selectedTier < 0) throw new IllegalStateException("Rarity roll did not select a tier");
        List<String[]> pool = new ArrayList<>();
        for (String[] essence : ESSENCES) {
            if (RARITIES[selectedTier].equals(essence[2])) pool.add(essence);
        }
        if (pool.isEmpty()) throw new IllegalStateException("Selected essence tier is empty");
        String[] selected = pool.get(boundedHashRoll(seed, 1, pool.size()));
        return new Creation(natureId, NATURE_NAMES[ni], backgroundId, backgroundName(backgroundId),
                attributes, seed, selected, RARITY_WEIGHTS[selectedTier]);
    }

    public static Creation setPending(String natureId, String backgroundId, long gameSeed) {
        natureName(natureId);
        backgroundName(backgroundId);
        pendingNature = natureId;
        pendingBackground = backgroundId;
        pendingSeed = gameSeed;
        pendingCreation = create(natureId, backgroundId, gameSeed);
        return pendingCreation;
    }

    public static boolean hasPendingFor(String natureId, String backgroundId) {
        return pendingCreation != null
                && pendingNature != null && pendingNature.equals(natureId)
                && pendingBackground != null && pendingBackground.equals(backgroundId);
    }

    public static Creation pendingCreation() {
        return pendingCreation;
    }

    public static String rarityOddsText() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < RARITIES.length; i++) {
            if (i > 0) text.append("\\n");
            text.append(RARITIES[i]).append(": ")
                    .append(String.format(java.util.Locale.ROOT, "%.1f", RARITY_WEIGHTS[i] / 100.0))
                    .append("%");
        }
        return text.toString();
    }

    public static void cancelPending() {
        clearPending();
    }

    public static void applyPending(Hero hero) {
        if (hero == null || pendingNature == null || pendingBackground == null) return;
        if (hero.systemCreationVersion != 0) { clearPending(); return; }
        Creation c = pendingCreation != null
                ? pendingCreation
                : create(pendingNature, pendingBackground, pendingSeed);
        hero.systemCreationVersion = SCHEMA_VERSION;
        hero.systemNatureId = c.natureId;
        hero.systemBackgroundId = c.backgroundId;
        hero.systemPower = c.power;
        hero.systemSpeed = c.speed;
        hero.systemSpirit = c.spirit;
        hero.systemRecovery = c.recovery;
        hero.systemCreationSeed = c.seed;
        hero.systemEssenceSlot1 = c.essenceId;
        hero.systemEssenceSlot2 = "";
        hero.systemEssenceSlot3 = "";
        hero.systemEssenceSlot4 = "";
        hero.systemEssenceName = c.essenceName;
        hero.systemEssenceRarity = c.rarity;
        hero.systemEssenceRarityWeight = c.rarityWeight;
        hero.systemEssenceTotalWeight = c.totalWeight;
        hero.systemEssenceCatalogueId = c.essenceCatalogueId;
        hero.systemEssenceCatalogueVersion = c.essenceCatalogueVersion;
        hero.systemEssenceRuleVersion = c.essenceRuleVersion;
        clearPending();
    }

    private static void clearPending() {
        pendingNature = null;
        pendingBackground = null;
        pendingSeed = 0L;
        pendingCreation = null;
    }

    private static int indexOf(String[] values, String target) {
        if (target == null) return -1;
        for (int i = 0; i < values.length; i++) if (values[i].equals(target)) return i;
        return -1;
    }

    private static int boundedHashRoll(long seed, int draw, int upper) {
        if (upper < 1) throw new IllegalArgumentException("Roll bound must be positive");
        BigInteger bound = BigInteger.valueOf(upper);
        BigInteger space = BigInteger.ONE.shiftLeft(64);
        BigInteger ceiling = space.subtract(space.mod(bound));
        int counter = 0;
        while (true) {
            String payload = "project-system-starting-essence|" + ESSENCE_RULE_VERSION + "|"
                    + ESSENCE_CATALOGUE_VERSION + "|" + seed + "|" + draw + "|" + counter;
            byte[] digest;
            try {
                digest = MessageDigest.getInstance("SHA-256").digest(payload.getBytes(StandardCharsets.UTF_8));
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 unavailable", e);
            }
            byte[] firstEight = new byte[8];
            System.arraycopy(digest, 0, firstEight, 0, 8);
            BigInteger value = new BigInteger(1, firstEight);
            if (value.compareTo(ceiling) < 0) return value.mod(bound).intValue();
            counter++;
        }
    }
}
