package dev.dong4j.zeka.ums;

import dev.dong4j.zeka.kernel.test.ZekaTest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.test.context.TestPropertySource;

/**
 * 用户中心集成测试基类(复用 @ZekaTest 约定, 连接本机 domi_ums 库).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Slf4j
@ZekaTest
@TestPropertySource(locations = "classpath:application-junit.yml")
public abstract class UmsApplicationTest {
}
