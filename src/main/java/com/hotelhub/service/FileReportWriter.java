package com.hotelhub.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileReportWriter implements ReportWriter {
    private final Path file;

    public FileReportWriter(Path file) {
        this.file = file;
    }

    @Override
    public void write(MonthlyReport report) {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("=== Monthly Report: " + report.getMonth() + " ===");
            writer.newLine();
            writer.write("Booked room-nights : " + report.getBookedRoomNights());
            writer.newLine();
            writer.write("Occupancy rate     : " + report.getOccupancyRate() + "%");
            writer.newLine();
            writer.write("Net revenue        : " + report.getRevenue());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write report to " + file, e);
        }
    }
}