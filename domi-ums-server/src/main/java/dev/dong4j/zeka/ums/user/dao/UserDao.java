package dev.dong4j.zeka.ums.user.dao;

import dev.dong4j.zeka.starter.mybatis.base.BaseDao;
import dev.dong4j.zeka.ums.user.entity.po.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问接口.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper
public interface UserDao extends BaseDao<User> {
}
