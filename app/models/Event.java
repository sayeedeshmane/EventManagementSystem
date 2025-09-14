package app.models;
import java.time.LocalDate;
public class Event {
    private int id;
    private String name, description, venue;
    private LocalDate eventDate;
    private int capacity;
    private int organizerId;
    public Event(){}

    public Event(int id, String name, LocalDate eventDate, int capacity, String venue, String desc, int orgId){
        this.id=id; this.name=name; this.eventDate=eventDate; this.capacity=capacity; this.venue=venue; this.description=desc; this.organizerId=orgId;
    }
    // getters/setters
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public String getName(){return name;} public void setName(String n){this.name=n;}
    public String getDescription(){return description;} public void setDescription(String d){this.description=d;}
    public String getVenue(){return venue;} public void setVenue(String v){this.venue=v;}
    public LocalDate getEventDate(){return eventDate;} public void setEventDate(LocalDate d){this.eventDate=d;}
    public int getCapacity(){return capacity;} public void setCapacity(int c){this.capacity=c;}
    public int getOrganizerId(){return organizerId;} public void setOrganizerId(int o){this.organizerId=o;}
    @Override public String toString(){
        return String.format("Event[id=%d, name=%s, date=%s, cap=%d, venue=%s, orgId=%d]", id, name, eventDate, capacity, venue, organizerId);
    }
}
