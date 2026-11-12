package Team2.DTO;

/**
 * 사용자 정보를 계층 사이에서 전달하는 객체이다.
 */
public class DUserDTO {
    private final long userId;
    private String name;
    private String userStatus;

    public DUserDTO(long userId, String name, String userStatus) {
        this.userId = userId;
        this.name = name;
        this.userStatus = userStatus;
    }

    public long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
    }
}
