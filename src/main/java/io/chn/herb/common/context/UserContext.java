package io.chn.herb.common.context;

import io.chn.herb.common.BusinessException;
import io.chn.herb.common.StatusCode;
import jdk.jshell.Snippet;

public final class UserContext {
    private static final ThreadLocal<LoginUser> USER_CONTEXT = new ThreadLocal<>();

    private UserContext() {

    }

    // set
    public static void set(LoginUser user) {
        USER_CONTEXT.set(user);
    }

    // get
    public static LoginUser get() {
        return USER_CONTEXT.get();
    }

    // getAccountId
    public static long requireAccountId() {
        LoginUser user = USER_CONTEXT.get();
        if (user == null) {
            throw new BusinessException(StatusCode.UNAUTHORIZED);
        }
        return user.accountId();
    }

    // getRole
    public static String requireRole() {
        LoginUser user = USER_CONTEXT.get();
        if (user == null) {
            throw new BusinessException(StatusCode.UNAUTHORIZED);
        }
        return user.role();
    }

    // isAdmin
    public static boolean isAdmin() {
        LoginUser user = USER_CONTEXT.get();
        return user != null && user.isAdmin();
    }

    // requireAdmin
    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BusinessException(StatusCode.FORBIDDEN);
        }
    }

    public static void clear() {
        USER_CONTEXT.remove();
    }

}
