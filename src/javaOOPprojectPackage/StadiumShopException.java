package javaOOPprojectPackage;
/*
    Author: Raheem Silvera
    awawawawa
*/
public class StadiumShopException extends RuntimeException {

    public StadiumShopException(String message) {
        super(message);
    }
}

/*
    for
    Insufficient product stock.
    Ticket sales exceeding stadium capacity.
    Insufficient payment.
    Attempting to sell an already-sold ticket.
    Duplicate product or ticket IDs.
*/
