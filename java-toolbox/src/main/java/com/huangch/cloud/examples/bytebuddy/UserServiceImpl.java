package com.huangch.cloud.examples.bytebuddy;

import com.huangch.cloud.examples.excel.User;

import java.util.ArrayList;
import java.util.List;

/**
 * @author huangch
 * @since 2023-11-10
 */
public class UserServiceImpl implements IUserService {


    @Override
    public String echo() {
        List<User> users = new ArrayList<User>();
        users.add(new User());
        System.out.println("hello world 111");
        return "aa";
    }
}
