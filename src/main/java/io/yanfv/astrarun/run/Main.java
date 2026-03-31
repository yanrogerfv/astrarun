package io.yanfv.astrarun.run;

import java.util.Scanner;

public class Main {
    void main() {
        Scanner scanner = new Scanner(System.in);

        int resolutionChoice = 1;
        int profileChoice = 1;
        boolean debugTelemetry = false;

        while (true) {
            IO.println("========================================================");
            IO.println("||                 ASTRA RUN TERMINAL                 ||");
            IO.println("||               NEURAL LAUNCH CONSOLE                ||");
            IO.println("========================================================");
            IO.println("| RESOLUTION LINK : " + resolutionLabel(resolutionChoice));
            IO.println("| ENGINE PROFILE  : " + profileLabel(profileChoice));
            IO.println("| DEBUG TELEMETRY : " + (debugTelemetry ? "ENABLED" : "DISABLED"));
            IO.println("--------------------------------------------------------");
            IO.println("| [1] Cycle Resolution");
            IO.println("| [2] Cycle Engine Profile");
            IO.println("| [3] Toggle Debug Telemetry");
            IO.println("| [4] Launch Astra Run");
            IO.println("| [5] Exit");
            IO.println("========================================================");
            IO.print("Select option >> ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1" -> resolutionChoice = (resolutionChoice % 3) + 1;
                case "2" -> profileChoice = (profileChoice % 3) + 1;
                case "3" -> debugTelemetry = !debugTelemetry;
                case "4" -> {
                    IO.println("\nBoot sequence confirmed...");
                    IO.println("Applying config: " + resolutionLabel(resolutionChoice)
                            + " | " + profileLabel(profileChoice)
                            + " | Debug=" + (debugTelemetry ? "ON" : "OFF"));
                    IO.println("Launching Astra Run...\n");
                    AstraRun.main();
                    return;
                }
                case "5" -> {
                    IO.println("Session terminated. Safe travels, pilot.");
                    return;
                }
                default -> IO.println("Unknown command. Use options 1-5.");
            }

            IO.println();
        }
    }

    String resolutionLabel(int option) {
        return switch (option) {
            case 1 -> "1920x1080 // STELLAR";
            case 2 -> "1280x720  // ORBIT";
            case 3 -> "2560x1440 // HYPER";
            default -> "UNKNOWN";
        };
    }

    String profileLabel(int option) {
        return switch (option) {
            case 1 -> "BALANCED";
            case 2 -> "PERFORMANCE";
            case 3 -> "CINEMATIC";
            default -> "UNKNOWN";
        };
    }
}
