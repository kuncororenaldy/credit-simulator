package com.creditsimulator;

import com.creditsimulator.controller.CreditController;

public class App {
    public static void main(String[] args) {
        CreditController controller = new CreditController();
        if (args.length > 0 && "file".equalsIgnoreCase(args[0])) {
            controller.runFromFiles(java.util.Arrays.copyOfRange(args, 1, args.length));
        } else {
            controller.runInteractive();
        }
    }
}
