package net.denlille.bounded_worlds;

import com.mojang.logging.LogUtils;
import net.denlille.bounded_worlds.config.ConfigFolder;
import net.denlille.bounded_worlds.config.ModConfigs;
import net.denlille.bounded_worlds.config.RequirementsConfig;
import net.denlille.bounded_worlds.event.WorldBorderHandler;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(BoundedWorlds.MODID)
public class BoundedWorlds {

    public static final String MODID = "bounded_worlds";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BoundedWorlds(ModContainer container) {
        // Folder + legacy file moves first, then the TOML->JSON migration —
        // all before NeoForge loads/corrects the TOML, while old keys are readable
        ConfigFolder.setup();
        RequirementsConfig.migrateIfNeeded();

        container.registerConfig(ModConfig.Type.COMMON, ModConfigs.SPEC,
                ConfigFolder.FOLDER_NAME + "/common.toml");
        NeoForge.EVENT_BUS.register(new WorldBorderHandler());
    }
}
