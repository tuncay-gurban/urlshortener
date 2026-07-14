package com.example.urlshortener;

public class Base62 {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final int BASE = ALPHABET.length();

    public static String encode(long id) {
        StringBuilder sb = new StringBuilder();

        while (id > 0) {
            int remeainder = (int) (id % BASE);
            sb.append(ALPHABET.charAt(remeainder));
            id = id / BASE;
        }

        return sb.reverse().toString();
    }
}
