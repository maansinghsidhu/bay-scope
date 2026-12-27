package com.northfield.bayscope.domain

/**
 * Offline SAE J2012 P/B/C/U fault-code decoder with curated real-world definitions
 * and deterministic structural decoding for any valid 5-character code.
 */
object ObdDtcCatalog {

    private val dtcRegex = Regex("^[PBCU][0-3][0-9A-F]{3}$")

    val featuredCodes: List<String> = listOf(
        "P0171",
        "P0300",
        "P0420",
        "P0128",
        "P0455",
        "C0035",
        "B0100",
        "U0100",
    )

    val catalog: List<DtcDefinition> = listOf(
        DtcDefinition(
            code = "P0171",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Fuel & Air Metering (Bank 1)",
            title = "System Too Lean (Bank 1)",
            summary = "PCM detects excessive positive fuel trim (+18% or higher) to maintain stoichiometric AFR.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Drivable short term; avoid heavy load or towing to prevent lean misfire.",
            likelyCauses = listOf(
                LikelyCause("Unmetered Vacuum Leak", 42, "Listen for hiss around PCV hoses, intake boot, and gasket."),
                LikelyCause("Contaminated MAF Sensor", 26, "Inspect hot-wire element for oil film or debris."),
                LikelyCause(
                    "Weak Fuel Delivery / Pressure",
                    20,
                    "Check fuel rail pressure under load and clogged filter.",
                ),
                LikelyCause("Exhaust Leak Before Upstream O2", 12, "Inspect manifold flange and flex pipe for soot."),
            ),
            verificationSteps = listOf(
                "Compare STFT + LTFT at idle vs 2,500 RPM: trims dropping at higher RPM confirm a vacuum leak.",
                "Inspect intake accordion hose and PCV valve grommet for splits.",
                "Check Bank 1 vs Bank 2 trims on V6/V8 engines to isolate single-bank vs shared air/fuel faults.",
            ),
            freezeFrameFocus = "STFT B1, LTFT B1, MAF g/s, Fuel Rail Pressure",
        ),
        DtcDefinition(
            code = "P0172",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Fuel & Air Metering (Bank 1)",
            title = "System Too Rich (Bank 1)",
            summary = "PCM pulls back fuel aggressively (negative LTFT) due to excess fuel or restricted airflow.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Avoid prolonged idling or driving; excess fuel washes cylinder walls " +
                "and overheats cat.",
            likelyCauses = listOf(
                LikelyCause(
                    "Leaking Fuel Injector / High Pressure",
                    36,
                    "Check fuel trim at hot idle and spark plugs.",
                ),
                LikelyCause("Skewed MAF or MAP Sensor", 28, "Verify barometric pressure key-on engine-off."),
                LikelyCause("Stuck-Open EVAP Purge Valve", 22, "Pinch purge line briefly to see if STFT recovers."),
                LikelyCause("Restricted Air Filter or Fouled Plugs", 14, "Inspect airbox and pull Bank 1 spark plugs."),
            ),
            verificationSteps = listOf(
                "Inspect spark plugs for dry black soot fouling (carbon).",
                "Check oil dipstick for raw fuel odor or elevated level.",
                "Verify coolant temp reads accurately so PCM exits cold enrichment.",
            ),
            freezeFrameFocus = "STFT B1, LTFT B1, ECT, Upstream O2 Voltage",
        ),
        DtcDefinition(
            code = "P0174",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Fuel & Air Metering (Bank 2)",
            title = "System Too Lean (Bank 2)",
            summary = "Bank 2 air-fuel mixture stays lean beyond adaptive trim limit.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Safe for gentle transit; repair promptly before catalytic converter overheating.",
            likelyCauses = listOf(
                LikelyCause("Bank 2 Intake / Gasket Leak", 40, "Smoke test intake plenum and Bank 2 runners."),
                LikelyCause("Shared MAF / Intake Boot Tear", 30, "Check if P0171 is also present for shared intake."),
                LikelyCause("Bank 2 Injector Restriction", 18, "Listen with mechanic stethoscope and balance test."),
                LikelyCause("Exhaust Leak Upstream of B2S1", 12, "Check manifold studs and gasket seams."),
            ),
            verificationSteps = listOf(
                "Check whether P0171 co-occurs; dual-bank lean points to MAF, fuel pump, or common vacuum.",
                "Inspect brake booster check valve and intake plenum gaskets.",
            ),
            freezeFrameFocus = "STFT B2, LTFT B2, STFT B1, LTFT B1",
        ),
        DtcDefinition(
            code = "P0300",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Ignition System / Misfire",
            title = "Random / Multiple Cylinder Misfire Detected",
            summary = "Crankshaft position sensor detected irregular combustion acceleration " +
                "across multiple cylinders.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "If MIL is flashing, stop driving immediately to protect the catalytic converter.",
            likelyCauses = listOf(
                LikelyCause(
                    "Worn Spark Plugs or Coil Boots",
                    35,
                    "Pull plugs to inspect gap, ceramic cracks, and fouling.",
                ),
                LikelyCause(
                    "Large Vacuum Leak / Lean Condition",
                    25,
                    "Correlate with P0171/P0174 and high positive LTFT.",
                ),
                LikelyCause("Low Fuel Pressure or Contaminated Fuel", 22, "Verify rail pressure and fuel quality."),
                LikelyCause("Timing Jump / Low Compression", 18, "Perform relative compression or leak-down test."),
            ),
            verificationSteps = listOf(
                "Inspect spark plug insulators for carbon tracking lines and check electrode gap.",
                "Review freeze-frame RPM, load, and fuel trims to separate ignition vs fuel starvation.",
                "Check battery/alternator voltage stability; low voltage weakens coil dwell.",
            ),
            freezeFrameFocus = "Engine RPM, Load %, STFT/LTFT, Coolant Temp",
        ),
        DtcDefinition(
            code = "P0301",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Ignition System / Misfire",
            title = "Cylinder 1 Misfire Detected",
            summary = "Combustion contribution on Cylinder 1 fell below misfire threshold.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "Avoid high throttle or flashing MIL; raw fuel damages exhaust catalysts.",
            likelyCauses = listOf(
                LikelyCause(
                    "Cylinder 1 Ignition Coil / Plug",
                    52,
                    "Swap Coil #1 to Cylinder #2 and see if code moves.",
                ),
                LikelyCause("Cylinder 1 Fuel Injector", 24, "Check injector resistance and spray pattern."),
                LikelyCause("Valve Cover Oil Leak into Plug Well", 14, "Inspect boot tip for wet engine oil pooling."),
                LikelyCause("Mechanical Compression Loss", 10, "Test dry/wet compression on Cylinder 1."),
            ),
            verificationSteps = listOf(
                "Pull Cylinder 1 spark plug and match deposit state in Bay Atlas.",
                "Perform coil-swap test with adjacent cylinder before buying parts.",
            ),
            freezeFrameFocus = "Misfire Counter C1, RPM, Load %, LTFT",
        ),
        DtcDefinition(
            code = "P0302",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Ignition System / Misfire",
            title = "Cylinder 2 Misfire Detected",
            summary = "Combustion contribution on Cylinder 2 fell below threshold.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "Limit driving; flashing MIL requires immediate stop.",
            likelyCauses = listOf(
                LikelyCause("Cylinder 2 Coil Pack or Spark Plug", 52, "Swap coil with Cylinder 1 or 3 to confirm."),
                LikelyCause("Injector Harness / Clogged Pintle", 24, "Check connector clip and pulsing signal."),
                LikelyCause("Coolant or Oil Seepage in Well", 14, "Inspect plug insulator for moisture or oil."),
                LikelyCause("Valve Lash / Compression Issue", 10, "Measure Cylinder 2 compression vs neighbors."),
            ),
            verificationSteps = listOf(
                "Inspect Cylinder 2 spark plug gap and porcelain insulator.",
                "Check coolant reservoir if cold-start misfire occurs with white exhaust steam.",
            ),
            freezeFrameFocus = "Misfire Counter C2, ECT, RPM, LTFT",
        ),
        DtcDefinition(
            code = "P0303",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Ignition System / Misfire",
            title = "Cylinder 3 Misfire Detected",
            summary = "Crankshaft rotational deceleration detected on Cylinder 3 firing stroke.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "Avoid highway speeds if shuddering or MIL flashes.",
            likelyCauses = listOf(
                LikelyCause("Faulty Ignition Coil / Fouled Plug", 50, "Swap coil and inspect plug electrodes."),
                LikelyCause("Injector Circuit or Fuel Delivery", 25, "Test injector resistance (~12-16 ohms typical)."),
                LikelyCause("Local Intake Runner Gasket Leak", 15, "Check runner bolt torque and vacuum spray."),
                LikelyCause("Cylinder Sealing / Head Gasket", 10, "Check compression and coolant pressure."),
            ),
            verificationSteps = listOf(
                "Pull Cylinder 3 plug and compare tip color in the Spark-Plug Comparator.",
                "Confirm coil swap shifts fault code before replacing injector.",
            ),
            freezeFrameFocus = "Misfire Counter C3, Engine Load, STFT",
        ),
        DtcDefinition(
            code = "P0304",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Ignition System / Misfire",
            title = "Cylinder 4 Misfire Detected",
            summary = "Cylinder 4 missed expected torque pulse within diagnostic window.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "Do not drive with flashing check-engine light.",
            likelyCauses = listOf(
                LikelyCause("Spark Plug Gap / Worn Coil", 52, "Check electrode wear and dielectric boot."),
                LikelyCause("Injector Fouling or Wire Chafe", 24, "Check harness near fuel rail bracket."),
                LikelyCause("Oil Fouling from Valve Seal", 14, "Look for crusty dark oil deposits on plug."),
                LikelyCause("Low Compression", 10, "Run compression gauge on Cylinder 4."),
            ),
            verificationSteps = listOf(
                "Swap Coil #4 to another cylinder and clear/retest.",
                "Inspect spark plug insulator for hairline crack or carbon tracking.",
            ),
            freezeFrameFocus = "Misfire Counter C4, RPM, Battery V",
        ),
        DtcDefinition(
            code = "P0420",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Auxiliary Emissions (Catalyst)",
            title = "Catalyst System Efficiency Below Threshold (Bank 1)",
            summary = "Downstream O2 sensor switches nearly in sync with upstream sensor, showing low oxygen storage.",
            severity = SeverityLevel.ADVISORY,
            drivableGuidance = "Vehicle remains drivable; fix underlying misfire or fuel trim issue " +
                "before replacing cat.",
            likelyCauses = listOf(
                LikelyCause(
                    "Degraded Catalytic Converter Substrate",
                    48,
                    "Verify downstream O2 mirrors upstream at hot cruise.",
                ),
                LikelyCause(
                    "Exhaust Leak Near Flex Joint / O2 Bung",
                    24,
                    "Check for ticking sound or black soot trails.",
                ),
                LikelyCause(
                    "Sluggish Upstream / Downstream O2 Sensor",
                    16,
                    "Compare sensor response time under snap throttle.",
                ),
                LikelyCause("Prior Misfire or Coolant/Oil Contamination", 12, "Resolve P030x/P0171/P0172 first."),
            ),
            verificationSteps = listOf(
                "Check fuel trims first: excessive positive or negative trims can trigger false P0420.",
                "Inspect exhaust pipe joints for pinholes drawing fresh air past O2 sensor.",
                "Verify no oil/coolant consumption fouls the catalyst honeycomb.",
            ),
            freezeFrameFocus = "B1S1 vs B1S2 Voltage, LTFT B1, ECT",
        ),
        DtcDefinition(
            code = "P0430",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Auxiliary Emissions (Catalyst)",
            title = "Catalyst System Efficiency Below Threshold (Bank 2)",
            summary = "Bank 2 catalytic converter oxygen storage capacity dropped below threshold.",
            severity = SeverityLevel.ADVISORY,
            drivableGuidance = "Normally drivable; verify Bank 2 exhaust tightness and fuel trims.",
            likelyCauses = listOf(
                LikelyCause("Aged Bank 2 Catalyst Core", 48, "Inspect thermal differential inlet vs outlet."),
                LikelyCause("Bank 2 Exhaust Flange Leak", 26, "Inspect gasket between manifold and Y-pipe."),
                LikelyCause("Biased Bank 2 O2 Sensor", 16, "Check sensor wiring against heat shields."),
                LikelyCause("Unresolved Bank 2 Rich/Misfire Event", 10, "Clear P030x/P0175 before condemning cat."),
            ),
            verificationSteps = listOf(
                "Confirm Bank 2 fuel trims sit within -8% to +8%.",
                "Inspect exhaust manifold cracks on Bank 2.",
            ),
            freezeFrameFocus = "B2S1 vs B2S2 Voltage, LTFT B2",
        ),
        DtcDefinition(
            code = "P0128",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Cooling & Engine Thermal Management",
            title = "Coolant Thermostat (Coolant Temp Below Regulating Temp)",
            summary = "Engine coolant failed to reach closed-loop operating temperature within modeled warm-up time.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Drivable, but rich fuel mixture reduces fuel economy and accelerates oil dilution.",
            likelyCauses = listOf(
                LikelyCause("Thermostat Stuck Open", 64, "Feel upper radiator hose during warm-up: warms too early."),
                LikelyCause("Biased ECT Sensor", 18, "Compare cold-soak ECT against ambient air temp (IAT)."),
                LikelyCause(
                    "Low Coolant Level / Air Pocket",
                    12,
                    "Inspect overflow tank & check for green/pink seepage.",
                ),
                LikelyCause("Cooling Fan Running Continuously", 6, "Confirm radiator fans stay off until ~95 C."),
            ),
            verificationSteps = listOf(
                "Enter cold-start & warmed coolant temp into the Freeze-Frame Plausibility Calculator.",
                "Inspect thermostat housing seam for crusty coolant residue.",
            ),
            freezeFrameFocus = "ECT Start, ECT Warm, Warm-Up Slope C/min, IAT",
        ),
        DtcDefinition(
            code = "P0118",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Cooling & Engine Thermal Management",
            title = "Engine Coolant Temperature Sensor 1 Circuit High",
            summary = "ECT signal voltage near 5V (open circuit or extreme cold reading -40 C).",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Fans may run at full speed and cold starts may flood; check connector immediately.",
            likelyCauses = listOf(
                LikelyCause(
                    "Unplugged or Corroded ECT Connector",
                    45,
                    "Inspect 2-pin coolant sensor plug for green corrosion.",
                ),
                LikelyCause("Open Signal or Ground Wire", 30, "Check harness near cylinder head or thermostat neck."),
                LikelyCause("Failed ECT Thermistor", 25, "Measure sensor resistance vs temperature chart."),
            ),
            verificationSteps = listOf(
                "Check live ECT readout: -40 C confirms open circuit.",
                "Inspect pigtail for coolant wick contamination inside connector.",
            ),
            freezeFrameFocus = "ECT Reading, IAT Reading, Fan Duty Cycle",
        ),
        DtcDefinition(
            code = "P0442",
            system = DtcSystem.POWERTRAIN,
            subsystem = "EVAP Emission Control",
            title = "Evaporative Emission System Leak Detected (Small Leak)",
            summary = "EVAP vacuum/pressure decay monitor detected a ~0.020-0.040 inch vapor leak.",
            severity = SeverityLevel.ADVISORY,
            drivableGuidance = "Fully drivable; tighten fuel cap first before smoke testing.",
            likelyCauses = listOf(
                LikelyCause("Cracked or Loose Fuel Cap Seal", 46, "Inspect rubber O-ring on gas cap for dry rot."),
                LikelyCause("Weeping EVAP Purge Valve", 24, "Test purge solenoid seal with hand vacuum pump."),
                LikelyCause(
                    "Charcoal Canister Vent Valve",
                    18,
                    "Check rear axle canister vent filter for spiders/rust.",
                ),
                LikelyCause("Split Rubber Vapor Hose", 12, "Inspect underbody lines near tank filler neck."),
            ),
            verificationSteps = listOf(
                "Inspect gas cap gasket and clean filler neck rim.",
                "Check EVAP purge hose under hood for ozone cracking.",
            ),
            freezeFrameFocus = "Fuel Tank Pressure, Fuel Level %, Ambient Temp",
        ),
        DtcDefinition(
            code = "P0455",
            system = DtcSystem.POWERTRAIN,
            subsystem = "EVAP Emission Control",
            title = "Evaporative Emission System Leak Detected (Large Leak)",
            summary = "EVAP system cannot pull vacuum during monitor test, indicating a gross vapor opening.",
            severity = SeverityLevel.ADVISORY,
            drivableGuidance = "Drivable; inspect fuel cap and under-hood purge hose right away.",
            likelyCauses = listOf(
                LikelyCause("Missing or Unclicked Gas Cap", 48, "Ensure cap clicks cleanly and seal is intact."),
                LikelyCause(
                    "Disconnected EVAP Purge Line",
                    26,
                    "Check quick-connects at intake manifold purge solenoid.",
                ),
                LikelyCause(
                    "Stuck-Open Canister Vent Solenoid",
                    18,
                    "Command vent closed and verify tank holds vacuum.",
                ),
                LikelyCause("Cracked Fuel Filler Neck Hose", 8, "Inspect wheel-well filler tube for fuel/vapor leak."),
            ),
            verificationSteps = listOf(
                "Verify gas cap seal and run drive cycle.",
                "Inspect purge valve line from firewall to intake.",
            ),
            freezeFrameFocus = "EVAP FTP Sensor, Purge Duty %, Fuel Level %",
        ),
        DtcDefinition(
            code = "P0562",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Vehicle Speed, Idle & Electrical",
            title = "System Voltage Low",
            summary = "PCM supply voltage dropped below minimum threshold (~10.5-11.5 V) while engine running.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Risk of sudden stall or limp mode if alternator stops charging.",
            likelyCauses = listOf(
                LikelyCause("Slipping or Cracked Serpentine Belt", 34, "Inspect belt ribs and tensioner in Bay Atlas."),
                LikelyCause("Failing Alternator / Worn Brushes", 34, "Verify 13.6-14.6 V charging output at battery."),
                LikelyCause("Sulfated Battery / Loose Terminal", 22, "Load-test battery and clean ground straps."),
                LikelyCause(
                    "Corroded Alternator B+ Cable",
                    10,
                    "Measure voltage drop from alternator stud to battery +.",
                ),
            ),
            verificationSteps = listOf(
                "Measure resting battery voltage (target >= 12.4 V) and charging voltage (13.6-14.7 V).",
                "Check serpentine belt glazing or missing rib chunks.",
            ),
            freezeFrameFocus = "Battery Voltage, Alternator Load, RPM",
        ),
        DtcDefinition(
            code = "P0101",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Fuel & Air Metering (MAF)",
            title = "Mass Air Flow Sensor Circuit Range/Performance",
            summary = "Measured MAF airflow disagrees with calculated volumetric efficiency from RPM, TPS, and MAP.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Drivable with possible hesitation or rough idle.",
            likelyCauses = listOf(
                LikelyCause("Dirty MAF Hot-Wire Element", 38, "Clean only with dedicated MAF sensor spray."),
                LikelyCause("Torn Intake Duct After MAF", 32, "Flex accordion hose to check hidden rib cracks."),
                LikelyCause("Clogged Air Filter or Mouse Nest", 16, "Open airbox and check filter pleats."),
                LikelyCause("Failing MAF Sensor", 14, "Check MAF g/s at warm idle (~2.0-5.5 g/s on 4-cyl)."),
            ),
            verificationSteps = listOf(
                "Inspect intake boot clamps between airbox and throttle body.",
                "Correlate with P0171/P0174 fuel trims.",
            ),
            freezeFrameFocus = "MAF g/s, RPM, Throttle %, LTFT",
        ),
        DtcDefinition(
            code = "P0340",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Ignition / Camshaft Timing",
            title = "Camshaft Position Sensor A Circuit (Bank 1)",
            summary = "PCM lost or detected erratic cam-to-crank phase pulses on Bank 1.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "May cause hard starting, stalling, or sudden no-start; inspect promptly.",
            likelyCauses = listOf(
                LikelyCause(
                    "Failed Hall/VR Cam Position Sensor",
                    45,
                    "Check sensor tip for metal shavings or oil intrusion.",
                ),
                LikelyCause("Chafed Sensor Wiring / Plug Oil", 25, "Inspect 5V/12V reference and ground continuity."),
                LikelyCause("Sludge-Blocked VVT / Timing Tensioner", 18, "Check oil level/condition on dipstick."),
                LikelyCause("Stretched Timing Chain / Belt", 12, "Listen for cold-start chain rattle."),
            ),
            verificationSteps = listOf(
                "Check engine oil level and dark sludge buildup first.",
                "Inspect cam sensor connector for oil wicking.",
            ),
            freezeFrameFocus = "RPM, Battery Voltage, Oil Temp / ECT",
        ),
        DtcDefinition(
            code = "P0507",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Idle Control System",
            title = "Idle Air Control System RPM Higher Than Expected",
            summary = "Warm idle speed sits 100+ RPM above PCM target despite closed throttle command.",
            severity = SeverityLevel.ADVISORY,
            drivableGuidance = "Drivable; watch for creeping in Drive at stops.",
            likelyCauses = listOf(
                LikelyCause("Intake Vacuum Leak / Split PCV Hose", 46, "Check positive fuel trims at idle."),
                LikelyCause("Carbon-Coked Throttle Plate", 30, "Inspect throttle bore for sticky carbon ring."),
                LikelyCause("Faulty IAC Valve / ETC Calibration", 16, "Reset idle learn after cleaning throttle body."),
                LikelyCause("Brake Booster Diaphragm Leak", 8, "Press brake pedal repeatedly and watch idle/STFT."),
            ),
            verificationSteps = listOf(
                "Check STFT + LTFT at warm idle in Park/Neutral.",
                "Inspect throttle body gasket and PCV hoses.",
            ),
            freezeFrameFocus = "Idle RPM, Throttle %, STFT B1, ECT",
        ),
        DtcDefinition(
            code = "P0700",
            system = DtcSystem.POWERTRAIN,
            subsystem = "Transmission Control",
            title = "Transmission Control System (MIL Request)",
            summary = "TCM flagged an internal transmission fault and requested PCM illuminate Check Engine.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "Transmission may enter limp gear; check fluid level/color and scan TCM codes.",
            likelyCauses = listOf(
                LikelyCause("Low or Burnt ATF Fluid", 36, "Check ATF color/smell in Bay Atlas (cherry vs brown)."),
                LikelyCause("Shift Solenoid / Pressure Switch Fault", 30, "Read TCM sub-codes (P0741/P0750/etc.)."),
                LikelyCause(
                    "Transmission Harness / Connector Corrosion",
                    20,
                    "Inspect round bulkhead plug for ATF seepage.",
                ),
                LikelyCause("Input/Output Speed Sensor Drop", 14, "Check erratic speedometer or harsh shifts."),
            ),
            verificationSteps = listOf(
                "Inspect underside and radiator cooler lines for red/pink ATF leaks.",
                "Scan dedicated TCM module for the root P07xx code.",
            ),
            freezeFrameFocus = "Vehicle Speed, Gear Command, ATF Temp, Voltage",
        ),
        DtcDefinition(
            code = "C0035",
            system = DtcSystem.CHASSIS,
            subsystem = "ABS / Wheel Speed Sensing",
            title = "Left Front Wheel Speed Sensor Circuit",
            summary = "ABS module lost coherent pulse signal from the Left Front hub tone ring.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Base hydraulic brakes work, but ABS and traction control are disabled.",
            likelyCauses = listOf(
                LikelyCause(
                    "Damaged Wheel Speed Sensor Cable",
                    42,
                    "Inspect wire clip along strut and steering knuckle.",
                ),
                LikelyCause("Rust-Jacked / Dirty Tone Ring", 26, "Check sensor air gap and iron dust buildup."),
                LikelyCause("Failed Wheel Bearing Hub Encoder", 20, "Check wheel play at 12 and 6 o'clock."),
                LikelyCause("Open ABS Sensor Coil", 12, "Unplug in wheel well and test continuity/AC mV."),
            ),
            verificationSteps = listOf(
                "Turn steering lock-to-lock while checking harness slack and insulation.",
                "Inspect CV boot or brake hose area for grease/fluid coating the tone ring.",
            ),
            freezeFrameFocus = "Wheel Speed LF vs RF, Battery Voltage",
        ),
        DtcDefinition(
            code = "C0040",
            system = DtcSystem.CHASSIS,
            subsystem = "ABS / Wheel Speed Sensing",
            title = "Right Front Wheel Speed Sensor Circuit",
            summary = "ABS module detected erratic or missing Right Front wheel speed signal.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "Drive cautiously on wet/icy roads; ABS/ESC inactive.",
            likelyCauses = listOf(
                LikelyCause("Pinched Strut Harness Wire", 42, "Inspect harness routing near brake caliper."),
                LikelyCause("Cracked Magnetic Tone Ring", 26, "Inspect hub seal backplate for debris."),
                LikelyCause("Worn Front Hub Bearing", 20, "Spin wheel and listen for bearing growl."),
                LikelyCause("Internal Sensor Failure", 12, "Compare ohms against Left Front sensor."),
            ),
            verificationSteps = listOf(
                "Inspect wheel well for torn inner fender liner rubbing the sensor lead.",
                "Check brake fluid reservoir level and caliper bleed screw dryness.",
            ),
            freezeFrameFocus = "Wheel Speed RF vs LF, Brake Switch",
        ),
        DtcDefinition(
            code = "B0100",
            system = DtcSystem.BODY,
            subsystem = "Supplemental Restraint / Body",
            title = "Driver Frontal Stage 1 Deployment Control / Sensor",
            summary = "SRS or body controller detected abnormal resistance on frontal airbag or sensor circuit.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "Airbag protection may be disabled; disconnect battery 10 min before inspecting SRS.",
            likelyCauses = listOf(
                LikelyCause("Clockspring Ribbon Fatigue", 44, "Check if horn or steering buttons cut out on turns."),
                LikelyCause("Under-Seat Yellow Connector Loose", 28, "Inspect seat track wiring for kicked plugs."),
                LikelyCause("Corroded Front Impact Sensor Plug", 18, "Check radiator core support sensor pins."),
                LikelyCause("Low System Voltage History", 10, "Verify battery resting voltage >= 12.4 V."),
            ),
            verificationSteps = listOf(
                "NEVER probe SRS squib connectors with a standard ohmmeter.",
                "Check steering column clockspring symptoms and battery health first.",
            ),
            freezeFrameFocus = "System Ignition Voltage, SRS Lamp State",
        ),
        DtcDefinition(
            code = "U0100",
            system = DtcSystem.NETWORK,
            subsystem = "CAN High-Speed Bus",
            title = "Lost Communication With ECM/PCM 'A'",
            summary = "Other vehicle modules stopped receiving heartbeat frames from the Engine Control Module.",
            severity = SeverityLevel.CRITICAL,
            drivableGuidance = "Risk of no-crank or sudden stall; inspect battery terminals and ECM fuses first.",
            likelyCauses = listOf(
                LikelyCause(
                    "Blown ECM Relay / Weak Battery",
                    38,
                    "Check main relay, fuses, and battery post tightness.",
                ),
                LikelyCause(
                    "Corroded Chassis Ground Strap",
                    26,
                    "Inspect engine-to-frame ground braid for green crust.",
                ),
                LikelyCause(
                    "CAN-H / CAN-L Bus Short or Open",
                    22,
                    "Measure DLC pins 6 & 14 key-off (target ~60 ohms).",
                ),
                LikelyCause("Water Intrusion in ECM Connector", 14, "Inspect cowl drain area and ECM plug seals."),
            ),
            verificationSteps = listOf(
                "Verify battery resting voltage (>= 12.4 V) before replacing any module.",
                "Check DLC Pin 16 power and Pins 4/5 chassis/signal ground.",
            ),
            freezeFrameFocus = "Battery Voltage, Bus Termination Resistance",
        ),
        DtcDefinition(
            code = "U0121",
            system = DtcSystem.NETWORK,
            subsystem = "CAN High-Speed Bus",
            title = "Lost Communication With Anti-Lock Brake System (ABS) Module",
            summary = "Gateway or PCM stopped receiving CAN frames from the ABS hydraulic control unit.",
            severity = SeverityLevel.CAUTION,
            drivableGuidance = "ABS/traction off; inspect ABS maxi-fuses and wheel-well ground.",
            likelyCauses = listOf(
                LikelyCause(
                    "Blown ABS Pump Fuse or Relay",
                    40,
                    "Inspect under-hood fuse box for blown 30A/40A ABS fuse.",
                ),
                LikelyCause("ABS Bulkhead Connector Corrosion", 30, "Check connector latch near master cylinder."),
                LikelyCause("Open CAN Pair to ABS Pump", 20, "Check twisted CAN pair continuity to gateway."),
                LikelyCause("Low Charging Voltage Drop", 10, "Verify alternator output stays >= 13.5 V."),
            ),
            verificationSteps = listOf(
                "Check ABS power and ground feeds under load.",
                "Inspect brake fluid seepage onto the ABS connector.",
            ),
            freezeFrameFocus = "Battery Voltage, ABS Wake Signal",
        ),
    )

