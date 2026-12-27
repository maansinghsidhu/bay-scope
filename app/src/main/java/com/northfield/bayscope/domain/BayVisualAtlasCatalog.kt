package com.northfield.bayscope.domain

/**
 * Mode selector for the Interactive Bay Atlas screen.
 */
enum class BayAtlasMode(val label: String) {
    LEAK_WHEEL("Fluid Leaks"),
    SPARK_PLUGS("Spark Plugs"),
    SERPENTINE_BELT("Belt Wear"),
}

/**
 * Engine-bay fluid leak signature for the radial color & viscosity wheel.
 */
data class FluidLeakProfile(
    val id: String,
    val name: String,
    val colorHex: Long,
    val sheenColorHex: Long,
    val viscosityLabel: String,
    val smellAndFeel: String,
    val commonOrigins: List<String>,
    val severity: SeverityLevel,
    val immediateAction: String,
)

/**
 * Spark-plug insulator and electrode visual deposit pattern.
 */
data class SparkPlugCondition(
    val id: String,
    val name: String,
    val insulatorTintHex: Long,
    val depositHex: Long,
    val gapAppearance: String,
    val diagnosis: String,
    val linkedDtcs: List<String>,
    val severity: SeverityLevel,
    val correctiveSteps: List<String>,
)

/**
 * Deterministic serpentine belt visual wear fault-tree node.
 */
data class BeltWearCondition(
    val id: String,
    val name: String,
    val visualCue: String,
    val rootCause: String,
    val severity: SeverityLevel,
    val actionChecklist: List<String>,
)

/**
 * Offline engine-bay physical wear reference atlas.
 */
object BayVisualAtlasCatalog {

    val fluidLeaks: List<FluidLeakProfile> = listOf(
        FluidLeakProfile(
            id = "oil",
            name = "Engine Oil",
            colorHex = 0xFF7A4B12,
            sheenColorHex = 0xFFB87624,
            viscosityLabel = "Thick / Amber to Black",
            smellAndFeel = "Slick, persistent oily film; faint burnt petroleum odor.",
            commonOrigins = listOf(
                "Valve cover gasket & spark-plug tube seals",
                "Oil filter housing O-ring or drain plug washer",
                "Oil pan perimeter or rear main seal",
            ),
            severity = SeverityLevel.CAUTION,
            immediateAction = "Check dipstick before driving; top up OEM grade and clean residue to trace source.",
        ),
        FluidLeakProfile(
            id = "coolant",
            name = "Coolant / Antifreeze",
            colorHex = 0xFF1EB980,
            sheenColorHex = 0xFF63E6BE,
            viscosityLabel = "Thin / Sweet & Slightly Slippery",
            smellAndFeel = "Sweet glycol smell; leaves chalky green, pink, or orange crust when dry.",
            commonOrigins = listOf(
                "Water pump weep hole or thermostat housing",
                "Upper/lower radiator hose clamps & plastic T-fittings",
                "Radiator end-tank crimp seam",
            ),
            severity = SeverityLevel.CRITICAL,
            immediateAction = "Check overflow tank COLD ONLY. Never open radiator cap while hot.",
        ),
        FluidLeakProfile(
            id = "atf",
            name = "ATF / Transmission",
            colorHex = 0xFFC92A42,
            sheenColorHex = 0xFFFF6B81,
            viscosityLabel = "Medium-Thin / Bright Cherry to Dark Red",
            smellAndFeel = "Sweet chemical petroleum scent; stains cardboard bright red/pink.",
            commonOrigins = listOf(
                "Transmission cooler lines at radiator",
                "Pan gasket or axle output shaft seals",
                "Electrical bulkhead sleeve O-ring",
            ),
            severity = SeverityLevel.CRITICAL,
            immediateAction = "Low ATF causes slip and rapid clutch burn; check fluid level per OEM temp procedure.",
        ),
        FluidLeakProfile(
            id = "brake",
            name = "Brake Fluid",
            colorHex = 0xFFD9B24C,
            sheenColorHex = 0xFFF5DF9D,
            viscosityLabel = "Clear-Gold / Slick & Paint-Corrosive",
            smellAndFeel = "Sharp alcohol-like glycol odor; eats paint if left on painted fenders.",
            commonOrigins = listOf(
                "Caliper piston dust boot or banjo copper washers",
                "Rear wheel cylinder or rusted hard brake lines",
                "Master cylinder booster flange",
            ),
            severity = SeverityLevel.CRITICAL,
            immediateAction = "DO NOT DRIVE if pedal feels soft or reservoir drops below MIN.",
        ),
        FluidLeakProfile(
            id = "power_steering",
            name = "Power Steering",
            colorHex = 0xFFB04A2E,
            sheenColorHex = 0xFFE67E5A,
            viscosityLabel = "Medium / Reddish-Amber & Foamy",
            smellAndFeel = "Hydraulic oil smell; often paired with pump whine during turns.",
            commonOrigins = listOf(
                "High-pressure crimped hose fitting",
                "Steering rack end-bellows seals",
                "Reservoir return hose clamp",
            ),
            severity = SeverityLevel.CAUTION,
            immediateAction = "Check level and bleed air; avoid holding steering at full lock.",
        ),
        FluidLeakProfile(
            id = "fuel",
            name = "Raw Fuel (Gasoline/Diesel)",
            colorHex = 0xFFE8C547,
            sheenColorHex = 0xFFFFF3BF,
            viscosityLabel = "Water-Thin / Evaporates Rapidly",
            smellAndFeel = "Unmistakable sharp fuel vapor odor; rainbow sheen on wet concrete.",
            commonOrigins = listOf(
                "Injector rail O-rings & quick-connect fittings",
                "High-pressure fuel pump flange",
                "Rusted tank feed or return line",
            ),
            severity = SeverityLevel.CRITICAL,
            immediateAction = "FIRE HAZARD — DO NOT START ENGINE until leak is repaired and vapor clears.",
        ),
        FluidLeakProfile(
            id = "ac_water",
            name = "A/C Condenser Water",
            colorHex = 0xFF3FA2C4,
            sheenColorHex = 0xFFA5D8EB,
            viscosityLabel = "Pure Water / Zero Sheen",
            smellAndFeel = "Odorless, clear, evaporates cleanly leaving zero stain.",
            commonOrigins = listOf(
                "Passenger-side firewall evaporator drain tube",
            ),
            severity = SeverityLevel.ADVISORY,
            immediateAction = "Normal A/C dehumidification condensation; no repair required.",
        ),
    )

