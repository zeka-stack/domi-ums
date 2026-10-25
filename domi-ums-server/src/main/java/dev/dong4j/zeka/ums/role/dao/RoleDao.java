package dev.dong4j.zeka.ums.role.dao;

import dev.dong4j.zeka.starter.mybatis.base.BaseDao;
import dev.dong4j.zeka.ums.role.entity.po.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色数据访问接口.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper
public interface RoleDao extends BaseDao<Role> {
}