    private val catalogMap: Map<String, DtcDefinition> = catalog.associateBy { it.code }

    /**
     * Normalizes user input and returns a structured decode result.
     */
    fun decode(rawInput: String): DtcDecodeResult {
        val normalized = rawInput.trim().uppercase().replace(" ", "")
        if (normalized.isEmpty()) {
            return DtcDecodeResult.Invalid("Enter a 5-character SAE J2012 code such as P0171 or U0100.")
        }
        if (!dtcRegex.matches(normalized)) {
            return DtcDecodeResult.Invalid(
                "Format must be [P/B/C/U] + [0-3] + 3 hex characters (example: P0171, C0035, B0100, U0100).",
            )
        }
        val exact = catalogMap[normalized]
        if (exact != null) {
            return DtcDecodeResult.Decoded(definition = exact, isExactCatalogMatch = true)
        }
        return DtcDecodeResult.Decoded(
            definition = buildStructuralFallback(normalized),
            isExactCatalogMatch = false,
        )
    }

    /**
     * Filters curated catalog entries by code prefix or symptom keyword.
     */
    fun search(query: String): List<DtcDefinition> {
        val q = query.trim()
        if (q.isEmpty()) return catalog
        val lower = q.lowercase()
        return catalog.filter { def ->
            def.code.lowercase().contains(lower) ||
                def.title.lowercase().contains(lower) ||
                def.subsystem.lowercase().contains(lower) ||
                def.summary.lowercase().contains(lower)
        }
    }

