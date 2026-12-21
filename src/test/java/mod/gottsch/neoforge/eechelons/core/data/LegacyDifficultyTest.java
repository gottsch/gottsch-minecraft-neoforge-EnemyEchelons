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

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A difficulty saved on 1.21.1 reads back on 26.1, and one saved on 26.1 is unchanged.
 *
 * @author Mark Gottschling on 12/19/2026
 */
class LegacyDifficultyTest {

    private static CompoundTag entity(CompoundTag attachments) {
        CompoundTag entity = new CompoundTag();
        entity.put(LegacyDifficulty.ATTACHMENTS, attachments);
        return entity;
    }

    private static CompoundTag oldForm() {
        CompoundTag attachments = new CompoundTag();
        attachments.putInt(LegacyDifficulty.DIFFICULTY, 7);
        attachments.putString(LegacyDifficulty.DIFFICULTY_NAME, "Elite");
        attachments.putInt("othermod:difficulty", 3);
        return attachments;
    }

    /** reads the attachments as an entity does, failing on any problem NeoForge would log */
    private static AttachmentHolder.AsField read(CompoundTag attachments) {
        ProblemReporter.Collector problems = new ProblemReporter.Collector();
        AttachmentHolder.AsField holder = new AttachmentHolder.AsField(new Holder());
        holder.deserializeInternal(RegistryAccess.EMPTY,
                TagValueInput.create(problems, RegistryAccess.EMPTY, attachments));
        assertTrue(problems.isEmpty(), problems.getReport());
        return holder;
    }

    private static final class Holder extends AttachmentHolder { }

    @Test
    void theOldFormKeepsItsDifficultyAndName() {
        CompoundTag entity = entity(oldForm());
        LegacyDifficulty.upgrade(entity);
        CompoundTag attachments = entity.getCompoundOrEmpty(LegacyDifficulty.ATTACHMENTS);
        assertEquals(3, attachments.getIntOr("othermod:difficulty", 0), "another mod's data was changed");
        attachments.remove("othermod:difficulty");

        AttachmentHolder.AsField holder = read(attachments);
        assertEquals(7, holder.getData(ModDataAttachements.DIFFICULTY));
        assertEquals("Elite", holder.getData(ModDataAttachements.DIFFICULTY_NAME));
    }

    @Test
    void theNewFormIsLeftAlone() {
        CompoundTag entity = entity(oldForm());
        LegacyDifficulty.upgrade(entity);
        CompoundTag once = entity.copy();
        LegacyDifficulty.upgrade(entity);
        assertEquals(once, entity);
    }

    @Test
    void anEntityWithoutADifficultyIsLeftAlone() {
        CompoundTag plain = new CompoundTag();
        plain.putString("id", "minecraft:zombie");
        CompoundTag before = plain.copy();
        LegacyDifficulty.upgrade(plain);
        assertEquals(before, plain);

        CompoundTag empty = entity(new CompoundTag());
        LegacyDifficulty.upgrade(empty);
        assertFalse(empty.getCompoundOrEmpty(LegacyDifficulty.ATTACHMENTS).contains(LegacyDifficulty.DIFFICULTY));
    }

    /** a mixin that stops applying would lose old difficulties without a word */
    @Test
    void theUpgradeRunsWhenAnEntityLoads() {
        assertTrue(Arrays.stream(Entity.class.getDeclaredMethods())
                .anyMatch(method -> method.getName().contains("upgradeDifficulty")));
    }
}
