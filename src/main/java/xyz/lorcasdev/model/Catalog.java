package xyz.lorcasdev.model;

import xyz.lorcasdev.util.Validator;

public class Catalog {
    private int id;
    private String name;
    private String description;
    private int price;
    private boolean isActive;
    private double estimatedBaseHours;
    private String imageUrl;
    
    // Constructor Vacío, se llena despues con setters
    public Catalog() {}
    
    // Constructor solo con ID para referencias cruzadas
    public Catalog(int id) {
	this.id = id;
    }

    // Constructor con ID y nombre (para referencias con nombre)
    public Catalog(int id, String name) {
        this.id = id;
        this.name = name;
    }
    
    // Constructor sin id (para insertar nuevos registros)
    public Catalog(String name, String description) {
    	setName(name);
        setDescription(description);
    }

    // Constructor para lectura de BD
    public Catalog(int id, String name, String description, int price, boolean isActive, double estimatedBaseHours, String imageUrl) {
        this.id = id;
        setName(name);
        setDescription(description);
        setPrice(price);
        setActive(isActive);
        setEstimatedBaseHours(estimatedBaseHours);
        setImageUrl(imageUrl);
    }

    public void setName(String name) {
        Validator.notEmpty(name, "nombre");
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(int price) {
    	Validator.notNegative(price, "precio");
        this.price= price;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void setEstimatedBaseHours(double estimatedBaseHours) {
        Validator.notNegative(estimatedBaseHours, "horas base estimadas");
        this.estimatedBaseHours = estimatedBaseHours;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

    public boolean isActive() {
        return isActive;
    }

    public double getEstimatedBaseHours() {
        return estimatedBaseHours;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | $%,d | %.1f hrs | %s",
                id, name, price, estimatedBaseHours,
                isActive ? "Activo" : "Inactivo");
    }
}
