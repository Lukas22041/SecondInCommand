package second_in_command.misc

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.ui.LabelAPI
import com.fs.starfarer.api.ui.TooltipMakerAPI
import com.fs.starfarer.api.util.Misc
import second_in_command.specs.SCOfficer

object SCXOSalary {

    const val BASE_SALARY = 1000f
    const val SALARY_PER_SKILL_POINT = 500f

    fun isEnabled() = Misc.isExtended()

    fun getPopulatedSystemsMult() = Global.getSettings().getFloat("officerSalaryMultInPopulatedSystems")

    fun getSpentSkillPoints(officer: SCOfficer) = officer.activeSkillIDs.size

    fun getFullSalary(spentSkillPoints: Int) : Float {
        return BASE_SALARY + spentSkillPoints * SALARY_PER_SKILL_POINT
    }

    fun getSalaryIfAssigned(spentSkillPoints: Int, checkIfInPopulatedSystem: Boolean) : Float {
        if (!isEnabled()) return 0f
        var salary = getFullSalary(spentSkillPoints)
        if (checkIfInPopulatedSystem && Misc.isInCivilizedSpace()) {
            salary *= getPopulatedSystemsMult()
        }
        return salary
    }

    fun getSalary(officer: SCOfficer, checkIfInPopulatedSystem: Boolean, spentSkillPoints: Int = getSpentSkillPoints(officer)) : Float {
        if (!isEnabled() || !officer.isAssigned()) return 0f
        return getSalaryIfAssigned(spentSkillPoints, checkIfInPopulatedSystem)
    }

    fun updateLabel(label: LabelAPI, spentSkillPoints: Int, isAssigned: Boolean) {
        val salary = Misc.getDGSCredits(if (isAssigned) getSalaryIfAssigned(spentSkillPoints, true) else 0f)
        val text = " - Monthly salary: $salary"
        if (label.text != text) {
            label.text = text
            label.setHighlight(salary)
            label.setHighlightColors(Misc.getHighlightColor())
            label.autoSizeToWidth(label.computeTextWidth(text))
        }
        label.setHighlightOnMouseover(true)
    }

    fun createLabel(element: TooltipMakerAPI, isAssigned: Boolean, spentSkillPoints: () -> Int) : LabelAPI {
        val label = element.addPara("", 0f, Misc.getTextColor(), Misc.getHighlightColor())
        updateLabel(label, spentSkillPoints(), isAssigned)
        element.addTooltip(label, TooltipMakerAPI.TooltipLocation.ABOVE, 450f) { tooltip ->
            addSalaryTooltip(tooltip, spentSkillPoints())
        }
        return label
    }

    fun addSalaryTooltip(tooltip: TooltipMakerAPI, spentSkillPoints: Int) {
        val full = getFullSalary(spentSkillPoints)
        val mult = getPopulatedSystemsMult()
        val reduced = full * mult

        tooltip.addPara("This executive officer will receive their full salary of %s only when outside of the populated systems. " +
                "When operating in civilized space, they will receive %s of their salary, or %s per month.", 0f,
            Misc.getHighlightColor(), Misc.getDGSCredits(full), "${Math.round(100f * mult)}%", Misc.getDGSCredits(reduced))

        tooltip.addPara("Each executive officer receives a base salary of %s credits per month, plus %s credits for every skill point spent.", 10f,
            Misc.getHighlightColor(), Misc.getWithDGS(BASE_SALARY), Misc.getWithDGS(SALARY_PER_SKILL_POINT))

        tooltip.addPara("Executive officers only receive a salary while they are assigned. ", 10f)
    }

}
