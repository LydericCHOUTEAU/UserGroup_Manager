package fr.ubs.users.model;

import java.io.File;
import java.util.List;
import jakarta.validation.constraints.*;

public class Main{

    public static void main(String[] args) {
        File f = new File("Test.json");
        try{
            JSONFileReader reader = new JSONFileReader(f);
            reader.toString();
            List<Group> g = reader.getGroups();
            List<User> u = reader.getUsers();
            g.add(new Group(1001, "newgroup"));
            u.add(new User(1001, 1001, "newuser", "A new user", "password", null));
            JSONFileWriter writer = new JSONFileWriter(f);
            writer.writeData(g, u);
        } catch (Exception e){
            System.out.println("Error reading the file: " + e.getMessage());
            return;
        }
    }
}
