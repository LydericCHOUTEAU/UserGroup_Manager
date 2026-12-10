package fr.ubs.users.webapp;

import fr.ubs.users.model.Group;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GroupViewModel {

    private String keyword;
    private List<Group> groupList;
    private List<Group> filteredGroupList;
    private Group selectedGroup;

    private final GroupService groupService = new GroupService();

    public GroupViewModel() {
    }

    @Init
    public void init() {
        try {
            this.groupList = groupService.findAllGroups();
        } catch (IOException e) {
            this.groupList = new ArrayList<>();
        }
        this.filteredGroupList = new ArrayList<>(this.groupList);
    }

    @Command
    @NotifyChange("filteredGroupList")
    public void search() {
        try {
            if (this.keyword == null || this.keyword.isEmpty()) {
                this.filteredGroupList = new ArrayList<>(this.groupList);
            } else {
                this.filteredGroupList = groupService.searchGroup(this.keyword);
            }
        } catch (IOException e) {
            this.filteredGroupList = new ArrayList<>();
        }
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public List<Group> getGroupList() {
        return groupList;
    }

    public List<Group> getFilteredGroupList() {
        return filteredGroupList;
    }

    public Group getSelectedGroup() {
        return selectedGroup;
    }

    public void setSelectedGroup(Group selectedGroup) {
        this.selectedGroup = selectedGroup;
    }
}
