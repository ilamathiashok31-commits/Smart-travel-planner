import java.util.*;

/**
 * SMART TRAVEL PLANNER - menu driven console program
 * Features: travel member list, places to visit (Chennai + more, add your own),
 *           rooms list, travel packages, and a plan calculator (distance, time, amount).
 *
 * Compile: javac SmartTravelPlannerApp.java
 * Run    : java SmartTravelPlannerApp
 */
public class SmartTravelPlannerApp {

    // ---------------- DATA CLASSES ----------------
    static class Member {
        String name; int age;
        Member(String name, int age) { this.name = name; this.age = age; }
    }

    static class Place {
        String name, city; double km, fee, hours;   // km = distance from Chennai
        Place(String name, String city, double km, double fee, double hours) {
            this.name = name; this.city = city; this.km = km; this.fee = fee; this.hours = hours;
        }
    }

    static class Room {
        String type; int price, capacity;           // price per room per night
        Room(String type, int price, int capacity) { this.type = type; this.price = price; this.capacity = capacity; }
    }

    static class Transport {
        String name; double speed, costKm; int capacity;   // costKm per vehicle (car) or per person
        Transport(String name, double speed, double costKm, int capacity) {
            this.name = name; this.speed = speed; this.costKm = costKm; this.capacity = capacity;
        }
    }

    static class TravelPackage {
        String name, description; String[] placeNames; int days, transportIdx, roomIdx;
        TravelPackage(String name, String description, String[] placeNames, int days, int transportIdx, int roomIdx) {
            this.name = name; this.description = description; this.placeNames = placeNames;
            this.days = days; this.transportIdx = transportIdx; this.roomIdx = roomIdx;
        }
    }

    static class Result {
        double km, travelHrs, sightHrs, transport, room, food, entry, misc, total;
        int rooms, nights;
    }

    // ---------------- DATA (edit freely) ----------------
    static final List<Member> members = new ArrayList<>();
    static final List<Place> places = new ArrayList<>();
    static final List<Room> rooms = new ArrayList<>();
    static final List<Transport> transports = new ArrayList<>();
    static final List<TravelPackage> packages = new ArrayList<>();
    static final double FOOD_PER_PERSON_PER_DAY = 600;
    static final Scanner sc = new Scanner(System.in);

    static {
        // name, city, distance from Chennai (km), entry fee (Rs), hours needed
        places.add(new Place("Marina Beach", "Chennai", 6, 0, 2));
        places.add(new Place("Kapaleeshwarar Temple", "Chennai", 8, 0, 1.5));
        places.add(new Place("Fort St. George Museum", "Chennai", 5, 25, 2));
        places.add(new Place("Guindy National Park", "Chennai", 12, 50, 2));
        places.add(new Place("Mahabalipuram Shore Temple", "Mahabalipuram", 58, 40, 3));
        places.add(new Place("Pondicherry Promenade & Auroville", "Pondicherry", 150, 50, 5));
        places.add(new Place("Tirupati Balaji Temple", "Tirupati", 145, 0, 6));
        places.add(new Place("Meenakshi Temple", "Madurai", 460, 50, 3));
        places.add(new Place("Ooty Botanical Garden & Lake", "Ooty", 560, 200, 5));
        places.add(new Place("Ramanathaswamy Temple", "Rameswaram", 565, 0, 3));

        rooms.add(new Room("Standard Non-AC", 1200, 2));
        rooms.add(new Room("Standard AC", 2200, 2));
        rooms.add(new Room("Deluxe", 3500, 2));
        rooms.add(new Room("Family Suite", 5000, 4));

        // speed km/h, cost per km, capacity (people per ticket / vehicle)
        transports.add(new Transport("Car", 55, 12.0, 4));
        transports.add(new Transport("Bus", 45, 2.5, 1));
        transports.add(new Transport("Train", 55, 1.8, 1));

        packages.add(new TravelPackage("Chennai City Tour", "Beach, temple, fort and park in one day",
                new String[]{"Marina Beach", "Kapaleeshwarar Temple", "Fort St. George Museum", "Guindy National Park"}, 1, 0, 0));
        packages.add(new TravelPackage("Heritage Weekend", "Mahabalipuram and Pondicherry",
                new String[]{"Mahabalipuram Shore Temple", "Pondicherry Promenade & Auroville"}, 2, 0, 1));
        packages.add(new TravelPackage("Spiritual Trip", "Tirupati and Madurai temples",
                new String[]{"Tirupati Balaji Temple", "Meenakshi Temple"}, 4, 1, 1));
        packages.add(new TravelPackage("Hill & Island Holiday", "Ooty and Rameswaram",
                new String[]{"Ooty Botanical Garden & Lake", "Ramanathaswamy Temple"}, 6, 2, 2));
    }

