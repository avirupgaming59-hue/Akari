# AKARI Device Simulator

A browser-based, interactive Android-shaped viewport for early UI/navigation walkthroughs on the `akari-phase-2` branch.

## Run
Open `index.html` in a modern browser, or serve this folder with any static HTTP server. No account, backend, or external asset is required.

## Automated browser smoke test
From the repository root:
`npm install --no-save playwright`
`npx playwright install chromium`
`node tools/akari-device-simulator/test.mjs`

## Scope and limitations
This is a **UI interaction prototype**, not an Android emulator and not the AKARI APK running in a browser. The device screens contain clearly illustrative sample data. It can check the simulator's own responsive viewport, navigation mock interactions, theme toggle and scrolling. It cannot verify Kotlin/Compose rendering, APK installation/launch, Android API 30 behavior, Android permissions, services, Room/database, downloads, source extensions, reader engine, security boundaries, or real-device performance. Those remain covered by Android build/unit/lint/instrumentation workflows and a physical Android 11 device session.

Do not mark the project's five engineering verification gates as passed based on this simulator.
