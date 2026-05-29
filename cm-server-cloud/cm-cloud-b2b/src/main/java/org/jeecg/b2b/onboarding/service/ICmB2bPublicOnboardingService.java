package org.jeecg.b2b.onboarding.service;

import org.jeecg.b2b.onboarding.vo.PublicClaimVO;
import org.jeecg.b2b.onboarding.vo.PublicOnboardingApplyVO;

import java.util.Map;

public interface ICmB2bPublicOnboardingService {

    Map<String, Object> apply(PublicOnboardingApplyVO vo);

    Map<String, Object> sendClaimCode(PublicClaimVO vo);

    Map<String, Object> claim(PublicClaimVO vo);
}
