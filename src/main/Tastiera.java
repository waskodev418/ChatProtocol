package main;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Tastiera {
    private static InputStreamReader input=new InputStreamReader(System.in);
    private static BufferedReader bufferInput=new BufferedReader(input);

    //metodo per legggere stringhe
    public static String leggiStringa() {
        String stringaLetta=null;
        try {
            stringaLetta=bufferInput.readLine();
        } catch (IOException e) {
            System.out.println("Errore in lettura");
        }
        return stringaLetta;
    }
    //overload metodo leggiStringa
    public static String leggiStringa(String msg) {
        String stringaLetta=null;
        System.out.println(msg);
        try {
            stringaLetta=bufferInput.readLine();
        } catch (IOException e) {
            System.out.println("Errore in lettura");
        }
        return stringaLetta;
    }
    //metodo per leggere interi
    public static int leggiIntero() {
        String stringaLetta=null;
        int number=0;
        do {
            try {
                //abbiamo letto una stringa
                stringaLetta=bufferInput.readLine();
                //convertiamo la stringa i numero
                try {
                    number=Integer.parseInt(stringaLetta);
                } catch(NumberFormatException ex) {
                    System.out.println("Inserimento non corretto");
                    stringaLetta=null;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }while(stringaLetta==null);
        return number;
    }

    public static int leggiIntero(String msg) {
        String stringaLetta=null;
        int number=0;
        do {
            System.out.println(msg);
            try {
                //abbiamo letto una stringa
                stringaLetta=bufferInput.readLine();
                //convertiamo la stringa i numero
                try {
                    number=Integer.parseInt(stringaLetta);
                } catch(NumberFormatException ex) {
                    System.out.println("Inserimento non corretto");
                    stringaLetta=null;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }while(stringaLetta==null);
        return number;
    }

    //metodo per leggere double
    public static double leggiDouble() {
        String stringaLetta=null;
        double number=0;
        do {
            try {
                //abbiamo letto una stringa
                stringaLetta=bufferInput.readLine();
                //convertiamo la stringa i numero
                try {
                    number=Double.parseDouble(stringaLetta);
                } catch(NumberFormatException ex) {
                    System.out.println("Inserimento non corretto");
                    stringaLetta=null;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }while(stringaLetta==null);
        return number;
    }



    public static double leggiDouble(String msg) {
        String stringaLetta=null;
        double number=0;
        do {
            System.out.println(msg);
            try {
                //abbiamo letto una stringa
                stringaLetta=bufferInput.readLine();
                //convertiamo la stringa i numero
                try {
                    number=Double.parseDouble(stringaLetta);
                } catch(NumberFormatException ex) {
                    System.out.println("Inserimento non corretto");
                    stringaLetta=null;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }while(stringaLetta==null);
        return number;
    }

}
