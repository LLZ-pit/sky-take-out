package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    //注入菜品和套餐的关联mapper
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    /*
    * 新增菜品和对应的口味
    * */
@Transactional//事务注解
    @Override
    public void saveWitherFlavor(DishDTO dishDTO) {
    //dishDto里面有口味数据所以不能传入dismapper里面要新建对象
    Dish dish = new Dish();
    BeanUtils.copyProperties(dishDTO,dish);
    //1.向菜品表插入一条数据
    dishMapper.insert(dish);
    //获取insert生成的主键值
    long dishId = dish.getId();

    //2.向口味表插入n条数据
    List<DishFlavor> flavors = dishDTO.getFlavors();
    if(flavors!=null&&flavors.size()>0){
        //要将获取的dishId交给dishflavors;
        flavors.forEach(flavor->{
            flavor.setDishId(dishId);
        });

        dishFlavorMapper.insertBatch(flavors);


    }


}
/*
* 菜品的分页查询
* */
    @Override
    public PageResult pageQueryDTO(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());//表示开始分页
        Page <DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(),page.getResult());

    }

    @Override
    public void deleteById(List<Long> ids) {
        //在删除之前要进行2个判断
        //1.判断是否起售中根据id查statis
        ids.forEach(id->{
           Dish dish = dishMapper.getById(id);
           if(dish.getStatus() == StatusConstant.ENABLE){
               //说明当前菜品在售卖
               throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }

        });

        //2.有没有被套餐包含要操作setmeal_dish用dish的id来查setmeal_dish看有没有套餐
       List<Long> setmealIds = setmealDishMapper.getSetmealDishIdsByDishId(ids);//一个菜可能对应多个套餐所以用集合来装
        if(setmealIds!=null&&setmealIds.size()>0){
            //说明存在所以不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }


        //3.判断可以删除的菜品是关联口味
       /* ids.forEach(id->{
            dishMapper.deleteById(id);
            //删除菜品对应的口味
           dishFlavorMapper.deleteByDishId(id);
        });*/
        //根据菜品id集合批量删除菜品数量
        dishMapper.deleteByIds(ids);

        //根据菜品id集合批量删除关联的口味数据
        dishFlavorMapper.deleteByDishIds(ids);

    }

    @Override
    public DishVO getByIdWithFlavor(Long id) {
        //1.根据id查菜品
        Dish dish = dishMapper.getById(id);

        //2.根据id查口味
      List<DishFlavor> dishFlavors =  dishFlavorMapper.getByDishId(id);
      DishVO dishVO = new DishVO();
      BeanUtils.copyProperties(dish,dishVO);//对象属性拷贝将dishFlavors和dishVo相同的属性拷贝给dishVo
     dishVO.setFlavors(dishFlavors);
        return dishVO;

    }
    /*根据iD修改菜品的基本信息和口味信息
     * */
    @Override
    public void updateWithFlavor(DishDTO dishDTO) {
        //1.修改菜品表
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.updateWithFlavor(dish);

        //2.修改口味表 先删除原有的口味信息 再插入口味数据
        //删除口味
        dishFlavorMapper.deleteByDishId(dish.getId());
        //重新插入口味
       List<DishFlavor> flavors = dishDTO.getFlavors();
        if(flavors!=null&&flavors.size()>0){
            //要将获取的dishId交给dishflavors;
            flavors.forEach(flavor->{
                flavor.setDishId(dish.getId());
            });

            dishFlavorMapper.insertBatch(flavors);
  }

    }

    @Override
    public List<Dish> list(Long categoryId) {
        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return dishMapper.list(dish);
    }

    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        /**
         * 条件查询菜品和口味
         * @param dish
         * @return
         */
            List<Dish> dishList = dishMapper.list(dish);

            List<DishVO> dishVOList = new ArrayList<>();

            for (Dish d : dishList) {
                DishVO dishVO = new DishVO();
                BeanUtils.copyProperties(d,dishVO);

                //根据菜品id查询对应的口味
                List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());

                dishVO.setFlavors(flavors);
                dishVOList.add(dishVO);
            }

            return dishVOList;

    }
}
