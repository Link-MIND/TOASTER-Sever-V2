package com.app.toaster.identity.application.port.in;

import java.util.List;

public interface GetAvatarsUseCase {

    /** 고를 수 있는 기본 아바타 (선택 화면 순서). 앱 업데이트 없이 아바타를 늘릴 수 있게 서버가 목록을 준다 */
    List<AvatarOption> getAvatars();

    record AvatarOption(String key, String imageUrl) {
    }
}
