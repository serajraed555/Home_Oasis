package com.example.homeoasis;

public class Plant {
    private String name;
    private String subCategory; // خضروات/فواكه/أشجار ظل
    private String season; // صيفي/شتوي/ربيعي
    private String harvestPeriod;
    private String wateringNeeds;
    private String soilType;
    private String description;

    public Plant(String name, String subCategory, String season, String harvestPeriod, String wateringNeeds, String soilType, String description) {
        this.name = name;
        this.subCategory = subCategory;
        this.season = season;
        this.harvestPeriod = harvestPeriod;
        this.wateringNeeds = wateringNeeds;
        this.soilType = soilType;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public String getSeason() {
        return season;
    }

    public String getHarvestPeriod() {
        return harvestPeriod;
    }

    public String getWateringNeeds() {
        return wateringNeeds;
    }

    public String getSoilType() {
        return soilType;
    }

    public String getDescription() {
        return description;
    }
}
