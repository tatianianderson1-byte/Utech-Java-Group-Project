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
    // Read a Ticket object from the RandomAccessFile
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
            file.readUTF()/*accessType*/);
        boolean isUsed = file.readBoolean();
        boolean isSold = file.readBoolean();
        if (isSold) {
            ticket.markAsSold();
        }
        if (isUsed) {
            ticket.markAsUsed();
        }
        return ticket;
    }
    // Write a FoodItem object to the RandomAccessFile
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
    // Write a Merchandise object to the RandomAccessFile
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
    // Write a Ticket object to the RandomAccessFile
    private void writeTicket(RandomAccessFile file, Ticket ticket) throws IOException {
        file.writeInt(ticket.getTicketID());
        file.writeUTF(ticket.getFixture().getId());
        file.writeDouble(ticket.getPrice());
        file.writeUTF(ticket.getSeatingCategory());
        file.writeUTF(ticket.getAccessType());
        file.writeBoolean(ticket.getIsUsed());
        file.writeBoolean(ticket.getIsSold());
    }
    // Count the number of tickets sold for a specific fixture
    private int countTicketsSold(Fixture fixture) {
        if (fixture == null) {
            throw new IllegalArgumentException("Fixture cannot be null");
        }
        int ticketsSold = 0;
        try (RandomAccessFile file = new RandomAccessFile("tickets.dat", "r")) {
            while (file.getFilePointer() < file.length()) {
                file.readInt(); // Skip ticket ID
                String fixtureID = file.readUTF();

                file.readDouble();    // Skip price
                file.readUTF();       // Skip seating category
                file.readUTF();       // Skip access type
                file.readBoolean(); // Skip used status
                boolean isSold = file.readBoolean(); // Read sold status

                //string fixture id so check strings ignoring case sensitivity
                if (fixtureID.equalsIgnoreCase(fixture.getId()) && isSold) {
                    ticketsSold++;
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to count tickets sold: " + e.getMessage());
        }
        return ticketsSold;
    }
    // Store products in their respective inventory files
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
                        throw new StadiumShopException("FoodItem ID already exists: " 
                        + p.getName());
                    }
                }

                FoodItem food = (FoodItem) p;
                
                file.seek(file.length());
                writeFoodItem(file, food);
            } catch (IOException e) {
                System.err.println (e.getMessage());
            }
        } else if (p instanceof Merchandise){
            try (RandomAccessFile file = new RandomAccessFile("merchandise.dat", "rw")) {
                file.seek(0);

                while (file.getFilePointer() < file.length()) {
                    Merchandise existingMerch = readMerchandise(file);

                    if (existingMerch.getProductID() == p.getProductID()) {
                        throw new StadiumShopException("Merchandise ID already exists: " 
                        + p.getName());
                    }
                }
                Merchandise merch = (Merchandise) p;

                file.seek(file.length());
                writeMerchandise(file, merch);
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
                    throw new StadiumShopException("Ticket ID already exists: " 
                    + t.getTicketID());
                }
                //Skip remaining fields to next record since only checking ticketId 
                file.readUTF();       // Fixture ID
                file.readDouble();    // Price
                file.readUTF();       // Seat Category
                file.readUTF();       // Access Type
                file.readBoolean();   // Use Status
                file.readBoolean();   // Sell Status
            }
            file.seek(file.length());
            writeTicket(file, t);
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

    private void updateFoodItemInventory(FoodItem updatedFood) throws IOException {
        if (updatedFood == null) {
            throw new IllegalArgumentException("Updated food item cannot be null");
        }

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
        }
        if (!found) {
            throw new StadiumShopException("Food item not found in inventory");
        }
        Files.move(
            java.nio.file.Paths.get("fooditems_temp.dat"),
            java.nio.file.Paths.get("fooditems.dat"),
            StandardCopyOption.REPLACE_EXISTING);
    }

    private void updateMerchandiseInventory(Merchandise updatedMerch) throws IOException {
        if (updatedMerch == null) {
            throw new IllegalArgumentException("Updated merchandise cannot be null");
        }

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
        }
        if (!found) {
            throw new StadiumShopException("Merchandise not found in inventory");
        }
        Files.move(
            java.nio.file.Paths.get("merchandise_temp.dat"),
            java.nio.file.Paths.get("merchandise.dat"),
            StandardCopyOption.REPLACE_EXISTING);
    }

    private void updateTicketInventory(Ticket updatedTicket) throws IOException {
        if (updatedTicket == null) {
            throw new IllegalArgumentException("Updated ticket cannot be null");
        }
        boolean found = false;

        try (RandomAccessFile original = new RandomAccessFile("tickets.dat", "r");
            RandomAccessFile temp = new RandomAccessFile("tickets_temp.dat", "rw")) {

            temp.setLength(0);

            while (original.getFilePointer() < original.length()) {
                int ticketID = original.readInt();
                String fixtureID = original.readUTF();
                double price = original.readDouble();
                String seatingCategory = original.readUTF();
                String accessType = original.readUTF();
                boolean isUsed = original.readBoolean();
                boolean isSold = original.readBoolean();

                if (ticketID == updatedTicket.getTicketID()) {
                    isSold = updatedTicket.getIsSold();
                    found = true;
                }

                temp.writeInt(ticketID);
                temp.writeUTF(fixtureID);
                temp.writeDouble(price);
                temp.writeUTF(seatingCategory);
                temp.writeUTF(accessType);
                temp.writeBoolean(isUsed);
                temp.writeBoolean(isSold);
            }

        } catch (IOException e) {
            throw new IOException("Failed to update ticket inventory: " + e.getMessage());
        }
        if (!found) {
            throw new StadiumShopException("Ticket not found in inventory");
        }
            try {
                Files.move(
                    java.nio.file.Paths.get("tickets_temp.dat"),
                    java.nio.file.Paths.get("tickets.dat"),
                    StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new IOException("Failed to replace ticket inventory file: " + e.getMessage());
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

    public void processTransaction(Spectator spectator, Transaction transaction) throws IOException {
        if (spectator == null) {
            throw new IllegalArgumentException("Spectator cannot be null");
        } else if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        } else if (transaction.getIsCompleted() || transaction.getIsCancelled()) {
            throw new StadiumShopException("Transaction is already completed or cancelled");
        } else if (transaction.getItemCount() == 0) {
            throw new StadiumShopException("Transaction has no items");
        } else if (!transaction.validatePayment()) {
            throw new StadiumShopException("Insufficient payment");
        } 

        // Checks whether each product is active and has enough stock.
        for (int x = 0; x < transaction.getItemCount(); x++) {
            TransactionItem item = transaction.getItem(x);

            if (item.getProduct() != null) {
                Product product = item.getProduct();

                if (!product.checkAvailability(item.getQuantity())) {
                    throw new StadiumShopException(
                        "Insufficient stock for product: " + product.getName());
                }
            } else if (item.getTicket() != null) {
                Ticket ticket = item.getTicket();
                ticket.validateTicket();

                Fixture fixture = ticket.getFixture();

                int capacity = fixture.getStadium().getSeatingCapacity();
                int alreadySold = countTicketsSold(fixture);
                int requested = countTicketsInTransaction(transaction, fixture);

                if (alreadySold + requested > capacity) {
                    throw new StadiumShopException(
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
                Ticket ticket = item.getTicket();
                ticket.markAsSold();
                updateTicketInventory(ticket);
            }
        }

        recordTransaction(spectator, transaction);
        for (int x = 0; x < transaction.getItemCount(); x++) {
            TransactionItem item = transaction.getItem(x);

            if (item.getTicket() != null) {
                recordSpectatorTicket(spectator, item.getTicket());
                spectator.addTicket(item.getTicket());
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
                total++;
            }
        }
        return total;
    }

    public void generateReceipt(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        if (transaction.getIsCompleted() && !transaction.getIsCancelled()) {
            System.out.println("Transaction Receipt:");
            System.out.println("--------------------");
            transaction.displayTransactionDetails();
        } else {
            throw new StadiumShopException("Cannot generate receipt for an incomplete transaction");
        }
    }

    private void recordSpectatorTicket(Spectator spectator, Ticket ticket) {
    if (spectator == null) {
        throw new IllegalArgumentException("Spectator cannot be null");
    } else if (ticket == null) {
        throw new IllegalArgumentException("Ticket cannot be null");
    }

    try (RandomAccessFile file = new RandomAccessFile("spectatorTickets.dat", "rw")) {
        file.seek(file.length());

        file.writeUTF(spectator.getIdNumber());
        file.writeInt(ticket.getTicketID());

    } catch (IOException e) {
        System.err.println(e.getMessage());
    }
}
    private void writeTransaction(RandomAccessFile file, String spectatorID, Transaction transaction)
        throws IOException {

        file.writeUTF(spectatorID);
        file.writeInt(transaction.getSaleID());
        file.writeUTF(transaction.getTransactionDate().toString());
        file.writeDouble(transaction.calculatePreTaxAmount());
        file.writeDouble(transaction.calculateTax());
        file.writeDouble(transaction.calculateSubtotal());
        file.writeDouble(transaction.getPaymentReceived());
        file.writeInt(transaction.getItemCount());

        for (int x = 0; x < transaction.getItemCount(); x++) {
            TransactionItem item = transaction.getItem(x);

            if (item.getProduct() != null) {
                file.writeUTF("Product");
                file.writeInt(item.getProduct().getProductID());
                file.writeUTF(item.getProduct().getName());
            } else {
                file.writeUTF("Ticket");
                file.writeInt(item.getTicket().getTicketID());
                file.writeUTF(item.getTicket().getFixture().getId());
            }

            file.writeInt(item.getQuantity());
            file.writeDouble(item.getPriceAtPurchase());
            file.writeDouble(item.calculateLineTotal());
        }
    }

    public void recordTransaction(Spectator spectator, Transaction transaction) {
        if (spectator == null) {
            throw new IllegalArgumentException("Spectator cannot be null");
        } else if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        } else if (!transaction.getIsCompleted()) {
            throw new StadiumShopException("Cannot record an incomplete transaction");
        }

        try (RandomAccessFile file = new RandomAccessFile("transactions.dat", "rw")) {
            file.seek(file.length());
            writeTransaction(file, spectator.getIdNumber(), transaction);

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void retrieveTransactionHistory() {
        try (RandomAccessFile file = new RandomAccessFile("transactions.dat", "r")) {
            while (file.getFilePointer() < file.length()) {

                System.out.println("\n===== Transaction History =====");
                System.out.println("Spectator ID: " + file.readUTF());
                System.out.println("Sale ID: " + file.readInt());
                System.out.println("Transaction Date: " + file.readUTF());
                System.out.printf("Subtotal: $%.2f%n", file.readDouble());
                System.out.printf("Tax: $%.2f%n", file.readDouble());
                System.out.printf("Total: $%.2f%n", file.readDouble());
                System.out.printf("Payment Received: $%.2f%n", file.readDouble());
                int itemCount = file.readInt();
                System.out.println("Items:");
                for (int x = 0; x < itemCount; x++) {
                    String itemType = file.readUTF();
                    int itemID = file.readInt();
                    String itemName = file.readUTF();
                    int quantity = file.readInt();
                    double price = file.readDouble();
                    double lineTotal = file.readDouble();

                    System.out.println("\nType: " + itemType);
                    System.out.println("ID: " + itemID);
                    System.out.println("Name / Fixture: " + itemName);
                    System.out.println("Quantity: " + quantity);
                    System.out.printf("Price: $%.2f%n", price);
                    System.out.printf("Line Total: $%.2f%n", lineTotal);
                }
                System.out.println("------------------------------");
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
    
    public void displayProducts() {
    	System.out.println("\n--------Stadium Shop Inventory------");
    	
    	
    	System.out.println("\n---Food Items---");
    	retrieveFoodItemInventory();
    	
    	System.out.println("\n--------Stadium Shop Inventory------");
    	retrieveMerchandiseInventory();
    }
}   

