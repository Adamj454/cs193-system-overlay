System Telemetry Overlay

A lightweight JavaFX desktop HUD that displays live system metrics: overlay frame rate (AnimationTimer), CPU load (OSHI), and memory usage (OSHI) in a semi-transparent, always-on-top window positioned near the top-right corner of the screen.

Required Downloads and Links (Windows)

Eclipse Temurin JDK 21 (64-bit Windows):
Download from https://adoptium.net/temurin/releases/?version=21
Pick Version 21 (LTS), Operating System: Windows, Architecture: x64, Package Type: JDK (.msi or .zip). Run the installer and keep the option to add Java to PATH enabled.
Open a new PowerShell window and verify:
java -version
javac -version
Both should show version 21.

Gluon OpenJFX JavaFX 21 SDK (Windows x64):
Download from https://gluonhq.com/products/javafx/
Select JavaFX version 21 (LTS), Operating System: Windows, Architecture: x64, and download the SDK zip file (not jmods).
Extract the zip file (for example to C:\JavaFX\javafx-sdk-21 or C:\Users<YourUser>\Downloads\javafx-sdk-21.0.13.1) and note the full path to its lib folder (the folder containing javafx.controls.jar and javafx.graphics.jar).

Project Repository (with pre-bundled OSHI, JNA, and SLF4J JARs in lib/):https://github.com/Adamj454/cs193-system-overlay

Step-by-Step Setup and Run (Windows PowerShell)

Clone the repository (or click Code -> Download ZIP on GitHub and extract it), then open PowerShell in that folder:
git clone https://github.com/Adamj454/cs193-system-overlay.git
cd cs193-system-overlay

Set $JFX to the exact Windows path of your extracted JavaFX 21 lib folder:$JFX = "C:\JavaFX\javafx-sdk-21\lib"
(Replace C:\JavaFX\javafx-sdk-21\lib with your actual JavaFX lib path, for example C:\Users\adamj\Downloads\openjfx-21.0.13.1_windows-x64_bin-sdk\javafx-sdk-21.0.13.1\lib.)

Verify JavaFX and project dependencies are present:
Get-ChildItem "$JFX\javafx.controls.jar"
Get-ChildItem "lib*.jar"

Create the out folder, compile, and launch the overlay:
if (-not (Test-Path "out")) { New-Item -ItemType Directory -Path "out" | Out-Null }
javac --module-path "$JFX" --add-modules javafx.controls -cp "lib/*" -d out src\Main.java src\OverlayWindow.java
java --module-path "$JFX" --add-modules javafx.controls -cp "out;lib/*" OverlayWindow

Controls and Behavior

Toggle overlay visibility: Click the overlay window so it has focus and press Ctrl+Shift+O to toggle opacity between 0.85 (visible) and 0.0 (hidden).

Window appearance and placement: Opens with StageStyle.TRANSPARENT, a dark semi-transparent HUD card, always-on-top stacking, and top-right screen positioning with an edge margin.

Exit: Close the window or press Ctrl+C in the PowerShell terminal that launched it to stop the background telemetry poller cleanly.

Project Structure
cs193-system-overlay/
lib/                  OSHI, JNA, and SLF4J dependency JARs
src/
Main.java           Application entry point
OverlayWindow.java  JavaFX HUD, AnimationTimer FPS counter, and OSHI telemetry polling
docs/                 Planning and design documents
README.md             Setup, build, and usage instructions

Known Limitations

Native Windows vs. WSLg: Built and tested for native Windows execution. Running inside WSLg can restrict window stacking (always-on-top), alpha transparency, and multi-monitor screen bounds.

Exclusive fullscreen apps: Some exclusive fullscreen games capture display focus above standard desktop overlays; windowed or borderless fullscreen modes display the overlay reliably.

Focused shortcut: Ctrl+Shift+O uses a JavaFX scene key filter and requires the overlay window to have focus.
