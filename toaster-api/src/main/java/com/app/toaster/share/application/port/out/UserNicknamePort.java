package com.app.toaster.share.application.port.out;

import java.util.Map;
import java.util.Set;

public interface UserNicknamePort {

    /**
     * 없는(탈퇴한) 사용자는 결과에서 빠진다.
     */
    Map<Long, String> findNicknames(Set<Long> userIds);
}
