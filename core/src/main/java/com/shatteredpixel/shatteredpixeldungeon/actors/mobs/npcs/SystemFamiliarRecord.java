/*
 * Shattered System Dungeon
 * Copyright (C) 2026 remynopse-del
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

/** Durable campaign ownership, separate from a transient floor actor. */
public class SystemFamiliarRecord implements Bundlable {

    private static final String OWNED = "owned";
    private static final String SPECIES = "species";

    private boolean owned;
    private String species = "";

    public boolean isOwned() {
        return owned;
    }

    public String species() {
        return species;
    }

    /** Idempotent grant used by a future quest/reward/progression integration. */
    public void grantSlime() {
        owned = true;
        species = "SLIME";
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put(OWNED, owned);
        bundle.put(SPECIES, species);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        owned = bundle.getBoolean(OWNED);
        species = bundle.getString(SPECIES);
        if (!owned) {
            species = "";
        } else if (species == null || species.isEmpty()) {
            species = "SLIME";
        }
    }
}
