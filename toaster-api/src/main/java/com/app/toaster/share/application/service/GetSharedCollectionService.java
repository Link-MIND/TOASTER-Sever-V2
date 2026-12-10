package com.app.toaster.share.application.service;

import com.app.toaster.share.application.port.in.GetSharedCollectionUseCase;
import com.app.toaster.share.application.port.in.MemberView;
import com.app.toaster.share.application.port.out.InvitePort;
import com.app.toaster.share.application.port.out.MemberPort;
import com.app.toaster.share.application.port.out.UserNicknamePort;
import com.app.toaster.share.application.service.MemberAccess.Access;
import com.app.toaster.share.domain.Invite;
import com.app.toaster.share.domain.Member;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetSharedCollectionService implements GetSharedCollectionUseCase {

    private final MemberAccess memberAccess;
    private final MemberPort memberPort;
    private final InvitePort invitePort;
    private final UserNicknamePort nicknamePort;
    private final Clock clock;

    GetSharedCollectionService(MemberAccess memberAccess, MemberPort memberPort, InvitePort invitePort,
                               UserNicknamePort nicknamePort, Clock clock) {
        this.memberAccess = memberAccess;
        this.memberPort = memberPort;
        this.invitePort = invitePort;
        this.nicknamePort = nicknamePort;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public SharedCollectionDetail get(long userId, long collectionId) {
        Access access = memberAccess.require(userId, collectionId);
        List<Member> members = memberPort.findAllByCollection(collectionId).stream()
                .sorted(Member.BY_SENIORITY)
                .toList();
        Map<Long, String> nicknames = nicknamePort.findNicknames(
                members.stream().map(Member::userId).collect(Collectors.toSet()));
        List<MemberView> memberViews = members.stream()
                .map(m -> new MemberView(m.userId(), nicknames.get(m.userId()), m.role(), m.joinedAt()))
                .toList();
        Instant now = Instant.now(clock);
        // 만료된 링크는 보여주지 않는다 → 화면에는 "링크 만들기" 가 뜬다
        List<Invite> invites = access.member().role().canManage()
                ? invitePort.findActiveByCollection(collectionId).stream().filter(i -> i.isUsableAt(now)).toList()
                : List.of();
        return new SharedCollectionDetail(access.collection(), access.member().role(), memberViews, invites);
    }
}
