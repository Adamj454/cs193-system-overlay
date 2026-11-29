System Telemetry Overlay
A lightweight JavaFX desktop HUD that displays live system metrics—overlay frame rate (AnimationTimer), CPU load (OSHI), and memory usage (OSHI)—in a semi-transparent, always-on-top window positioned near the top-right corner of the screen.

Prerequisites (Windows)
Java Development Kit (JDK) 21 (64-bit for Windows, such as Eclipse Temurin 21) installed and added to PATH.

Verify in PowerShell: java -version and javac -version should both show version 21.

Windows x64 JavaFX 21 SDK:

Download the JavaFX 21 Windows x64 SDK from Gluon OpenJFX and extract it (for example, to C:\JavaFX\javafx-sdk-21).

Build and Run (Windows PowerShell)
Clone the repository and enter the project directory:

PowerShell
git clone https://github.com/Adamj454/cs193-system-overlay.git
cd cs193-system-overlay
Set $JFX to your extracted JavaFX 21 lib folder:

PowerShell
$JFX = "C:\JavaFX\javafx-sdk-21\lib"
Compile and launch the overlay:

PowerShell
if (-not (Test-Path "out")) { New-Item -ItemType Directory -Path "out" | Out-Null }
javac --module-path "$JFX" --add-modules javafx.controls -cp "lib/*" -d out src\Main.java src\OverlayWindow.java
java --module-path "$JFX" --add-modules javafx.controls -cp "out;lib/*" OverlayWindow
Controls & Behavior
Toggle Overlay Visibility (Ctrl+Shift+O): Click the overlay window so it has focus and press Ctrl+Shift+O to toggle opacity between 0.85 (visible) and 0.0 (hidden).

Window Placement: Opens undecorated (StageStyle.TRANSPARENT), always-on-top, and anchored near the top-right corner of the primary display.

Exit: Press Ctrl+C in the PowerShell terminal that launched the app to stop the background telemetry poller and close the window cleanly.

Project Structure
Plaintext
cs193-system-overlay/
├── lib/                   # OSHI, JNA, and SLF4J dependency JARs
├── src/
│   ├── Main.java          # Application entry point
│   └── OverlayWindow.java # JavaFX HUD, AnimationTimer FPS, and OSHI polling
├── docs/                  # Planning and system design documents
└── README.md              # Setup, build, and usage instructions
Known Limitations
Native Windows vs. WSLg: Designed and tested for native Windows execution. Running inside WSLg can restrict window stacking (always-on-top), alpha transparency, and multi-monitor screen bounds.

Exclusive Fullscreen Apps: Some exclusive fullscreen games capture display focus above standard desktop overlays; windowed or borderless fullscreen modes display the overlay reliably.

Focused Hotkey: Ctrl+Shift+O uses a JavaFX scene key filter and requires the overlay window to have focus.
