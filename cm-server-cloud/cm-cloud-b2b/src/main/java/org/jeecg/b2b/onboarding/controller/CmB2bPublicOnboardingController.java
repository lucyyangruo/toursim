package org.jeecg.b2b.onboarding.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.b2b.onboarding.service.ICmB2bPublicOnboardingService;
import org.jeecg.b2b.onboarding.vo.PublicClaimVO;
import org.jeecg.b2b.onboarding.vo.PublicOnboardingApplyVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.shiro.IgnoreAuth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Api(tags = "B2B-公开入驻")
@RestController
@RequestMapping("/b2b")
public class CmB2bPublicOnboardingController {

    @Autowired
    private ICmB2bPublicOnboardingService publicOnboardingService;

    @IgnoreAuth
    @ApiOperation(value = "提交公开入驻申请")
    @PostMapping("/public/onboarding/apply")
    public Result<Map<String, Object>> apply(@RequestBody PublicOnboardingApplyVO vo) {
        return Result.OK("入驻申请已提交，请等待审核", publicOnboardingService.apply(vo));
    }

    @IgnoreAuth
    @ApiOperation(value = "发送主体认领验证码")
    @PostMapping("/public/onboarding/send-claim-code")
    public Result<Map<String, Object>> sendClaimCode(@RequestBody PublicClaimVO vo) {
        return Result.OK("认领验证码已发送", publicOnboardingService.sendClaimCode(vo));
    }

    @ApiOperation(value = "认领B2B主体")
    @PostMapping("/onboarding/claim")
    public Result<Map<String, Object>> claim(@RequestBody PublicClaimVO vo) {
        return Result.OK("认领成功", publicOnboardingService.claim(vo));
    }
}
