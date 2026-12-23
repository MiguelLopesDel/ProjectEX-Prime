package dev.miguellopesdel.projectex;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.resource.PathPackResources;

import java.nio.file.Path;

/**
 * Puts {@code blacklist_power_flower_from_watch} into effect.
 *
 * <p>ProjectE reads what the Watch of Flowing Time skips from a tag, which a config value cannot
 * change by itself. Power flowers are in that tag by default, and turning the option off adds a
 * built in data pack that takes them out again.
 */
@Mod.EventBusSubscriber(modid = ProjectEX.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PowerFlowerWatchPack {
	private static final String NAME = "watch_affects_power_flowers";

	private PowerFlowerWatchPack() {
	}

	@SubscribeEvent
	public static void onAddPackFinders(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.SERVER_DATA) {
			return;
		}

		Path path = ModList.get().getModFileById(ProjectEX.MOD_ID).getFile().findResource("resourcepacks", NAME);

		// The option is read in here rather than outside because this runs again on every /reload.
		event.addRepositorySource(consumer -> {
			if (!ProjectEXConfig.COMMON_SPEC.isLoaded() || ProjectEXConfig.COMMON.blacklistPowerFlowerFromWatch.get()) {
				return;
			}

			Pack pack = Pack.readMetaAndCreate(ProjectEX.MOD_ID + ":" + NAME,
					Component.literal("ProjectEX: Watch affects Power Flowers"), true,
					id -> new PathPackResources(id, true, path),
					PackType.SERVER_DATA, Pack.Position.TOP, PackSource.BUILT_IN);

			if (pack != null) {
				consumer.accept(pack);
			}
		});
	}
}
