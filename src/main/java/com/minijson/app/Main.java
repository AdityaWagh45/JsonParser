package com.minijson.app;

public final class Main {
    
    private Main() {

    }
    public static void main(String[] args) {
        System.out.println("Welcome to MiniJson Project!!");
        System.out.println("Command Line Arguments Received : " + args.length);
        
        for(int i = 0; i < args.length; i++) {
            System.out.println(String.format("Index : %d - argument : %s", i, args[i]));
        }
    }
}