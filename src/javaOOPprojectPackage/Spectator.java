package javaOOPprojectPackage;
/*
    Author: Raheem Silvera
    awawawawa
*/
public class Spectator extends Person {
    private Ticket[] tickets;
    private Transaction[] transactions;
    private int ticketCount;
    private int transactionCount;

    
    public Spectator(String idNumber, String name, int age, String gender) {

    super(idNumber, name, age, gender);
    this.tickets = new Ticket[100];
    this.transactions = new Transaction[100];
    this.ticketCount = 0;
    this.transactionCount = 0;
    }

    @Override
	public String roles()
	{
		return "Spectator: " + getName();
	}

    // reject null checks cap add n goes up
    public void addTicket(Ticket ticket) {
        if (ticket == null){
            throw new IllegalArgumentException("Ticket cannot be null.");
        } else if (ticketCount < tickets.length) {
            tickets[ticketCount++] = ticket;
        } else {
            throw new IllegalStateException("Cannot add more tickets.");
        }
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null){
            throw new IllegalArgumentException("Transaction cannot be null.");
        } else if (transactionCount < transactions.length) {
            transactions[transactionCount++] = transaction;
        } else {
            throw new IllegalStateException("Cannot add more transactions.");
        }
    }

    public void displayTickets() {
        for (int i = 0; i < ticketCount; i++) {
        tickets[i].showTicketDetails();
        }
    }

    public void displayTransactions() {
        for (int i = 0; i < transactionCount; i++) {
            transactions[i].displayTransactionDetails();
        }
    }

    public void displaySpectatorDetails() {

        System.out.println(super.toString());
        System.out.println("\nTicket Details:");
        displayTickets();
        System.out.println("\nTransaction History:");
        displayTransactions();  
    }
    
}
