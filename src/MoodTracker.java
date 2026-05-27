import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Iterator;

public class MoodTracker {
    Scanner scanner;
    ArrayList<Mood> moods;

    public MoodTracker(){
        scanner = new Scanner(System.in);
        moods = new ArrayList<>();
    }

    //Start the tracker for mood manipulation.
    public void start(){
        while(true){
            System.out.println("Press 'a' to add mood\n" +
                    "'d' to delete mood(s)\n" +
                    "'e' to edit mood\n" +
                    "'s' to search for moods\n" +
                    "'m' to get all moods\n" +
                    "'w' to write the moods to a file\n" +
                    "Type 'Exit' to exit");

            String menuOption = scanner.nextLine();
            switch(menuOption){
                case "a":
                    addMood();
                    continue;
                case "d":
                    deleteMood();
                    continue;
                case "e":
                    editMood();
                    continue;
                case "s":
                    searchMood();
                    continue;
                case "m":
                    getAllMoods();
                    continue;
                case "w":
                    writeMood();
                    continue;
                case "Exit":
                    System.out.println("Thank you for using mood tracker. Goodbye!");
                    break;
                default:
                    System.out.println("Not a valid input.");
            }
        }
    }

    // Implementing addMood method to add moods in the tracker.
    private void addMood(){
        System.out.println("Enter mood name.");
        String moodName = scanner.nextLine();
        System.out.println("Are you adding mood for current date? (y/n)");
        String isForCurrentDate = scanner.nextLine();
        Mood moodToAdd = null;
        if(isForCurrentDate.equalsIgnoreCase("n")){
            try{
                System.out.println("Input the date in dd/MM/yyyy format.");
                String dateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate moodDate = LocalDate.parse(dateStr, dateFormatter);
                System.out.println("Input the time in HH:mm:ss format");
                String timeStr = scanner.nextLine();
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                LocalTime moodTime  = LocalTime.parse(timeStr, timeFormatter);
                System.out.println("Add notes about this mood.");
                String moodNotes = scanner.nextLine();
                if(moodNotes.strip().equalsIgnoreCase("")){
                    moodToAdd = new Mood(moodName, moodDate, moodTime);
                }else{
                    moodToAdd = new Mood(moodName, moodDate, moodTime,moodNotes);
                }
            }catch(DateTimeParseException dfe){
                System.out.println("Incorrect format of date and time. Cannot create mood.\n"+dfe);
            }
        }else{
            System.out.println("Add notes about this mood.");
            String moodNotes = scanner.nextLine();
            if(moodNotes.strip().equalsIgnoreCase("")){
                moodToAdd = new Mood(moodName);
            }else{
                moodToAdd = new Mood(moodName, moodNotes);
            }
        }
        try{
            boolean isValid = isMoodValid(moodToAdd, moods);
            if(isValid) {
                moods.add(moodToAdd);
                System.out.println("The mood has been added to the tracker");
            }
        }catch(InvalidMoodException ime){
            System.out.println("The mood is not valid.");
        }
    }

    //Validating moods before adding.
    public static boolean isMoodValid(Mood mood, ArrayList<Mood> moods)
            throws InvalidMoodException{
        for(Mood tempMood : moods){
            if(tempMood.equals(mood)){
                throw new InvalidMoodException();
            }
        }
        return true;
    }

