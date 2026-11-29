package com.example.agenfree;

// Essa classe serve para compartilhar informações entre as activity
public class AppData {

    private static AppData instance;

    public boolean freelancer = true;
    public boolean viewFreelancer = false;

    private AppData() {}

    public static AppData getInstance(){
        if (instance == null) {
            instance = new AppData();
        }
        return instance;
    }
}
