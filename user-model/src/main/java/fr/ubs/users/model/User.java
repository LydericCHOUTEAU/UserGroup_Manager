package fr.ubs.users.model;

import org.json.JSONObject;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public class User {
  private static final String UID_FIELD = "uid";
  private static final String GID_FIELD = "gid";
  private static final String LOGIN_FIELD = "login";
  private static final String DESCRIPTION_FIELD = "description";
  private static final String PASSWORD_FIELD = "password";
  private static final String EXPIRATION_DATE_FIELD = "expiration_date";

  @NotNull
  private int uid;

  @NotNull
  private int gid;

  @NotNull
  private String login;

  @NotNull
  private String description;

  @NotNull
  private String password;

  @NotNull
  private LocalDate expirationDate;

  private User() {
  }

  public User(int uid, int gid, String login, String desc, String password, LocalDate expDate) {
    this.uid = uid;
    this.gid = gid;
    this.login = login;
    this.description = desc;
    this.password = password;
    this.expirationDate = expDate;
  }

  public int getUid() { return this.uid; }
  public int getGid() { return this.gid; }
  public String getLogin() { return this.login; }
  public String getDescription() { return this.description; }
  public String getPassword() { return this.password; }
  public LocalDate getExpirationDate() { return this.expirationDate; }

  public org.json.JSONObject toJSON() {
    org.json.JSONObject obj = new org.json.JSONObject();
    obj.put(UID_FIELD, this.uid);
    obj.put(GID_FIELD, this.gid);
    obj.put(LOGIN_FIELD, this.login);
    obj.put(DESCRIPTION_FIELD, this.description == null ? org.json.JSONObject.NULL : this.description);
    obj.put(PASSWORD_FIELD, this.password == null ? org.json.JSONObject.NULL : this.password);
    if (this.expirationDate != null) obj.put(EXPIRATION_DATE_FIELD, this.expirationDate.toString());
    else obj.put(EXPIRATION_DATE_FIELD, org.json.JSONObject.NULL);
    return obj;
  }

  public static User fromJson(JSONObject obj) {
    if (obj == null) return null;
    int uid = obj.getInt(UID_FIELD);
    int gid = obj.getInt(GID_FIELD);
    String login = obj.optString(LOGIN_FIELD, null);
    String description = obj.optString(DESCRIPTION_FIELD, null);
    String password = obj.optString(PASSWORD_FIELD, null);
    LocalDate expDate = null;
    if (obj.has(EXPIRATION_DATE_FIELD) && !obj.isNull(EXPIRATION_DATE_FIELD)) {
      String s = obj.optString(EXPIRATION_DATE_FIELD, null);
      if (s != null && !s.isEmpty()) {
        expDate = LocalDate.parse(s);
      }
    }
    return new User(uid, gid, login, description, password, expDate);
  }
}
