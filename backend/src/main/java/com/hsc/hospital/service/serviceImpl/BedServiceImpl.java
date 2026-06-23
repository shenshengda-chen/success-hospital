package com.hsc.hospital.service.serviceImpl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.entity.convert.BedConvert;
import com.hsc.hospital.entity.dto.request.AddBedRequest;
import com.hsc.hospital.entity.dto.request.UpdateBedRequest;
import com.hsc.hospital.entity.po.Bed;
import com.hsc.hospital.entity.vo.BedPageVo;
import com.hsc.hospital.entity.vo.BedVo;
import com.hsc.hospital.mapper.BedMapper;
import com.hsc.hospital.service.BedService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("BedService")
@RequiredArgsConstructor
public class BedServiceImpl extends ServiceImpl<BedMapper, Bed> implements BedService {

    private final BedConvert bedConvert;

    @Override
    public List<BedVo> findEmptyBed() {
        return bedConvert.toVoList(lambdaQuery().eq(Bed::getBState, 0).list());
    }

    @Override
    public List<BedVo> findBedByPid(Integer pId) {
        return bedConvert.toVoList(lambdaQuery().eq(Bed::getPId, pId).list());
    }

    @Override
    public BedPageVo findAllBeds(Integer pageNum, Integer pageSize, String query) {
        Page<Bed> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Bed> lambdaQuery = Wrappers.<Bed>lambdaQuery().like(Bed::getPId, query);

        IPage<Bed> iPage = this.page(page, lambdaQuery);

        BedPageVo pageVo = new BedPageVo();
        pageVo.populatePage(iPage, bedConvert.toVoList(iPage.getRecords()));

        return pageVo;
    }

    @Override
    public BedVo findBed(Integer bId) {
        return bedConvert.toVo(this.getById(bId));
    }

    @Override
    public Boolean addBed(AddBedRequest request) {
        Bed bed = bedConvert.toPo(request);
        Bed existBed = this.getById(bed.getBId());

        if (existBed != null) {
            return Boolean.FALSE;
        }

        bed.setBState(0);

        return this.save(bed);
    }

    @Override
    public Boolean updateBed(UpdateBedRequest request) {
        Bed bed = bedConvert.toPo(request);
        Bed existBed = this.getById(bed.getBId());

        if (existBed != null && existBed.getBState().equals(1)) {
            return false;
        }

        bed.setBStart(DateUtil.today());
        bed.setBState(1);
        bed.setVersion(existBed.getVersion());

        return this.updateById(bed);
    }

    @Override
    public Boolean deleteBed(Integer bId) {
        return this.removeById(bId);
    }

    @Override
    public Boolean clearBed(int bId) {
        return lambdaUpdate()
                .set(Bed::getPId, -1)
                .set(Bed::getDId, -1)
                .set(Bed::getBReason, null)
                .set(Bed::getBStart, null)
                .set(Bed::getBState, 0)
                .eq(Bed::getBId, bId)
                .update();
    }

    @Override
    public Integer countBed(String bStart) {
        return lambdaQuery().eq(Bed::getBStart, bStart).count();
    }
}
