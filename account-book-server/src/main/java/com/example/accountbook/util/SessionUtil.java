package com.example.accountbook.util;

import com.example.accountbook.common.SessionConstants;
import com.example.accountbook.common.UserRole;
import com.example.accountbook.common.exception.BusinessException;
import com.example.accountbook.common.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class SessionUtil {

    private SessionUtil() {
    }

    public static Long getCurrentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        Object userId = session.getAttribute(SessionConstants.USER_ID);
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return (Long) userId;
    }

    public static String getCurrentRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object role = session.getAttribute(SessionConstants.ROLE);
        return role != null ? role.toString() : null;
    }

    public static boolean isAdmin(HttpServletRequest request) {
        return UserRole.ADMIN.equals(getCurrentRole(request));
    }
}
