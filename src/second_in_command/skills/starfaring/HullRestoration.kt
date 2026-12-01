package second_in_command.skills.starfaring

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.combat.MutableShipStatsAPI
import com.fs.starfarer.api.combat.ShipAPI
import com.fs.starfarer.api.impl.campaign.ids.Commodities
import com.fs.starfarer.api.impl.campaign.ids.Stats
import com.fs.starfarer.api.ui.TooltipMakerAPI
import com.fs.starfarer.api.util.Misc
import second_in_command.SCData
import second_in_command.specs.SCBaseSkillPlugin

class HullRestoration : SCBaseSkillPlugin() {

    companion object {
        var RECOVERY_PROB = 2f
        var DMOD_AVOID_CHANCE = 0.6f
        var PARTS_DROP_RATE_INCREASE_MULT = 4f
    }

    override fun getAffectsString(): String {
        return "fleet"
    }

    override fun addTooltip(data: SCData, tooltip: TooltipMakerAPI) {

        val parts = Global.getSettings().getCommoditySpec(Commodities.PARTS)
        val partsName = Misc.ucFirst(parts.name.lowercase())

        tooltip.addPara("All of your ships are almost always recoverable if lost in combat", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())
        tooltip.addPara("Ships lost in combat have a 60%% chance to avoid d-mods", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())
        tooltip.addPara("Increases the chance to find $partsName during post-battle salvage operations by 4x", 0f, Misc.getHighlightColor(), Misc.getHighlightColor(), "4x")
        tooltip.addPara("Repairing d-mods no longer requires being docked at a spaceport", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())

    }

    //Applied from the separate player skill, as d-mods are rolled while the ship is no longer considered part of the fleet
    override fun callEffectsFromSeparateSkill(stats: MutableShipStatsAPI, hullSize: ShipAPI.HullSize?, id: String?) {
        stats.dynamic.getMod(Stats.DMOD_ACQUIRE_PROB_MOD).modifyMult(id, 1f - DMOD_AVOID_CHANCE)
    }

    override fun advance(data: SCData, amount: Float?) {
        applyFleetEffects(data)
    }

    override fun onActivation(data: SCData) {
        applyFleetEffects(data)
    }

    override fun onDeactivation(data: SCData) {
        data.fleet.stats.dynamic.getMod(Stats.SHIP_RECOVERY_MOD).unmodify("sc_hull_restoration")
        data.fleet.stats.dynamic.getStat(Stats.DOMAIN_GRADE_PARTS_DROP_RATE_MULT).unmodify("sc_hull_restoration")
        if (data.isPlayer) {
            Global.getSector().playerStats.dynamic.getMod(Stats.ALLOW_RESTORE_ANYWHERE).unmodify("sc_hull_restoration")
        }
    }

    private fun applyFleetEffects(data: SCData) {
        data.fleet.stats.dynamic.getMod(Stats.SHIP_RECOVERY_MOD).modifyFlat("sc_hull_restoration", RECOVERY_PROB)
        data.fleet.stats.dynamic.getStat(Stats.DOMAIN_GRADE_PARTS_DROP_RATE_MULT).modifyMult("sc_hull_restoration", PARTS_DROP_RATE_INCREASE_MULT)
        if (data.isPlayer) {
            Global.getSector().playerStats.dynamic.getMod(Stats.ALLOW_RESTORE_ANYWHERE).modifyFlat("sc_hull_restoration", 1f)
        }
    }

}
