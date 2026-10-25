package dev.dong4j.zeka.ums.role.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import dev.dong4j.zeka.ums.role.entity.po.UserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户-角色关联数据访问接口(物理删除, 无需 BaseDao 增强).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper
public interface UserRoleDao extends BaseMapper<UserRole> {
}
