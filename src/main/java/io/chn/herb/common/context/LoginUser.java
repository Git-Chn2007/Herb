package io.chn.herb.common.context;

public record LoginUser(long accountId, String role, String deviceId) {

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
