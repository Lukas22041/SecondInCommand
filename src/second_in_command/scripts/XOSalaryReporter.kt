package second_in_command.scripts

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.campaign.econ.MonthlyReport
import com.fs.starfarer.api.campaign.listeners.EconomyTickListener
import com.fs.starfarer.api.impl.campaign.shared.SharedData
import com.fs.starfarer.api.impl.campaign.tutorial.TutorialMissionIntel
import com.fs.starfarer.api.ui.TooltipMakerAPI
import com.fs.starfarer.api.util.Misc
import second_in_command.SCUtils
import second_in_command.misc.SCXOSalary

class XOSalaryReporter : EconomyTickListener {

    companion object {
        const val NODE_ID = "sc_node_id_xo_payroll"
    }

    override fun reportEconomyTick(iterIndex: Int) {
        if (!SCXOSalary.isEnabled()) return
        if (TutorialMissionIntel.isTutorialInProgress()) return

        val data = SCUtils.getPlayerData()
        val officers = data.getAssignedOfficers().filterNotNull()
        if (officers.isEmpty()) return

        val numIter = Global.getSettings().getFloat("economyIterPerMonth")
        val f = 1f / numIter

        val report = SharedData.getData().currentReport

        val fleetNode = report.getNode(MonthlyReport.FLEET)
        fleetNode.name = "Fleet"
        fleetNode.custom = MonthlyReport.FLEET
        fleetNode.tooltipCreator = report.monthlyReportTooltip

        val xoNode = report.getNode(fleetNode, NODE_ID)
        xoNode.name = "Executive officer payroll"
        xoNode.custom = NODE_ID
        xoNode.icon = Global.getSettings().getSpriteName("income_report", "officers")
        xoNode.tooltipCreator = PayrollTooltip()

        for (officer in officers) {
            val spent = SCXOSalary.getSpentSkillPoints(officer)
            val salary = SCXOSalary.getSalary(officer, true, spent)
            if (salary <= 0f) continue

            val oNode = report.getNode(xoNode, "sc_xo_${officer.person.id}")
            oNode.name = "${officer.person.nameString} (${officer.getAptitudePlugin().name})"
            oNode.upkeep += salary * f
            oNode.custom = NODE_ID
            oNode.icon = officer.person.portraitSprite
            oNode.tooltipCreator = OfficerTooltip(spent)
        }
    }

    override fun reportEconomyMonthEnd() {

    }

    class PayrollTooltip : TooltipMakerAPI.TooltipCreator {
        override fun isTooltipExpandable(tooltipParam: Any?) = false
        override fun getTooltipWidth(tooltipParam: Any?) = 450f
        override fun createTooltip(tooltip: TooltipMakerAPI, expanded: Boolean, tooltipParam: Any?) {
            tooltip.addPara("Each executive officer receives a base salary of %s credits per month, plus %s credits for every skill point spent. " +
                    "Executive officers only receive a salary while they are assigned.", 0f,
                Misc.getHighlightColor(), Misc.getWithDGS(SCXOSalary.BASE_SALARY), Misc.getWithDGS(SCXOSalary.SALARY_PER_SKILL_POINT))
        }
    }

    class OfficerTooltip(var spentSkillPoints: Int) : TooltipMakerAPI.TooltipCreator {
        override fun isTooltipExpandable(tooltipParam: Any?) = false
        override fun getTooltipWidth(tooltipParam: Any?) = 450f
        override fun createTooltip(tooltip: TooltipMakerAPI, expanded: Boolean, tooltipParam: Any?) {
            SCXOSalary.addSalaryTooltip(tooltip, spentSkillPoints)
        }
    }

}
