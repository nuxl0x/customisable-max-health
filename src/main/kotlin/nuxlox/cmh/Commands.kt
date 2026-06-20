package nuxlox.cmh

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.server.command.CommandManager.argument
import net.minecraft.server.command.CommandManager.literal
import com.mojang.brigadier.arguments.DoubleArgumentType
import me.shedaniel.autoconfig.AutoConfig
import net.minecraft.text.Text
import nuxlox.cmh.CustomisableMaxHealth.applyMaxHealth
import nuxlox.cmh.CustomisableMaxHealth.config

object Commands {

    fun maxHealthCommand() {
        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
            dispatcher.register(
                literal("maxhealth")
                    .requires { source -> source.hasPermissionLevel(2) }
                    .then(literal("set")
                        .then(
                            argument("value", DoubleArgumentType.doubleArg(1.0, 1024.0))
                                .executes { context ->
                                    val newValue = DoubleArgumentType.getDouble(context, "value")

                                    config.maxHealth = newValue

                                    AutoConfig.getConfigHolder(CustomisableMaxHealthConfig::class.java).save()

                                    val source = context.source
                                    val players = source.server.playerManager.playerList
                                    players.forEach { player ->
                                        applyMaxHealth(player, forceMaxHealth = false)
                                    }

                                    source.sendFeedback({ Text.literal("Max health updated to $newValue") }, true)

                                    1
                                }
                        )
                    )
            )
        }
    }

    fun registerCommands() {
        maxHealthCommand()
    }
}