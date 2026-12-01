package second_in_command.skills.improvisation

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.combat.MutableShipStatsAPI
import com.fs.starfarer.api.combat.ShipAPI
import com.fs.starfarer.api.combat.ShipVariantAPI
import com.fs.starfarer.api.impl.campaign.ids.Stats
import com.fs.starfarer.api.impl.campaign.ids.Tags
import com.fs.starfarer.api.ui.TooltipMakerAPI
import com.fs.starfarer.api.util.Misc
import second_in_command.SCData
import second_in_command.specs.SCBaseSkillPlugin

class DerelictFortifications : SCBaseSkillPlugin() {

    override fun getAffectsString(): String {
        return "all ships in the fleet"
    }

    override fun addTooltip(data: SCData, tooltip: TooltipMakerAPI) {

        tooltip.addPara("+10 armor for damage reduction calculations only per d-mod (maximum effect at 5)", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())
        tooltip.addPara("+3%% armor and hitpoints per d-mod (maximum effect at 5)", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())
        tooltip.addPara("+10%% faster in-combat weapon and engine repairs per d-mod (maximum effect at 5)", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())
        tooltip.addPara("Reduces most negative effects of d-mods by 20%%*", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())
        tooltip.addPara("Ships with d-mods gain new d-mods (up to 5), afterwards their d-mods periodically change", 0f, Misc.getHighlightColor(), Misc.getHighlightColor())

        tooltip.addSpacer(10f)

        tooltip.addPara("*This effect stacks multiplicatively with others of the same kind", 0f, Misc.getGrayColor(), Misc.getHighlightColor(), "multiplicatively")

    }

    override fun applyEffectsBeforeShipCreation(data: SCData, stats: MutableShipStatsAPI, variant: ShipVariantAPI, hullSize: ShipAPI.HullSize?, id: String?) {

        var dmods = 0
        var dmodSpecs = Global.getSettings().allHullModSpecs.filter { it.hasTag(Tags.HULLMOD_DMOD) }
        var hmods = variant.permaMods
        for (hmod in hmods) {
            if (dmodSpecs.map { it.id }.contains(hmod)) {
                dmods += 1
            }
        }

        dmods = dmods.coerceIn(0, 5)

        var bonus = 3f * dmods

        stats.armorBonus.modifyPercent(id, bonus)
        stats.hullBonus.modifyPercent(id, bonus)

        val repairBonus = 10f * dmods
        val repairTimeMult = 1f / ((100f + repairBonus) / 100f)
        stats.combatWeaponRepairTimeMult.modifyMult(id, repairTimeMult)
        stats.combatEngineRepairTimeMult.modifyMult(id, repairTimeMult)


        stats.dynamic.getStat(Stats.DMOD_EFFECT_MULT).modifyMult(id, 0.80f)
        Preservation.reapplyDmods(variant, hullSize, stats)
        stats!!.effectiveArmorBonus.modifyFlat(id, 10f * dmods)

    }

    override fun applyEffectsAfterShipCreation(data: SCData, ship: ShipAPI, variant: ShipVariantAPI, id: String?) {

    }

    override fun advance(data: SCData, amunt: Float?) {

    }

    override fun onActivation(data: SCData) {

    }

    override fun onDeactivation(data: SCData) {

    }


}