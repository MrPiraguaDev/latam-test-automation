package com.greensqa.generator.service;

import java.nio.file.Path;

public interface IEmailService {
    void sendWithAttachment(Path attachment, String subject, String body);
}
