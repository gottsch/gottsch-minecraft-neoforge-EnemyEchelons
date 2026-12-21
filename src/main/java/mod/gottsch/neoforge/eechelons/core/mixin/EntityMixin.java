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
package mod.gottsch.neoforge.eechelons.core.mixin;

import mod.gottsch.neoforge.eechelons.core.data.LegacyDifficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Upgrades a difficulty saved on 1.21.1 before the entity reads its data. No event has the saved data of a mob loaded
 * from a chunk.
 *
 * @author Mark Gottschling on 12/19/2026
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "load", at = @At("HEAD"))
    private void eechelonsapi$upgradeDifficulty(ValueInput input, CallbackInfo ci) {
        if (input instanceof TagValueInput) {
            LegacyDifficulty.upgrade(((ITagValueInputMixin) input).eechelonsapi$getInput());
        }
    }
}
