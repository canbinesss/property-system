package com.example.modules.auth.service;

public record PermissionGrant(String permissionCode, String dataScope) {
    public boolean allows(String requestedCode) {
        return requestedCode != null && requestedCode.equals(permissionCode);
    }
}
