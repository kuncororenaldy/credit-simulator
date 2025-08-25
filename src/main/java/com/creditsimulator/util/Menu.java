package com.creditsimulator.util;

public class Menu {
    public void show() {
        System.out.println("\nCommands:");
        System.out.println(" show - list commands");
        System.out.println(" new - start input wizard");
        System.out.println(" save-sheet <name> - save current result to sheets/<name>.json");
        System.out.println(" switch-sheet <name> - load existing sheet and make it active");
        System.out.println(" list - list saved sheets");
        System.out.println(" load - load inputs from JSON web service and auto-calc");
        System.out.println(" exit - quit");
    }
}
