package com.hotelhub.service;

public class ConsoleReportWriter implements ReportWriter {
    @Override
    public void write(MonthlyReport report) {
        System.out.println("=== Monthly Report: " + report.getMonth() + " ===");
        System.out.println("Booked room-nights : " + report.getBookedRoomNights());
        System.out.println("Occupancy rate     : " + report.getOccupancyRate() + "%");
        System.out.println("Net revenue        : " + report.getRevenue());
    }
}