package com.demo.hexagonal.infraestructure.mail;

import com.demo.hexagonal.domain.port.output.IProductoMailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductoMailAdapter implements IProductoMailService {

    private final JavaMailSender mailSender;

    @Override
    public Mono<Void> enviarNotificacion(String destinatario, String asunto, String mensaje) {
        // boundedElastic porque JavaMailSender es bloqueante
        return Mono.fromRunnable(() -> {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(destinatario);
            mail.setSubject(asunto);
            mail.setText(mensaje);
            mailSender.send(mail);
            log.info("[MAIL_SENT] destinatario={} asunto={}", destinatario, asunto);
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    public Mono<Void> notificarStockBajo(String nombreProducto, int stockActual) {
        String asunto  = "Alerta: Stock bajo — " + nombreProducto;
        String mensaje = "El producto '" + nombreProducto + "' tiene stock bajo. Disponible: " + stockActual;
        return enviarNotificacion("admin@empresa.com", asunto, mensaje);
    }
}
