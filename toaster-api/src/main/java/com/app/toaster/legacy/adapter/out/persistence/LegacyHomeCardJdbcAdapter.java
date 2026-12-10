package com.app.toaster.legacy.adapter.out.persistence;

import com.app.toaster.legacy.application.port.out.LegacyHomeCardPort;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * 운영자가 DB 에 직접 넣는 몇십 줄짜리 표라 엔티티 없이 SQL 로 읽는다.
 */
@Component
class LegacyHomeCardJdbcAdapter implements LegacyHomeCardPort {

    private final JdbcClient jdbc;

    LegacyHomeCardJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Site> sites() {
        return jdbc.sql("SELECT id, title, sub, image, url FROM legacy_home_sites ORDER BY id")
                .query((rs, i) -> new Site(rs.getLong("id"), rs.getString("title"), rs.getString("sub"),
                        rs.getString("image"), rs.getString("url")))
                .list();
    }

    @Override
    public List<Link> links() {
        return jdbc.sql("SELECT id, title, image, url FROM legacy_home_links ORDER BY id")
                .query((rs, i) -> new Link(rs.getLong("id"), rs.getString("title"), rs.getString("image"), rs.getString("url")))
                .list();
    }
}
