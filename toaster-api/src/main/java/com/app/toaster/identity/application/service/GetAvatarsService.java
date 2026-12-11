package com.app.toaster.identity.application.service;

import com.app.toaster.identity.application.port.in.GetAvatarsUseCase;
import com.app.toaster.identity.domain.Avatar;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
class GetAvatarsService implements GetAvatarsUseCase {

    private final ProfileAssembler assembler;

    GetAvatarsService(ProfileAssembler assembler) {
        this.assembler = assembler;
    }

    @Override
    public List<AvatarOption> getAvatars() {
        return Arrays.stream(Avatar.values())
                .map(avatar -> new AvatarOption(avatar.key(), assembler.imageUrl(avatar)))
                .toList();
    }
}
