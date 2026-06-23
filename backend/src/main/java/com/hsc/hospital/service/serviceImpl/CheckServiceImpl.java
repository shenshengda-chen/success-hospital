package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.entity.convert.CheckConvert;
import com.hsc.hospital.entity.dto.request.AddCheckRequest;
import com.hsc.hospital.entity.dto.request.UpdateCheckRequest;
import com.hsc.hospital.entity.po.Checks;
import com.hsc.hospital.entity.vo.CheckVo;
import com.hsc.hospital.entity.vo.ChecksPageVo;
import com.hsc.hospital.mapper.CheckMapper;
import com.hsc.hospital.service.CheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("CheckService")
@RequiredArgsConstructor
public class CheckServiceImpl extends ServiceImpl<CheckMapper, Checks> implements CheckService {

    private final CheckConvert checkConvert;

    @Override
    public ChecksPageVo findChecksPage(Integer pageNum, Integer pageSize, String query) {
        Page<Checks> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Checks> lambdaQuery = Wrappers.<Checks>lambdaQuery()
                .like(Checks::getChName, query);

        IPage<Checks> iPage = this.page(page, lambdaQuery);

        ChecksPageVo pageVo = new ChecksPageVo();
        pageVo.populatePage(iPage, checkConvert.toVoList(iPage.getRecords()));

        return pageVo;
    }

    @Override
    public CheckVo findCheck(Integer chId) {
        return checkConvert.toVo(this.getById(chId));
    }

    @Override
    public Boolean addCheck(AddCheckRequest request) {
        Checks checks = checkConvert.toPo(request);
        Checks existChecks = this.getById(checks.getChId());
        if (existChecks != null) {
            return Boolean.FALSE;
        }
        return this.save(checks);
    }

    @Override
    public Boolean deleteChecks(Integer chId) {
        return this.removeById(chId);
    }

    @Override
    public Boolean updateChecks(UpdateCheckRequest request) {
        Checks checks = checkConvert.toPo(request);
        return this.updateById(checks);
    }
}
