package com.hsc.hospital.service;

import com.hsc.hospital.entity.dto.request.AddCheckRequest;
import com.hsc.hospital.entity.dto.request.UpdateCheckRequest;
import com.hsc.hospital.entity.vo.CheckVo;
import com.hsc.hospital.entity.vo.ChecksPageVo;

public interface CheckService {
    ChecksPageVo findChecksPage(Integer pageNum, Integer pageSize, String query);
    CheckVo findCheck(Integer chId);
    Boolean addCheck(AddCheckRequest request);
    Boolean deleteChecks(Integer chId);
    Boolean updateChecks(UpdateCheckRequest request);
}
