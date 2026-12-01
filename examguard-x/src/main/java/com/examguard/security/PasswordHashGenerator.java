
package com.examguard.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Scanner;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter your new password: ");
        String password = scanner.nextLine();

        String hash = new BCryptPasswordEncoder().encode(password);

        System.out.println("\nYour BCrypt password hash:");
        System.out.println(hash);

        scanner.close();
    }
}
