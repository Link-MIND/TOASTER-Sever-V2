package com.app.toaster.common.url;

import com.app.toaster.common.crypto.Sha256;
import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 저장되는 링크 URL (개인 링크, 공용 아이템 공통). 중복 판정과 미리보기 캐시 키는 {@link #hash()} 로 한다.
 *
 * <p>공유 시트로 들어오는 URL 은 인코딩되지 않은 한글, 공백, '|' 등이 흔해서 java.net.URI 로 엄격하게 검사하지 않는다.
 * 정규화(앞뒤 공백 제거)와 형식 검사는 MySQL 로 똑같이 재현할 수 있어야 한다 — migration/ 참고.
 * <ul>
 *   <li>정규화: {@code REGEXP_REPLACE(url, '^[[:space:]]+|[[:space:]]+$', '')}</li>
 *   <li>형식: {@code REGEXP '^https?://[^/?#[:space:]]+([/?#]|$)'}</li>
 *   <li>해시: {@code SHA2(정규화된 url, 256)}</li>
 * </ul>
 */
public record LinkUrl(String value) {

    public static final int MAX_LENGTH = 2048;

    private static final Pattern HTTP_URL = Pattern.compile("^https?://([^/?#\\s]+)(?:[/?#].*)?$",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    public LinkUrl {
        if (value == null) {
            throw new BusinessException(CommonErrorCode.INVALID_URL);
        }
        value = value.strip();
        if (value.length() > MAX_LENGTH || !HTTP_URL.matcher(value).matches()) {
            throw new BusinessException(CommonErrorCode.INVALID_URL);
        }
    }

    public String hash() {
        return Sha256.hex(value);
    }

    /**
     * userinfo 와 포트를 뗀 호스트 (소문자).
     */
    public String host() {
        Matcher matcher = HTTP_URL.matcher(value);
        matcher.matches();
        String authority = matcher.group(1);
        String hostAndPort = authority.substring(authority.lastIndexOf('@') + 1);
        int colon = hostAndPort.startsWith("[") ? hostAndPort.indexOf(']') + 1 : hostAndPort.indexOf(':');
        String host = colon > 0 && colon < hostAndPort.length() ? hostAndPort.substring(0, colon) : hostAndPort;
        return host.toLowerCase(Locale.ROOT);
    }
}
