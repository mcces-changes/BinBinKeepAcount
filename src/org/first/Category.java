package org.first;

public class Category {
    private String id;
    private String name;
    private String icon;
    private CategoryType type;

    public Category(String id, String name, String icon, CategoryType type) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.type = type;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public CategoryType getType() { return type; }
}

