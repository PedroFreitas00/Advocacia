package Util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtil {
    public static String gerarMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5"); 
            byte[] hashBytes = md.digest(input.getBytes()); 


            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b)); 
            }
            return sb.toString();

        } catch (Exception e) {
            
            System.err.println("Erro inesperado ao gerar hash MD5: " + e.getMessage());
            throw new RuntimeException("Erro inesperado ao gerar hash MD5", e);
        }
    }
}
