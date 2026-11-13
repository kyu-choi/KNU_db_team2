package Team2.Exception;

/**
 * 동일한 사용자와 유닛 조합의 멤버십이 이미 존재할 때 발생하는 업무 예외이다.
 */
public class DuplicateMembershipException extends IllegalStateException {
    public DuplicateMembershipException(String message, Throwable cause) {
        super(message, cause);
    }
}
