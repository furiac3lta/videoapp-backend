package com.videoapp.backend.domain.port;

import com.videoapp.backend.domain.model.GoogleUserInfo;

public interface GoogleIdentityPort {

    GoogleUserInfo verify(String idToken);
}
