package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SetmealDishMapper {
    /**
     * 根据菜品id查询对应的套餐id
     * @param dishIds
     * @return
     */
    List<Long> getSetmealIdsByDishmeaIds(List<Long> dishIds);

    /**
     * 批量保存套餐和菜品的关联关系
     * @param setmealDishes
     */
    void insertBatch(@Param("setmealDishes") List<SetmealDish> setmealDishes);

    /**
     * 批量删除套餐和菜品的关联关系
     * @param ids
     */
    void deleteBySetmealIds(@Param("setmealIds") List<Long> ids);

    /**
     * 根据套餐id删除关联的菜品
     * @param id
     */
    void deleteBySetmealId(Long id);
}
