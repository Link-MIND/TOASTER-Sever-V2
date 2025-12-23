package com.app.toaster;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * toaster-api 의 컨트롤러 슬라이스 테스트(@WebMvcTest)가 찾는 설정 클래스.
 * 실제 앱(ToasterApplication)은 toaster-bootstrap 에 있어 이 모듈의 테스트 클래스패스에 없다.
 */
@ConfigurationPropertiesScan
@SpringBootApplication
class ApiTestApplication {
}