    private fun buildStructuralFallback(code: String): DtcDefinition {
        val system = DtcSystem.entries.first { it.prefix == code[0] }
        val digit2 = code[1]
        val isGenericIso = digit2 == '0' || digit2 == '2'
        val originLabel = if (isGenericIso) "ISO/SAE Standardized" else "Manufacturer-Specific"
        val subsystem = resolveSubsystem(system, code[2])

        return DtcDefinition(
            code = code,
            system = system,
            subsystem = "$subsystem ($originLabel)",
            title = "${system.label} $originLabel Fault ($code)",
            summary = "Decoded via SAE J2012 structure: ${system.label} domain, $subsystem group, " +
                "${if (isGenericIso) "generic OBD-II standard" else "OEM-extended"} definition.",
            severity = when (system) {
                DtcSystem.POWERTRAIN -> SeverityLevel.CAUTION
                DtcSystem.NETWORK, DtcSystem.BODY -> SeverityLevel.CAUTION
                DtcSystem.CHASSIS -> SeverityLevel.ADVISORY
            },
            drivableGuidance = "Check vehicle driveability symptoms, warning lamps, " +
                "and freeze-frame data before travel.",
            likelyCauses = listOf(
                LikelyCause(
                    component = "$subsystem Sensor or Actuator",
                    probabilityPercent = 45,
                    inspectionHint = "Inspect connector locking tabs, pin tension, and fluid contamination.",
                ),
                LikelyCause(
                    component = "Wiring Harness / Ground Integrity",
                    probabilityPercent = 35,
                    inspectionHint = "Check harness routing near hot exhaust or moving brackets for chafe.",
                ),
                LikelyCause(
                    component = "Mechanical / Vacuum / Fluid Prerequisite",
                    probabilityPercent = 20,
                    inspectionHint = "Verify supply voltage, fluid level, and OEM TSBs for $code.",
                ),
            ),
            verificationSteps = listOf(
                "Inspect the $subsystem circuit connector and clean corrosion.",
                "Verify battery resting (>= 12.4 V) and charging (13.6-14.7 V) stability.",
                "Check OEM service bulletin for $code on your exact engine/chassis.",
            ),
            freezeFrameFocus = "Battery V, Engine RPM, ECT, Fuel Trims",
            isGenericIso = isGenericIso,
        )
    }

    private fun resolveSubsystem(system: DtcSystem, digit3: Char): String {
        if (system != DtcSystem.POWERTRAIN) {
            return when (system) {
                DtcSystem.CHASSIS -> "Braking, Steering & Suspension"
                DtcSystem.BODY -> "Restraints, HVAC & Cabin Electronics"
                DtcSystem.NETWORK -> "CAN / LIN Module Communication"
                DtcSystem.POWERTRAIN -> "General Powertrain"
            }
        }
        return when (digit3) {
            '0', '1', '2' -> "Fuel & Air Metering"
            '3' -> "Ignition System & Misfire"
            '4' -> "Auxiliary Emission Controls"
            '5' -> "Vehicle Speed, Idle & Auxiliary Inputs"
            '6' -> "Computer & Output Circuits"
            '7', '8', '9' -> "Transmission & Driveline"
            else -> "Extended Powertrain Subsystems"
        }
    }
}
