package dev.dong4j.zeka.ums.client.dao;

import dev.dong4j.zeka.starter.mybatis.base.BaseDao;
import dev.dong4j.zeka.ums.client.entity.po.Client;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户端数据访问接口.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper
public interface ClientDao extends BaseDao<Client> {
}
