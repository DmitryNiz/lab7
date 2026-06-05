package common.responses;

public class AddIfMaxResponse extends Response {
    public int newId;
    public boolean isAdded;

    public AddIfMaxResponse(String res, int newId, boolean isAdded) {
        super("ad_if_max", res);
        this.newId = newId;
        this.isAdded = isAdded;
    }
}
