package com.app.toaster.common.error;

/**
 * 각 모듈이 자기 enum 으로 구현한다. 도메인에서도 쓰므로 프레임워크 타입에 의존하지 않는다.
 */
public interface ErrorCode {

    String name();

    int status();

    String message();
}