    // ---------------- INPUT HELPERS ----------------
    static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static String readText(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.isEmpty()) return s;
            System.out.println("  Cannot be empty.");
        }
    }

    static int readInt(String prompt, int lo, int hi) {
        while (true) {
            try {
                int v = Integer.parseInt(readLine(prompt));
                if (v >= lo && v <= hi) return v;
            } catch (NumberFormatException e) { /* ask again */ }
            System.out.println("  Enter a whole number between " + lo + " and " + hi + ".");
        }
    }

    static double readDouble(String prompt, double lo, double hi) {
        while (true) {
            try {
                double v = Double.parseDouble(readLine(prompt));
                if (v >= lo && v <= hi) return v;
            } catch (NumberFormatException e) { /* ask again */ }
            System.out.println("  Enter a number between " + lo + " and " + hi + ".");
        }
    }

    static List<Integer> readMulti(String prompt, int n) {
        while (true) {
            String s = readLine(prompt).replace(" ", "");
            try {
                TreeSet<Integer> set = new TreeSet<>();
                for (String p : s.split(",")) set.add(Integer.parseInt(p) - 1);
                boolean ok = !set.isEmpty();
                for (int i : set) if (i < 0 || i >= n) ok = false;
                if (ok) return new ArrayList<>(set);
            } catch (NumberFormatException e) { /* ask again */ }
            System.out.println("  Enter numbers from 1 to " + n + " separated by commas (e.g. 1,3).");
        }
    }

    static String fmtTime(double hours) {
        int m = (int) Math.round(hours * 60);
        return (m / 60) + "h " + String.format("%02d", m % 60) + "m";
    }

    // ---------------- CALCULATION ----------------
    /** Assumes a round trip from Chennai to the farthest chosen place. */
    static Result calc(List<Place> ps, int days, Transport t, Room r, int people) {
        double far = 0, sight = 0, fee = 0;
        for (Place p : ps) { far = Math.max(far, p.km); sight += p.hours; fee += p.fee; }
        Result x = new Result();
        x.km = 2 * far;
        x.travelHrs = x.km / t.speed;
        x.sightHrs = sight;
        int units = (int) Math.ceil(people / (double) t.capacity);
        x.transport = x.km * t.costKm * units;
        x.nights = Math.max(0, days - 1);
        x.rooms = (int) Math.ceil(people / (double) r.capacity);
        x.room = (double) x.nights * x.rooms * r.price;
        x.food = FOOD_PER_PERSON_PER_DAY * people * days;
        x.entry = fee * people;
        x.misc = 0.10 * (x.transport + x.room + x.food + x.entry);
        x.total = x.transport + x.room + x.food + x.entry + x.misc;
        return x;
    }

    static void showPlan(String title, List<Place> ps, int days, Transport t, Room r) {
        int people = Math.max(1, members.size());
        Result x = calc(ps, days, t, r, people);
        System.out.println("\n==============================================================");
        System.out.println("  " + title);
        System.out.println("  " + people + " traveller(s) | " + days + " day(s) | " + t.name + " | " + r.type);
        System.out.println("==============================================================");
        System.out.println("Places:");
        for (Place p : ps) System.out.printf("  - %-34s %-14s %5.0f km%n", p.name, p.city, p.km);
        System.out.printf("%nRound-trip distance : %,.0f km%n", x.km);
        System.out.printf("Travel time         : %s%n", fmtTime(x.travelHrs));
        System.out.printf("Sightseeing time    : %s%n", fmtTime(x.sightHrs));
        int minDays = (int) Math.ceil((x.travelHrs + x.sightHrs) / 10.0);
        if (days < minDays) System.out.println("Tip: schedule is tight - at least " + minDays + " day(s) is more comfortable.");
        System.out.println("\n--- COST ---");
        System.out.printf("%-30s: Rs.%,10.0f%n", "Transport (" + t.name + ")", x.transport);
        System.out.printf("%-30s: Rs.%,10.0f%n", "Rooms (" + x.rooms + " x " + x.nights + " night)", x.room);
        System.out.printf("%-30s: Rs.%,10.0f%n", "Food", x.food);
        System.out.printf("%-30s: Rs.%,10.0f%n", "Entry tickets", x.entry);
        System.out.printf("%-30s: Rs.%,10.0f%n", "Misc / emergency (10%)", x.misc);
        System.out.println("-------------------------------------------");
        System.out.printf("%-30s: Rs.%,10.0f%n", "TOTAL", x.total);
        System.out.printf("%-30s: Rs.%,10.0f%n", "Per person", x.total / people);
        if (members.isEmpty()) System.out.println("(No members added yet - shown for 1 traveller.)");
    }

    // ---------------- MENU ACTIONS ----------------
    static void addMember() {
        String name = readText("Member name: ");
        int age = readInt("Age: ", 1, 120);
        members.add(new Member(name, age));
        System.out.println("Member added. Total members: " + members.size());
    }

    static void viewMembers() {
        System.out.println("\n=== TRAVEL MEMBERS ===");
        if (members.isEmpty()) { System.out.println("No members yet."); return; }
        for (int i = 0; i < members.size(); i++)
            System.out.printf("%2d. %-20s Age: %d%n", i + 1, members.get(i).name, members.get(i).age);
        System.out.println("Total: " + members.size());
    }

    static void removeMember() {
        if (members.isEmpty()) { System.out.println("No members to remove."); return; }
        viewMembers();
        int n = readInt("Number to remove (0 to cancel): ", 0, members.size());
        if (n > 0) System.out.println("Removed " + members.remove(n - 1).name);
    }

    static void viewPlaces() {
        System.out.println("\n=== PLACES TO VISIT (distance from Chennai) ===");
        System.out.printf("%2s  %-34s %-14s %7s %8s %6s%n", "No", "Place", "City", "KM", "Fee(Rs)", "Hours");
        for (int i = 0; i < places.size(); i++) {
            Place p = places.get(i);
            System.out.printf("%2d. %-34s %-14s %7.0f %8.0f %6.1f%n", i + 1, p.name, p.city, p.km, p.fee, p.hours);
        }
    }

    static void addPlace() {
        String name = readText("Place name: ");
        String city = readText("City: ");
        double km = readDouble("Distance from Chennai in km: ", 0, 5000);
        double fee = readDouble("Entry fee per person (Rs): ", 0, 100000);
        double hrs = readDouble("Hours needed to visit: ", 0.5, 24);
        places.add(new Place(name, city, km, fee, hrs));
        System.out.println("Place added.");
    }

    static void viewRooms() {
        System.out.println("\n=== ROOMS (price per room per night) ===");
        for (int i = 0; i < rooms.size(); i++) {
            Room r = rooms.get(i);
            System.out.printf("%d. %-18s Rs.%,6d   sleeps %d%n", i + 1, r.type, r.price, r.capacity);
        }
    }

    static Place findPlace(String name) {
        for (Place p : places) if (p.name.equals(name)) return p;
        return null;
    }

    static List<Place> packagePlaces(TravelPackage pk) {
        List<Place> list = new ArrayList<>();
        for (String n : pk.placeNames) { Place p = findPlace(n); if (p != null) list.add(p); }
        return list;
    }

    static void viewPackages() {
        int people = Math.max(1, members.size());
        System.out.println("\n=== TRAVEL PLAN PACKAGES (price for " + people + " traveller(s)) ===");
        for (int i = 0; i < packages.size(); i++) {
            TravelPackage pk = packages.get(i);
            Result x = calc(packagePlaces(pk), pk.days, transports.get(pk.transportIdx), rooms.get(pk.roomIdx), people);
            System.out.printf("%d. %-22s %d day(s) | %-5s | %-16s | Rs.%,.0f%n", i + 1, pk.name, pk.days,
                    transports.get(pk.transportIdx).name, rooms.get(pk.roomIdx).type, x.total);
            System.out.println("   " + pk.description);
        }
        int n = readInt("\nEnter package number for full details (0 to go back): ", 0, packages.size());
        if (n > 0) {
            TravelPackage pk = packages.get(n - 1);
            showPlan("PACKAGE: " + pk.name, packagePlaces(pk), pk.days,
                    transports.get(pk.transportIdx), rooms.get(pk.roomIdx));
        }
    }

    static void customPlan() {
        if (members.isEmpty()) {
            System.out.println("Tip: add travel members first (menu 1) so the cost uses the right group size.");
        }
        viewPlaces();
        List<Integer> sel = readMulti("\nChoose places (e.g. 1,5,6): ", places.size());
        List<Place> chosen = new ArrayList<>();
        for (int i : sel) chosen.add(places.get(i));
        int days = readInt("Number of days (1-30): ", 1, 30);

        System.out.println("\nTransport:");
        for (int i = 0; i < transports.size(); i++) System.out.println((i + 1) + ". " + transports.get(i).name);
        Transport t = transports.get(readInt("Choose transport: ", 1, transports.size()) - 1);

        viewRooms();
        Room r = rooms.get(readInt("Choose room type: ", 1, rooms.size()) - 1);
        showPlan("CUSTOM TRAVEL PLAN", chosen, days, t, r);
    }

    // ---------------- MAIN ----------------
    public static void main(String[] args) {
        System.out.println("==============================================================");
        System.out.println("                  SMART TRAVEL PLANNER");
        System.out.println("==============================================================");
        while (true) {
            System.out.println("\n----------------- MAIN MENU -----------------");
            System.out.println(" 1. Add travel member");
            System.out.println(" 2. View travel members");
            System.out.println(" 3. Remove travel member");
            System.out.println(" 4. View places to visit");
            System.out.println(" 5. Add a new place");
            System.out.println(" 6. View rooms");
            System.out.println(" 7. View travel plan packages");
            System.out.println(" 8. Create my own travel plan (distance, time, amount)");
            System.out.println(" 9. Exit");
            int ch = readInt("Enter your choice: ", 1, 9);
            switch (ch) {
                case 1: addMember(); break;
                case 2: viewMembers(); break;
                case 3: removeMember(); break;
                case 4: viewPlaces(); break;
                case 5: addPlace(); break;
                case 6: viewRooms(); break;
                case 7: viewPackages(); break;
                case 8: customPlan(); break;
                default:
                    System.out.println("Happy journey!");
                    return;
            }
        }
    }
}