    val sparkPlugConditions: List<SparkPlugCondition> = listOf(
        SparkPlugCondition(
            id = "normal",
            name = "Normal Tan / Light Gray",
            insulatorTintHex = 0xFFD9C7AE,
            depositHex = 0xFF9C8B75,
            gapAppearance = "Clean electrodes with light tan or pale gray ceramic nose.",
            diagnosis = "Balanced air-fuel ratio, healthy heat range, and clean oil control.",
            linkedDtcs = emptyList(),
            severity = SeverityLevel.ADVISORY,
            correctiveSteps = listOf(
                "Verify electrode gap matches under-hood emission label.",
                "Torque dry or per OEM spec without over-tightening tapered seats.",
            ),
        ),
        SparkPlugCondition(
            id = "carbon_fouled",
            name = "Dry Black Carbon Soot",
            insulatorTintHex = 0xFF424549,
            depositHex = 0xFF1F2124,
            gapAppearance = "Velvety dry black soot coating ceramic nose and ground strap.",
            diagnosis = "Rich fuel mixture, weak ignition spark, clogged air filter, or excessive short-trip idling.",
            linkedDtcs = listOf("P0172", "P0175", "P0300", "P0128"),
            severity = SeverityLevel.CAUTION,
            correctiveSteps = listOf(
                "Inspect fuel trims for negative LTFT and check stuck-open EVAP purge.",
                "Verify thermostat warm-up slope so engine leaves cold enrichment.",
                "Check air filter and ignition coil secondary resistance.",
            ),
        ),
        SparkPlugCondition(
            id = "oil_fouled",
            name = "Wet Glossy Oil Fouling",
            insulatorTintHex = 0xFF3A3129,
            depositHex = 0xFF120E0A,
            gapAppearance = "Wet black oil glaze on threads, shell, and electrode tip.",
            diagnosis = "Oil bypassing valve-stem seals, worn piston rings, or leaking valve-cover plug tube seal.",
            linkedDtcs = listOf("P0301", "P0302", "P0303", "P0304", "P0420"),
            severity = SeverityLevel.CRITICAL,
            correctiveSteps = listOf(
                "Check if oil sits ABOVE the plug hex in the tube (valve cover seal vs internal rings).",
                "Perform dry/wet cylinder compression test if oil is on the firing tip only.",
                "Check PCV valve for stuck-closed crankcase pressure buildup.",
            ),
        ),
        SparkPlugCondition(
            id = "ash_deposits",
            name = "Crusty White / Tan Ash",
            insulatorTintHex = 0xFFE8E3D9,
            depositHex = 0xFFC4B69C,
            gapAppearance = "Chalky encrusted ash bridging or flaking off the ground electrode.",
            diagnosis = "Gradual oil or fuel-additive ash buildup burning inside the combustion chamber.",
            linkedDtcs = listOf("P0300", "P0420"),
            severity = SeverityLevel.CAUTION,
            correctiveSteps = listOf(
                "Monitor engine oil consumption between intervals.",
                "Replace fouled plug set and verify PCV system flow.",
            ),
        ),
        SparkPlugCondition(
            id = "overheated",
            name = "Blistered White / Eroded",
            insulatorTintHex = 0xFFF7F7F7,
            depositHex = 0xFFDEE2E6,
            gapAppearance = "Stark chalk-white porcelain with pitted or melted electrode corners.",
            diagnosis = "Sustained lean mixture, wrong plug heat range (too hot), or cooling-system overheat.",
            linkedDtcs = listOf("P0171", "P0174", "P0300"),
            severity = SeverityLevel.CRITICAL,
            correctiveSteps = listOf(
                "Check positive LTFT for vacuum leak or weak fuel delivery immediately.",
                "Confirm OEM plug heat-range part number and cooling system health.",
            ),
        ),
        SparkPlugCondition(
            id = "coolant_washed",
            name = "Steam-Cleaned / Rust Tint",
            insulatorTintHex = 0xFFEDE4DC,
            depositHex = 0xFFA65A38,
            gapAppearance = "Unusually spotless washed ceramic on 1-2 plugs with faint rust tint.",
            diagnosis = "Coolant entering combustion chamber (head gasket or cracked head) steam-cleaning the plug.",
            linkedDtcs = listOf("P0301", "P0302", "P0303", "P0304"),
            severity = SeverityLevel.CRITICAL,
            correctiveSteps = listOf(
                "Perform cooling system pressure test and combustion-gas block test.",
                "Inspect engine oil cap for milky milkshake emulsion.",
            ),
        ),
    )