    //Implementing deleteMood method to delete moods from the tracker.
    private void deleteMood(){
        System.out.println("Press 1 to delete all moods by date.");
        System.out.println("Press 2 to delete a specific mood.");
        String deleteVariant = scanner.nextLine();

        if(deleteVariant.equals("1")){
            try{
                System.out.println("Enter date in dd/MM/yyyy format.");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, formatter);

                boolean isMoodDeleted = deleteMoodsByDate(moodDate, moods);

                if(isMoodDeleted){
                    System.out.println("The moods have been deleted.");
                }else{
                    System.out.println("No matching moods found.");
                }
            }catch(DateTimeParseException dte){
                System.out.println("Incorrect format of date. Cannot delete mood.");
            }
        }else if(deleteVariant.equals("2")){
            try{
                System.out.println("Enter the mood name.");
                String moodName = scanner.nextLine();
                System.out.println("Enter the date in dd/MM/yyyy format");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
                System.out.println("Enter the time in HH:mm:ss format.");
                String moodTimeStr = scanner.nextLine();
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                LocalTime moodTime = LocalTime.parse(moodTimeStr, timeFormatter);
                Mood delMood = new Mood(moodName, moodDate, moodTime);

                boolean isMoodDeleted = deleteSpecificMood(delMood, moods);

                if(isMoodDeleted){
                    System.out.println("The mood has been deleted.");
                }else{
                    System.out.println("No matching mood found.");
                }
            }catch(DateTimeParseException dte){
                System.out.println("Incorrect format of date and time. Cannot delete mood.");
            }
        }else{
            System.out.println("Invalid choice.");
        }
    }

    //Implementing deleteMoodByDate method to delete moods by date.
    public static boolean deleteMoodsByDate(LocalDate moodDate, ArrayList<Mood> moods){
        boolean removed = false;
        Iterator<Mood> iterator = moods.iterator();

        while (iterator.hasNext()) {
            Mood mood = iterator.next();

            if (mood.getDate().equals(moodDate)) {
                iterator.remove();
                removed =  true;
            }
        }
        return removed;
    }

    //Implementing deleteIndividualMood method to delete mood individually.
    public static boolean deleteSpecificMood(Mood mood, ArrayList<Mood> moods){
        for(Mood tempmood : moods){
            if(tempmood.equals(mood)){
                moods.remove(tempmood);
                return true;
            }
        }
        return false;
    }

    //Implementing editMood method to edit mood notes.
    private void editMood(){
        Mood moodToEdit = null;
        try{
            System.out.println("Enter the mood name.");
            String moodName = scanner.nextLine();
            System.out.println("Enter the date in dd/MM/yyyy format.");
            String moodDateStr = scanner.nextLine();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
            System.out.println("Enter the time in HH:mm:ss format.");
            String moodTimeStr = scanner.nextLine();
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            LocalTime moodTime = LocalTime.parse(moodTimeStr, timeFormatter);
            System.out.println("Enter the new notes.");
            String moodNotes = scanner.nextLine();
            if(moodNotes.strip().equalsIgnoreCase("")){
                System.out.println("No notes entered.");
            }else{
                moodToEdit = new Mood(moodName, moodDate, moodTime, moodNotes);
                boolean isMoodEdited = editMoods(moodToEdit, moods);
                if(isMoodEdited){
                    System.out.println("The mood has been successfully edited.");
                }else{
                    System.out.println("No matching mood could be found.");
                }
            }
        }catch(DateTimeParseException dte){
            System.out.println("Incorrect format of date or time. Cannot create mood.");
        }
    }

    public static boolean editMoods(Mood moodToEdit, ArrayList<Mood> moods){
        for(Mood tempmood : moods){
            if(tempmood.equals(moodToEdit)){
                tempmood.setNotes(moodToEdit.getNotes());
                return true;
            }
        }
        return false;
    }

    //Implementing searchMood method to search moods by date or specific mood.
    private void searchMood(){
        System.out.println("Press 1 to search all moods by date.");
        System.out.println("Press 2 to search for a specific mood.");
        String searchVariant = scanner.nextLine();
        if(searchVariant.equals("1")){
            try{
                System.out.println("Enter the date in dd/MM/yyyy format.");
                String moodDateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate moodDate = LocalDate.parse(moodDateStr, dateFormatter);
                searchMoodByDate(moodDate, moods);
            }catch(DateTimeParseException dte){
                System.out.println("Incorrect format of date and time. Cannot search mood.");
            }
        }else if(searchVariant.equals("2")){
            try{
                System.out.println("Enter the mood name.");
                String moodName = scanner.nextLine();
                System.out.println("Enter the mood date in dd/MM/yyyy foramt.");
                String dateStr = scanner.nextLine();
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate moodDate = LocalDate.parse(dateStr, dateFormatter);
                System.out.println("Enter the mood time in HH:mm:ss format.");
                String timeStr = scanner.nextLine();
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                LocalTime moodTime = LocalTime.parse(timeStr, timeFormatter);

                Mood moodToSearch = new Mood(moodName, moodDate, moodTime);
                searchSpecificMood(moodToSearch, moods);
            }catch(DateTimeParseException dte){
                System.out.println("Incorrect format of date and time. Cannot search mood.");
            }
        }else{
            System.out.println("Invalid choice.");
        }
    }

    public static void searchMoodByDate(LocalDate moodDate, ArrayList<Mood> moods){
        boolean found  = false;
        for(Mood tempmood : moods){
            if(tempmood.getDate().equals(moodDate)){
                found = true;
                System.out.println(tempmood);
            }
        }
        if(!found){
            System.out.println("No matching records could be found!");
        }
    }

    public static void searchSpecificMood(Mood moodToSearch, ArrayList<Mood> moods){
        boolean found = false;
        for(Mood tempmood : moods){
            if(tempmood.equals(moodToSearch)){
                found = true;
                System.out.println(tempmood);
            }
        }
        if(!found){
            System.out.println("No matching records could be found!");
        }
    }

    //Implementing getAllMood method to retrieve all moods.
    private void getAllMoods(){
        if(moods.isEmpty()){
            System.out.println("No moods found!");
        }
        for(Mood moodObj : moods){
            System.out.println(moodObj);
        }
    }

    //Implementing writeMood method to write all moods to a file.
    private void writeMood(){
        try (PrintWriter writer = new PrintWriter(new FileWriter("Moods.txt"))) {
            for (Mood mood : moods) {
                writer.println(mood+"\n\n");
            }
            System.out.println("The entries are written to a file");
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        MoodTracker tracker = new MoodTracker();
        tracker.start();
    }
}