import com.hotelhub.command.CommandHistory;
import com.hotelhub.config.AppConfig;
import com.hotelhub.factory.*;
import com.hotelhub.model.Booking;
import com.hotelhub.model.Room;
import com.hotelhub.model.RoomStatus;
import com.hotelhub.notification.AuditLogListener;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.notification.ConsoleEmailSender;
import com.hotelhub.notification.ConsoleSmsSender;
import com.hotelhub.notification.EmailNotificationListener;
import com.hotelhub.notification.HousekeepingListener;
import com.hotelhub.notification.InMemoryAuditLog;
import com.hotelhub.notification.SmsNotificationListener;
import com.hotelhub.payment.GlobalPayAdapter;
import com.hotelhub.payment.PayFastAdapter;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.payment.PaymentService;
import com.hotelhub.pricing.*;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.GuestRepository;
import com.hotelhub.repository.HousekeepingTaskRepository;
import com.hotelhub.repository.InMemoryBookingRepository;
import com.hotelhub.repository.InMemoryGuestRepository;
import com.hotelhub.repository.InMemoryHousekeepingTaskRepository;
import com.hotelhub.repository.InMemoryRoomRepository;
import com.hotelhub.repository.RoomRepository;
import com.hotelhub.service.AvailabilityService;
import com.hotelhub.service.BookingService;
import com.hotelhub.service.ConsoleReportWriter;
import com.hotelhub.service.FileReportWriter;
import com.hotelhub.service.GuestService;
import com.hotelhub.service.HousekeepingService;
import com.hotelhub.service.ReportService;
import com.hotelhub.service.ReportWriter;
import com.hotelhub.service.RoomService;
import com.hotelhub.ui.AcceptanceScenarioRunner;
import com.hotelhub.ui.ConsoleReader;
import com.hotelhub.ui.HousekeepingMenu;
import com.hotelhub.ui.MainMenu;
import com.hotelhub.ui.ManagerMenu;
import com.hotelhub.ui.Menu;
import com.hotelhub.ui.ReceptionistMenu;
import com.hotelhub.util.AdjustableClock;
import com.hotelhub.value.Money;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AppConfig config = new AppConfig(Paths.get("config.properties"));
        AdjustableClock clock = new AdjustableClock(LocalDate.now());

        // Repositories
        RoomRepository roomRepo = new InMemoryRoomRepository();
        GuestRepository guestRepo = new InMemoryGuestRepository();
        BookingRepository bookingRepo = new InMemoryBookingRepository();
        HousekeepingTaskRepository taskRepo = new InMemoryHousekeepingTaskRepository();

        // Factory Method: load rooms from file
        RoomFactoryRegistry factoryRegistry = new RoomFactoryRegistry();
        factoryRegistry.register("SINGLE", new SingleRoomFactory());
        factoryRegistry.register("DOUBLE", new DoubleRoomFactory());
        factoryRegistry.register("SUITE", new SuiteRoomFactory());

        Path roomsPath = Paths.get(config.getRoomsFile());
        RoomLoader roomLoader = new RoomLoader(factoryRegistry);
        List<Room> rooms = roomLoader.load(roomsPath);
        if (rooms.isEmpty()) {
            roomRepo.save(new SingleRoomFactory().create(101, RoomStatus.AVAILABLE));
            roomRepo.save(new SingleRoomFactory().create(102, RoomStatus.AVAILABLE));
            roomRepo.save(new DoubleRoomFactory().create(201, RoomStatus.AVAILABLE));
            roomRepo.save(new DoubleRoomFactory().create(202, RoomStatus.AVAILABLE));
            roomRepo.save(new SuiteRoomFactory().create(301, RoomStatus.AVAILABLE));
            roomRepo.save(new SuiteRoomFactory().create(302, RoomStatus.MAINTENANCE));
        } else {
            for (Room room : rooms) {
                roomRepo.save(room);
            }
        }

        // Core services
        RoomService roomService = new RoomService(roomRepo);
        GuestService guestService = new GuestService(guestRepo);
        AvailabilityService availabilityService = new AvailabilityService(bookingRepo);
        HousekeepingService housekeepingService = new HousekeepingService(taskRepo, roomRepo);

        // Pricing & Refund strategies
        // Pricing & Refund strategies
        PricingService pricingService = new PricingService(new StandardPricingPolicy());

        // Payment adapters
        List<PaymentGateway> gateways = Arrays.asList(
                new PayFastAdapter(new PayFastClient(), "HOTELHUB_KEY"),
                new GlobalPayAdapter(new GlobalPayGateway(), "HOTELHUB_TOKEN")
        );
        PaymentService paymentService = new PaymentService(gateways, config.getPaymentProvider());

        // Observer: notifications & audit log
        InMemoryAuditLog auditLog = new InMemoryAuditLog();
        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new EmailNotificationListener(new ConsoleEmailSender()));
        publisher.subscribe(new SmsNotificationListener(new ConsoleSmsSender()));
        publisher.subscribe(new HousekeepingListener(housekeepingService));
        publisher.subscribe(new AuditLogListener(auditLog));

        RefundPolicy refundPolicy = new MembershipRefundPolicy(new TimeBasedRefundPolicy());
        BookingService bookingService = new BookingService(
                bookingRepo, availabilityService, pricingService, paymentService, refundPolicy, publisher, clock);

        // Reporting
        List<ReportWriter> writers = Arrays.asList(
                new ConsoleReportWriter(),
                new FileReportWriter(Paths.get("monthly_report.txt"))
        );
        ReportService reportService = new ReportService(bookingRepo, roomRepo, writers);

        // Command invoker
        CommandHistory commandHistory = new CommandHistory(auditLog);

        // UI menus
        ConsoleReader reader = new ConsoleReader(new Scanner(System.in));
        Map<String, Menu> menus = new LinkedHashMap<>();
        menus.put("RECEPTIONIST", new ReceptionistMenu(
                reader, bookingService, guestService, roomService, housekeepingService, commandHistory));
        menus.put("HOUSEKEEPING", new HousekeepingMenu(reader, housekeepingService));
        menus.put("MANAGER", new ManagerMenu(
                reader, pricingService, paymentService, reportService, auditLog, clock));

        AcceptanceScenarioRunner scenarioRunner = new AcceptanceScenarioRunner(roomsPath);
        MainMenu mainMenu = new MainMenu(reader, menus, scenarioRunner);
        mainMenu.run();
    }
}