package ticket.booking.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class UserBookingService{
    
    private ObjectMapper objectMapper = new ObjectMapper();

    private List<User> userList;

    private User user;

    private final String USER_FILE_PATH = "app/src/main/java/ticket/booking/localDB/users.json";

    public UserBookingService(User user) throws IOException {
        this.user = user;
        loadUserListFromFile();
    }

    public UserBookingService() throws IOException {
        loadUserListFromFile();
    }

    private void loadUserListFromFile() throws IOException {
        userList = objectMapper.readValue(new File(USER_FILE_PATH), new TypeReference<List<User>>() {});
    }

    public Boolean loginUser(){
        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    public Boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }catch (IOException ex){
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile() throws IOException {
        File usersFile = new File(USER_FILE_PATH);
        objectMapper.writeValue(usersFile, userList);
    }

    public void fetchBookings(){
        Optional<User> userFetched = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        if(userFetched.isPresent()){
            this.user = userFetched.get();
            userFetched.get().printTickets();
        }
    }

//    public Boolean cancelBooking(String ticketId){
//
//
//        Scanner s = new Scanner(System.in);
//        System.out.println("Enter the ticket id to cancel");
//        ticketId = s.next();
//
//        if (ticketId == null || ticketId.isEmpty()) {
//            System.out.println("Ticket ID cannot be null or empty.");
//            return Boolean.FALSE;
//        }
//
//        String finalTicketId1 = ticketId;  //Because strings are immutable
//        boolean removed = user.getTicketsBooked().removeIf(ticket -> ticket.getTicketId().equals(finalTicketId1));
//
//        String finalTicketId = ticketId;
//        user.getTicketsBooked().removeIf(Ticket -> Ticket.getTicketId().equals(finalTicketId));
//        if (removed) {
//            System.out.println("Ticket with ID " + ticketId + " has been canceled.");
//            return Boolean.TRUE;
//        }else{
//        System.out.println("No ticket found with ID " + ticketId);
//            return Boolean.FALSE;
//        }
//    }
//

    public List<Train> getTrains(String source, String destination){
        try{
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        }catch(IOException ex){
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train train){
            return train.getSeats();
    }

//    public Boolean bookTrainSeat(Train train, int row, int seat) {
//        try{
//            TrainService trainService = new TrainService();
//            List<List<Integer>> seats = train.getSeats();
//            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
//                if (seats.get(row).get(seat) == 0) {
//                    seats.get(row).set(seat, 1);
//                    train.setSeats(seats);
//                    trainService.addTrain(train);
//                    return true; // Booking successful
//                } else {
//                    return false; // Seat is already booked
//                }
//            } else {
//                return false; // Invalid row or seat index
//            }
//        }catch (IOException ex){
//            return Boolean.FALSE;
//        }
//    }

//    public Boolean bookTrainSeat(Train train, int row, int seat) {
//        try {
//            TrainService trainService = new TrainService();
//            List<List<Integer>> seats = train.getSeats();
//            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
//                if (seats.get(row).get(seat) == 0) {
//                    seats.get(row).set(seat, 1);
//                    train.setSeats(seats);
//                    trainService.updateTrain(train); // safer than addTrain
//
//                    //  Create a ticket
//                    Ticket ticket = new Ticket(
//                            UUID.randomUUID().toString(),   // ticketId
//                            user.getUserId(),               // userId
//                            train.getStations().get(0),     // source (for demo, or pass real input)
//                            train.getStations().get(train.getStations().size() - 1), // destination
//                            new java.util.Date().toString(), // dateOfTravel (or ask user input)
//                            train
//                    );
//
//                    // Add to user's tickets
//                    user.getTicketsBooked().add(ticket);
//                    //  Update the user inside userList too
//                    for (int i = 0; i < userList.size(); i++) {
//                        if (userList.get(i).getUserId().equals(user.getUserId())) {
//                            userList.set(i, user);
//                            System.out.println("Success");
//                            break;
//                        }
//                    }
//
//                    //  Persist back to users.json
//                    saveUserListToFile();
//
//                    return true; // Booking successful
//                } else {
//                    return false; // Seat already booked
//                }
//            } else {
//                return false; // Invalid row or seat index
//            }
//        } catch (IOException ex) {
//            return Boolean.FALSE;
//        }
//    }

    public Boolean bookTrainSeat(User loggedInUser, Train train, int row, int seat, String source, String destination) {
        try {
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.updateTrain(train); // persist seat booking

                    // Create a ticket
                    Ticket ticket = new Ticket(
                            UUID.randomUUID().toString(),
                            loggedInUser.getUserId(),
                            source,
                            destination,
                            java.time.LocalDate.now().toString(),
                            train
                    );

                    // Add ticket to the actual logged-in user
                    loggedInUser.getTicketsBooked().add(ticket);

                    // Replace this user in the userList and persist to file
                    for (int i = 0; i < userList.size(); i++) {
                        if (userList.get(i).getUserId().equals(loggedInUser.getUserId())) {
                            userList.set(i, loggedInUser);
                            break;
                        }
                    }
                    saveUserListToFile();

                    System.out.println("Ticket ID: " + ticket.getTicketId());
                    return true;
                } else {
                    return false; // Seat already booked
                }
            } else {
                return false; // Invalid row or seat
            }
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    public Optional<User> getUserByNameAndPassword(String name, String password) {
        return userList.stream()
                .filter(u -> u.getName().equals(name) && UserServiceUtil.checkPassword(password, u.getHashedPassword()))
                .findFirst();
    }
    public User getUserFromDb(String username) {
        return userList.stream()
                .filter(u -> u.getName().equals(username))
                .findFirst()
                .orElse(null);
    }

    public Boolean cancelBooking(User user, String ticketId) {
        if (user == null) {
            System.out.println("You must login first.");
            return Boolean.FALSE;
        }

        if (ticketId == null || ticketId.isEmpty()) {
            System.out.println("Ticket ID cannot be null or empty.");
            return Boolean.FALSE;
        }

        // Find the ticket
        Optional<Ticket> ticketOpt = user.getTicketsBooked().stream()
                .filter(ticket -> ticket.getTicketId().equals(ticketId))
                .findFirst();

        if (!ticketOpt.isPresent()) {
            System.out.println("No ticket found with ID " + ticketId);
            return Boolean.FALSE;
        }

        Ticket ticket = ticketOpt.get();

        // 1. Remove from user’s ticket list
        user.getTicketsBooked().remove(ticket);

        try {
            // 2. Free the seat in the train
            Train train = ticket.getTrain();
            List<List<Integer>> seats = train.getSeats();
            boolean seatFreed = false;

            for (int i = 0; i < seats.size(); i++) {
                for (int j = 0; j < seats.get(i).size(); j++) {
                    if (seats.get(i).get(j) == 1) {

                        seats.get(i).set(j, 0);
                        seatFreed = true;
                        break;
                    }
                }
                if (seatFreed) break;
            }

            if (!seatFreed) {
                System.out.println("Warning: Could not find booked seat to free.");
            }

            // 3. Save updated user list
            saveUserListToFile();

            // 4. Update trains.json
            TrainService trainService = new TrainService();
            trainService.updateTrain(train);

            System.out.println("Ticket with ID " + ticketId + " has been canceled and seat freed.");
            return Boolean.TRUE;
        } catch (IOException e) {
            System.out.println("Error while canceling booking: " + e.getMessage());
            return Boolean.FALSE;
        }
    }

}
