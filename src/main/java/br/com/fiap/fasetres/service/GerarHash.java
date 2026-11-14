package br.com.fiap.fasetres.service;

public class GerarHash {
    public static void main(String[] args) {
        var encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        System.out.println(encoder.encode("senha123"));
    }
}
