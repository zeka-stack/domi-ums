package dev.dong4j.zeka.ums.menu.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import dev.dong4j.zeka.ums.menu.entity.po.RoleMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色-菜单关联数据访问接口(物理删除).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper
public interface RoleMenuDao extends BaseMapper<RoleMenu> {
}
