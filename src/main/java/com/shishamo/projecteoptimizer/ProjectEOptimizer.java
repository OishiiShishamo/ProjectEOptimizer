package com.shishamo.projecteoptimizer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraftforge.fml.common.Mod;

@Mod(ProjectEOptimizer.MOD_ID)
public final class ProjectEOptimizer {
    public static final String MOD_ID = "projecteoptimizer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public ProjectEOptimizer() {
        LOGGER.info("ProjectE Optimizer loaded (ProjectExpansion/TeamProjectE mixins are conditionally enabled)");
    }
}
