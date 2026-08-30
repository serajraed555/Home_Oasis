package com.example.homeoasis.model;

public class Plant {
    private String name;
    private String subCategory;
    private String season;
    private String harvestPeriod;
    private String wateringNeeds;
    private String soilType;
    private String sunNeeds;
    private String description;
    private String plantingMethod;
    private int imageResId; // معرف الصورة
    private int startMonth;
    private int endMonth;

    public Plant(String name, String subCategory, String season, String harvestPeriod, String wateringNeeds, String soilType, String sunNeeds, String description, String plantingMethod, int imageResId, int startMonth, int endMonth) {
        this.name = name;
        this.subCategory = subCategory;
        this.season = season;
        this.harvestPeriod = harvestPeriod;
        this.wateringNeeds = wateringNeeds;
        this.soilType = soilType;
        this.sunNeeds = sunNeeds;
        this.description = description;
        this.plantingMethod = plantingMethod;
        this.imageResId = imageResId;
        this.startMonth = startMonth;
        this.endMonth = endMonth;
    }

    public String getName() { return name; }
    public String getSubCategory() { return subCategory; }
    public String getSeason() { return season; }
    public String getHarvestPeriod() { return harvestPeriod; }
    public String getWateringNeeds() { return wateringNeeds; }
    public String getSoilType() { return soilType; }
    public String getSunNeeds() { return sunNeeds; }
    public String getDescription() { return description; }
    public String getPlantingMethod() { return plantingMethod; }
    public int getImageResId() { return imageResId; }
    public int getStartMonth() { return startMonth; }
    public int getEndMonth() { return endMonth; }
}
