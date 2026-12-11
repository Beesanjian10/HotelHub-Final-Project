package com.hotelhub.ui;

import com.hotelhub.exception.HotelException;
import com.hotelhub.model.HousekeepingTask;
import com.hotelhub.service.HousekeepingService;

import java.util.List;

public class HousekeepingMenu implements Menu {
    private final ConsoleReader reader;
    private final HousekeepingService housekeepingService;

    public HousekeepingMenu(ConsoleReader reader, HousekeepingService housekeepingService) {
        this.reader = reader;
        this.housekeepingService = housekeepingService;
    }

    @Override
    public void run() {
        while (true) {
            System.out.println("\n--- Housekeeping Menu ---");
            System.out.println("1. List open cleaning tasks");
            System.out.println("2. List all tasks");
            System.out.println("3. Mark room as cleaned");
            System.out.println("0. Back");

            int choice = reader.readInt("Choice: ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        printTasks(housekeepingService.listOpenTasks());
                        break;
                    case 2:
                        printTasks(housekeepingService.listTasks());
                        break;
                    case 3:
                        int roomNum = reader.readInt("Room number cleaned: ");
                        housekeepingService.markCleaned(roomNum);
                        System.out.println("Room " + roomNum + " is now AVAILABLE.");
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (HotelException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printTasks(List<HousekeepingTask> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        for (HousekeepingTask t : tasks) {
            System.out.println("Task #" + t.getId()
                    + " | Room: " + t.getRoom().getNumber()
                    + " | Booking #" + t.getBookingId()
                    + " | Completed: " + t.isCompleted());
        }
    }
}