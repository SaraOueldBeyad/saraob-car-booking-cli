package com.saraob;

import com.saraob.booking.*;
import com.saraob.car.Car;
import com.saraob.car.CarArrayDataAccessService;
import com.saraob.car.CarDAO;
import com.saraob.user.User;
import com.saraob.user.UserArrayDataAccessService;
import com.saraob.user.UserDAO;
import com.saraob.user.UserService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Main {
    public static void main(String[] args) {

        Scanner scnr = new Scanner(System.in);

        CarBookingDAO carBookingFileDataAccessService = new CarBookingFileDataAccessService("carbooking.dat");
        CarDAO carDAO = new CarArrayDataAccessService();
        UserDAO userDAO = new UserArrayDataAccessService();

        CarBookingService carBookingService = new CarBookingService(carBookingFileDataAccessService, carDAO, userDAO);

        int choice = 0;

        do {
            System.out.println("""
                    1 - Book Car
                    2 - Delete Booking
                    3 - View All User Booked Cars
                    4 - View All Bookings
                    5 - View Available Cars
                    6 - View Available Electric Cars
                    7 - View All Users
                    8 - Exit
                    """);
            try {
                System.out.print("Please select an option from the menu: ");
                choice = scnr.nextInt();
                scnr.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Please enter a number from the menu.");
                choice = 0;
                scnr.nextLine();
            }

            switch (choice) {
                case 1 -> {
                    try {
                        System.out.print("Please enter user ID: ");
                        UUID userId = UUID.fromString(scnr.nextLine());

                        System.out.print("Please enter car ID: ");
                        UUID carId = UUID.fromString(scnr.nextLine());

                        System.out.print("Please enter a valid start date (YYYY-MM-DD): ");
                        LocalDate startDate = LocalDate.parse(scnr.nextLine());

                        System.out.print("Please enter a valid end date (YYYY-MM-DD): ");
                        LocalDate endDate = LocalDate.parse(scnr.nextLine());

                        System.out.println(carBookingService.bookCar(userId, carId, startDate, endDate));

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    } catch (IllegalStateException e) {
                        System.out.println(e.getMessage());
                    } catch (DateTimeParseException e) {
                        System.out.println("The provided date is invalid.");
                    }
                }
                case 2 -> {
                    try {
                        System.out.print("Please enter your booking ID: ");
                        UUID bookingId = UUID.fromString(scnr.nextLine());
                        System.out.println(carBookingService.deleteBooking(bookingId));
                    } catch (IllegalArgumentException e) {
                        System.out.println("The provided booking ID is invalid.");
                    } catch (NullPointerException e) {
                        System.out.println("Please provide a valid booking ID");
                    } catch (NoSuchElementException e) {
                        System.out.println("No booking was found with the provided ID.");
                    }
                }
                case 3 -> {
                    try {
                        System.out.print("Please enter user ID: ");
                        UUID userId = UUID.fromString(scnr.nextLine());

                        List<CarBooking> userBookings = carBookingService.getUserBookedCars(userId);

                        if (userBookings.size() == 0) {
                            System.out.println("User has no bookings.");
                        } else {
                            for (CarBooking carBooking : userBookings) {
                                System.out.println(carBooking);
                            }
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println("The provided user ID is invalid.");
                    }
                }
                case 4 -> {
                    List<CarBooking> carBookings = carBookingService.getAllCarBookings();
                    if (carBookings.size() == 0){
                        System.out.println("There is no bookings.");
                    } else {
                        for (CarBooking carBooking : carBookings){
                            System.out.println(carBooking);
                        }
                    }
                }
                case 5 -> {
                    try {
                        System.out.print("Please enter a valid start date (YYYY-MM-DD): ");
                        LocalDate startDate = LocalDate.parse(scnr.nextLine());

                        System.out.print("Please enter a valid end date (YYYY-MM-DD): ");
                        LocalDate endDate = LocalDate.parse(scnr.nextLine());

                        List<Car> cars = carBookingService.getAvailableCars(startDate, endDate);

                        if (cars.size() == 0){
                            System.out.println("There is no available cars for the provided dates.");
                        } else {
                            for (Car car : cars){
                                System.out.println(car);
                            }
                        }
                    } catch (DateTimeParseException e) {
                        System.out.println("The provided date is invalid.");
                    } catch (IllegalArgumentException e){
                        System.out.println("Please provide a valid date.");
                    }
                }
                case 6 -> {
                    try {
                        System.out.print("Please enter a valid start date (YYYY-MM-DD): ");
                        LocalDate startDate = LocalDate.parse(scnr.nextLine());

                        System.out.print("Please enter a valid end date (YYYY-MM-DD): ");
                        LocalDate endDate = LocalDate.parse(scnr.nextLine());

                        List<Car> electricCars = carBookingService.getAvailableElectricCars(startDate, endDate);

                        if (electricCars.size() == 0){
                            System.out.println("There is no available electric cars for the provided dates.");
                        } else {
                            for (Car car : electricCars){
                                System.out.println(car);
                            }
                        }
                    } catch (DateTimeParseException e) {
                        System.out.println("The provided date is invalid.");
                    }
                }
                case 7 -> {
                    UserService userService = new UserService(userDAO);
                    for (User user : userService.getAllUsers()){
                        System.out.println(user);
                    }
                }
                case 8 -> System.out.println("Exit.");
                default -> System.out.println("Please provide a valid number from the menu.");
            }
            System.out.println();
        } while (choice != 8);

    }
}
