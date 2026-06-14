package xyz.lorcasdev.model;

import xyz.lorcasdev.model.enums.ComplexityLevel;
import xyz.lorcasdev.util.Validator;

public class CatalogItem {
    private int id;
    private Catalog catalog;
    private Item item;
    private boolean isOptional;
    private boolean isActive;
    private ComplexityLevel complexityLevel;
    private Integer priceOverride;
    private Double hoursOverride;
    
    // Constructor Vacío, se llena despues con setters
    public CatalogItem() {}

    // Constructor solo con ID para referencias cruzadas
    public CatalogItem(int id) {
        this.id = id;
    }
    
    // Constructor sin id (para insertar nuevos registros)
    public CatalogItem(Catalog catalog, Item item, ComplexityLevel complexityLevel, Integer priceOverride, Double hoursOverride) {
	this.catalog = catalog;
        this.item = item;
        this.complexityLevel = complexityLevel;
        this.priceOverride = priceOverride;
        this.hoursOverride = hoursOverride;
    }
    
    // Constructor para lectura de BD
    public CatalogItem(int id, Catalog catalog, Item item, Boolean isOptional, Boolean isActive, ComplexityLevel complexityLevel, Integer priceOverride, Double hoursOverride) {
        this.id = id;
        setCatalog(catalog);
        setItem(item);
        setIsOptional(isOptional);
        setActive(isActive);
        setComplexityLevel(complexityLevel);
        setPriceOverride(priceOverride);
        setHoursOverride(hoursOverride);
    }
    
    public void setCatalog(Catalog catalog) {
        Validator.notNull(catalog, "catalog");
        this.catalog = catalog;
    }
    
    public void setItem(Item item) {
	Validator.notNull(item, "item");
        this.item = item;
    }

    public void setIsOptional(boolean isOptional) {
        this.isOptional = isOptional;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public void setComplexityLevel(ComplexityLevel complexityLevel) {
        if (complexityLevel == null) {
            throw new IllegalArgumentException("La complejidad es obligatoria");
        }

        this.complexityLevel = complexityLevel;
    }

    public void setPriceOverride(Integer priceOverride) {
        if (priceOverride != null) {
            Validator.positive(priceOverride, "sobreescritura de precio");
        }
        this.priceOverride = priceOverride;
    }

    public void setHoursOverride(Double hoursOverride) {
        if (hoursOverride != null) {
            Validator.notNegative(hoursOverride, "sobreescritura de horas");
        }
        this.hoursOverride = hoursOverride;
    }

    public int getId() {
        return id;
    }

    public Catalog getCatalog() {
        return catalog;
    }

    public Item getItem() {
        return item;
    }

    public boolean isOptional() {
        return isOptional;
    }

    public boolean isActive() {
        return isActive;
    }

    public ComplexityLevel getComplexityLevel() {
        return complexityLevel;
    }

    public Integer getPriceOverride() {
        return priceOverride;
    }

    public Double getHoursOverride() {
        return hoursOverride;
    }

    public int getFinalPrice() {
        return priceOverride != null
                ? priceOverride
                : item.getBaseUnitPrice();
    }

    public double getFinalEstimatedHours() {
        return hoursOverride != null
                ? hoursOverride
                : item.getBaseEstimatedHours();
    }

    @Override
    public String toString() {
        return String.format("CatalogItem[%d] - Service: %s, Item: %s (%s) | %,d | %.1f hrs | %s | %s",
                id, catalog.getName(), item.getName(), complexityLevel, getFinalPrice(), getFinalEstimatedHours(),
                isOptional ? "Opcional" : "Obligatorio",
                isActive ? "Activo" : "Inactivo");
    }
}
