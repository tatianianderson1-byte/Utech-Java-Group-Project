package javaOOPprojectPackage;
/*
    Author: Raheem Silvera
    awawawawa
*/
import java.time.LocalDate;

public class FoodItem extends Product{
    public enum foodCategory{
        MEALS, SNACKS, BEVERAGES, DESSERTS, NOTHING
    }
    private LocalDate expiryDate;
    private foodCategory category;
    private String ingredients;
    private boolean isPerishable;
    // assume food is only ordered in batches

    public FoodItem(){
        super();
        this.expiryDate = LocalDate.now();
        this.category = foodCategory.NOTHING;
        this.ingredients = "N/A";
        this.isPerishable = false;
    }

    public FoodItem (int productID, String name, double price, String description, int qtyInStock,
        boolean isActive, LocalDate expiryDate, foodCategory category, String ingredients,
        boolean isPerishable){
        super(productID, name, price, description, qtyInStock, isActive);
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date cannot be null");
        }else if (category == null) {
            throw new IllegalArgumentException("Food category cannot be null");
        }
        validateString(ingredients, "Ingredients");
        
        this.expiryDate = expiryDate;
        this.category = category;
        this.ingredients = ingredients;
        this.isPerishable = isPerishable;
    }

    public FoodItem (FoodItem f){
        super(f);
        this.expiryDate = f.expiryDate;
        this.category = f.category;
        this.ingredients = f.ingredients;
        this.isPerishable = f.isPerishable;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public foodCategory getCategory() {
        return category;
    }

    public String getIngredients() {
        return ingredients;
    }
    public boolean getIsPerishable (){
        return isPerishable;
    }

    //probs need to separate for spacing
    @Override
    public void showProductDetails(){
        super.Display();
        System.out.println("Category: " + category);
        System.out.println("Expiry Date: " + expiryDate);
        System.out.println("Ingredients: " + ingredients);
        System.out.println("Perishable: " + isPerishable);
    }
    @Override 
    public long calculateRecordLength(){
        /*productid + price + qtyinstock + isActive + Name + Description
          expiry day, month, year + category + ingredients + isPerishable*/
        return (((4 + 8 + 4 + 1 + 122 + 452) + (4 + 4 + 4 + 29 + 602 + 1)));
    }
    public boolean isExpired(){
        return expiryDate.isBefore(LocalDate.now());
    }
    public void checkExpiryDate(){
        LocalDate today = LocalDate.now();

        if (isExpired()){
            System.out.println("Expired");
        } else if (!expiryDate.isAfter(today.plusDays(7))) {
            System.out.println("Expiring soon");
        } else {
            System.out.println("Not expired");
        }
    }

}