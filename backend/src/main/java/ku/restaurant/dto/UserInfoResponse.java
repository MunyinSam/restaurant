package ku.restaurant.dto;

public class UserInfoResponse {
   private String username;

   // TODO(assignment-2): LEARNING.md Task 4 — add a `role` field (+ getter/setter) and
   //   take it in the constructor, so the frontend can show admin-only menus.
   //   The frontend already reads `user.role` (Restaurant.jsx), so the "Add Restaurant"
   //   link appears for ROLE_ADMIN as soon as this is done.

   public UserInfoResponse(String username) {
      this.username = username;
   }

   public String getUsername() {
      return username;
   }

   public void setUsername(String username) {
      this.username = username;
   }
}
