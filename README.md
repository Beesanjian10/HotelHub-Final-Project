# HotelHub

HotelHub is my final project for Advanced Software Engineering at An-Najah National University.

The Nablus Grand Hotel's old booking system was a single class (`HotelManager`) that handled pricing, storage, emails, receipts and reports, so it was hard to change and test. I analysed its design problems and rebuilt it as a clean, object-oriented Java application that follows the SOLID principles. The original code is kept in `legacy-hotel/` for comparison.

## Features

- **Rooms:** Single, Double and Suite rooms, loaded from `rooms.txt`. Each room has a status (available, occupied, dirty, maintenance).
- **Bookings:** guests, extras (extra bed, late checkout, airport pickup) and a booking life cycle: pending, confirmed, checked in, checked out, cancelled or no-show.
- **Pricing:** each room type calculates its own charge, and the manager can switch between the Standard and Ramadan Offer pricing policies while the program is running. Money is handled with `BigDecimal` and rounded once at the end.
- **Payments and refunds:** two payment providers (PayFast and GlobalPay) behind one interface, and refund rules based on timing and membership level.
- **Notifications:** email, SMS and an audit log, triggered by booking events.
- **Housekeeping:** cleaning tasks are created automatically after check-out.
- **Reports:** a monthly report written to the console and to a file.
- **Undo/redo** for receptionist actions (create booking, check-in, check-out, cancel).

The program is in-memory with a console menu. It uses no database and no framework.

## Requirements

- Java 17 or newer
- Maven (optional, only for `mvn compile`)

## Build

With Maven:

    mvn compile

Or with plain `javac`:

    javac -d out $(find src/main -name "*.java")

On Windows (PowerShell):

    javac -d out (Get-ChildItem -Recurse src/main -Filter *.java).FullName

## Run

Run from the project root, because the program reads `config.properties` and `rooms.txt` from the current folder.

After `mvn compile`:

    java -cp target/classes Main

After the plain `javac` build:

    java -cp out Main

The main menu offers the Receptionist, Housekeeping and Manager roles, plus option 4, which runs the acceptance scenarios from Appendix A.

## Configuration

- `config.properties`
  - `payment.provider` is `PAYFAST` or `GLOBALPAY`.
  - `rooms.file` is the path to the room file.
- `rooms.txt` has one room per line in the format `TYPE;ROOM_NUMBER[;STATUS]`, for example `SUITE;302;MAINTENANCE`. The status defaults to `AVAILABLE`.

## Project structure

    src/main/java/
    ├── Main.java                 Wires all objects together (the only place that creates concrete classes)
    └── com/hotelhub/
        ├── model/                Room, SingleRoom, DoubleRoom, SuiteRoom, RoomStatus, Guest, Booking, BookingBuilder, Payment
        ├── value/                Immutable value objects: Money, DateRange, Email
        ├── factory/              Factory Method: room factories, registry and RoomLoader (reads rooms.txt)
        ├── state/                State pattern: the booking life cycle
        ├── pricing/              Strategy (PricingPolicy, RefundPolicy) and Decorator (extras)
        ├── payment/              Adapter: PayFast and GlobalPay behind PaymentGateway
        ├── notification/         Observer: BookingEventPublisher, email, SMS, audit and housekeeping listeners
        ├── command/              Command pattern: undo/redo
        ├── repository/           Repository interfaces and in-memory implementations
        ├── service/              Business logic: BookingService, AvailabilityService, ReportService and others
        ├── ui/                   Console menus
        ├── exception/            Custom exception hierarchy
        ├── config/               AppConfig (reads config.properties)
        └── util/                 AdjustableClock (a clock that can be set for testing)
    src/main/java/com/thirdparty/ Simulated external payment libraries (not modified)
    legacy-hotel/                 The original code that was refactored
    rooms.txt, config.properties  Runtime configuration

## Design

The design follows the SOLID principles. Services depend on interfaces and receive them in their constructors, and only `Main` creates concrete classes. Adding a new room type, pricing policy, payment provider or notification channel means adding a class, not editing existing ones.
