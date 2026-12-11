package com.hotelhub.ui;

import com.hotelhub.exception.HotelException;
import com.hotelhub.notification.AuditLog;
import com.hotelhub.payment.PaymentService;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RamadanOfferPolicy;
import com.hotelhub.pricing.StandardPricingPolicy;
import com.hotelhub.service.ReportService;
import com.hotelhub.util.AdjustableClock;

import java.time.LocalDate;
import java.time.YearMonth;

public class ManagerMenu implements Menu {
    private final ConsoleReader reader;
    private final PricingService pricingService;
    private final PaymentService paymentService;
    private final ReportService reportService;
    private final AuditLog auditLog;
    private final AdjustableClock clock;

    public ManagerMenu(ConsoleReader reader,
                       PricingService pricingService,
                       PaymentService paymentService,
                       ReportService reportService,
                       AuditLog auditLog,
                       AdjustableClock clock) {
        this.reader = reader;
        this.pricingService = pricingService;
        this.paymentService = paymentService;
        this.reportService = reportService;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @Override
    public void run() {
        while (true) {
            System.out.println("\n--- Manager Menu (Today: " + clock.getDate() + ") ---");
            System.out.println("1. Switch pricing policy (Standard / Ramadan Offer)");
            System.out.println("2. Switch payment provider (PayFast / GlobalPay)");
            System.out.println("3. Generate monthly report");
            System.out.println("4. View audit log");
            System.out.println("5. Set simulated system date");
            System.out.println("0. Back");

            int choice = reader.readInt("Choice: ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        switchPricingPolicy();
                        break;
                    case 2:
                        switchPaymentProvider();
                        break;
                    case 3:
                        showMonthlyReport();
                        break;
                    case 4:
                        showAuditLog();
                        break;
                    case 5:
                        LocalDate newDate = reader.readDate("New system date");
                        clock.setDate(newDate);
                        System.out.println("System date updated to " + clock.getDate());
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (HotelException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void switchPricingPolicy() {
        System.out.println("1. Standard Policy");
        System.out.println("2. Ramadan Offer Policy");
        int choice = reader.readInt("Select policy: ");
        if (choice == 1) {
            pricingService.setActivePolicy(new StandardPricingPolicy());
            System.out.println("Active pricing policy: Standard");
        } else if (choice == 2) {
            pricingService.setActivePolicy(new RamadanOfferPolicy());
            System.out.println("Active pricing policy: Ramadan Offer");
        } else {
            System.out.println("Invalid selection.");
        }
    }

    private void switchPaymentProvider() {
        String provider = reader.readLine("Enter provider (PAYFAST / GLOBALPAY): ");
        paymentService.switchProvider(provider);
        System.out.println("Active payment provider: " + paymentService.getActiveProviderName());
    }

    private void showMonthlyReport() {
        String ymText = reader.readLine("Enter month (YYYY-MM): ");
        YearMonth ym = YearMonth.parse(ymText);
        reportService.generate(ym);
    }

    private void showAuditLog() {
        System.out.println("=== Audit Log ===");
        for (String entry : auditLog.getEntries()) {
            System.out.println(entry);
        }
    }
}