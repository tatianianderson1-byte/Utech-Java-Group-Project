package javaOOPprojectPackage;
/*
    Author: Raheem Silvera
    awawawawa
*/

import java.time.LocalDate;

public class Transaction{
    private int saleID;
    private LocalDate transactionDate;
    private TransactionItem[] items;
    private int itemCount;
    private double paymentReceived;
    private boolean completed;
    private boolean cancelled;

    public Transaction(int saleID, LocalDate transactionDate) {
        if (saleID <= 0) {
        throw new IllegalArgumentException("Sale ID must be positive");
        }
        if (transactionDate == null) {
            throw new IllegalArgumentException("Transaction date cannot be null");
        }
        this.saleID = saleID;
        this.transactionDate = transactionDate;
        this.items = new TransactionItem[100];
        this.itemCount = 0;
        this.paymentReceived = 0.00;
        this.completed = false;
        this.cancelled = false;
    }

    public void setPaymentReceived(double paymentReceived) {
        if (paymentReceived < 0) {
            throw new IllegalArgumentException("Payment received cannot be negative");
        }
        if (completed) {
            throw new IllegalStateException("Cannot set payment received for a completed transaction");
        } 
        if (cancelled) {
            throw new IllegalStateException("Cannot set payment for a canceled transaction");
     }
        this.paymentReceived = paymentReceived;
    }

    public double getPaymentReceived() {
        return paymentReceived;
    }

    public int getSaleID() {
        return saleID;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public int getItemCount() {
        return itemCount;
    }
    public boolean getIsCompleted() {
        return completed;
    }
    public boolean getIsCancelled() {
        return cancelled;
    }

    public void addItem(TransactionItem item){
        if (completed){
            throw new IllegalStateException("Items cannot be added to a completed Transaction");
        } else if (cancelled){
            throw new IllegalStateException("Items cannot be added to a canceled Transaction");
        } else if (item == null){
            throw new IllegalArgumentException ("No items");
        } else if (itemCount >= items.length){
            throw new IllegalStateException("No more items can be added");
        }else if (item.getTicket() != null && containsTicket(item.getTicket())) {
            throw new IllegalArgumentException("Ticket is already in this transaction");
        }
        items[itemCount] = item;
        itemCount++;
    }

    public double calculateSubtotal(){
        double total = 0.0;

        for (int x = 0; x < itemCount; x++){
            total += items[x].calculateLineTotal();
        }

        return total;
    }

    //all prices include gct so this gets price b4 gct
    public double calculatePreTaxAmount(){

        return calculateSubtotal()/1.15;
    }

    public double calculateTax(){
        return calculateSubtotal() - calculatePreTaxAmount();
    }

    public boolean validatePayment(){
        //if true returns true if false is false
        if (cancelled) {
            return false;
        }
        return paymentReceived >= calculateSubtotal();
    }

    public double calculateChange() {
        if (cancelled) {
            throw new IllegalStateException("Cannot calculate change for a canceled transaction");
        } else if (!validatePayment()) {
            throw new IllegalStateException("Insufficient payment");
        }

        return paymentReceived - calculateSubtotal();
    }

    public void completeTransaction(){
        if (itemCount == 0) {
            throw new IllegalStateException("Cannot complete an empty transaction");
        }else if (completed) {
            throw new IllegalStateException("Transaction has already been completed");
        } else if (cancelled) {
            throw new IllegalStateException("Transaction has been canceled");
        } else if (!validatePayment()){
            throw new IllegalStateException("Insufficient payment");
        } else {
            completed = true;
        }
    }
    //only able to cancel before payment recieved
    public void cancelTransaction(){
        if (paymentReceived > 0) {
            throw new IllegalStateException("Transaction cannot be canceled after payment received");
        } else if (completed){
            throw new IllegalStateException("Transaction has already been completed");
        } else if (cancelled){
            throw new IllegalStateException("Transaction has already been canceled");
        } else {
            for(int x = 0; x < itemCount; x++){
                items[x] = null;
            }
            itemCount = 0;
            cancelled = true;
        }
    }
    public TransactionItem getItem(int index) {
        if (index < 0 || index >= itemCount) {
            throw new IndexOutOfBoundsException("Invalid transaction item index");
        }
        return items[index];
    }


    //prevents multiple tickets of the same ID being added to the transaction
    public boolean containsTicket(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        for (int x = 0; x < itemCount; x++) {
            Ticket existingTicket = items[x].getTicket();

            if (existingTicket != null &&existingTicket.getTicketID() == ticket.getTicketID()) {
                return true;
            }
        }
        return false;
    }

    public void displayTransactionDetails(){
        System.out.println("Sale ID: " + saleID);
        System.out.printf("Subtotal: $%.2f%n", calculatePreTaxAmount());
        System.out.printf("GCT (15%): $%.2f%n", calculateTax());
        System.out.printf("Total: $%.2f%n", calculateSubtotal());
        System.out.println("Transaction Date: " + transactionDate);
        System.out.printf("Payment Received: $%.2f%n", paymentReceived);
        if (cancelled) {
        System.out.println("Change: Not available (transaction canceled)");
        } else if (validatePayment()) {
            System.out.printf("Change: $%.2f%n", calculateChange());
        } else {
            System.out.println("Change: Not available (insufficient payment)");
        }
        System.out.println("Completed: " + completed);
        System.out.println("Items:");
        for (int x = 0; x < itemCount; x++){
            items[x].displayItemDetails();
        }
    }
}