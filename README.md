===
System Telemetry Overlay

A lightweight JavaFX desktop HUD that displays live system metrics: overlay frame rate (AnimationTimer), CPU load (OSHI), and memory usage (OSHI) in a semi-transparent, always-on-top window positioned near the top-right corner of the screen.

Prerequisites (Windows)

Java Development Kit (JDK) 21 (64-bit for Windows, such as Eclipse Temurin 21) installed and added to PATH.
Verify in PowerShell with: java -version and javac -version (both should report version 21).

Windows x64 JavaFX 21 SDK downloaded and extracted (for example to C:\Users\adamj\Downloads\openjfx-21.0.13.1_windows-x64_bin-sdk\javafx-sdk-21.0.13.1 or C:\JavaFX\javafx-sdk-21).

Build and Run (Windows PowerShell)

Clone the repository and open the project folder:
git clone https://github.com/Adamj454/cs193-system-overlay.git
cd cs193-system-overlay

Set $JFX to your extracted Windows JavaFX 21 lib directory:$JFX = "C:\Users\adamj\Downloads\openjfx-21.0.13.1_windows-x64_bin-sdk\javafx-sdk-21.0.13.1\lib"

Create the output directory, compile, and run the overlay:
if (-not (Test-Path "out")) { New-Item -ItemType Directory -Path "out" | Out-Null }
javac --module-path "$JFX" --add-modules javafx.controls -cp "lib/" -d out src\Main.java src\OverlayWindow.java
java --module-path "$JFX" --add-modules javafx.controls -cp "out;lib/" OverlayWindow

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

Native Windows vs. WSLg: Built and tested for native Windows execution. Running inside WSLg can limit window stacking, alpha transparency, and screen bounds reporting.

Exclusive fullscreen apps: Some exclusive fullscreen games capture display focus above standard desktop overlays; windowed or borderless fullscreen modes display the overlay reliably.

Focused shortcut: Ctrl+Shift+O uses a JavaFX scene key filter and requires the overlay window to be focused.
===
