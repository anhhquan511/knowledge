package com.knowledge.patterns.singleton;

public class Main {
    public static void main(String[] args) {
        AppConfigManager configA = AppConfigManager.getInstance();
        AppConfigManager configB = AppConfigManager.getInstance();

        System.out.println("Same instance? " + (configA == configB));
        configA.set("app.env", "production");
        System.out.println("Read from configB -> app.env = " + configB.get("app.env"));

        EnumConfigRegistry.INSTANCE.setFeature("betaSearch", true);
        System.out.println("Enum Singleton -> betaSearch = " + EnumConfigRegistry.INSTANCE.isFeatureEnabled("betaSearch"));
    }
}
