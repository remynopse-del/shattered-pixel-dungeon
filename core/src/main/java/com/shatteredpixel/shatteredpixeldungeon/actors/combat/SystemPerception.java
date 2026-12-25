/*
 * Shattered System Dungeon
 * Copyright (C) 2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.combat;

/** Deterministic perception check. Proximity alone never reveals a target. */
public final class SystemPerception {

    public enum Reason {
        VISUAL, AUDITORY, SPECIAL_SENSE, NONE
    }

    public static final class Input {
        public final int distance;
        public final int sightRange;
        public final int hearingRange;
        public final boolean lineOfSight;
        public final int light;
        public final int stealth;
        public final int noise;
        public final int alertness;
        public final int hearingThreshold;
        public final int specialSenseRange;

        public Input(int distance, int sightRange, int hearingRange, boolean lineOfSight,
                     int light, int stealth, int noise, int alertness,
                     int hearingThreshold, int specialSenseRange) {
            if (distance < 0 || sightRange < 0 || hearingRange < 0 || specialSenseRange < 0) {
                throw new IllegalArgumentException("Perception distances cannot be negative");
            }
            checkPercent("light", light);
            checkPercent("stealth", stealth);
            checkPercent("noise", noise);
            checkPercent("alertness", alertness);
            checkPercent("hearingThreshold", hearingThreshold);
            this.distance = distance;
            this.sightRange = sightRange;
            this.hearingRange = hearingRange;
            this.lineOfSight = lineOfSight;
            this.light = light;
            this.stealth = stealth;
            this.noise = noise;
            this.alertness = alertness;
            this.hearingThreshold = hearingThreshold;
            this.specialSenseRange = specialSenseRange;
        }

        private static void checkPercent(String name, int value) {
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException(name + " must be between 0 and 100");
            }
        }
    }

    public static final class Result {
        public final boolean detected;
        public final Reason reason;

        private Result(boolean detected, Reason reason) {
            this.detected = detected;
            this.reason = reason;
        }
    }

    private SystemPerception() {}

    public static Result evaluate(Input sample) {
        if (sample == null) throw new IllegalArgumentException("Perception input is required");

        if (sample.specialSenseRange > 0 && sample.distance <= sample.specialSenseRange) {
            return new Result(true, Reason.SPECIAL_SENSE);
        }
        if (sample.distance <= sample.sightRange
                && sample.lineOfSight
                && sample.light > 0
                && sample.light + sample.alertness / 2 >= sample.stealth) {
            return new Result(true, Reason.VISUAL);
        }
        if (sample.distance <= sample.hearingRange
                && sample.noise >= sample.hearingThreshold) {
            return new Result(true, Reason.AUDITORY);
        }
        return new Result(false, Reason.NONE);
    }
}
