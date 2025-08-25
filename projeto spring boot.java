// src/main/java/com/example/patterns/model/Notificacao.java
package com.example.patterns.model;

public class Notificacao {

    private final String destinatario;
    private final String titulo;
    private final String corpo;
    private final String tipo; // "email", "sms", etc.

    // Construtor privado para forçar o uso do Builder
    private Notificacao(Builder builder) {
        this.destinatario = builder.destinatario;
        this.titulo = builder.titulo;
        this.corpo = builder.corpo;
        this.tipo = builder.tipo;
    }

    // Getters
    public String getDestinatario() { return destinatario; }
    public String getTitulo() { return titulo; }
    public String getCorpo() { return corpo; }
    public String getTipo() { return tipo; }
    
    @Override
    public String toString() {
        return "Notificacao{" + "destinatario='" + destinatario + '\'' + ", titulo='" + titulo + '\'' + ", corpo='" + corpo + '\'' + ", tipo='" + tipo + '\'' + '}';
    }

    // Classe interna Builder
    public static class Builder {
        private String destinatario;
        private String titulo;
        private String corpo;
        private String tipo;

        public Builder(String tipo, String destinatario) {
            this.tipo = tipo;
            this.destinatario = destinatario;
        }

        public Builder comTitulo(String titulo) {
            this.titulo = titulo;
            return this;
        }

        public Builder comCorpo(String corpo) {
            this.corpo = corpo;
            return this;
        }

        public Notificacao construir() {
            return new Notificacao(this);
        }
    }
}

// src/main/java/com/example/patterns/strategy/Notificador.java
package com.example.patterns.strategy;

import com.example.patterns.model.Notificacao;

public interface Notificador {
    void enviar(Notificacao notificacao);
    String getTipo(); // Método para identificar a estratégia
}
// src/main/java/com/example/patterns/strategy/EmailNotificador.java
package com.example.patterns.strategy;

import com.example.patterns.model.Notificacao;
import org.springframework.stereotype.Component;

@Component("email") // Nome do bean para fácil identificação
public class EmailNotificador implements Notificador {

    @Override
    public void enviar(Notificacao notificacao) {
        System.out.println("Enviando notificação por E-MAIL...");
        System.out.println("Para: " + notificacao.getDestinatario());
        System.out.println("Título: " + notificacao.getTitulo());
        System.out.println("Corpo: " + notificacao.getCorpo());
        System.out.println("E-mail enviado com sucesso!");
    }

    @Override
    public String getTipo() {
        return "email";
    }
}
// src/main/java/com/example/patterns/strategy/SmsNotificador.java
package com.example.patterns.strategy;

import com.example.patterns.model.Notificacao;
import org.springframework.stereotype.Component;

@Component("sms")
public class SmsNotificador implements Notificador {

    @Override
    public void enviar(Notificacao notificacao) {
        System.out.println("Enviando notificação por SMS...");
        System.out.println("Para: " + notificacao.getDestinatario());
        System.out.println("Mensagem: " + notificacao.getCorpo());
        System.out.println("SMS enviado com sucesso!");
    }
    
    @Override
    public String getTipo() {
        return "sms";
    }
}
// src/main/java/com/example/patterns/service/NotificationService.java
package com.example.patterns.service;

import com.example.patterns.model.Notificacao;
import com.example.patterns.strategy.Notificador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service // Anotação que torna esta classe um Singleton gerenciado pelo Spring
public class NotificationService {

    // Spring injeta todas as implementações de Notificador em um mapa!
    // A chave é o nome do bean (ex: "email", "sms") e o valor é a instância.
    private final Map<String, Notificador> notificadores;

    @Autowired
    public NotificationService(List<Notificador> notificadoresList) {
        this.notificadores = notificadoresList.stream()
                .collect(Collectors.toMap(Notificador::getTipo, Function.identity()));
    }

    public void notificar(Notificacao notificacao) {
        Notificador notificador = notificadores.get(notificacao.getTipo());
        
        if (notificador == null) {
            throw new IllegalArgumentException("Tipo de notificação inválido ou não suportado: " + notificacao.getTipo());
        }
        
        notificador.enviar(notificacao);
    }
}
// src/main/java/com/example/patterns/controller/NotificationController.java
package com.example.patterns.controller;

import com.example.patterns.model.Notificacao;
import com.example.patterns.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// DTO para receber os dados da requisição
record NotificationRequest(String tipo, String destinatario, String titulo, String corpo) {}

@RestController
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/enviar")
    public String enviarNotificacao(@RequestBody NotificationRequest request) {
        // Usando o Padrão Builder para criar o objeto Notificacao
        Notificacao notificacao = new Notificacao.Builder(request.tipo(), request.destinatario())
                .comTitulo(request.titulo())
                .comCorpo(request.corpo())
                .construir();
        
        notificationService.notificar(notificacao);
        
        return "Notificação agendada para envio!";
    }
}
