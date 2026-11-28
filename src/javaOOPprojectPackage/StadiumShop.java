package javaOOPprojectPackage;
/*
    Author: Raheem Silvera
    awawawawa
*/
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;


public class StadiumShop{
    private final double taxRate = 0.15;

    public StadiumShop(){

    }
    public double gettaxRate(){
        return taxRate;
    }

    private FoodItem readFoodItem(RandomAccessFile file) throws IOException {
        return new FoodItem(
            file.readInt()/*productID*/,
            file.readUTF()/*name*/,
            file.readDouble()/*price*/,
            file.readUTF()/*description*/,
            file.readInt()/*quantity*/,
            file.readBoolean()/*isActive*/,
            LocalDate.parse(file.readUTF())/*expiryDate*/,
            FoodItem.foodCategory.valueOf(file.readUTF())/*category*/,
            file.readUTF()/*ingredients*/,
            file.readBoolean()/*isPerishable*/
        );
    }

    private Merchandise readMerchandise(RandomAccessFile file) throws IOException {
        return new Merchandise(
            file.readInt()/*productID*/,
            file.readUTF()/*name*/,
            file.readDouble()/*price*/,
            file.readUTF()/*description*/,
            file.readInt()/*quantity*/,
            file.readBoolean()/*isActive*/,
            file.readUTF()/*size*/,
            file.readUTF()/*team*/,
            file.readUTF()/*color*/,
            Merchandise.merchType.valueOf(file.readUTF())/*type*/
        );
    }
    private Ticket readTicket(RandomAccessFile file, StadiumFixtureManagement fixtureManagement) 
        throws IOException, FixtureException {
        if (fixtureManagement == null) {
            throw new IllegalArgumentException("Fixture management cannot be null");
        }
        int ticketID = file.readInt();
        String fixtureID = file.readUTF();
        Fixture fixture = fixtureManagement.findFixture(fixtureID);
        Ticket ticket = new Ticket(
            ticketID/*ticketID*/,
            fixture/*fixture*/,
            file.readDouble()/*price*/,
            file.readUTF()/*seatingCategory*/,
            file.readUTF()/*accessType*/
        );
        if (file.readBoolean()/*isUsed*/){
            ticket.markAsUsed();
        }
        return ticket;
    }

    private void writeFoodItem(RandomAccessFile file, FoodItem food) throws IOException {
        file.writeInt(food.getProductID());
        file.writeUTF(food.getName());
        file.writeDouble(food.getPrice());
        file.writeUTF(food.getDescription());
        file.writeInt(food.getQtyInStock());
        file.writeBoolean(food.getIsActive());
        file.writeUTF(food.getExpiryDate().toString());
        file.writeUTF(food.getCategory().name());
        file.writeUTF(food.getIngredients());
        file.writeBoolean(food.getIsPerishable());
    }

    private void writeMerchandise(RandomAccessFile file, Merchandise merch) throws IOException {
        file.writeInt(merch.getProductID());
        file.writeUTF(merch.getName());
        file.writeDouble(merch.getPrice());
        file.writeUTF(merch.getDescription());
        file.writeInt(merch.getQtyInStock());
        file.writeBoolean(merch.getIsActive());
        file.writeUTF(merch.getSize());
        file.writeUTF(merch.getTeam());
        file.writeUTF(merch.getColor());
        file.writeUTF(merch.getType().name());
    }

    private void writeTicket(RandomAccessFile file, Ticket ticket) throws IOException {
        file.writeInt(ticket.getTicketID());
        file.writeUTF(ticket.getFixture().getId());
        file.writeDouble(ticket.getPrice());
        file.writeUTF(ticket.getSeatingCategory());
        file.writeUTF(ticket.getAccessType());
        file.writeBoolean(ticket.getIsUsed());
    }

