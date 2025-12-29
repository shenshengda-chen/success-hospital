package com.hsc.hospital.service;

import com.hsc.hospital.entity.po.Drug;
import com.hsc.hospital.entity.vo.DrugPageVo;

public interface DrugService {

    DrugPageVo findDrugsPage(Integer pageNum, Integer pageSize, String drName);
    Drug findDrug(Integer drId);
    /** 减少药物数量 @param drId 药物id @param usedNumber 数量 @return 结果 */
    Boolean reduceDrugNumber(Integer drId, Integer usedNumber);
    /** 添加药物 @param drug 药物信息 @return 结果 */
    Boolean addDrug(Drug drug);
    /** 删除药物 @param drId 药物id @return 结果 */
    Boolean deleteDrug(Integer drId);
    /** 修改药物 @param drug 药物信息 @return 结果 */
    Boolean modifyDrug(Drug drug);

}
