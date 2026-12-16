package ku.restaurant.dto;

// Lab 8 homework: the frontend uses `role` to show admin-only menus
public class UserInfoResponse {
   private String username;
   private String role;

   public UserInfoResponse(String username, String role) {
      this.username = username;
      this.role = role;
   }

   public String getUsername() {
      return username;
   }

   public void setUsername(String username) {
      this.username = username;
   }

   public String getRole() {
      return role;
   }

   public void setRole(String role) {
      this.role = role;
   }
}
