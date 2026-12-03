# JWT 鉴权链路

1. 登录：`AuthService.login` 用 BCrypt 校验密码，签发含 `sub=userId`、`role=role` 的 JWT，2 小时有效。
2. 前端：Axios 请求拦截器统一注入 `Authorization: Bearer <token>`。
3. 后端：`JwtAuthFilter` 白名单放行登录与文档，其余请求解析 token 并写入 `UserContext`（ThreadLocal）。
4. 业务层：`UserContext.getUserId()/getRole()` 完成归属判断与角色校验；`finally` 中清理上下文，防止线程池污染。
5. 异常：401 令牌无效/缺失，403 角色不足。
