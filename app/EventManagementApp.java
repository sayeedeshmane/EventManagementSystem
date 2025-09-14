package app;
import app.models.User;
import app.models.Event;
import app.dao.*;
import app.service.AuthService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class EventManagementApp{
    private static Scanner sc = new Scanner(System.in);
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("=== Event Management System (Console) ===");
        while(true){
            try {
                if(currentUser==null) mainGuestMenu();
                else mainUserMenu();
            } catch(Exception ex){
                System.out.println("ERROR: " + ex.getMessage());
            }
        }
    }

    private static void mainGuestMenu() throws Exception {
        System.out.println("\n1) Register  2) Login  3) List Events  4) Search Event  0) Exit");
        System.out.print("Choice: ");
        String c=sc.nextLine().trim();
        switch(c){
            case "1": registerFlow(); break;
            case "2": loginFlow(); break;
            case "3": listEvents(); break;
            case "4": searchFlow(); break;
            case "0": System.out.println("Bye"); System.exit(0); break;
            default: System.out.println("Invalid");
        }
    }

    private static void mainUserMenu() throws Exception {
        System.out.printf("\nLogged in as %s (%s)\n", currentUser.getUsername(), currentUser.getRole());
        System.out.println("1) Create Event 2) My Events 3) List Events 4) Search 5) Register to Event 6) Cancel Registration");
        System.out.println("7) Account Update 8) Delete Account 9) Reports 10) Logout 0) Exit");
        System.out.print("Choice: ");
        String c=sc.nextLine().trim();
        switch(c){
            case "1": createEventFlow(); break;
            case "2": listMyEvents(); break;
            case "3": listEvents(); break;
            case "4": searchFlow(); break;
            case "5": registerToEvent(); break;
            case "6": cancelRegistration(); break;
            case "7": updateAccount(); break;
            case "8": deleteAccount(); break;
            case "9": reportsFlow(); break;
            case "10": currentUser=null; System.out.println("Logged out"); break;
            case "0": System.out.println("Bye"); System.exit(0); break;
            default: System.out.println("Invalid");
        }
    }

    private static void registerFlow() throws Exception {
        System.out.print("Choose username: "); String u=sc.nextLine().trim();
        System.out.print("Password: "); String p=sc.nextLine().trim();
        System.out.print("Full name: "); String n=sc.nextLine().trim();
        System.out.print("Email: "); String e=sc.nextLine().trim();
        System.out.print("Role (USER/ORG) [default USER]: "); String r=sc.nextLine().trim();
        if(r.isEmpty()) r="USER";
        User newUser = AuthService.register(u,p,n,e,r);
        System.out.println("Registered: " + newUser);
    }

    private static void loginFlow() throws Exception {
        System.out.print("Username: "); String u=sc.nextLine().trim();
        System.out.print("Password: "); String p=sc.nextLine().trim();
        User uobj = AuthService.login(u,p);
        if(uobj==null) System.out.println("Invalid credentials");
        else { currentUser = uobj; System.out.println("Welcome "+currentUser.getUsername()); }
    }

    private static void createEventFlow() throws Exception {
        if(!currentUser.getRole().equals("ORG") && !currentUser.getRole().equals("ADMIN")) {
            System.out.println("Only ORGANIZERS or ADMIN can create events.");
            return;
        }
        System.out.print("Event name: "); String name=sc.nextLine().trim();
        System.out.print("Description: "); String desc=sc.nextLine().trim();
        System.out.print("Date (YYYY-MM-DD): "); String d=sc.nextLine().trim();
        LocalDate dt;
        try { dt=LocalDate.parse(d); } catch(DateTimeParseException ex){ System.out.println("Bad date"); return; }
        System.out.print("Capacity: "); int cap = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Venue: "); String venue=sc.nextLine().trim();
        Event e = new Event();
        e.setName(name); e.setDescription(desc); e.setEventDate(dt); e.setCapacity(cap); e.setVenue(venue); e.setOrganizerId(currentUser.getId());
        Event created = EventDAO.create(e);
        System.out.println("Created event: " + created);
    }

    private static void listEvents() throws Exception {
        List<Event> evs = EventDAO.listAll();
        if(evs.isEmpty()) System.out.println("No events");
        else evs.forEach(System.out::println);
    }

    private static void listMyEvents() throws Exception {
        List<Event> all = EventDAO.listAll();
        all.stream().filter(ev -> ev.getOrganizerId()==currentUser.getId()).forEach(System.out::println);
    }

    private static void searchFlow() throws Exception {
        System.out.print("Search by (1) Name (2) Date: ");
        String ch=sc.nextLine().trim();
        if(ch.equals("1")) {
            System.out.print("Enter name query: "); String q=sc.nextLine().trim();
            List<Event> res = EventDAO.searchByName(q);
            res.forEach(System.out::println);
        } else {
            System.out.print("Enter Date YYYY-MM-DD: "); String d=sc.nextLine().trim();
            try { LocalDate ld=LocalDate.parse(d); List<Event> res=EventDAO.filterByDate(ld); res.forEach(System.out::println);}
            catch(Exception ex){ System.out.println("Invalid date"); }
        }
    }

    private static void registerToEvent() throws Exception {
        System.out.print("Event id to register: "); int id=Integer.parseInt(sc.nextLine().trim());
        Event e = EventDAO.findById(id);
        if(e==null){ System.out.println("Event not found"); return; }
        boolean ok = RegistrationDAO.registerUserToEvent(currentUser.getId(), id);
        if(ok) System.out.println("Registered successfully");
        else System.out.println("Could not register (maybe full or already registered)");
    }

    private static void cancelRegistration() throws Exception {
        System.out.print("Event id to cancel registration: "); int id=Integer.parseInt(sc.nextLine().trim());
        boolean ok = RegistrationDAO.cancelRegistration(currentUser.getId(), id);
        System.out.println(ok? "Cancelled" : "No registration found");
    }

    private static void updateAccount() throws Exception {
        System.out.print("New full name (leave blank to skip): "); String n=sc.nextLine().trim();
        System.out.print("New email (leave blank to skip): "); String e=sc.nextLine().trim();
        System.out.print("New password (leave blank to skip): "); String p=sc.nextLine().trim();
        if(!n.isEmpty()) currentUser.setFullName(n);
        if(!e.isEmpty()) currentUser.setEmail(e);
        if(!p.isEmpty()) currentUser.setPassword(p);
        boolean ok = app.dao.UserDAO.update(currentUser);
        System.out.println(ok? "Updated":"Update failed");
    }

    private static void deleteAccount() throws Exception {
        System.out.print("Are you sure? Type DELETE to confirm: ");
        String c=sc.nextLine().trim();
        if(!"DELETE".equals(c)) { System.out.println("Aborted"); return; }
        boolean ok = app.dao.UserDAO.delete(currentUser.getId());
        if(ok) { currentUser=null; System.out.println("Account deleted"); } else System.out.println("Delete failed");
    }

    private static void reportsFlow() throws Exception {
        if(!currentUser.getRole().equals("ORG") && !currentUser.getRole().equals("ADMIN")){
            System.out.println("Only ORG/ADMIN can view reports");
            return;
        }
        System.out.println("1) Attendees per my events  2) Top events by attendance  3) Details for event");
        System.out.print("Choice: "); String ch=sc.nextLine().trim();
        switch(ch){
            case "1":
                List<Event> my = EventDAO.listAll();
                my.stream().filter(ev->ev.getOrganizerId()==currentUser.getId()).forEach(ev->{
                    try {
                        int c = RegistrationDAO.countAttendees(ev.getId());
                        System.out.printf("Event %d - %s : %d attendees (capacity %d)%n", ev.getId(), ev.getName(), c, ev.getCapacity());
                    } catch(Exception ex){ System.out.println("err " + ex.getMessage()); }
                });
                break;
            case "2":
                Map<Integer,Integer> map = RegistrationDAO.attendeesPerEvent();
                // show top events
                map.entrySet().stream().sorted((a,b)->b.getValue()-a.getValue()).limit(5).forEach(en->{
                    try {
                        Event ev = EventDAO.findById(en.getKey());
                        if(ev!=null) System.out.printf("%s (id %d) -> %d attendees%n", ev.getName(), ev.getId(), en.getValue());
                    } catch(Exception ex){ }
                });
                break;
            case "3":
                System.out.print("Event id: "); int id=Integer.parseInt(sc.nextLine().trim());
                Event ev = EventDAO.findById(id);
                if(ev==null) System.out.println("No event");
                else {
                    System.out.println(ev);
                    System.out.println("Attendees: " + RegistrationDAO.countAttendees(id));
                }
                break;
            default: System.out.println("Invalid");
        }
    }
}
