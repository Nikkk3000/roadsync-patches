package app.subenoeva.patches.roadsync.pairing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.subenoeva.patches.shared.Constants.COMPATIBILITY_ROADSYNC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Lets RoadSync pair a brand-new motorcycle and reach the handlebar controls with no Google account
 * and no network — complements [app.subenoeva.patches.roadsync.login.bypassGoogleLoginPatch], which
 * only gets you into onboarding.
 */
@Suppress("unused")
val offlinePairingPatch = bytecodePatch(
    name = "Offline pairing",
    description = "Lets RoadSync pair a new motorcycle and reach the handlebar controls with no " +
        "Google account and no network, by serving the vehicle catalog locally instead of from " +
        "Honda's server. Complements \"Bypass Google login\". Control pages fall back to defaults " +
        "for the placeholder model.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ROADSYNC)

    execute {
        // getVehicles(List, List, String, Continuation): return an empty list instead of calling
        // ModelApi.listModels so saveVehicle takes its isEmpty() fallback offline.
        GetVehiclesFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )

        // getVehicleSeries(List, Continuation): return listOf(LocalVehicle.Companion.getUNKNOWN())
        // so SelectModel renders one tappable card offline.
        GetVehicleSeriesFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/drivemode/sab/common/data/vehicles/LocalVehicle;->Companion:Lcom/drivemode/sab/common/data/vehicles/LocalVehicle${'$'}Companion;
                invoke-virtual { v0 }, Lcom/drivemode/sab/common/data/vehicles/LocalVehicle${'$'}Companion;->getUNKNOWN()Lcom/drivemode/sab/common/data/vehicles/LocalVehicle;
                move-result-object v0
                invoke-static { v0 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )

        // getVehicleCatalogs(boolean, Continuation): return listOf(VehicleCatalog(placeholder, 1))
        // so the Start screen renders one tappable card offline.
        GetVehicleCatalogsFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/drivemode/sab/common/data/vehicles/LocalVehicle;->Companion:Lcom/drivemode/sab/common/data/vehicles/LocalVehicle${'$'}Companion;
                invoke-virtual { v0 }, Lcom/drivemode/sab/common/data/vehicles/LocalVehicle${'$'}Companion;->getUNKNOWN()Lcom/drivemode/sab/common/data/vehicles/LocalVehicle;
                move-result-object v0
                new-instance v1, Lcom/drivemode/sab/common/data/vehicles/VehicleCatalog;
                const/4 v2, 0x1
                invoke-direct { v1, v0, v2 }, Lcom/drivemode/sab/common/data/vehicles/VehicleCatalog;-><init>(Lcom/drivemode/sab/common/data/vehicles/LocalVehicle;I)V
                invoke-static { v1 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )

        // Neutralize the sentinel guard in handleVehicleSelection so tapping the placeholder card
        // navigates on to the Reset/bond screen.
        val guard = StartOnNextGuardFingerprint.method
        val instructions = guard.implementation!!.instructions
        val ifIndex = instructions.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        val register = (instructions[ifIndex] as OneRegisterInstruction).registerA
        guard.addInstructions(ifIndex, "const/4 v$register, 0x0")

        // getSetupPage(String, String, Continuation): return a local Pair<Uri, String> with static
        // HTML instructions instead of calling ModelApi over gRPC.
        GetSetupPageFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "https://localhost/"
                invoke-static { v0 }, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
                move-result-object v0
                const-string v1, "<html><body><h2>Pairing mode</h2><p>Put the motorcycle into BTU pairing mode, then start the scan.</p></body></html>"
                new-instance v2, Lkotlin/Pair;
                invoke-direct { v2, v0, v1 }, Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                return-object v2
            """,
        )
    }
}
