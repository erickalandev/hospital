package com.tech.fiap.notificacao.service;

import com.tech.fiap.notificacao.dto.NotificacaoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService {

    private final JavaMailSender mailSender;
    private final String remetente;

    public NotificacaoService(JavaMailSender mailSender,
                              @Value("${spring.mail.username}") String remetente) {
        this.mailSender = mailSender;
        this.remetente = remetente;
    }

    public void enviarEmail(NotificacaoDTO notificacaoDTO) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(remetente);
        email.setTo(notificacaoDTO.destinatario());
        email.setSubject("Notificação do Hospital");
        email.setText(notificacaoDTO.mensagem());

        mailSender.send(email);
    }
}
