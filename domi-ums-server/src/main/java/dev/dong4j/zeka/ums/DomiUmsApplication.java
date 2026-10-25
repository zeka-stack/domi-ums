package dev.dong4j.zeka.ums;

import dev.dong4j.zeka.starter.launcher.ZekaStarter;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Domi UMS 用户中心启动入口.
 *
 * <p>用户/账号/角色/菜单/客户端主数据的唯一持有方, 认证服务(domi-auth)登录时
 * 通过内部接口回调本服务获取用户与角色. 包名落在框架默认扫描前缀内.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@SpringBootApplication
public class DomiUmsApplication extends ZekaStarter {
}
