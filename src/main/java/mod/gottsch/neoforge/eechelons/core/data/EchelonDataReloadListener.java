/*
 * This file is part of  Enemy Echelons API.
 * Copyright (c) 2026 Mark Gottschling (gottsch)
 *
 * Enemy Echelons API is free software: you can redistribute it and/or modify
 * it under the terms of the Open Software Licence 3.0.
 *
 * Enemy Echelons API is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * Open Software Licence 3.0 for more details.
 *
 * You should have received a copy of the Open Software Licence
 * along with Enemy Echelons. If not, see <https://www.tldrlegal.com/license/open-software-licence-3-0>.
 */
package mod.gottsch.neoforge.eechelons.core.data;

import com.google.gson.JsonElement;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Reads every json file in a data folder on server start and on /reload, and hands them to a handler.
 * @author Mark Gottschling on 11/03/2026
 */
public class EchelonDataReloadListener extends SimpleJsonResourceReloadListener<JsonElement> {
    private final Consumer<Map<Identifier, JsonElement>> handler;

    // 26.1: the listener decodes through a codec and lists files with a FileToIdConverter; the
    // pass-through JSON codec keeps the raw files for EchelonDataLoader, and json(directory) still
    // scans sub-folders (echelons/exclusions)
    public EchelonDataReloadListener(String directory, Consumer<Map<Identifier, JsonElement>> handler) {
        super(ExtraCodecs.JSON, FileToIdConverter.json(directory));
        this.handler = handler;
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        handler.accept(files);
    }
}
