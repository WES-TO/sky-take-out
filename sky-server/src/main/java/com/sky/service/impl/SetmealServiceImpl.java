package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.CustomException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SetmealServiceImpl implements SetmealService {


    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    SetmealDishMapper setmealDishMapper;

    /**
     * 新增套餐，同时需要保存套餐和菜品的关联关系
     * @param setmealDTO
     */
    @Transactional
    @Override
    public void saveWithDish(SetmealDTO setmealDTO) {

        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        //向套餐表插入1条数据
        setmealMapper.insert(setmeal);

        //获取insert语句生成的主键值
        Long setmealId = setmeal.getId();

        //保存套餐和菜品的关联关系
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && setmealDishes.size() > 0) {
            setmealDishes.forEach(setmealDish -> {
                setmealDish.setSetmealId(setmealId);
            });

            //回填套餐id
            setmealDTO.setId(setmealId);

            //向套餐菜品关系表批量插入多条数据
            setmealDishMapper.insertBatch(setmealDishes);
        }
    }

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {

        //使用PageHelper插件进行分页
        PageHelper.startPage(setmealPageQueryDTO.getPage(),setmealPageQueryDTO.getPageSize());

        //执行查询(根据DTO里的条件动态查询)
        Page<Setmeal> page = setmealMapper.pageQuery(setmealPageQueryDTO);

        //封装成统一的PageResult返回

        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 批量删除套餐
     * @param ids
     */
    @Transactional
    @Override
    public void deleteBatch(List<Long> ids) {
        // 1. 根据 id 查询套餐状态
        List<Setmeal> setmeals = setmealMapper.selectByIds(ids);
        if (setmeals != null && !setmeals.isEmpty()) {
            // 2. 如果套餐还在起售状态，不能删除
            for(Setmeal setmeal : setmeals){
                if (setmeal.getStatus() == StatusConstant.ENABLE) {
                    throw new CustomException("套餐正在起售中，不能删除");
                }
            }
        }
        // 3. 删除套餐和菜品的关联关系（先删从表）
        setmealDishMapper.deleteBySetmealIds(ids);

        // 4. 删除套餐本身（再删主表）
        setmealMapper.deleteByIds(ids);

    }

    /**
     * 套餐起售,停售
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        // 1. 构建更新对象
        Setmeal setmeal = Setmeal.builder()
                .id(id)
                .status(status)
                .build();

        // 2. 开启公共字段自动填充（如果是用了 AutoFill 切面）
        // (通常业务层的自动填充需要通过 ThreadLocal 获取当前登录用户，然后由 AOP 切面去填)
        // 可以手动设置：

        setmeal.setUpdateTime(LocalDateTime.now());
        setmeal.setUpdateUser(BaseContext.getCurrentId());

        //3.执行更新
        setmealMapper.update(setmeal);

    }

    /**
     * 根据id查询套餐
     * @param id
     * @return
     */
    @Override
    public Setmeal getById(Long id) {
        return setmealMapper.getById(id);
    }

    /**
     * 修改套餐
     * @param setmealDTO
     */
    @Override
    public void updeta(SetmealDTO setmealDTO) {
        //1. 把 DTO 转换成实体类
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        //2. 补全自动填充字段（或者使用 AOP 切面）
        setmeal.setUpdateTime(LocalDateTime.now());
        setmeal.setUpdateUser(BaseContext.getCurrentId());

        //3. 更新套餐主表（使用你之前写好的动态 update SQL）
        setmealMapper.update(setmeal);

        //4. 取出菜品列表
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && setmealDishes.size() > 0) {
            //5. 先删除旧的关联菜品（这是修改套餐的标准做法！）
            setmealDishMapper.deleteBySetmealId(setmealDTO.getId());

            // 6. 重新给每个菜品绑定套餐 ID
            setmealDishes.forEach(setmealDish -> {
                setmealDish.setSetmealId(setmealDTO.getId());
            });

            // 7. 重新批量插入新的关联菜品
            setmealDishMapper.insertBatch(setmealDishes);
        }

    }

    /**
     * 条件查询
     * @param setmeal
     * @return
     */
    public List<Setmeal> list(Setmeal setmeal) {
        List<Setmeal> list = setmealMapper.list(setmeal);
        return list;
    }

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    public List<DishItemVO> getDishItemById(Long id) {
        return setmealMapper.getDishItemBySetmealId(id);
    }
}
