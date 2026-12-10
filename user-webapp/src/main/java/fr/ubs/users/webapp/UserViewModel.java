package fr.ubs.users.webapp;

import fr.ubs.users.model.User;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserViewModel {

    private String keyword;
    private List<User> userList;
    private List<User> updatableUserList;
    private User selectedUser;

    private final UserService userService = new UserService();

    public UserViewModel() {
    }

    @Init
    public void init() {
        try {
            this.userList = userService.findAllUsers();
        } catch (IOException e) {
            this.userList = new ArrayList<>();
        }
        this.updatableUserList = new ArrayList<>(this.userList);
    }

    @Command
    @NotifyChange({"updatableUserList", "updatableUserList"})
    public void search() {
        try {
            if (this.keyword == null || this.keyword.isEmpty()) {
                this.updatableUserList = new ArrayList<>(this.userList);
            } else {
                this.updatableUserList = userService.searchUser(this.keyword);
            }
        } catch (IOException e) {
            this.updatableUserList = new ArrayList<>();
        }
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public List<User> getUserList() {
        return userList;
    }

    public List<User> getupdatableUserList() {
        return updatableUserList;
    }

    public List<User> getUpdatableUserList() {
        return updatableUserList;
    }

    public void setUpdatableUserList(List<User> updatableUserList) {
        this.updatableUserList = updatableUserList;
    }

    public User getSelectedUser() {
        return selectedUser;
    }

    public void setSelectedUser(User selectedUser) {
        this.selectedUser = selectedUser;
    }
}
