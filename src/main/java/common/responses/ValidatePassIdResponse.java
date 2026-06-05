package common.responses;

import java.util.Set;

public class ValidatePassIdResponse extends Response {
    public Set<String> passIds;

    public ValidatePassIdResponse(String res, Set<String> passIds) {
        super("val", res);
        this.passIds = passIds;
    }
}
