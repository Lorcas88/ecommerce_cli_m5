package xyz.lorcasdev.model;

import xyz.lorcasdev.util.Validator;

public class Item {

    private int id;
    private String name;
    private String description;
    private int baseUnitPrice;
    private double baseEstimatedHours;
    private boolean isActive;

    // Constructor Vacío, se llena despues con setters
    public Item() {}
    
    // Constructor solo con ID para referencias cruzadas
    public Item(int id) {
	this.id = id;
    }
    
    // Constructor sin id (para insertar nuevos registros)
    public Item(String name, String description, int baseUnitPrice, double baseEstimatedHours) {
    	setName(name);
        setDescription(description);
        setBaseUnitPrice(baseUnitPrice);
        setBaseEstimatedHours(baseEstimatedHours);
    }
    
    // Constructor para lectura de BD
    public Item(int id, String name, String description, int baseUnitPrice, double baseEstimatedHours, boolean isActive) {
	this.id = id;
	setName(name);
        setDescription(description);
        setBaseUnitPrice(baseUnitPrice);
        setBaseEstimatedHours(baseEstimatedHours);
        setActive(isActive);
    }

    // Setters
    public void setName(String name) {
        Validator.notEmpty(name, "nombre");
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setBaseUnitPrice(int baseUnitPrice) {
        Validator.positive(baseUnitPrice, "precio unitario base");
        this.baseUnitPrice = baseUnitPrice;
    }

    public void setBaseEstimatedHours(double baseEstimatedHours) {
        Validator.notNegative(baseEstimatedHours, "horas estimadas base");
        this.baseEstimatedHours = baseEstimatedHours;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getBaseUnitPrice() {
        return baseUnitPrice;
    }

    public double getBaseEstimatedHours() {
        return baseEstimatedHours;
    }

    public boolean isActive() {
        return isActive;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | $%d | %.1f hrs | %s", id, name, baseUnitPrice, baseEstimatedHours, isActive ? "Activo" : "Inactivo");
    }
}
