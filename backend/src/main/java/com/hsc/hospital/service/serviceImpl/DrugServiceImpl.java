package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.entity.convert.DrugConvert;
import com.hsc.hospital.entity.dto.request.AddDrugRequest;
import com.hsc.hospital.entity.dto.request.UpdateDrugRequest;
import com.hsc.hospital.entity.po.Drug;
import com.hsc.hospital.entity.vo.DrugPageVo;
import com.hsc.hospital.entity.vo.DrugVo;
import com.hsc.hospital.mapper.DrugMapper;
import com.hsc.hospital.service.DrugService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("DrugService")
@RequiredArgsConstructor
public class DrugServiceImpl extends ServiceImpl<DrugMapper, Drug> implements DrugService {

    private final DrugMapper drugMapper;
    private final DrugConvert drugConvert;

    @Override
    public DrugPageVo findDrugsPage(Integer pageNum, Integer pageSize, String drName) {
        Page<Drug> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Drug> lambdaQuery = Wrappers.<Drug>lambdaQuery()
                .like(Drug::getDrName, drName);

        IPage<Drug> iPage = this.drugMapper.selectPage(page, lambdaQuery);

        DrugPageVo pageVo = new DrugPageVo();
        pageVo.populatePage(iPage, drugConvert.toVoList(iPage.getRecords()));

        return pageVo;
    }

    @Override
    public DrugVo findDrug(Integer drId) {
        return drugConvert.toVo(this.getById(drId));
    }

    @Override
    public Boolean reduceDrugNumber(Integer drId, Integer usedNumber) {
        Drug drug = this.getById(drId);
        if (drug.getDrNumber() < usedNumber) {
            return Boolean.FALSE;
        }
        drug.setDrNumber(drug.getDrNumber() - usedNumber);
        return this.updateById(drug);
    }

    @Override
    public Boolean addDrug(AddDrugRequest request) {
        Drug drug = drugConvert.toPo(request);
        Drug existDrug = this.getById(drug.getDrId());
        if (existDrug != null) {
            return Boolean.FALSE;
        }
        return this.save(drug);
    }

    @Override
    public Boolean deleteDrug(Integer drId) {
        return this.removeById(drId);
    }

    @Override
    public Boolean modifyDrug(UpdateDrugRequest request) {
        Drug drug = drugConvert.toPo(request);
        return this.updateById(drug);
    }
}
