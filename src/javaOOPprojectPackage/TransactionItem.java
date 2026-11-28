package javaOOPprojectPackage;
/*
    Author: Raheem Silvera
    awawawawa
*/

public class TransactionItem{
    private Product product;
    private Ticket ticket;
    private int quantity;
    private double priceAtPurchase;


    public TransactionItem(Product product, int quantity){
        if (product == null){
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (quantity <= 0){
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    
        this.product = product;
        this.quantity = quantity;
        //priceAtPurchase is set to the product's price at the time of purchase
        this.priceAtPurchase = product.getPrice();
        this.ticket = null; // No ticket associated with product
    }

    public TransactionItem(Ticket ticket, int quantity){
        if (ticket == null){
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        if (quantity <= 0){
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    
        this.ticket = ticket;
        this.quantity = quantity;
        //priceAtPurchase is set to the ticket's price at the time of purchase
        this.priceAtPurchase = ticket.getPrice();
        this.product = null; // No product associated with ticket
    }
    public Product getProduct() {
        return product;
    }
    public Ticket getTicket() {
        return ticket;
    }
    public int getQuantity() {
        return quantity;
    }

    public double calculateLineTotal(){
        return priceAtPurchase * quantity;
    }

    public void displayItemDetails(){
        if (product != null) {
            System.out.println("Product ID: " + product.getProductID());
            System.out.println("Product Name: " + product.getName());
        } else if (ticket != null) {
            System.out.println("Ticket ID: " + ticket.getTicketID());
            System.out.println("Fixture: " + ticket.getFixture().getId());
        }
        System.out.println("Price at Purchase: " + priceAtPurchase);
        System.out.println("Quantity: " + quantity);
        System.out.println("Line Total: " + calculateLineTotal());
    }
}