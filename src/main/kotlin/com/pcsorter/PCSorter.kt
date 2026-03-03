package com.pcsorter

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Environment(EnvType.CLIENT)
object PCSorter : ClientModInitializer {
    const val MOD_ID = "pcsorter"
    val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

    override fun onInitializeClient() {
        LOGGER.info("PCSorter initializing...")
        LOGGER.info("PCSorter initialized! Sort your Cobblemon PC visually with search & filters.")
    }
}
