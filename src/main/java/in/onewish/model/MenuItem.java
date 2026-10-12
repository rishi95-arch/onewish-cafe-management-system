package in.onewish.model;

import java.math.BigDecimal;

public record MenuItem(long id, String name, String description, BigDecimal price, long categoryId, String category,
                       String imageUrl, String foodType, boolean available) {
    /** JavaBeans aliases used by the deployed Tomcat JSP EL resolver. */
    public long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public long getCategoryId() { return categoryId; }
    public String getCategory() { return category; }
    public String getImageUrl() { return imageUrl; }
    public String getFoodType() { return foodType; }
    public boolean isAvailable() { return available; }
}
