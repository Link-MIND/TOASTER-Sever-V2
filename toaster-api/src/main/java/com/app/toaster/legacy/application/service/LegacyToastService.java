package com.app.toaster.legacy.application.service;

import com.app.toaster.legacy.application.port.in.LegacyToast;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase;
import com.app.toaster.link.application.port.in.AssignLinkCollectionsUseCase;
import com.app.toaster.link.application.port.in.ChangeLinkReadStatusUseCase;
import com.app.toaster.link.application.port.in.DeleteLinkUseCase;
import com.app.toaster.link.application.port.in.GetLinkUseCase;
import com.app.toaster.link.application.port.in.RenameLinkUseCase;
import com.app.toaster.link.application.port.in.SaveLinkCommand;
import com.app.toaster.link.application.port.in.SaveLinkUseCase;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
class LegacyToastService implements LegacyToastUseCase {

    private static final int RECENT_SIZE = 3;

    private final SaveLinkUseCase saveLinkUseCase;
    private final ChangeLinkReadStatusUseCase changeLinkReadStatusUseCase;
    private final DeleteLinkUseCase deleteLinkUseCase;
    private final RenameLinkUseCase renameLinkUseCase;
    private final AssignLinkCollectionsUseCase assignLinkCollectionsUseCase;
    private final GetLinkUseCase getLinkUseCase;
    private final LegacyLinkReader linkReader;

    LegacyToastService(SaveLinkUseCase saveLinkUseCase, ChangeLinkReadStatusUseCase changeLinkReadStatusUseCase,
                       DeleteLinkUseCase deleteLinkUseCase, RenameLinkUseCase renameLinkUseCase,
                       AssignLinkCollectionsUseCase assignLinkCollectionsUseCase, GetLinkUseCase getLinkUseCase,
                       LegacyLinkReader linkReader) {
        this.saveLinkUseCase = saveLinkUseCase;
        this.changeLinkReadStatusUseCase = changeLinkReadStatusUseCase;
        this.deleteLinkUseCase = deleteLinkUseCase;
        this.renameLinkUseCase = renameLinkUseCase;
        this.assignLinkCollectionsUseCase = assignLinkCollectionsUseCase;
        this.getLinkUseCase = getLinkUseCase;
        this.linkReader = linkReader;
    }

    @Override
    public void save(long userId, String linkUrl, Long categoryId) {
        Set<Long> collectionIds = categoryId == null || categoryId <= 0 ? Set.of() : Set.of(categoryId);
        saveLinkUseCase.save(new SaveLinkCommand(userId, linkUrl, null, collectionIds));
    }

    /**
     * 레거시는 이미 같은 상태면 400 을 냈지만, 구 앱에 에러를 보여줄 이유가 없어 v2 처럼 그대로 성공시킨다.
     */
    @Override
    public ReadStatus changeReadStatus(long userId, long toastId, boolean read) {
        changeLinkReadStatusUseCase.changeReadStatus(userId, toastId, read);
        return new ReadStatus(read);
    }

    @Override
    public void delete(long userId, long toastId) {
        deleteLinkUseCase.delete(userId, toastId);
    }

    @Override
    public ModifiedTitle rename(long userId, long toastId, String title) {
        renameLinkUseCase.rename(userId, toastId, title);
        return new ModifiedTitle(getLinkUseCase.getLink(userId, toastId).displayTitle());
    }

    @Override
    public ModifiedCategory move(long userId, long toastId, long categoryId) {
        assignLinkCollectionsUseCase.assign(userId, toastId, categoryId <= 0 ? Set.of() : Set.of(categoryId));
        return new ModifiedCategory(categoryId);
    }

    @Override
    public List<LegacyToast> recentlySaved(long userId) {
        return linkReader.toToasts(userId, linkReader.recent(userId, RECENT_SIZE));
    }
}
