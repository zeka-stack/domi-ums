package dev.dong4j.zeka.ums.menu.dao;

import dev.dong4j.zeka.starter.mybatis.base.BaseDao;
import dev.dong4j.zeka.ums.menu.entity.po.Menu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单数据访问接口.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper
public interface MenuDao extends BaseDao<Menu> {
}
