package ru.virtuoz.client;

public class User {
   public static final String ROLE_OWNER = "Owner";
   public static final String ROLE_ADMIN = "Admin";
   public static final String ROLE_BETA = "Beta";
   public static final String ROLE_YOUTUBE = "YouTube";
   public static final String ROLE_PREMIUM = "Premium";
   public static final String ROLE_USER = "User";

   public static native boolean auth();

   public static native int getUID();

   public static native String getSubscribe();

   public static native String getLogin();

   public static native String getRole();

   public static String subscribe() {
      return getSubscribe();
   }

   public static boolean hasSubscription() {
      String value = getSubscribe();
      return value != null && !value.isBlank();
   }

   public static boolean hasRole(String role) {
      String current = getRole();
      return current != null && current.equalsIgnoreCase(role);
   }

   public static boolean hasAnyRole(String... roles) {
      for (String role : roles) {
         if (hasRole(role)) {
            return true;
         }
      }

      return false;
   }

   public static boolean isUser() {
      return hasRole("User");
   }

   public static boolean isPremium() {
      return hasRole("Premium");
   }

   public static boolean isBeta() {
      return hasRole("Beta");
   }

   public static boolean isAdmin() {
      return hasRole("Admin");
   }

   public static boolean isOwner() {
      return hasRole("Owner");
   }

   public static boolean isYouTube() {
      return hasRole("YouTube");
   }

   public static boolean isStaff() {
      return isAdmin() || isOwner();
   }

   public static User.Role role() {
      return User.Role.from(getRole());
   }

   public enum Role {
      OWNER("Owner"),
      ADMIN("Admin"),
      BETA("Beta"),
      YOUTUBE("YouTube"),
      PREMIUM("Premium"),
      USER("User"),
      UNKNOWN("");

      private final String value;

      Role(String value) {
         this.value = value;
      }

      public String value() {
         return this.value;
      }

      public static User.Role from(String value) {
         for (User.Role role : values()) {
            if (role != UNKNOWN && role.value.equalsIgnoreCase(value)) {
               return role;
            }
         }

         return UNKNOWN;
      }
   }
}
