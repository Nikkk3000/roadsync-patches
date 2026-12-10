package app.subenoeva.patches.roadsync.pairing

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * `VehiclesRepository.getVehicleCatalogs(boolean, Continuation)`.
 *
 * The pairing **Start** screen (`OnboardingPairingStartViewModel`) loads its list of motorcycle
 * models from here. Anchored on the defining class plus the unique `(boolean, Continuation) ->
 * Object` signature.
 */
internal object GetVehicleCatalogsFingerprint : Fingerprint(
    definingClass = "Lcom/drivemode/sab/common/data/vehicles/VehiclesRepository;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "Lkotlin/coroutines/Continuation;"),
)

/**
 * `VehiclesRepository.getVehicleSeries(List, Continuation)`.
 *
 * The pairing **SelectModel** screen (`OnboardingPairingSelectModelViewModel.loadVehicles`) calls
 * this with the tapped model's series label. Anchored on the class plus the unique
 * `(List, Continuation) -> Object` signature.
 */
internal object GetVehicleSeriesFingerprint : Fingerprint(
    definingClass = "Lcom/drivemode/sab/common/data/vehicles/VehiclesRepository;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/util/List;", "Lkotlin/coroutines/Continuation;"),
)

/**
 * `VehiclesRepository.getVehicles(List, List, String, Continuation)`.
 *
 * Called during `saveVehicle` after a successful BLE bond. Returning an empty list lets
 * `saveVehicle` take its `isEmpty()` fallback and persist the user-selected vehicle offline.
 */
internal object GetVehiclesFingerprint : Fingerprint(
    definingClass = "Lcom/drivemode/sab/common/data/vehicles/VehiclesRepository;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/util/List;",
        "Ljava/util/List;",
        "Ljava/lang/String;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

/**
 * `OnboardingPairingStartFragment.handleVehicleSelection(SetupVehicle)`.
 *
 * Neutralizes the sentinel guard that ignores taps on the `LocalVehicle.UNKNOWN` placeholder so
 * the offline catalog card navigates straight to the Reset/bond screen.
 */
internal object StartOnNextGuardFingerprint : Fingerprint(
    definingClass = "Lcom/drivemode/sab/onboarding/pair/OnboardingPairingStartFragment;",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/drivemode/sab/onboarding/pair/OnboardingPairingStartViewModel\$SetupVehicle;",
    ),
    strings = listOf("Tapped Ready To Pair Button"),
)

/**
 * `VehiclesRepository.getSetupPage(String, String, Continuation)`.
 *
 * Disambiguates `getSetupPage` from `getTutorialPage` (which shares the same signature) by
 * matching the cast to `ApiV2$ModelSetupPageUrl`.
 */
internal object GetSetupPageFingerprint : Fingerprint(
    definingClass = "Lcom/drivemode/sab/common/data/vehicles/VehiclesRepository;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lkotlin/coroutines/Continuation;",
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? TypeReference)?.type ==
                "Lcom/honda/roadsync/api/v2/ApiV2\$ModelSetupPageUrl;"
        } == true
    },
)
