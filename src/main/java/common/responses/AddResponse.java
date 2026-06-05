package common.responses;

public class AddResponse extends Response {
    public int newId;

    public AddResponse(String res, int newId) {
        super("add", res);
        this.newId = newId;
    }
}
