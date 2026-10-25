package dev.dong4j.zeka.ums.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import dev.dong4j.zeka.ums.user.entity.po.Account;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录账号数据访问接口.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper
public interface AccountDao extends BaseMapper<Account> {
}
