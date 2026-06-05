package common.requests;

import common.utility.User;

import java.io.Serializable;

public class Request implements Serializable {
    public final String name;
    public User user;

    public Request(String name, User user) {
        this.name = name;
        this.user = user;
    }

    public User getUser() {
        return user;
    }
}
