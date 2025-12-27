package com.project.ratio_app.email;

import com.project.ratio_app.model.User;

public interface EmailService {
    void sendAsync(User user, String message);
}