    val beltWearConditions: List<BeltWearCondition> = listOf(
        BeltWearCondition(
            id = "healthy",
            name = "Clean Crisp V-Ribs",
            visualCue = "Even matte rubber ribs, sharp grooves, zero glaze or fraying.",
            rootCause = "Normal tensioner damping and pulley alignment.",
            severity = SeverityLevel.ADVISORY,
            actionChecklist = listOf(
                "Re-inspect every 15,000 miles or during oil changes.",
            ),
        ),
        BeltWearCondition(
            id = "cracking",
            name = "Transverse Rib Cracking",
            visualCue = "Multiple cracks across the underside V-ribs (> 3 cracks per inch).",
            rootCause = "Heat-aged EPDM rubber hardening and tension flex fatigue.",
            severity = SeverityLevel.CAUTION,
            actionChecklist = listOf(
                "Replace serpentine belt soon before strand separation.",
                "Spin idler and tensioner bearings by hand for roughness when belt is off.",
            ),
        ),
        BeltWearCondition(
            id = "glazed",
            name = "Glazed / Shiny Backside",
            visualCue = "Mirror-smooth polished backing or shiny rib sidewalls paired with chirp.",
            rootCause = "Belt slippage from weak spring tensioner or oil/coolant drip.",
            severity = SeverityLevel.CAUTION,
            actionChecklist = listOf(
                "Check alternator charging voltage (13.6-14.7 V) under accessory load.",
                "Fix upstream oil/coolant drip before fitting new belt.",
                "Verify automatic tensioner travel marks.",
            ),
        ),
        BeltWearCondition(
            id = "frayed",
            name = "Edge Fraying / Cord Thread",
            visualCue = "Fuzzy cord threads peeling off outer belt edge.",
            rootCause = "Misaligned pulley (power steering, A/C, or harmonic balancer wobble).",
            severity = SeverityLevel.CRITICAL,
            actionChecklist = listOf(
                "Sight along pulley faces for axial offset or bent bracket.",
                "Check crankshaft harmonic balancer rubber ring for separation.",
            ),
        ),
        BeltWearCondition(
            id = "chunking",
            name = "Missing Rib Chunks",
            visualCue = "Gaps where rib rubber tore clean down to reinforcement cord.",
            rootCause = "Imminent belt snap — risk of sudden alternator, water-pump, and steering loss.",
            severity = SeverityLevel.CRITICAL,
            actionChecklist = listOf(
                "Replace belt immediately; inspect all grooved pulleys for lodged debris.",
                "Replace weak belt tensioner as a pair.",
            ),
        ),
    )
}
