package org.jeecg.exterior.constant;

import java.util.Arrays;
import java.util.List;

public interface CmResponseConstant {

    /**
     * 响应状态码（00000成功 66666、66667处理中）
     */
    String SUCCESS = "00000";
    String CODE_PROCESS_66666 = "66666";
    String CODE_PROCESS_66667 = "66667";

    // 第三方配置项
    List<String> PAYMENT_CONFIG_TYPES = Arrays.asList(
            "allinpay-public-key-str",
            "query-url",
            "sp-app-id",
            "app-id",
            "secret-key",
            "download-url",
            "private-key-str",
            "format",
            "charset",
            "sign-type",
            "version",
            "open_account_url",
            "pay_url",
            "upload_url",
            "open_account_callback_url",
            "protocol_sign_callback_url",
            "protocol_sign_jump_url",
            "member_info_supplement_callback_url"
    );
}
