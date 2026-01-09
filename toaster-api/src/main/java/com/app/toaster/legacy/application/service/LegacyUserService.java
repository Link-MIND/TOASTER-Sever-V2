package com.app.toaster.legacy.application.service;

import com.app.toaster.collection.application.port.in.GetCollectionsUseCase;
import com.app.toaster.collection.application.port.in.GetCollectionsUseCase.CollectionSort;
import com.app.toaster.collection.domain.Collection;
import com.app.toaster.identity.application.port.in.GetMyProfileUseCase;
import com.app.toaster.identity.application.port.in.MyProfile;
import com.app.toaster.legacy.application.port.in.LegacyUserUseCase;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase;
import com.app.toaster.link.application.port.in.GetLinkCountsUseCase.LinkCounts;
import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase;
import com.app.toaster.link.application.port.in.GetWeeklyLinkStatsUseCase.WeeklyLinkStats;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class LegacyUserService implements LegacyUserUseCase {

    /** 레거시 서버는 한국 시간으로 "이번 주" 를 셌다 */
    private static final ZoneId LEGACY_ZONE = ZoneId.of("Asia/Seoul");
    private static final int MAIN_PAGE_CATEGORIES = 3;

    private final GetMyProfileUseCase getMyProfileUseCase;
    private final GetLinkCountsUseCase getLinkCountsUseCase;
    private final GetWeeklyLinkStatsUseCase getWeeklyLinkStatsUseCase;
    private final GetCollectionsUseCase getCollectionsUseCase;
    private final LegacyProperties.DefaultImages defaultImages;

    LegacyUserService(GetMyProfileUseCase getMyProfileUseCase, GetLinkCountsUseCase getLinkCountsUseCase,
                      GetWeeklyLinkStatsUseCase getWeeklyLinkStatsUseCase, GetCollectionsUseCase getCollectionsUseCase,
                      LegacyProperties properties) {
        this.getMyProfileUseCase = getMyProfileUseCase;
        this.getLinkCountsUseCase = getLinkCountsUseCase;
        this.getWeeklyLinkStatsUseCase = getWeeklyLinkStatsUseCase;
        this.getCollectionsUseCase = getCollectionsUseCase;
        this.defaultImages = properties.defaultImages();
    }

    @Override
    public MainPage mainPage(long userId) {
        MyProfile profile = getMyProfileUseCase.getMyProfile(userId);
        LinkCounts counts = getLinkCountsUseCase.getCounts(userId);
        List<Collection> collections = getCollectionsUseCase.getCollections(userId, CollectionSort.MANUAL);
        // 레거시 규칙: 클립이 4개 미만이면 전부, 아니면 최근 열어본 3개
        List<Collection> shown = collections.size() <= MAIN_PAGE_CATEGORIES ? collections
                : getCollectionsUseCase.getCollections(userId, CollectionSort.RECENTLY_OPENED).stream()
                        .limit(MAIN_PAGE_CATEGORIES)
                        .toList();
        return new MainPage(
                profile.nickname(),
                counts.all().total() - counts.all().unread(),
                counts.all().total(),
                LegacyCategories.of(shown, counts));
    }

    @Override
    public MyPage myPage(long userId) {
        MyProfile profile = getMyProfileUseCase.getMyProfile(userId);
        LinkCounts counts = getLinkCountsUseCase.getCounts(userId);
        WeeklyLinkStats weekly = getWeeklyLinkStatsUseCase.getWeeklyStats(userId, LEGACY_ZONE);
        return new MyPage(
                profile.nickname(),
                defaultImages.profileOr(profile.profileImageUrl()),
                counts.all().total() - counts.all().unread(),
                weekly.read(),
                weekly.saved());
    }

    @Override
    public Settings settings(long userId) {
        return new Settings(getMyProfileUseCase.getMyProfile(userId).nickname(), false);
    }

    @Override
    public PushAllowed changePushAllowed(long userId, boolean allowed) {
        return new PushAllowed(allowed);
    }
}
