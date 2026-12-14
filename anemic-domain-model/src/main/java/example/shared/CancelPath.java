package example.shared;

public interface CancelPath {
    String name();
    void cancel(Long orderId);
}
