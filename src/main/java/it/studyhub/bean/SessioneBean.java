package it.studyhub.bean;

public record SessioneBean(
        String sessionId,
        String email,
        String ruoloAutenticato,
        boolean autenticato) {
}
