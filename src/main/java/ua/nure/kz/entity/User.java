package ua.nure.kz.entity;

import java.io.Serializable;
import java.util.List;

public class User implements Serializable {
    private int id;
    private String login;
    private String password;
    private String fullName;
    private Role role;
    private List<Team> teams;

    public User() {}
    public User(int id, String login, String password, String fullName, Role role, List<Team> teams) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.teams = teams;
    }

    public int getId() { return id; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public List<Team> getTeams() { return teams; }

    public void setId(int id) { this.id = id; }
    public void setLogin(String login) { this.login = login; }
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setRole(Role role) { this.role = role; }
    public void setTeams(List<Team> teams) { this.teams = teams; }

    public String getTeamsAsString() {
        if (teams == null || teams.isEmpty()) {
            return "Не призначено";
        }
        return teams.stream()
                .map(Team::getName)
                .reduce((t1, t2) -> t1 + ", " + t2)
                .orElse("");
    }
}