package com.hotelhub.ui;

import com.hotelhub.command.CancelBookingCommand;
import com.hotelhub.command.CheckInCommand;
import com.hotelhub.command.CheckOutCommand;
import com.hotelhub.command.CommandHistory;
import com.hotelhub.command.CreateBookingCommand;
import com.hotelhub.exception.HotelException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingBuilder;
import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.Room;
import com.hotelhub.pricing.ExtraType;
import com.hotelhub.service.BookingService;
import com.hotelhub.service.GuestService;
import com.hotelhub.service.HousekeepingService;
import com.hotelhub.service.RoomService;

import java.time.LocalDate;

public class ReceptionistMenu implements Menu {
    private final ConsoleReader reader;
    private final BookingService bookingService;
    private final GuestService guestService;
    private final RoomService roomService;
    private final HousekeepingService housekeepingService;
    private final CommandHistory history;

    public ReceptionistMenu(ConsoleReader reader,
                            BookingService bookingService,
                            GuestService guestService,
                            RoomService roomService,
                            HousekeepingService housekeepingService,
                            CommandHistory history) {
        this.reader = reader;
        this.bookingService = bookingService;
        this.guestService = guestService;
        this.roomService = roomService;
        this.housekeepingService = housekeepingService;
        this.history = history;
    }

    @Override
    public void run() {
        while (true) {
            System.out.println("\n--- Receptionist Menu ---");
            System.out.println("1. List rooms");
            System.out.println("2. Register guest");
            System.out.println("3. Create booking");
            System.out.println("4. Pay booking");
            System.out.println("5. Check in");
            System.out.println("6. Check out");
            System.out.println("7. Cancel booking");
            System.out.println("8. Mark no-show");
            System.out.println("9. List bookings");
            System.out.println("10. Undo last action");
            System.out.println("11. Redo last action");
            System.out.println("0. Back");

            int choice = reader.readInt("Choice: ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        listRooms();
                        break;
                    case 2:
                        registerGuest();
                        break;
                    case 3:
                        createBooking();
                        break;
                    case 4:
                        payBooking();
                        break;
                    case 5:
                        checkIn();
                        break;
                    case 6:
                        checkOut();
                        break;
                    case 7:
                        cancelBooking();
                        break;
                    case 8:
                        markNoShow();
                        break;
                    case 9:
                        listBookings();
                        break;
                    case 10:
                        undo();
                        break;
                    case 11:
                        redo();
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (HotelException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void listRooms() {
        for (Room r : roomService.listRooms()) {
            System.out.println(r);
        }
    }

    private void registerGuest() {
        String name = reader.readLine("Guest name: ");
        String email = reader.readLine("Email: ");
        String phone = reader.readLine("Phone (optional, press Enter to skip): ");
        String levelText = reader.readLine("Membership (REGULAR / SILVER / GOLD): ").toUpperCase();
        MembershipLevel level = levelText.isEmpty() ? MembershipLevel.REGULAR : MembershipLevel.valueOf(levelText);
        Guest g = guestService.register(name, email, phone, level);
        System.out.println("Registered guest: " + g.getName() + " (" + g.getEmail() + ")");
    }

    private void createBooking() {
        String email = reader.readLine("Guest email: ");
        Guest guest = guestService.findByEmail(email);
        int roomNum = reader.readInt("Room number: ");
        Room room = roomService.getRoom(roomNum);
        LocalDate checkIn = reader.readDate("Check-in date");
        LocalDate checkOut = reader.readDate("Check-out date");

        BookingBuilder builder = new BookingBuilder()
                .guest(guest)
                .room(room)
                .dates(checkIn, checkOut);

        String extraBed = reader.readLine("Add Extra Bed? (y/n): ");
        if (extraBed.equalsIgnoreCase("y")) {
            builder.withExtra(ExtraType.EXTRA_BED);
        }
        String pickup = reader.readLine("Add Airport Pickup? (y/n): ");
        if (pickup.equalsIgnoreCase("y")) {
            builder.withExtra(ExtraType.AIRPORT_PICKUP);
        }
        String late = reader.readLine("Add Late Checkout? (y/n): ");
        if (late.equalsIgnoreCase("y")) {
            builder.withExtra(ExtraType.LATE_CHECKOUT);
        }
        String req = reader.readLine("Special requests (optional): ");
        builder.specialRequests(req);

        CreateBookingCommand cmd = new CreateBookingCommand(bookingService, builder);
        history.execute(cmd);
        Booking created = bookingService.findBooking(cmd.getCreatedBookingId());
        System.out.println("Booking #" + created.getId() + " created. Total: " + created.getTotalPrice());
    }

    private void payBooking() {
        int id = reader.readInt("Booking ID: ");
        bookingService.pay(id);
        System.out.println("Booking #" + id + " paid and CONFIRMED.");
    }

    private void checkIn() {
        int id = reader.readInt("Booking ID: ");
        history.execute(new CheckInCommand(bookingService, id));
        System.out.println("Booking #" + id + " checked in.");
    }

    private void checkOut() {
        int id = reader.readInt("Booking ID: ");
        history.execute(new CheckOutCommand(bookingService, housekeepingService, id));
        System.out.println("Booking #" + id + " checked out.");
    }

    private void cancelBooking() {
        int id = reader.readInt("Booking ID: ");
        CancelBookingCommand cmd = new CancelBookingCommand(bookingService, id);
        history.execute(cmd);
        System.out.println("Booking #" + id + " cancelled. Refund: " + cmd.getRefund());
    }

    private void markNoShow() {
        int id = reader.readInt("Booking ID: ");
        bookingService.markNoShow(id);
        System.out.println("Booking #" + id + " marked as NO_SHOW.");
    }

    private void listBookings() {
        for (Booking b : bookingService.listBookings()) {
            System.out.println("#" + b.getId() + " | Guest: " + b.getGuest().getName()
                    + " | Room: " + b.getRoom().getNumber()
                    + " | " + b.getDateRange().getCheckIn() + " to " + b.getDateRange().getCheckOut()
                    + " | Total: " + b.getTotalPrice()
                    + " | Status: " + b.getStatus());
        }
    }

    private void undo() {
        history.undo();
        System.out.println("Undo completed.");
    }

    private void redo() {
        history.redo();
        System.out.println("Redo completed.");
    }
}