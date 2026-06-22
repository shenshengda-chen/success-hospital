package com.hsc.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsc.hospital.entity.po.Doctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


 //医生相关 持久层（mapper）
@Mapper
public interface DoctorUserMapper extends BaseMapper<Doctor> {
    // @param dId   医生id@param dStar 评分@return 结果
    Boolean updateStar(@Param("dId") Integer dId, @Param("dStar") Double dStar);
     // DoctorUserMapper.java
     int updatePassword(@Param("dId") Integer dId, @Param("dPassword") String dPassword);

     List<String> selectDistinctSections();
}
