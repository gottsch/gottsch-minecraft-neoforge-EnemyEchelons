/*
 * This file is part of Enemy Echelons API.
 * Copyright (c) 2026 Mark Gottschling (gottsch)
 *
 * Enemy Echelons API is free software: you can redistribute it and/or modify
 * it under the terms of the Open Software Licence 3.0.
 *
 * Enemy Echelons API is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * Open Software Licence 3.0 for more details.
 *
 * You should have received a copy of the Open Software Licence
 * along with Enemy Echelons. If not, see <https://www.tldrlegal.com/license/open-software-licence-3-0>.
 */
package mod.gottsch.neoforge.eechelons.core.data;

import mod.gottsch.neoforge.eechelons.EEchelonsApiMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Brings a mob's difficulty over from a world last played on 1.21.1.
 * <p>
 * 1.21.1 saved {@code eechelonsapi:difficulty} as a plain number and {@code eechelonsapi:difficulty_name} as a plain
 * string. NeoForge 26.1 only reads attachments saved as a compound, and discards anything else before the attachment's
 * own reader runs. So the saved data is rewritten to the new form, {@code {value: ...}}, just before the entity reads
 * it (see {@code EntityMixin}). Data already in the new form is left alone.
 *
 * @author Mark Gottschling on 12/19/2026
 */
public final class LegacyDifficulty {
    /** where NeoForge keeps an entity's attachments in its saved data */
    static final String ATTACHMENTS = "neoforge:attachments";
    static final String DIFFICULTY = EEchelonsApiMod.MODID + ":difficulty";
    static final String DIFFICULTY_NAME = EEchelonsApiMod.MODID + ":difficulty_name";

    private LegacyDifficulty() {}

    /**
     * @param entity an entity's saved data, changed in place
     */
    public static void upgrade(CompoundTag entity) {
        if (entity.get(ATTACHMENTS) instanceof CompoundTag attachments) {
            if (attachments.get(DIFFICULTY) instanceof NumericTag difficulty) {
                wrap(attachments, DIFFICULTY, difficulty);
            }
            if (attachments.get(DIFFICULTY_NAME) instanceof StringTag name) {
                wrap(attachments, DIFFICULTY_NAME, name);
            }
        }
    }

    private static void wrap(CompoundTag attachments, String key, Tag value) {
        CompoundTag wrapped = new CompoundTag();
        wrapped.put(ModDataAttachements.VALUE, value);
        attachments.put(key, wrapped);
    }
}
