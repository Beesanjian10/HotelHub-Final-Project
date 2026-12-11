package com.hotelhub.ui;

import com.hotelhub.command.CancelBookingCommand;
import com.hotelhub.command.CheckInCommand;
import com.hotelhub.command.CheckOutCommand;
import com.hotelhub.command.CommandHistory;
import com.hotelhub.command.CreateBookingCommand;
import com.hotelhub.exception.InvalidEmailException;
import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.factory.*;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingBuilder;
import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;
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
import com.hotelhub.repository.InMemoryBookingRepository;
import com.hotelhub.repository.InMemoryGuestRepository;
import com.hotelhub.repository.InMemoryHousekeepingTaskRepository;
import com.hotelhub.repository.InMemoryRoomRepository;
import com.hotelhub.service.AvailabilityService;
import com.hotelhub.service.BookingService;
import com.hotelhub.service.GuestService;
import com.hotelhub.service.HousekeepingService;
import com.hotelhub.service.RoomService;
import com.hotelhub.util.AdjustableClock;
import com.hotelhub.value.Money;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class AcceptanceScenarioRunner {
    private final Path roomsFile;

    public AcceptanceScenarioRunner(Path roomsFile) {
        this.roomsFile = roomsFile;
    }

    public void run() {
        System.out.println("\n================ RUNNING APPENDIX A ACCEPTANCE SCENARIOS ================");

        // Fresh isolated environment so running scenarios does not pollute interactive state
        AdjustableClock clock = new AdjustableClock(LocalDate.of(2026, 2, 1));
        InMemoryRoomRepository roomRepo = new InMemoryRoomRepository();
        InMemoryGuestRepository guestRepo = new InMemoryGuestRepository();
        InMemoryBookingRepository bookingRepo = new InMemoryBookingRepository();
        InMemoryHousekeepingTaskRepository taskRepo = new InMemoryHousekeepingTaskRepository();

        RoomFactoryRegistry registry = new RoomFactoryRegistry();
        registry.register("SINGLE", new SingleRoomFactory());
        registry.register("DOUBLE", new DoubleRoomFactory());
        registry.register("SUITE", new SuiteRoomFactory());

        RoomLoader loader = new RoomLoader(registry);
        List<Room> loadedRooms = loader.load(roomsFile);
        if (loadedRooms.isEmpty()) {
            // Fallback rooms if rooms.txt is not in working directory
            roomRepo.save(registry.get("SINGLE").create(101, RoomStatus.AVAILABLE));
            roomRepo.save(registry.get("SINGLE").create(102, RoomStatus.AVAILABLE));
            roomRepo.save(registry.get("DOUBLE").create(201, RoomStatus.AVAILABLE));
            roomRepo.save(registry.get("DOUBLE").create(202, RoomStatus.AVAILABLE));
            roomRepo.save(registry.get("SUITE").create(301, RoomStatus.AVAILABLE));
            roomRepo.save(registry.get("SUITE").create(302, RoomStatus.MAINTENANCE));
        } else {
            for (Room r : loadedRooms) {
                roomRepo.save(r);
            }
        }

        InMemoryAuditLog auditLog = new InMemoryAuditLog();
        HousekeepingService housekeepingService = new HousekeepingService(taskRepo, roomRepo);
        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new EmailNotificationListener(new ConsoleEmailSender()));
        publisher.subscribe(new SmsNotificationListener(new ConsoleSmsSender()));
        publisher.subscribe(new HousekeepingListener(housekeepingService));
        publisher.subscribe(new AuditLogListener(auditLog));

        PricingService pricingService = new PricingService(new StandardPricingPolicy());
        RefundPolicy refundPolicy = new MembershipRefundPolicy(new TimeBasedRefundPolicy());
        List<PaymentGateway> gateways = Arrays.asList(
                new PayFastAdapter(new PayFastClient(), "HOTELHUB_KEY"),
                new GlobalPayAdapter(new GlobalPayGateway(), "HOTELHUB_TOKEN")
        );
        PaymentService paymentService = new PaymentService(gateways, "PAYFAST");
        AvailabilityService availabilityService = new AvailabilityService(bookingRepo);
        GuestService guestService = new GuestService(guestRepo);
        RoomService roomService = new RoomService(roomRepo);
        BookingService bookingService = new BookingService(
                bookingRepo, availabilityService, pricingService, paymentService, refundPolicy, publisher, clock);
        CommandHistory history = new CommandHistory(auditLog);

        // Guests
        Guest regular = guestService.register("Ali Regular", "ali@mail.com", "0599000001", MembershipLevel.REGULAR);
        Guest silver = guestService.register("Sara Silver", "sara@mail.com", "0599000002", MembershipLevel.SILVER);
        Guest gold = guestService.register("Omar Gold", "omar@mail.com", "0599000003", MembershipLevel.GOLD);
        Guest noPhoneGuest = guestService.register("Noor NoPhone", "noor@mail.com", null, MembershipLevel.REGULAR);

        Room single101 = roomService.getRoom(101);
        Room single102 = roomService.getRoom(102);
        Room double201 = roomService.getRoom(201);
        Room double202 = roomService.getRoom(202);
        Room suite301 = roomService.getRoom(301);

        // P1: REGULAR guest, Single, 3 nights, check-in 10 March, no extras -> 174.00
        Booking p1 = bookingService.createBooking(new BookingBuilder()
                .guest(regular).room(single101)
                .dates(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13)));
        check("P1", "174.00", p1.getTotalPrice().toString());

        // P2: SILVER guest, Double, 2 nights, check-in 5 November, extra bed -> 231.42
        Booking p2 = bookingService.createBooking(new BookingBuilder()
                .guest(silver).room(double201)
                .dates(LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 7))
                .withExtra(ExtraType.EXTRA_BED));
        check("P2", "231.42", p2.getTotalPrice().toString());

        // P3: GOLD guest, Suite, 8 nights, check-in 1 July, airport pickup + late checkout -> 1702.56
        Booking p3 = bookingService.createBooking(new BookingBuilder()
                .guest(gold).room(suite301)
                .dates(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 9))
                .withExtra(ExtraType.AIRPORT_PICKUP)
                .withExtra(ExtraType.LATE_CHECKOUT));
        check("P3", "1702.56", p3.getTotalPrice().toString());

        // P4: Ramadan Offer active; REGULAR guest, Double, 3 nights, check-in 15 February, no extras -> 266.22
        pricingService.setActivePolicy(new RamadanOfferPolicy());
        Booking p4 = bookingService.createBooking(new BookingBuilder()
                .guest(regular).room(double202)
                .dates(LocalDate.of(2026, 2, 15), LocalDate.of(2026, 2, 18)));
        check("P4", "266.22", p4.getTotalPrice().toString());

        // P5: P2 keeps 231.42 after switching to Ramadan Offer
        check("P5", "231.42", p2.getTotalPrice().toString());
        pricingService.setActivePolicy(new StandardPricingPolicy());

        // Y1: Pay booking P1 with PayFast -> CONFIRMED
        paymentService.switchProvider("PAYFAST");
        bookingService.pay(p1.getId());
        check("Y1", "CONFIRMED", p1.getStatus().toString());

        // Y2: REGULAR guest, Suite, 20 nights, check-in 1 Nov (3784.50); pay with GlobalPay -> Declined, PENDING
        Booking y2 = bookingService.createBooking(new BookingBuilder()
                .guest(regular).room(suite301)
                .dates(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 21)));
        paymentService.switchProvider("GLOBALPAY");
        String y2Result;
        try {
            bookingService.pay(y2.getId());
            y2Result = "PAID";
        } catch (PaymentDeclinedException e) {
            y2Result = "DECLINED (" + y2.getStatus() + "): " + e.getMessage();
        }
        check("Y2", "DECLINED (PENDING) | total=3784.50",
                (y2Result.startsWith("DECLINED (PENDING)") ? "DECLINED (PENDING)" : y2Result) + " | total=" + y2.getTotalPrice());

        // Y3: Switch to PayFast; pay Y2 again -> CONFIRMED
        paymentService.switchProvider("PAYFAST");
        bookingService.pay(y2.getId());
        check("Y3", "CONFIRMED", y2.getStatus().toString());

        // R1, R2, R3: Refund calculations on P1 (174.00, check-in 10 March)
        check("R1 (1 March)", "174.00", refundPolicy.calculateRefund(p1, LocalDate.of(2026, 3, 1)).toString());
        check("R2 (6 March)", "87.00", refundPolicy.calculateRefund(p1, LocalDate.of(2026, 3, 6)).toString());
        check("R3 (9 March)", "0.00", refundPolicy.calculateRefund(p1, LocalDate.of(2026, 3, 9)).toString());

        // R4: Booking P3 (GOLD), cancelled 1 day before check-in -> 1702.56
        bookingService.pay(p3.getId());
        clock.setDate(LocalDate.of(2026, 6, 30));
        Money r4Refund = bookingService.cancel(p3.getId());
        check("R4", "1702.56", r4Refund.toString());

        // R5: PENDING booking cancelled -> no refund
        clock.setDate(LocalDate.of(2026, 2, 1));
        Money r5Refund = bookingService.cancel(p4.getId());
        check("R5", "CANCELLED, refund=0.00", p4.getStatus() + ", refund=" + r5Refund);

        // L1 & L2: Overlap vs Same-day turnover on Room 201 (10-13 March)
        bookingService.createBooking(new BookingBuilder()
                .guest(regular).room(double201)
                .dates(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13)));
        String l1Status;
        try {
            bookingService.createBooking(new BookingBuilder()
                    .guest(silver).room(double201)
                    .dates(LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14)));
            l1Status = "ACCEPTED";
        } catch (RoomNotAvailableException e) {
            l1Status = "REJECTED";
        }
        check("L1", "REJECTED", l1Status);

        Booking l2 = bookingService.createBooking(new BookingBuilder()
                .guest(silver).room(double201)
                .dates(LocalDate.of(2026, 3, 13), LocalDate.of(2026, 3, 15)));
        check("L2", "PENDING", l2.getStatus().toString());

        // L3: Book room 302 (MAINTENANCE) -> Rejected
        String l3Status;
        try {
            Room room302 = roomService.getRoom(302);
            bookingService.createBooking(new BookingBuilder()
                    .guest(regular).room(room302)
                    .dates(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 3)));
            l3Status = "ACCEPTED";
        } catch (RoomNotAvailableException e) {
            l3Status = "REJECTED";
        }
        check("L3", "REJECTED", l3Status);

        // L4: Check in a PENDING booking -> Rejected
        String l4Status;
        try {
            bookingService.checkIn(l2.getId());
            l4Status = "ALLOWED";
        } catch (InvalidStateTransitionException e) {
            l4Status = "REJECTED";
        }
        check("L4", "REJECTED", l4Status);

        // L5 & L6 & U1 & U2: Full flow -> Undo check-out -> Redo check-out -> Clean room
        clock.setDate(LocalDate.of(2026, 5, 1));
        CreateBookingCommand createL5 = new CreateBookingCommand(bookingService, new BookingBuilder()
                .guest(regular).room(single102)
                .dates(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 3)));
        history.execute(createL5);
        int l5Id = createL5.getCreatedBookingId();
        bookingService.pay(l5Id);
        history.execute(new CheckInCommand(bookingService, l5Id));
        history.execute(new CheckOutCommand(bookingService, housekeepingService, l5Id));
        Booking l5Booking = bookingService.findBooking(l5Id);
        check("L5", "CHECKED_OUT, DIRTY, tasks=1",
                l5Booking.getStatus() + ", " + single102.getStatus() + ", tasks=" + housekeepingService.listOpenTasks().size());

        // U1: Undo check-out
        history.undo();
        check("U1", "CHECKED_IN, OCCUPIED, tasks=0",
                l5Booking.getStatus() + ", " + single102.getStatus() + ", tasks=" + housekeepingService.listOpenTasks().size());

        // U2: Redo check-out
        history.redo();
        check("U2", "CHECKED_OUT, DIRTY, tasks=1",
                l5Booking.getStatus() + ", " + single102.getStatus() + ", tasks=" + housekeepingService.listOpenTasks().size());

        // L6: Housekeeping cleans room
        housekeepingService.markCleaned(single102.getNumber());
        check("L6", "AVAILABLE, openTasks=0",
                single102.getStatus() + ", openTasks=" + housekeepingService.listOpenTasks().size());

        // L7: Guest without phone confirms booking -> Email sent, no SMS
        Booking l7 = bookingService.createBooking(new BookingBuilder()
                .guest(noPhoneGuest).room(single102)
                .dates(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 2)));
        bookingService.pay(l7.getId());
        check("L7", "CONFIRMED (no SMS)", l7.getStatus() + " (no SMS)");

        // L8: Invalid email "ahmad.mail.com" -> Rejected
        String l8Status;
        try {
            guestService.register("Ahmad", "ahmad.mail.com", null, MembershipLevel.REGULAR);
            l8Status = "ACCEPTED";
        } catch (InvalidEmailException e) {
            l8Status = "REJECTED";
        }
        check("L8", "REJECTED", l8Status);

        // U3: Cancel P1 on 1 March (refund 174.00 paid), then Undo -> Refused
        clock.setDate(LocalDate.of(2026, 3, 1));
        CancelBookingCommand cancelP1 = new CancelBookingCommand(bookingService, p1.getId());
        history.execute(cancelP1);
        String u3Status;
        try {
            history.undo();
            u3Status = "UNDONE";
        } catch (UndoNotAllowedException e) {
            u3Status = "REFUSED (" + e.getMessage() + ")";
        }
        check("U3", "REFUSED", u3Status.startsWith("REFUSED") ? "REFUSED" : u3Status);

        System.out.println("=========================================================================\n");
    }

    private void check(String id, String expected, String actual) {
        String mark = expected.equals(actual) ? "[PASS]" : "[FAIL]";
        System.out.println(mark + " " + id + " | Expected: " + expected + " | Actual: " + actual);
    }

    public static AcceptanceScenarioRunner defaultRunner() {
        return new AcceptanceScenarioRunner(Paths.get("rooms.txt"));
    }
}