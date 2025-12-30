package net.urumbu.phys_lab_ms.service;

public interface EmailService {
    void sendSimpleMessage(String to, String subject, String text);
}
