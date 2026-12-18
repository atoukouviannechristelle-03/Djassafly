package com.djassafly.ui.nav;

import com.djassafly.ui.data.Role;

public final class AccessGuard {
    private AccessGuard() {}

    public static boolean canAccess(Route route, Role role) {
        if (role == null) return route == Route.LOGIN || route == Route.REGISTER;
        if (route == Route.LOGIN || route == Route.REGISTER || route == Route.CHANGE_PASSWORD) return true;
        if (role == Role.ADMIN) return route.name().startsWith("ADMIN_");
        if (role == Role.TRANSITAIRE) return route.name().startsWith("TRANSITAIRE_");
        return route.name().startsWith("CLIENT_");
    }
}
