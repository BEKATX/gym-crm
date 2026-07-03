package com.gym.crm.util;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component // Tells Spring to manage this class
public class ProfileUtils {

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    // Requirement: Username calculated from first name and last name
    public String generateUsername(String firstName, String lastName, List<String> existingUsernames) {
        String base = firstName + "." + lastName;
        int maxSuffix = -1;
        boolean exactMatch = false;

        for (String uname : existingUsernames) {
            if (uname.equals(base)) {
                exactMatch = true;
            } else if (uname.startsWith(base)) {
                try {
                    // Check if there is a number at the end
                    int suffix = Integer.parseInt(uname.substring(base.length()));
                    maxSuffix = Math.max(maxSuffix, suffix);
                } catch (NumberFormatException ignored) {
                    // Ignore if it's not a number
                }
            }
        }

        if (!exactMatch && maxSuffix == -1) {
            return base; // e.g., John.Smith
        }
        return base + (maxSuffix == -1 ? 1 : maxSuffix + 1); // e.g., John.Smith1
    }

    // Requirement: Password generated as a random 10 chars length string
    public String generatePassword() {
        StringBuilder pwd = new StringBuilder(10);
        Random rnd = new Random();
        for (int i = 0; i < 10; i++) {
            pwd.append(CHARS.charAt(rnd.nextInt(CHARS.length())));
        }
        return pwd.toString();
    }
}