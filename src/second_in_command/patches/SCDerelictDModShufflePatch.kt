package second_in_command.patches

import com.fs.starfarer.api.characters.MutableCharacterStatsAPI
import com.fs.starfarer.api.impl.campaign.ids.Skills
import com.fs.starfarer.api.impl.campaign.skills.FieldRepairsScript
import patchlib.api.context.MethodCallContext
import patchlib.api.match.ClassMatch
import patchlib.api.match.MethodMatch
import patchlib.api.patch.Patch
import patchlib.api.patch.RedirectMethodCall
import second_in_command.SCUtils

/** Vanilla's FieldRepairsScript only shuffles d-mods if the player has the vanilla Derelict Operations skill.
 * Makes that check also pass while SiC's Derelict Operations or Derelict Fortifications skill is active. */
@Patch(target = ClassMatch(type = FieldRepairsScript::class))
object SCDerelictDModShufflePatch {

    @JvmStatic
    @RedirectMethodCall(
        target = MethodMatch(methodName = "advance", parameterCount = 1),
        call = MethodMatch(methodName = "getSkillLevel", parameterCount = 1),
        owner = ClassMatch(subtype = MutableCharacterStatsAPI::class))
    fun redirectGetSkillLevel(context: MethodCallContext) {
        val level = context.call() as Float
        context.setResult(level)

        if (level > 0f) return
        if (context.getCallArg(0) != Skills.DERELICT_CONTINGENT) return

        val data = SCUtils.getPlayerData()
        if (data.isSkillActive("sc_improvisation_derelict_operations") || data.isSkillActive("sc_improvisation_derelict_fortifications")) {
            context.setResult(1f)
        }
    }

}
