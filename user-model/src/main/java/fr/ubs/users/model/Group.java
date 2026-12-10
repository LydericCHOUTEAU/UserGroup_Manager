package fr.ubs.users.model;

import org.json.JSONObject;
import jakarta.validation.constraints.*;

public class Group {
  private static final String GID_FIELD = "gid";
  private static final String NAME_FIELD = "name";

  @NotNull
  @Min(0)
  private Integer gid;

  @NotBlank
  private String name;

  public Group() {}

  public Group(Integer gid, String name){
    this.gid = gid;
    this.name = name;
  }

  public Integer getGid() {
    return gid;
  }
  public void setGid(Integer gid) {
    this.gid = gid;
  }

  public String getName() {
    return name;
  }
  public void setName(String name) {
    this.name = name;
  }

  public static Group fromJSON(JSONObject obj){
    if(obj == null) return null;
    Integer gid = obj.has(GID_FIELD) ? obj.getInt(GID_FIELD) : null;
    String name = obj.optString(NAME_FIELD, null);
    return new Group(gid, name);
  }

  public JSONObject toJSON(){
    JSONObject obj = new JSONObject();
    obj.put(GID_FIELD, this.gid);
    obj.put(NAME_FIELD, this.name);
    return obj;
  }
  @Override
  public String toString(){
    return this.toJSON().toString();
  }
}
