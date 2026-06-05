package common.responses;


import java.util.List;

public class HistoryResponse extends Response {
    public final List<String> history;

    public HistoryResponse(String res, List<String> history) {
        super("history", res);
        this.history = history;
    }
}
