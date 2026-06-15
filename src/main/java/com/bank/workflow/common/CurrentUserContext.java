package com.bank.workflow.common;

/**
 * Lưu {@link CurrentUser} theo từng request bằng ThreadLocal.
 * Được {@code MockUserFilter} set ở đầu request và clear ở cuối request.
 */
public final class CurrentUserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private CurrentUserContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        return HOLDER.get();
    }

    /**
     * Lấy user hiện tại, ném lỗi nếu thiếu header xác thực.
     */
    public static CurrentUser require() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new UnauthenticatedException("Thiếu header X-User-Id / X-User-Role");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
