package javaOOPprojectPackage;
/*
    Author: Raheem Silvera
    awawawawa
*/
public class Ticket {
    private int ticketID;
    private Fixture fixture;
    private double price;
    private String seatingCategory;
    private String accessType;
    private boolean isUsed; 
    private boolean isSold;

    public Ticket(int ticketID, Fixture fixture, double price, String seatingCategory,
        String accessType){
        if (fixture == null){
            throw new IllegalArgumentException("Fixture cannot be null");
        }
        if (ticketID <= 0){
            throw new IllegalArgumentException("Ticket ID must be greater than 0");
        }
        if (price < 0){
            throw new IllegalArgumentException("Price cannot be negative");
        }
        //trim checks for empty space strings like "    "
        if (seatingCategory == null || seatingCategory.trim().isEmpty()){
            throw new IllegalArgumentException("Seating category cannot be null or empty");
        }
        if (accessType == null || accessType.trim().isEmpty()){
            throw new IllegalArgumentException("Access type cannot be null or empty");
        }
        this.ticketID = ticketID;
        this.fixture = fixture;
        this.price = price;
        this.seatingCategory = seatingCategory;
        this.accessType = accessType;
        //no new ticket can be used so defaut false
        this.isUsed = false;
        this.isSold = false;
    }

    public int getTicketID(){
        return ticketID;
    }

    public Fixture getFixture(){
        return fixture;
    }

    public double getPrice(){
        return price;
    }

    public String getSeatingCategory(){
        return seatingCategory;
    }

    public String getAccessType(){
        return accessType;
    }

    public boolean getIsUsed(){
        return isUsed;
    }
    public boolean getIsSold(){
        return isSold;
    }

    public void markAsSold() {
        if (isSold) {
            throw new IllegalStateException("Ticket has already been sold");
        }
        isSold = true;
    }

    public void validateTicket() {
        if (isUsed) {
            throw new IllegalStateException("Ticket has already been used");
        } else if (isSold) {
            throw new IllegalStateException("Ticket has already been sold");
        }
    }

    public void markAsUsed(){
        if (isUsed) {
            throw new IllegalStateException("Ticket has already been used");
        } else if (!isSold) {
            throw new IllegalStateException("Ticket has not been sold");
        }

        isUsed = true;
    }

    public String checkTicketStatus(){
        if (isUsed) {
            return "Used";

        } else{
            return "Unused";

        }
    }

    public void showTicketDetails(){ 
        System.out.println("Fixture: " + fixture.toString());
        System.out.println("Ticket ID: " + ticketID);
        System.out.println("Price: $" + price);
        System.out.println("Seating Category: " + seatingCategory);
        System.out.println("Access Type: " + accessType);
        System.out.println("Status: " + checkTicketStatus());
    }
}
