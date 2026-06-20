package nuxlox.cmh

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import me.shedaniel.autoconfig.AutoConfig
import net.minecraft.client.MinecraftClient
import net.minecraft.util.ActionResult

class ModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> {
        val configHolder = AutoConfig.getConfigHolder(CustomisableMaxHealthConfig::class.java)

        configHolder.registerSaveListener { _, _ ->
            MinecraftClient.getInstance().server?.let { currentServer ->
                val players = currentServer.playerManager.playerList
                players.forEach { player ->
                    CustomisableMaxHealth.applyMaxHealth(player, forceMaxHealth = false)
                }
            }
            ActionResult.SUCCESS
        }

        return ConfigScreenFactory { parent ->
            AutoConfig.getConfigScreen(CustomisableMaxHealthConfig::class.java, parent).get()
        }
    }
}