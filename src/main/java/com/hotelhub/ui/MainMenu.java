package com.hotelhub.ui;

import java.util.Map;

public class MainMenu implements Menu {
    private final ConsoleReader reader;
    private final Map<String, Menu> menus;
    private final AcceptanceScenarioRunner scenarioRunner;

    public MainMenu(ConsoleReader reader, Map<String, Menu> menus, AcceptanceScenarioRunner scenarioRunner) {
        this.reader = reader;
        this.menus = menus;
        this.scenarioRunner = scenarioRunner;
    }

    @Override
    public void run() {
        while (true) {
            System.out.println("\n================ HotelHub System ================");
            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("4. Run acceptance scenarios (Appendix A)");
            System.out.println("0. Exit");

            int choice = reader.readInt("Select role: ");
            switch (choice) {
                case 1:
                    menus.get("RECEPTIONIST").run();
                    break;
                case 2:
                    menus.get("HOUSEKEEPING").run();
                    break;
                case 3:
                    menus.get("MANAGER").run();
                    break;
                case 4:
                    scenarioRunner.run();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}