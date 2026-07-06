package fyi.ect.common.login;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public class LoginContext {
    private static final String USER_KEY = "user";

    public static boolean userLoggedIn(HttpSession session) {
        LoginUser userDTO = (LoginUser) session.getAttribute(USER_KEY);
        return userDTO != null;
    }

    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param session session
     * @return
     */
    public static UserTypeEnum userType(HttpSession session) {
        LoginUser userDTO = (LoginUser) session.getAttribute(USER_KEY);
        return userDTO.getUserType();
    }
    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param session session
     * @return
     */
    public static String userTypeCode(HttpSession session) {
        return LoginContext.userType(session).getCode();
    }
    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param session session
     * @return
     */
    public static boolean userIsActive(HttpSession session) {
        LoginUser userDTO = (LoginUser) session.getAttribute(USER_KEY);
        return userDTO.isActive();
    }
    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param session session
     * @return
     */
    public static int userId(HttpSession session) {
        LoginUser userDTO = (LoginUser) session.getAttribute(USER_KEY);
        return userDTO.getId();
    }

    public static boolean userLoggedIn(HttpServletRequest request) {
        return LoginContext.userLoggedIn(request.getSession());
    }
    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param request request
     * @return
     */
    public static UserTypeEnum userType(HttpServletRequest request) {
        return LoginContext.userType(request.getSession());
    }
    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param request request
     * @return
     */
    public static String userTypeCode(HttpServletRequest request) {
        return LoginContext.userTypeCode(request.getSession());
    }
    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param request request
     * @return
     */
    public static boolean userIsActive(HttpServletRequest request) {
        return LoginContext.userIsActive(request.getSession());
    }
    /**
     * <h2>注意：空指针异常</h2>
     * 调用前总是要使用userLoggedIn方法判断非空，或者通过业务逻辑确保非空。千万不要改成“为空则返回false”，这会混淆方法的目的。
     * @param request request
     * @return
     */
    public static int userId(HttpServletRequest request) {
        return LoginContext.userId(request.getSession());
    }


    public static void setLoginUser(HttpSession session, LoginUser user) {
        session.setAttribute(USER_KEY, user);
    }

    public static void setLoginUser(HttpServletRequest request, LoginUser user) {
        LoginContext.setLoginUser(request.getSession(), user);
    }
}
