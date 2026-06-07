package crime.reporting.system;

public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String createdAt;

    public User(int id, String username, String password, String fullName,
                String email, String phone, String role, String createdAt) {
        this.id = id; this.username = username; this.password = password;
        this.fullName = fullName; this.email = email; this.phone = phone;
        this.role = role; this.createdAt = createdAt;
    }

    public int getId()         { return id; }
    public String getUsername(){ return username; }
    public String getPassword(){ return password; }
    public String getFullName(){ return fullName; }
    public String getEmail()   { return email; }
    public String getPhone()   { return phone; }
    public String getRole()    { return role; }
    public String getCreatedAt(){ return createdAt; }
}
