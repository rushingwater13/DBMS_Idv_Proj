import java.sql.Connection;
import java.sql.Statement;
import java.util.Scanner;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class IP {

    // Database credentials
    final static String HOSTNAME = "pete0177-sql-server.database.windows.net";
    final static String DBNAME   = "cs-dsa-4513-sql-db";
    final static String USERNAME = "pete0177";
    final static String PASSWORD = "N4hwA$k0!h";

    // Database connection string
    final static String URL = String.format("jdbc:sqlserver://%s:1433;database=%s;user=%s;password=%s;encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30;",
            HOSTNAME, DBNAME, USERNAME, PASSWORD);
    
    // Query templates
    final static String QUERY_TEMPLATE_1 = "EXEC IP_option_1 @plid = ?, @plname = ?;";

    final static String QUERY_TEMPLATE_2 = "EXEC IP_option_2 @plid = ?, @plname = ?, @pid = ?, @destination = ?;";
    
    final static String QUERY_TEMPLATE_3 = "SELECT * FROM Pilot;";
    
    // Menu prompt
    final static String PROMPT =
        "\nPlease select one of the options below:\n" +
        "1) Insert a new visitor into the database and associate them with one or more park programs.\n" +
        "2) Insert a new ranger into the database and assign them to a ranger team.\n" +
        "3) Insert a new ranger team into the database and set its leader.\n" +
        "4) Insert a new donation from a donor.\n" +
        "5) Insert a new researcher into the database and associate them with one or more ranger teams.\n" +
        "6) Insert a report submitted by a ranger team to a researcher.\n" +
        "7) Insert a new park program into the database for a specific park.\n" +
        "8) Retrieve the names and contact information of all emergency contacts for a specific person.\n" +
        "9) Retrieve the list of visitors enrolled in a specific park program, including their accessibility needs.\n" +
        "10) Retrieve all park programs for a specific park that started after a given date.\n" +
        "11) Retrieve the total and average donation amount received in a month from all anonymous donors\n." +
        "12) Retrieve the list of rangers in a team, including their certifications, years of service and their role in the team.\n" +
        "13) Retrieve the names, IDs, contact information, and newsletter subscription status of all individuals in the database.\n" +
        "14) Update the salary of researchers overseeing more than one ranger team by a 3% increase.\n" +
        "15) Delete visitors who have not enrolled in any park programs and whose park passes have expired.\n" +
        "16) Import: enter new teams from a data file until the file is empty.\n" +
        "17) Export: retrieve names and mailing addresses of all people in the mailing list and output them to a data file.\n" +
        "18) Quit\n";

    static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) throws SQLException {

        System.out.println("Welcome to the Individual Project application!");
        final Scanner sc = new Scanner(System.in);
        String option = "";

        while (!option.equals("18")) {
            System.out.println(PROMPT);
            option = sc.next();

            switch (option) {
                case "1":
                    // Option 1
                	//Grab Visitor ID
                	System.out.println("Please enter Visitor ID: ");
                    final int ID_number = sc.nextInt();
                    
                    //Grab Visitor Name
                    String[] parts = null;
                    while (true) {
                        System.out.println("Please enter Visitor name (Last, First, MI): ");
                        sc.nextLine();
                        String full_name = sc.nextLine();

                        //split up the parts and check format
                        parts = full_name.split(",");
                        if(parts.length == 2 || parts.length == 3) {
                            break; // correct format, carry on
                        } else {
                            System.out.println("Invalid format. Please include last name, first name, and (optional) middle initial (seperated by commas).");
                        }
                    }

                    //put the parts into the name variables
                    String last_name = parts[0].trim();
                    String first_name = parts[1].trim();
                    String middle_initial = parts[2].trim();


                    //Grab Visitor Date of Birth
                    LocalDate date_of_birth;
                    while(true) {
                        System.out.println("Please enter Visitor date of birth (YYYY-MM-DD): ");
                        sc.nextLine();
                        final String dob_string = sc.nextLine();

                        try {
                            date_of_birth = LocalDate.parse(dob_string, formatter);
                            break; // correct format, so carry on
                        } catch (DateTimeParseException e) {
                            System.out.println("Invalid format. Please enter as YYYY-MM-DD (ex. 2023-03-13).");
                        }
                    }

                    //Grab Visitor Gender
                    String gender;
                    while(true) {
                        System.out.println("Please enter Visitor gender (Male, Female, other, Prefer not to answer): ");
                        sc.nextLine();
                        gender = sc.nextLine().trim().toLowerCase();

                        if(gender.equals("male") || gender.equals("female") || gender.equals("other") || gender.equals("perfer not to answer")) {
                            break;  // valid input, carry on
                        } else {
                            System.out.println("Please enter 'male', 'female', 'other', or 'prefer not to answer' only.");
                        }
                    }

                    //Grab Visitor Address
                    while(true) {
                        System.out.println("Please enter Visitor address (ex. 13 Hazelwood St, Norman, OK, 73064): ");
                        sc.nextLine();
                        String full_address = sc.nextLine();

                        //parse the address
                        parts = full_address.split(",");
                        if(parts.length == 4) {
                            break; //correct format, carry on
                        } else {
                            System.out.println("Invalid format. Please enter street, city, and state, zip (include 3 commas).");
                        }
                    }

                    // fill in the parts of the address
                    String street = parts[0].trim();
                    String city = parts[1].trim();
                    String state = parts[2].trim();
                    String postal_code = parts[3].trim();
                    


                    //Grab if Visitor is Subscribed to Newsletter
                    String answer;
                    while(true) {
                        System.out.println("Please enter Visitor newsletter subscription status (y/n): ");
                        sc.nextLine();
                        answer = sc.nextLine().trim().toLowerCase();

                        if(answer.equals("y") || answer.equals("n")) {
                            break; //correct format, carry on
                        } else {
                            System.out.println("Invalid format. Please enter only 'y' or 'n'.");
                        }
                    }

                    //Grab Visitor phone numbers
                    String phone_string;
                    while(true) {
                        System.out.println("Please enter visitor phone numbers (comma separated): ");
                        sc.nextLine();
                        phone_string = sc.nextLine();

                        if(!phone_string.isEmpty()) {
                            break; // not empty, carry on
                        } else {
                            System.out.println("Please enter a phone number.");
                        }
                    }
                    // Split on commas
                    String[] phone_nums = phone_string.split(",");
                    List<String> phone_List = new ArrayList<>();
                    for(String p : phone_nums) {
                        String trimmed = p.trim();
                        phone_List.add(trimmed);
                    }


                    //Grab Visitor email addresses
                    String email_string;
                    while(true) {
                        System.out.println("Please enter visitor email addresses (comma separated): ");
                        sc.nextLine();
                        email_string = sc.nextLine();

                        if(!email_string.isEmpty()) {
                            break; // not empty, carry on
                        } else {
                            System.out.println("Please enter an email address.");
                        }
                    }
                    // Split on commas
                    String[] emails = email_string.split(",");
                    List<String> email_List = new ArrayList<>();
                    for(String e : emails) {
                        String trimmed = e.trim();
                        email_List.add(trimmed);
                    }


                    //Grab Visitor program enrollment
                    int count = 0;
                    List<String> park_List = new ArrayList<>();
                    List<String> prog_List = new ArrayList<>();
                    List<LocalDate> visit_List = new ArrayList<>();
                    List<String> access_List = new ArrayList<>();
                    while(count == 0) {
                        while(true) {
                            System.out.println("Please enter National Park and program name to enroll in (comma separated): ");
                            sc.nextLine();
                            String park_prog = sc.nextLine();

                            parts = park_prog.split(",");
                            if(parts.length == 2) {
                                break; //correct format, 
                            } else {
                                System.out.println("Invalid format. Please enter National Park and program name (ex. Zion, guided hike)");
                            }
                        }
                        String NP_name = parts[0].trim().toLowerCase();
                        park_List.add(NP_name);
                        String prog_name = parts[1].trim().toLowerCase();
                        prog_List.add(prog_name);

                        while(true) {
                            System.out.println("Please enter program visit date (YYYY-MM-DD): ");
                            sc.nextLine();
                            final String date_string = sc.nextLine();

                            try {
                                LocalDate visit_date = LocalDate.parse(date_string, formatter);
                                visit_List.add(visit_date);
                                break; // correct format, so carry on
                            } catch (DateTimeParseException e) {
                                System.out.println("Invalid format. Please enter as YYYY-MM-DD (ex. 2023-03-13).");
                            }
                        }

                        System.out.println("Please enter any accessibility needs: ");
                        sc.nextLine();
                        String access = sc.nextLine();
                        access_List.add(access.trim());

                        while(true) {
                            System.out.println("Would you like to enroll in another program? (y/n)");
                            sc.nextLine();
                            answer = sc.nextLine().trim().toLowerCase();

                            if(answer.equals("y")) {
                                break; //correct format, carry on
                            } else if (answer.equals("n")) {
                                count = 1;
                            } else {
                                System.out.println("Invalid format. Please enter only 'y' or 'n'.");
                            }
                        }
                    }
                    

                    System.out.println("Connecting to the database...");
                    // Get a database connection and prepare a query statement
                    try (final Connection connection = DriverManager.getConnection(URL)) {
                        try (
                            final PreparedStatement statement = connection.prepareStatement(QUERY_TEMPLATE_1)) {
                            // Populate the query template with the data collected from the user
                            statement.setInt(1, ID_number);
                            statement.setString(2, first_name);

                            System.out.println("Dispatching the query...");
                            // Actually execute the populated query
                            final int rows_inserted = statement.executeUpdate();
                            System.out.println(String.format("Done. %d rows inserted.", rows_inserted));
                        }
                    }
                    
                    break;

                case "2":
                    // Option 2
                	System.out.println("Please enter Pilot ID: ");
                    final int plid2 = sc.nextInt();
                    
                    //Grab Pilot Name
                    System.out.println("Please enter Pilot Name: ");
                    sc.nextLine();
                    final String plname2 = sc.nextLine();
                    
                    //Grab Passenger ID
                    System.out.println("Please enter Passenger ID: ");
                    final int pid = sc.nextInt();
                    
                    //Grab Destination
                    System.out.println("Please enter a Destination: ");
                    sc.nextLine();
                    final String destination = sc.nextLine();
                    
                    System.out.println("Connecting to the database...");
                    // Get a database connection and prepare a query statement
                    try (final Connection connection = DriverManager.getConnection(URL)) {
                        try (
                            final PreparedStatement statement = connection.prepareStatement(QUERY_TEMPLATE_2)) {
                            // Populate the query template with the data collected from the user
                            statement.setInt(1, plid2);
                            statement.setString(2, plname2);
                            statement.setInt(3, pid);
                            statement.setString(4, destination);

                            System.out.println("Dispatching the query...");
                            // Actually execute the populated query
                            final int rows_inserted = statement.executeUpdate();
                            System.out.println(String.format("Done. %d rows inserted.", rows_inserted));
                        }
                    }
                    break;

                case "3":
                    // Option 3
                	System.out.println("Connecting to the database...");
                    // Get the database connection, create statement and execute it right away, as no user input need be collected
                    try (final Connection connection = DriverManager.getConnection(URL)) {
                        System.out.println("Dispatching the query...");
                        try (
                            final Statement statement = connection.createStatement();
                            final ResultSet resultSet = statement.executeQuery(QUERY_TEMPLATE_3)) {

                                System.out.println("Contents of the Student table:");
                                System.out.println("Pilot ID | Pilot Name | Hours Flown");

                                // Unpack the tuples returned by the database and print them out to the user
                                while (resultSet.next()) {
                                    System.out.println(String.format("%s | %s | %s ",
                                        resultSet.getInt(1),
                                        resultSet.getString(2),
                                        resultSet.getString(3)));
                                }
                        }
                    }
                	
                    break;

                case "4":
                    // Option 4:
                    break;

                case "5":
                    // Option 5:
                    break;

                case "6":
                    // Option 6:
                    break;

                case "7":
                    // Option 7:
                    break;

                case "8":
                    // Option 8:
                    break;

                case "9":
                    // Option 9:
                    break;

                case "10":
                    // Option 10:
                    break;

                case "11":
                    // Option 11:
                    break;

                case "12":
                    // Option 12:
                    break;

                case "13":
                    // Option 13:
                    break;

                case "14":
                    // Option 14:
                    break;

                case "15":
                    // Option 15:
                    break;

                case "16":
                    // Option 16:
                    break;

                case "17":
                    // Option 17:
                    break;

                case "18":
                	// Option 18: Exit Program
                    System.out.println("Exiting! Goodbye!");
                    break;

                default:
                    System.out.println(String.format("Unrecognized option: %s. Please try again.", option));
                    break;
            }
        }

        sc.close();
    }
}
