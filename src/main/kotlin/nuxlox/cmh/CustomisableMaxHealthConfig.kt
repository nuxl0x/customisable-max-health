package nuxlox.cmh

import me.shedaniel.autoconfig.ConfigData
import me.shedaniel.autoconfig.annotation.Config
import me.shedaniel.autoconfig.annotation.ConfigEntry

@Config(name = "customisable-max-health")
class CustomisableMaxHealthConfig : ConfigData {
    @ConfigEntry.Gui.Tooltip
    var maxHealth: Double = 20.0
}