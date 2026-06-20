package nuxlox.cmh

import me.shedaniel.autoconfig.AutoConfig
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.entity.attribute.EntityAttributes
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.stat.Stats
import org.slf4j.LoggerFactory

object CustomisableMaxHealth : ModInitializer {
	const val MOD_ID: String = "customisable-max-health"
	lateinit var config: CustomisableMaxHealthConfig
	private set

    private val LOGGER = LoggerFactory.getLogger(MOD_ID)

	override fun onInitialize() {
		LOGGER.info("CustomisableMaxHealth initialized.")
		AutoConfig.register(CustomisableMaxHealthConfig::class.java, ::GsonConfigSerializer)
		config = AutoConfig.getConfigHolder(CustomisableMaxHealthConfig::class.java).config

		ServerPlayConnectionEvents.JOIN.register { handler, _, _ ->
			val isFirstJoin = handler.player.statHandler.getStat(Stats.CUSTOM.getOrCreateStat(Stats.LEAVE_GAME)) == 0
			applyMaxHealth(handler.player, forceMaxHealth = isFirstJoin)
		}

		ServerPlayerEvents.AFTER_RESPAWN.register { _, player, _ ->
			applyMaxHealth(player, forceMaxHealth = true)
		}

		Commands.registerCommands()
	}

	fun applyMaxHealth(player: ServerPlayerEntity, forceMaxHealth: Boolean) {
		player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)?.let { maxHealth ->
			maxHealth.baseValue = config.maxHealth

			if (forceMaxHealth) {
				player.health = player.maxHealth
			} else {
				if (player.health > player.maxHealth) {
					player.health = player.maxHealth
				}
			}

		}
	}
}
