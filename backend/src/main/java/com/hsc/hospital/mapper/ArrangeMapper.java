package com.hsc.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsc.hospital.entity.po.Arrange;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;


//排班 持久层（mapper）
@SuppressWarnings("all")
@Mapper
public interface ArrangeMapper extends BaseMapper<Arrange> {
    //根据日期还有科室查询@param arTime   时间@param dSection  科室@return 排班信息
    List<Arrange> findByTime(@Param("ar_time") String arTime, @Param("d_section") String dSection);
    // 新增悲观锁查询方法
    @Select("SELECT * FROM arrange WHERE ar_id = #{arId} FOR UPDATE")
    Arrange selectArrangeForUpdate(@Param("arId") String arId);

    // 新增扣减号源方法
    @Update("UPDATE arrange SET remaining_slots = remaining_slots - 1 WHERE ar_id = #{arId} AND remaining_slots > 0")
    int decreaseRemainingSlots(@Param("arId") String arId);

    // 新增增加号源方法（用于回滚）
    @Update("UPDATE arrange SET remaining_slots = remaining_slots + 1 WHERE ar_id = #{arId}")
    int increaseRemainingSlots(@Param("arId") String arId);
    // 新增根据ID查询
    @Select("SELECT * FROM arrange WHERE ar_id = #{arId}")
    Arrange findById(@Param("arId") String arId);
}
