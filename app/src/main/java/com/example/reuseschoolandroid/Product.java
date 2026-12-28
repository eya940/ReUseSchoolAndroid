package com.example.reuseschoolandroid;

public class Product {

    private int id;
    private int user_id;
    private String title;
    private String description;
    private String category;
    private String condition_product;
    private String type;
    private String image;
    private String status;

    public Product(int id, int user_id, String title,
                   String description, String category,
                   String condition_product, String type,
                   String image, String status) {

        this.id = id;
        this.user_id = user_id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.condition_product = condition_product;
        this.type = type;
        this.image = image;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getUser_id() {
        return user_id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getCondition_product() {
        return condition_product;
    }

    public String getType() {
        return type;
    }

    public String getImage() {
        return image;
    }

    public String getStatus() {
        return status;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setCondition_product(String condition_product) {
        this.condition_product = condition_product;
    }

    public void setType(String type) {
        this.type = type;
    }
}
