package com.lab.borrow.common;

import com.lab.borrow.config.UserContext;

/**
 * 服务层角色校验工具。
 * 前端路由守卫只负责体验，真正的越权拦截必须落在服务端 service 层。
 */
public final class RoleGuard {

    private RoleGuard() {}

    public static boolean isAdmin() {
        String role = UserContext.getRole();
        return "ADMIN".equals(role) || "SUPER_ADMIN".equals(role);
    }

    public static boolean isSuperAdmin() {
        return "SUPER_ADMIN".equals(UserContext.getRole());
    }

    /** 实验室管理员及以上可用 */
    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BizException(403, "无权限访问：需要实验室管理员及以上角色");
        }
    }

    /** 仅系统管理员可用 */
    public static void requireSuperAdmin() {
        if (!isSuperAdmin()) {
            throw new BizException(403, "无权限访问：需要系统管理员角色");
        }
    }
}
