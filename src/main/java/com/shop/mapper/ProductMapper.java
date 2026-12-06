package com.shop.mapper;

import com.shop.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品数据访问接口，负责动态条件分页和商品增删改查。
 */
public interface ProductMapper {

    /** 统计符合筛选条件的商品数量。 */
    long count(@Param("name") String name,
               @Param("category") String category,
               @Param("status") Integer status);

    /** 查询当前页商品。 */
    List<Product> selectPage(@Param("name") String name,
                             @Param("category") String category,
                             @Param("status") Integer status,
                             @Param("offset") int offset,
                             @Param("size") int size);

    /** 按主键查询商品详情。 */
    Product findById(@Param("id") Long id);

    /** 新增商品。 */
    int insert(Product product);

    /** 按主键更新商品。 */
    int update(Product product);

    /** 按主键删除商品。 */
    int deleteById(@Param("id") Long id);

    /** 下单时原子扣减库存，库存不足或商品下架时返回 0。 */
    int decrementStock(@Param("id") Long id, @Param("quantity") int quantity);

    /** 取消订单时恢复库存，商品已删除时返回 0。 */
    int increaseStock(@Param("id") Long id, @Param("quantity") int quantity);
}