    private int countTicketsSold(Fixture fixture) {
        if (fixture == null) {
            throw new IllegalArgumentException("Fixture cannot be null");
        }

        int ticketsSold = 0;

        try (RandomAccessFile file = new RandomAccessFile("tickets.dat", "r")) {
            while (file.getFilePointer() < file.length()) {
                int ticketID = file.readInt();
                String fixtureID = file.readUTF();

                file.readDouble();    // Skip price
                file.readUTF();       // Skip seating category
                file.readUTF();       // Skip access type
                file.readBoolean();   // Skip used status

                if (fixtureID.equalsIgnoreCase(fixture.getId())) {
                    ticketsSold++;
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to count tickets sold: " + e.getMessage());
        }
        return ticketsSold;
    }

    public void storeProduct(Product p){
        if (p == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (p instanceof FoodItem){
            try (RandomAccessFile file = new RandomAccessFile ("fooditems.dat", "rw")){
                file.seek(0);

                while (file.getFilePointer() < file.length()) {
                    FoodItem existingFood = readFoodItem(file);

                    if (existingFood.getProductID() == p.getProductID()) {
                        throw new IllegalArgumentException("Product ID already exists");
                    }
                }

                FoodItem food = (FoodItem) p;
                
                file.seek(file.length());
                file.writeInt(p.getProductID());
                file.writeUTF(p.getName());
                file.writeDouble(p.getPrice());
                file.writeUTF(p.getDescription());
                file.writeInt(p.getQtyInStock());
                file.writeBoolean(p.getIsActive());
                file.writeUTF(food.getExpiryDate().toString());
                file.writeUTF(food.getCategory().name());
                file.writeUTF(food.getIngredients());   
                file.writeBoolean(food.getIsPerishable());

            } catch (IOException e) {
                System.err.println (e.getMessage());
            }

        } else if (p instanceof Merchandise){
            try (RandomAccessFile file = new RandomAccessFile("merchandise.dat", "rw")) {
                file.seek(0);

                while (file.getFilePointer() < file.length()) {
                    Merchandise existingMerch = readMerchandise(file);

                    if (existingMerch.getProductID() == p.getProductID()) {
                        throw new IllegalArgumentException("Product ID already exists");
                    }
                }

                Merchandise merch = (Merchandise) p;

                file.seek(file.length());
                file.writeInt(p.getProductID());
                file.writeUTF(p.getName());
                file.writeDouble(p.getPrice());
                file.writeUTF(p.getDescription());
                file.writeInt(p.getQtyInStock());
                file.writeBoolean(p.getIsActive());
                file.writeUTF(merch.getSize());
                file.writeUTF(merch.getTeam());
                file.writeUTF(merch.getColor());
                file.writeUTF(merch.getType().name());

            } catch (IOException e) {
               System.err.println (e.getMessage());
            }
        } else {
            throw new IllegalArgumentException("Unsupported product type");
        }
    }

    public void storeTicket(Ticket t){
        if (t == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        int ticketID;
        try (RandomAccessFile file = new RandomAccessFile("tickets.dat", "rw")) {
            file.seek(0);

            while (file.getFilePointer() < file.length()){
                ticketID = file.readInt();
                if (ticketID == t.getTicketID()){
                    throw new IllegalArgumentException ("Ticket id already exists");
                }
                //Skip remaining fields to next record since only checking ticketId 
                file.readUTF();       // Fixture ID
                file.readDouble();    // Price
                file.readUTF();       // Seat Category
                file.readUTF();       // Access Type
                file.readBoolean();   // Use Status
            }

            file.seek(file.length());
            file.writeInt(t.getTicketID());
            file.writeUTF(t.getFixture().getId());
            file.writeDouble(t.getPrice());
            file.writeUTF(t.getSeatingCategory());
            file.writeUTF(t.getAccessType());
            file.writeBoolean(t.getIsUsed());
            

        } catch (IOException e) {
           System.err.println (e.getMessage());
        }
    }

    public void retrieveFoodItemInventory() {
        try (RandomAccessFile file = new RandomAccessFile("fooditems.dat", "r")) {
            file.seek(0);

            while (file.getFilePointer() < file.length()) {
                FoodItem food = readFoodItem(file);
                food.showProductDetails();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void retrieveMerchandiseInventory() {
        try (RandomAccessFile file = new RandomAccessFile("merchandise.dat", "r")) {
            file.seek(0);

            while (file.getFilePointer() < file.length()) {
                Merchandise merch = readMerchandise(file);
                merch.showProductDetails();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void retrieveTicketInventory(StadiumFixtureManagement fixtureManagement) {
        try (RandomAccessFile file = new RandomAccessFile("tickets.dat", "r")) {
            file.seek(0);

            while (file.getFilePointer() < file.length()) {
                Ticket ticket = readTicket(file, fixtureManagement);
                ticket.showTicketDetails();
            }
        } catch (IOException | FixtureException e) {
            System.err.println(e.getMessage());
        }
    }

    private void updateFoodItemInventory(FoodItem updatedFood) {
        if (updatedFood == null) {
            throw new IllegalArgumentException("Updated food item cannot be null");
        }
        boolean success = false;
        boolean found = false;
        try (RandomAccessFile original = new RandomAccessFile("fooditems.dat", "r");
            RandomAccessFile temp = new RandomAccessFile("fooditems_temp.dat", "rw")) {

            temp.setLength(0);

            while (original.getFilePointer() < original.length()) {
                FoodItem food = readFoodItem(original);
                if (food.getProductID() == updatedFood.getProductID()) {
                    food = updatedFood;
                    found = true;
                }
                writeFoodItem(temp, food);
            }
            
            success = found;

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        if (success) {
            try {
                Files.move(java.nio.file.Paths.get("fooditems_temp.dat"),
                    java.nio.file.Paths.get("fooditems.dat"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private void updateMerchandiseInventory(Merchandise updatedMerch) {
        if (updatedMerch == null) {
            throw new IllegalArgumentException("Updated merchandise cannot be null");
        }
        boolean success = false;
        boolean found = false;
        try (RandomAccessFile original = new RandomAccessFile("merchandise.dat", "r");
            RandomAccessFile temp = new RandomAccessFile("merchandise_temp.dat", "rw")) {

            temp.setLength(0);

            while (original.getFilePointer() < original.length()) {
                Merchandise merch = readMerchandise(original);
                if (merch.getProductID() == updatedMerch.getProductID()) {
                    merch = updatedMerch;
                    found = true;
                }
                writeMerchandise(temp, merch);
            }
            
            success = found;

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        if (success) {
            try {
                Files.move(java.nio.file.Paths.get("merchandise_temp.dat"),
                    java.nio.file.Paths.get("merchandise.dat"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    public FoodItem searchFoodItem(int productID) {
        if (productID <= 0) {
            throw new IllegalArgumentException("Product ID must be positive");
        }

        try (RandomAccessFile file = new RandomAccessFile("fooditems.dat", "r")) {
            file.seek(0);

            while (file.getFilePointer() < file.length()) {
                FoodItem food = readFoodItem(file);

                if (food.getProductID() == productID) {
                    return food;
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        return null;
    }       

    public Merchandise searchMerchandise(int productID) {
        if (productID <= 0) {
            throw new IllegalArgumentException("Product ID must be positive");
        }

        try (RandomAccessFile file = new RandomAccessFile("merchandise.dat", "r")) {
            file.seek(0);

            while (file.getFilePointer() < file.length()) {
                Merchandise merch = readMerchandise(file);

                if (merch.getProductID() == productID) {
                    return merch;
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        return null;
    }
    // might not need

    public void displayProducts() {
        System.out.println("- - - - Food Items - - - -");
        retrieveFoodItemInventory();
        System.out.println("\n- - - - Merchandise - - - -");
        retrieveMerchandiseInventory();
    }

    public void processTransaction(Spectator spectator, Transaction transaction){
        if (spectator == null) {
            throw new IllegalArgumentException("Spectator cannot be null");
        } else if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }

        //Checks whether each product is active and has enough stock.
        for (int x = 0; x < transaction.getItemCount(); x++) {
            TransactionItem item = transaction.getItem(x);

            if (item.getProduct() != null) {
                Product product = item.getProduct();

                if (!product.checkAvailability(item.getQuantity())) {
                    throw new IllegalStateException(
                        "Insufficient stock for product: " + product.getName()
                    );
                }
            } else if (item.getTicket() != null) {
                Ticket ticket = item.getTicket();
                ticket.validateTicket();

                Fixture fixture = ticket.getFixture();

                int capacity = fixture.getStadium().getSeatingCapacity();
                int alreadySold = countTicketsSold(fixture);
                int requested = countTicketsInTransaction(transaction, fixture);

                if (alreadySold + requested > capacity) {
                    throw new IllegalStateException(
                        "Ticket sales would exceed stadium capacity for fixture: "
                        + fixture.getId());
                }
            }
        }

        transaction.completeTransaction();

        for (int x = 0; x < transaction.getItemCount(); x++) {
            TransactionItem item = transaction.getItem(x);
            if (item.getProduct() != null) {
                Product product = item.getProduct();
                product.reduceStock(item.getQuantity());

                if (product instanceof FoodItem) {
                    updateFoodItemInventory((FoodItem) product);
                } else if (product instanceof Merchandise) {
                    updateMerchandiseInventory((Merchandise) product);
                }
            } else if (item.getTicket() != null) {
                // Store purchased tickets here.
            }
        }

        spectator.addTransaction(transaction);


    }
    private int countTicketsInTransaction(Transaction transaction, Fixture fixture) {
        int total = 0;

        for (int x = 0; x < transaction.getItemCount(); x++) {
            TransactionItem item = transaction.getItem(x);

            if (item.getTicket() != null &&
                item.getTicket().getFixture().getId().equalsIgnoreCase(fixture.getId())) {

                total += item.getQuantity();
            }
        }

        return total;
    }

    public void recordTransaction(){

    }

    public void retrieveTransactionHistory(){

    }

    public void generateReceipt(){
        
    }
}   

