package model;

/**
 * 管理員（帳號 / 密碼 / 姓名）。
 */
public class User {
    private Integer id;
    private String account;
    private String password;
    private String name;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return account + " - " + name;
    }
}
