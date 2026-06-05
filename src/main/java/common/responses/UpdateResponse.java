package common.responses;

public class UpdateResponse extends Response {
    public UpdateResponse(String res) {
        super("update_by_id", res);
    }
}
