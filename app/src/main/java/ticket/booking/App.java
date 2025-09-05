package ticket.booking;

import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.service.UserBookingService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.util.*;

public class App {

    public static void main(String[] args) throws IOException {
        System.out.println("Running Train Booking System");
        Scanner scanner = new Scanner(System.in);
        int option = 0;
        String source = null;
        String dest = null;

        User loggedInUser = null;

        UserBookingService userBookingService;

        try {
            userBookingService = new UserBookingService();
        } catch (IOException ex) {
            System.out.println("Error initializing booking service: " + ex.getMessage());
            return;
        }

        Train trainSelectedForBooking = null;

        while (true) {
            System.out.println("\nChoose option:");
            System.out.println("1. Sign up");
            System.out.println("2. Login");
            System.out.println("3. Fetch Bookings");
            System.out.println("4. Search Trains");
            System.out.println("5. Book a Seat");
            System.out.println("6. Cancel my Booking");
            System.out.println("7. Exit the App");

            if (!scanner.hasNextInt()) {
                System.out.println("Please enter a valid number.");
                scanner.next(); // clear invalid input
                continue;
            }
            option = scanner.nextInt();

            switch (option) {
                case 1: // Sign up
                    System.out.println("Enter the username to signup:");
                    String nameToSignUp = scanner.next();
                    System.out.println("Enter the password to signup:");
                    String passwordToSignUp = scanner.next();
                    User userToSignup = new User(
                            nameToSignUp,
                            passwordToSignUp,
                            UserServiceUtil.hashPassword(passwordToSignUp),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );
                    if (userBookingService.signUp(userToSignup)) {
                        loggedInUser = userToSignup;
                        System.out.println("Sign up successful, you are now logged in.");
                    } else {
                        System.out.println("Sign up failed.");
                    }
                    break;


                case 2: // Login
                    System.out.println("Enter the username to Login:");
                    String nameToLogin = scanner.next();
                    System.out.println("Enter the password to Login:");
                    String passwordToLogin = scanner.next();

                    User loginAttempt = new User(nameToLogin, passwordToLogin,
                            UserServiceUtil.hashPassword(passwordToLogin),
                            new ArrayList<>(),
                            null);

                    userBookingService = new UserBookingService(loginAttempt);

                    if (userBookingService.loginUser()) {
                        // Fetch the actual user from userBookingService
                        loggedInUser = userBookingService.getUserFromDb(nameToLogin);
                        System.out.println("Login successful.");
                    } else {
                        System.out.println("Invalid credentials.");
                    }
                    break;


                case 3: // Fetch Bookings
                    if (loggedInUser == null) {
                        System.out.println("You must login first to fetch your bookings.");
                    } else {
                        System.out.println("Fetching your bookings...");
                        loggedInUser.printTickets();
                    }
                    break;


                case 4: // Search Trains
                    System.out.println("Type your source station:");
                    source = scanner.next();
                    System.out.println("Type your destination station:");
                    dest = scanner.next();

                    List<Train> trains = userBookingService.getTrains(source, dest);
                    if (trains == null || trains.isEmpty()) {
                        System.out.println("No trains found for this route.");
                        break;
                    }

                    int index = 1;
                    for (Train t : trains) {
                        System.out.println(index + ". Train id : " + t.getTrainId());
                        Map<String, String> stationTimes = t.getStationTimes();
                        if (stationTimes != null) {
                            for (Map.Entry<String, String> entry : stationTimes.entrySet()) {
                                System.out.println("   Station: " + entry.getKey() + " | Time: " + entry.getValue());
                            }
                        }
                        index++;
                    }

                    System.out.println("Select a train by typing number (1 - " + trains.size() + "):");
                    int choice = scanner.nextInt();
                    if (choice >= 1 && choice <= trains.size()) {
                        trainSelectedForBooking = trains.get(choice - 1);
                        System.out.println("Selected Train: " + trainSelectedForBooking.getTrainId());
                    } else {
                        System.out.println("Invalid selection.");
                    }
                    break;

                case 5: // Book a seat
                    if (trainSelectedForBooking == null) {
                        System.out.println("Please search and select a train first (Option 4).");
                        break;
                    }
                    if (loggedInUser == null) {
                        System.out.println("You must login before booking a ticket.");
                        break;
                    }

                    System.out.println("Select a seat out of these seats:");
                    List<List<Integer>> seats = userBookingService.fetchSeats(trainSelectedForBooking);
                    if (seats == null || seats.isEmpty()) {
                        System.out.println("No seats available for this train.");
                        break;
                    }

                    for (List<Integer> row : seats) {
                        for (Integer val : row) {
                            System.out.print(val + " ");
                        }
                        System.out.println();
                    }

                    System.out.println("Enter the row:");
                    int row = scanner.nextInt();
                    System.out.println("Enter the column:");
                    int col = scanner.nextInt();

                    System.out.println("Booking your seat...");
//                    Boolean booked = userBookingService.bookTrainSeat(trainSelectedForBooking, row, col);
                    Boolean booked = userBookingService.bookTrainSeat(
                            loggedInUser,
                            trainSelectedForBooking,
                            row,
                            col,
                            source,        // keep the source typed earlier
                            dest           // keep the destination typed earlier
                    );

                    if (Boolean.TRUE.equals(booked)) {
//                        // Create Ticket and add to user
//                        Ticket newTicket = new Ticket(
//                                UUID.randomUUID().toString(),
//                                loggedInUser.getUserId(),
//                                "source_here",       // TODO: save source when selecting train
//                                "destination_here",  // TODO: save destination when selecting train
//                                java.time.LocalDate.now().toString(),
//                                trainSelectedForBooking
//                        );
//                        loggedInUser.getTicketsBooked().add(newTicket);
//
                        System.out.println("Booked! Enjoy your journey.");
//                        System.out.println("Ticket ID: " + newTicket.getTicketId());
                    } else {
                        System.out.println("Can't book this seat.");
                    }
                    break;

                case 6: // Cancel booking
                    if (loggedInUser == null) {
                        System.out.println("You must login first to cancel bookings.");
                        break;
                    }
                    if (loggedInUser.getTicketsBooked().isEmpty()) {
                        System.out.println("You have no bookings to cancel.");
                        break;
                    }

                    System.out.println("Your current bookings:");
                    loggedInUser.printTickets();

                    System.out.println("Enter the Ticket ID to cancel:");
                    String ticketId = scanner.next();

                    userBookingService.cancelBooking(loggedInUser, ticketId);
                    break;


                case 7: // Exit
                    System.out.println("Exiting... Goodbye!");
                    return;

                default:
                    System.out.println("Invalid option, please try again.");
            }
        }
    }
}
